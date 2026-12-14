#!/usr/bin/env python3
"""NF-01, NF-02, NF-04, NF-05: check the built app before anything ships.

  check_apk.py --apk app-debug.apk --aab app-release.aab

Fails on any permission other than AndroidX's app-private receiver permission, a target SDK
below 36, any reference to android.webkit.WebView in the release dex, or an AAB of 10 MB or
more. Uses aapt2 from the newest Android build-tools.
"""
import argparse
import os
import re
import subprocess
import sys
import zipfile
from pathlib import Path

MIN_TARGET_SDK = 36
MAX_AAB_BYTES = 10 * 1024 * 1024
ALLOWED_PERMISSION = re.compile(r'^[A-Za-z0-9_.]+\.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION$')
WEBVIEW = b'Landroid/webkit/WebView;'


def permissions_problems(names):
    return [f'unexpected permission {n}' for n in names if not ALLOWED_PERMISSION.match(n)]


def parse_permissions(aapt_output):
    """Names from `aapt2 dump permissions`, which prints `uses-permission: name='x'` lines."""
    names = re.findall(r"uses-permission(?:-sdk-23)?: name='([^']+)'", aapt_output)
    if aapt_output.count('uses-permission') != len(names):
        # An output format this parser does not know must fail, not pass silently.
        names.append('<unparsed uses-permission line>')
    return names


def parse_target_sdk(badging):
    match = re.search(r"targetSdkVersion:'(\d+)'", badging)
    return int(match.group(1)) if match else None


def target_sdk_problems(target):
    if target is None:
        return ['target SDK not found']
    if target < MIN_TARGET_SDK:
        return [f'target SDK {target} is below {MIN_TARGET_SDK}']
    return []


def dex_problems(archive):
    problems = []
    with zipfile.ZipFile(archive) as zf:
        dex = [n for n in zf.namelist() if n.endswith('.dex')]
        if not dex:
            problems.append('no dex files found')
        for name in dex:
            if WEBVIEW in zf.read(name):
                problems.append(f'{name} references android.webkit.WebView')
    return problems


def size_problems(path):
    size = os.path.getsize(path)
    if size >= MAX_AAB_BYTES:
        return [f'{Path(path).name} is {size} bytes, limit {MAX_AAB_BYTES}']
    return []


def find_aapt2():
    home = os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
    if not home:
        sys.exit('Set ANDROID_HOME to find aapt2.')
    candidates = sorted(Path(home, 'build-tools').glob('*/aapt2'),
                        key=lambda p: [int(x) if x.isdigit() else x for x in re.split(r'[.-]', p.parent.name)])
    if not candidates:
        sys.exit('aapt2 not found under build-tools.')
    return str(candidates[-1])


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--apk', required=True, help='debug or release APK for permissions and target SDK')
    parser.add_argument('--aab', required=True, help='release AAB for the dex and size checks')
    args = parser.parse_args()
    aapt2 = find_aapt2()
    perms = subprocess.run([aapt2, 'dump', 'permissions', args.apk], check=True, capture_output=True, text=True).stdout
    badging = subprocess.run([aapt2, 'dump', 'badging', args.apk], check=True, capture_output=True, text=True).stdout
    problems = (permissions_problems(parse_permissions(perms))
                + target_sdk_problems(parse_target_sdk(badging))
                + dex_problems(args.aab)
                + size_problems(args.aab))
    if problems:
        print('App check failed:')
        for p in problems:
            print(f'  {p}')
        return 1
    print(f'App check passed: no permissions beyond the private receiver one, target SDK '
          f'{parse_target_sdk(badging)}, no WebView, AAB {os.path.getsize(args.aab)} bytes.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
