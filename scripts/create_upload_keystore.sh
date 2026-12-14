#!/usr/bin/env bash
# RL-04 / RL-05: create the Google Play upload keystore and store it as GitHub Actions secrets.
# Play App Signing keeps the app signing key; this repo only ever has the upload key.
#
# keytool prompts for the passwords; nothing is passed on the command line, written into the
# repo, or kept in shell history. The keystore is written OUTSIDE the repo. Back it up offline.
# If it is lost, Play can reset the upload key, but uploads stop until it does.
#
# Usage: scripts/create_upload_keystore.sh [keystore-path]
# Needs: keytool (JDK), gh (logged in, with access to this repo).
set -euo pipefail

command -v keytool >/dev/null || { echo "keytool not found. Install a JDK or set PATH." >&2; exit 1; }
command -v gh >/dev/null || { echo "gh not found. Install the GitHub CLI and run gh auth login." >&2; exit 1; }

KEYSTORE="${1:-$HOME/.android-keys/twofold-upload.jks}"
ALIAS="twofold-upload"

case "$(realpath -m "$KEYSTORE")" in
  "$(git rev-parse --show-toplevel)"/*) echo "Refusing to write the keystore inside the repo." >&2; exit 1 ;;
esac
if [ -e "$KEYSTORE" ]; then
  echo "$KEYSTORE already exists; reusing it (delete it first to make a new one)."
else
  mkdir -p "$(dirname "$KEYSTORE")"
  chmod 700 "$(dirname "$KEYSTORE")"
  echo "Creating $KEYSTORE (alias '$ALIAS'). Use one strong password for both prompts."
  keytool -genkeypair -v -keystore "$KEYSTORE" -storetype PKCS12 -alias "$ALIAS" \
    -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Twofold Upload"
  chmod 600 "$KEYSTORE"
fi

read -r -s -p "Keystore password (again, for the GitHub secret): " PASS; echo
PASS_ENV="$PASS" keytool -list -keystore "$KEYSTORE" -storepass:env PASS_ENV >/dev/null 2>&1 \
  || { echo "Password does not open the keystore." >&2; exit 1; }

base64 -w0 "$KEYSTORE" | gh secret set TWOFOLD_UPLOAD_KEYSTORE_BASE64
printf '%s' "$PASS" | gh secret set TWOFOLD_UPLOAD_KEYSTORE_PASSWORD
printf '%s' "$PASS" | gh secret set TWOFOLD_UPLOAD_KEY_PASSWORD
printf '%s' "$ALIAS" | gh secret set TWOFOLD_UPLOAD_KEY_ALIAS
unset PASS

echo "Secrets set. Now back up $KEYSTORE and its password somewhere safe and offline."
