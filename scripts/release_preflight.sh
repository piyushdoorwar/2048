#!/usr/bin/env bash
# RL-08: run every pre-tag check on your machine and stop at the first failure.
# Push the release tag only after this prints "Preflight passed".
#
# Usage: scripts/release_preflight.sh
# Needs: git, gh (logged in), python3, JDK 21 and the Android SDK (ANDROID_HOME).
# Prints secret names only, never a value.
set -euo pipefail
cd "$(dirname "$0")/.."

step() { printf '\n== %s\n' "$*"; }
fail() { printf '\nPreflight failed: %s\n' "$*" >&2; exit 1; }

step "1/4 Working tree clean and equal to origin/main"
git fetch --quiet origin || fail "couldn't fetch origin; check the network and retry."
[[ -z "$(git status --porcelain)" ]] || fail "the working tree has changes; commit or stash them."
[[ "$(git rev-parse HEAD)" == "$(git rev-parse origin/main)" ]] \
  || fail "HEAD is not origin/main; push or pull first so the tag lands on what CI tests."
echo "HEAD $(git rev-parse --short HEAD) is origin/main."

step "2/4 Upload signing secrets exist (names only)"
secrets=$(gh secret list --json name --jq '.[].name')
for s in TWOFOLD_UPLOAD_KEYSTORE_BASE64 TWOFOLD_UPLOAD_KEYSTORE_PASSWORD TWOFOLD_UPLOAD_KEY_ALIAS TWOFOLD_UPLOAD_KEY_PASSWORD; do
  grep -qx "$s" <<<"$secrets" || fail "secret $s is missing; run scripts/create_upload_keystore.sh."
done
echo "All four upload secrets exist."

step "3/4 CI passed on this commit"
conclusion=$(gh run list --branch main --workflow ci.yml --commit "$(git rev-parse HEAD)" --limit 1 \
  --json conclusion --jq '.[0].conclusion // ""')
[[ "$conclusion" == "success" ]] || fail "CI on this commit is '${conclusion:-missing}'; wait for a green run."

step "4/4 Guards, tests, lint and app checks"
python3 scripts/public_guard.py --history
python3 scripts/test_check_apk.py
(cd android && ./gradlew --no-daemon --console=plain :game:test :app:testDebugUnitTest :app:lintDebug \
  :app:assembleDebug :app:bundleRelease)
python3 scripts/check_apk.py --apk android/app/build/outputs/apk/debug/app-debug.apk \
  --aab android/app/build/outputs/bundle/release/app-release.aab

printf '\nPreflight passed for %s. Tag it now (git tag vX.Y.Z && git push origin vX.Y.Z), then watch the Release run.\n' \
  "$(git rev-parse --short HEAD)"
