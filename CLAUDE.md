# CLAUDE.md

Guidance for working in this repo. `AGENTS.md` points here.

## What this repo is

- `web/` is the **web game** (plain HTML, CSS and JavaScript modules, no build step),
  published by GitHub Pages at `2048.piyushdoorwar.com` ([spec 05](spec/05-web.md)).
  `web-tests/` holds its tests and is not published.
- `android/` is **Twofold**, the native Android version (Kotlin, Jetpack Compose), package
  `com.piyushdoorwar.twofold`, released to Google Play.

The app loads no web content: no WebView, no browser wrapper (D-01).

## Spec-first (SDD with BMAD): the hard rule

`spec/` is the source of truth. Read [spec/README.md](spec/README.md) first.

- Any change in behaviour starts as a spec edit, committed on its own (`spec: ...`), before
  the code. Never implement behaviour the spec does not describe.
- Work one story at a time from [spec/03-epics.md](spec/03-epics.md); update the story's
  status, dev record and the index in the same commit that builds it.
- If code and spec disagree, stop; fix the spec first and log why in `spec/decisions.md`.
- Tests for criteria marked *(test)* start with the requirement ID
  (``fun `GM-03 merges each tile once per move`()``).
- Open questions go in `spec/open-questions.md`, not in code comments.

## Hard rules

- **No permissions, no network, no web content** (NF-01, NF-02). `scripts/check_apk.py`
  enforces it in CI.
- **`android/game` stays pure Kotlin.** No Android imports; rules, codec and sound synthesis
  live there and are unit-tested.
- **Colours, type and shapes come from `ui/theme` tokens** ([DESIGN.md](DESIGN.md)). Never
  hard-code a colour in a composable.
- **No emojis** in UI text, code, docs or commits.
- **No versions from memory.** Check the official release page before adding or bumping a
  dependency; pin it in `android/gradle/libs.versions.toml`. Stable releases only.
- **Never commit a keystore, password or build output.** Signing comes from CI secrets only.
  Run the public guard before commits (`git config core.hooksPath .githooks` once per clone).
- **Commits carry only Piyush's name.** No co-author trailers, no "generated with" lines.
  Small commits, one story or spec change each, on `main` (trunk-based, no PRs).
- **Stage files by name**, never `git add -A` or a directory; check `git status` first.
- **Releases** follow [spec 04](spec/04-release-and-play.md): preflight, then a `vX.Y.Z` tag
  on `main`. Fix a failed release with a new patch tag, never by moving a pushed tag.

## Commands

The web game needs Node 24:

```bash
cd web-tests && npm ci && npm test   # rules, then the real page in Chrome
node serve.mjs                       # http://localhost:8820
```

The app needs JDK 21 and the Android SDK (platform 37.2).

```bash
cd android
./gradlew :game:test                 # rules, codec, sound synthesis (plain JVM)
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew :app:installDebug          # to a connected phone
cd ..
python3 scripts/public_guard.py --staged
scripts/release_preflight.sh         # RL-08, before tagging
```

## Architecture

See [spec/02-architecture.md](spec/02-architecture.md). In short: `:game` (pure engine) ->
`GameViewModel` (StateFlow) -> Compose `GameScreen`; `GameStore` on DataStore; `SoundPlayer`
on SoundPool with synthesised WAVs; haptics through `performHapticFeedback`.
