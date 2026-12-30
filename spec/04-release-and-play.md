# 04 Release pipeline and Google Play

Status: Approved (2026-12-14)

## Release and repo (RL)

- **RL-01** Version name comes from the release tag `vMAJOR.MINOR.PATCH` (CI sets
  `TWOFOLD_VERSION`). Version code is `major*10000 + minor*100 + patch`. Local builds are
  `0.0.0-dev` with code 1.
- **RL-02** CI runs on every push and pull request: public guard over full history, `:game`
  tests, app unit tests, lint, debug APK, unsigned minified release bundle, and
  `scripts/check_apk.py` (no permissions except AndroidX's private receiver permission, no
  WebView reference, target SDK at least 36, AAB under 10 MB). The debug APK is uploaded as
  an artifact for sideloading.
- **RL-03** The release workflow runs on a pushed `v*.*.*` tag. It refuses a tag that is not
  on `main` or is older than the newest published release, runs every CI check, builds and signs
  the APK and the AAB, verifies both signatures, and publishes a GitHub release with the APK to install
  on a phone (`2048-X.Y.Z.apk`), the AAB for Play, the R8 mapping file and `SHA256SUMS`.
- **RL-04** Signing material exists only in GitHub Actions secrets:
  `TWOFOLD_UPLOAD_KEYSTORE_BASE64`, `TWOFOLD_UPLOAD_KEYSTORE_PASSWORD`,
  `TWOFOLD_UPLOAD_KEY_ALIAS`, `TWOFOLD_UPLOAD_KEY_PASSWORD`. The keystore is never in the
  repo. `scripts/create_upload_keystore.sh` creates it outside the repo and sets the secrets.
- **RL-05** The same key signs the APK and the AAB. A phone accepts an update only when the key is the
  same, so losing it would mean uninstalling the app to update it. If the app goes to Play, give
  Play App Signing this key, so that both kinds of install can update each other.
- **RL-06** `scripts/public_guard.py` blocks keystores, build output, secrets and unapproved
  binaries. It runs as a pre-commit hook (`git config core.hooksPath .githooks`) and in CI.
- **RL-07** Dependabot proposes Gradle (`/android`) and GitHub Actions updates weekly,
  grouped.
- **RL-08** `scripts/release_preflight.sh` runs every check locally before a tag: clean tree,
  on `main`, up to date with origin, public guard, Gradle tests, lint and release bundle.
- **RL-09** Dependencies are stable releases pinned in `libs.versions.toml`, checked on their
  official release pages before adding or bumping.
- **RL-10** Commits are small, one story or spec change each, directly on `main`, carrying only
  Piyush's name. A failed release check is fixed with a new patch tag, never by moving a
  pushed tag.
- **RL-11** GitHub Pages publishes only `web/`, not the Android sources or spec.
  The privacy page is added to the published files once Piyush approves publishing it
  (Q-02).

## Google Play (PL)

- **PL-01** Store listing text is in [../store/listing.md](../store/listing.md): app name
  (30 characters or fewer), short description (80 or fewer), full description (4000 or
  fewer), with the credit to the original 2048.
- **PL-02** The privacy policy is [../privacy/index.html](../privacy/index.html), to be
  served at `https://piyushdoorwar.com/2048/privacy/`. It states that the app collects,
  stores off-device and shares nothing.
- **PL-03** Data safety form: the app collects no data and shares no data. Data is not
  encrypted in transit because none is transmitted. There is no account, so no deletion
  request mechanism is needed.
- **PL-04** Content rating (IARC): category Game; no violence, fear, sexuality, language,
  controlled substances, gambling, user interaction, sharing of location, purchases or ads.
  The expected result is the lowest rating (for example PEGI 3, ESRB Everyone).
- **PL-05** Target audience: 13 and over for the first release (D-07). Choosing ages under
  13 brings the Families policy into scope; revisit after the first release.
- **PL-06** Other declarations: no ads; app access needs no login; not a news, government,
  financial, health or COVID app; no sensitive permissions.
- **PL-07** Graphics: a 512 x 512 PNG icon and a 1024 x 500 PNG feature graphic are rendered
  by CI from SVG sources in `store/graphics/`. Phone screenshots (2 to 8) are taken on a real
  phone from the debug or internal-test build.
- **PL-08** First track is internal testing (no review wait for most apps, up to 100
  testers), then closed testing. Production on a personal account created after
  2023-11-13 needs 12 testers opted in to a closed test for 14 days; that is outside the
  first-week goal.

## Steps only Piyush can do

1. Confirm the app name and package id (Q-01). The package id cannot change after the first
   upload.
2. Create the upload key and the four secrets: `scripts/create_upload_keystore.sh`. Back the
   keystore and password up offline.
3. Approve publishing the privacy page (Q-02).
4. Run `scripts/release_preflight.sh`, then tag `v0.1.0` on `main` and push the tag. Download
   the AAB from the draft GitHub release.
5. Play Console: create the app (Game, Free), then complete the Set up your app tasks with
   the answers in PL-03 to PL-06, the listing from PL-01 and the graphics from PL-07.
6. Testing > Internal testing: add a tester list, create a release, upload the AAB, roll out,
   open the opt-in link on a phone and install from Play.
