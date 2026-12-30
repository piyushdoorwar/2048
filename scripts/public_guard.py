#!/usr/bin/env python3
"""RL-06: fail closed on private material before it reaches the public repo.

Reports paths and reasons only; never prints the matched secret.
  --staged   files staged for commit (pre-commit hook)
  --tracked  files in the index
  --history  every blob in every reachable commit (pre-push hook, CI)
"""
import argparse
import hashlib
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

# RL-06: binaries allowed in the repo, pinned by SHA-256.
APPROVED_BINARY = {
    # Gradle 9.9.4 wrapper, verified in CI by gradle/actions/wrapper-validation.
    'android/gradle/wrapper/gradle-wrapper.jar': '621008afc4f5d59357fcf06ffa644dd5aade5e091bdc363742710445f73cdaf8',
    # The app's font: web/fonts/anek-latin.woff2 as TrueType, which Android needs.
    'android/app/src/main/res/font/anek_latin.ttf': '62a0dcf07be8683ed0cc6dced5b3916375493b95f32b1877d90de6601aa55694',
    # Web game: font (Anek Latin, OFL, see web/fonts/OFL.txt) and icons drawn by web-tests/icons.mjs.
    'web/fonts/anek-latin.woff2': '0f682106199c411f22aaebb88ce1ade0a7b7c102c0df267980a0b385c0e2f43d',
    'web/icons/192.png': 'd5952c9193911479e2e47df0dbc302870df48babf400055767890bbcb00c9639',
    'web/icons/512.png': '768dd3690c626d9ef07850e7857ec678dc99648e792c36546be29aeeaa5c9634',
    'web/icons/maskable-512.png': '4d3244ab1e54d07fa32092070d30ded699b39856b844e3888edbdf502fdbbfe4',
    'web/icons/apple-180.png': '1a12fc9806e1e8e45be2c1d99de0a04266276b4b7c8e2e522a5e75fc8d370d7a',
}



def _load_history():
    """Binaries that exist only in earlier commits, pinned by SHA-256 (path -> set of digests)."""
    pinned = {}
    for line in (ROOT / 'scripts' / 'public_guard_history.txt').read_text().splitlines():
        if line.strip() and not line.startswith('#'):
            digest, path = line.split(None, 1)
            pinned.setdefault(path.strip(), set()).add(digest)
    return pinned


# Earlier binaries that stay valid in history only.
HISTORICAL_BINARY = _load_history()

PRIVATE_PATH = re.compile(
    r'(^|/)(build|captures|\.gradle|\.kotlin|\.idea)(/|$)'
    r'|(^|/)(local|keystore)\.properties$'
    r'|(^|/)\.env'
    r'|\.(jks|keystore|p12|pem|apk|aab|log)$'
)
MEDIA = ('.png', '.jpg', '.jpeg', '.webp', '.gif', '.heic', '.mp4', '.mp3', '.pdf')
SECRET = re.compile(
    r'-----BEGIN (?:RSA |EC |OPENSSH |ENCRYPTED )?PRIVATE KEY-----'
    r'|\b(?:gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{50,})\b'
    r'|\bAKIA[A-Z0-9]{16}\b'
    r'|\bAIza[0-9A-Za-z_-]{35}\b'
)
# A secret-looking key assigned a literal value. Lines that read from env/secrets are fine.
ASSIGNMENT = re.compile(
    r'(?im)^\s*["\']?(?:anthropic[._-]?api[._-]?key|api[._-]?key|store[._-]?password|key[._-]?password'
    r'|keystore[._-]?password|password|secret|token)["\']?\s*[=:]\s*["\']?([^\s"\'#]{6,})'
)
SAFE_VALUE = re.compile(r'^(\$\{\{|\$[A-Z_]|System\.getenv|os\.environ|os\.getenv|signingEnv|uploadSigning|env\.|secrets\.|<)')


def git(*args):
    return subprocess.check_output(['git', *args], cwd=ROOT)


def problems(path, data, history=False):
    reasons = []
    if PRIVATE_PATH.search(path):
        reasons.append('private or generated path')
    digest = hashlib.sha256(data).hexdigest()
    if history and digest in HISTORICAL_BINARY.get(path, ()):
        return reasons
    if path in APPROVED_BINARY:
        if digest != APPROVED_BINARY[path]:
            reasons.append('approved binary changed: verify provenance, then update its checksum')
        return reasons
    if path.lower().endswith(MEDIA):
        reasons.append('media file (screenshots and photos may hold personal data)')
    try:
        text = data.decode('utf-8')
    except UnicodeDecodeError:
        return reasons + ['unapproved binary']
    if SECRET.search(text):
        reasons.append('possible key or token')
    if path != 'scripts/public_guard.py':
        for m in ASSIGNMENT.finditer(text):
            if not SAFE_VALUE.match(m.group(1)):
                reasons.append('populated secret-like setting')
                break
    return reasons


def main():
    parser = argparse.ArgumentParser()
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument('--staged', action='store_true')
    mode.add_argument('--tracked', action='store_true')
    mode.add_argument('--history', action='store_true')
    args = parser.parse_args()
    failures = []
    if args.history:
        seen = set()
        for rev in git('rev-list', '--all').decode().split():
            for entry in filter(None, git('ls-tree', '-rz', '--full-tree', rev).split(b'\0')):
                meta, path_b = entry.split(b'\t', 1)
                mode_, _kind, oid = meta.split()
                path = path_b.decode()
                if (path, oid) in seen:
                    continue
                seen.add((path, oid))
                reasons = (['symlink or submodule'] if mode_ in (b'120000', b'160000')
                           else problems(path, git('cat-file', 'blob', oid.decode()), history=True))
                if reasons:
                    failures.append((f'{rev[:8]}:{path}', reasons))
    else:
        listing = (git('diff', '--cached', '--name-only', '--diff-filter=ACMR', '-z') if args.staged
                   else git('ls-files', '-z'))
        for path_b in filter(None, listing.split(b'\0')):
            path = path_b.decode()
            mode_ = git('ls-files', '-s', '--', path).split()[0]
            reasons = (['symlink or submodule'] if mode_ in (b'120000', b'160000')
                       else problems(path, git('show', ':' + path)))
            if reasons:
                failures.append((path, reasons))
    if failures:
        print('STOP: possible private material. Do not commit or push; review locally first.')
        for path, reasons in failures:
            print(f'  {path}: {", ".join(reasons)}')
        return 1
    print('Public guard passed. Still review the diff: patterns cannot catch every secret.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
