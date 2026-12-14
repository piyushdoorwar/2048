# 02 Architecture (BMAD: Architect)

Status: Approved (2026-12-14)

## Approach

A fully native Android app in Kotlin with Jetpack Compose (D-01). The web game at the repo
root stays as it is and is the rules reference; no web file is packaged into the app and
nothing is ever loaded from the web.

## Repository layout

```
/                      web game (GitHub Pages), unchanged
/android               the Android build (own Gradle wrapper)
  /game                pure Kotlin JVM module: rules, saved-state codec, sound synthesis
  /app                 Android app module: Compose UI, ViewModel, storage, audio, haptics
/spec                  this specification (BMAD artifacts)
/store                 Play listing text and store graphics sources (SVG)
/privacy               privacy policy page (static HTML)
/scripts               public guard, APK policy check, keystore helper, release preflight
/.github               CI, release and Pages workflows, Dependabot
```

## Modules and responsibilities

| Module / package | Responsibility | Requirements |
|---|---|---|
| `:game` `game` | `GameEngine` (new game, move, spawn, undo snapshot, win and game-over detection), `Hints`, `Swipe` classifier | GM-01..GM-12, IN-01, NF-07 |
| `:game` `game` | `StateCodec`: versioned text encoding of the current game | PS-01, PS-04 |
| `:game` `game` | `BoardDescription`: spoken summary of the board | A11Y-01 |
| `:game` `sound` | `ToneSynth` (oscillators and envelope to 16-bit PCM), `Wav` encoder, `SoundBank` (the web sound table), `SoundCues` (which sounds a move triggers, with delays) | AU-01 |
| `:app` `data` | `GameStore`: Jetpack DataStore Preferences for game state, best score, volume | PS-01..PS-05 |
| `:app` `audio` | `SoundPlayer`: renders every sound to WAV in the cache folder once, plays through `SoundPool` with game audio attributes, no audio focus | AU-01..AU-04 |
| `:app` `ui` | `GameViewModel` (single `StateFlow` of `GameUiState`, hint timer, persistence calls), `GameScreen`, `BoardView`, dialogs | UI-*, IN-*, GM-10, GM-11, A11Y-* |
| `:app` `ui.theme` | Colours, type and shapes from DESIGN.md tokens | UI-02 |
| `:app` `MainActivity` | Splash, edge to edge, `setContent` | UI-05, UI-06 |

`:game` has no Android imports (enforced by being a plain Kotlin JVM module), so every rule
runs in JVM unit tests locally and in CI.

## Data flow

```mermaid
flowchart LR
  Input[Swipe / keys / a11y actions / buttons] --> VM[GameViewModel]
  VM -->|move, undo, newGame| Engine[":game GameEngine (pure)"]
  Engine -->|MoveOutcome| VM
  VM -->|GameUiState StateFlow| UI[Compose GameScreen + BoardView]
  VM -->|SoundCues| Sound[SoundPlayer / SoundPool]
  VM -->|haptic events| UI
  VM <-->|StateCodec text, best, volume| Store[GameStore / DataStore file]
```

Trust boundary: none crosses the device. There is no network code, no permission and no
third-party service. The only persisted data is a small preferences file in the app's
private storage, excluded from backup (PS-05).

## Key design choices

- **Immutable engine state.** `GameState` holds the board, score, the won flag, the next tile
  id and an optional undo snapshot. `move` returns a `MoveOutcome` with the new state, the
  values merged, the spawned tile and "ghost" tiles (tiles consumed by a merge) so the UI can
  slide them into their partner before they disappear (UI-03).
- **Stable tile ids.** Each tile keeps its id while it slides; the tile nearer the wall
  survives a merge. Compose keys tiles by id so position animations retarget (IN-04).
- **Saved state** encodes only values, score and the won flag (`v1|score|won|16 values`). Ids
  are reassigned on load. Undo is not saved (GM-09).
- **Sound** is synthesised in `:game` (unit-tested), written once as WAV files to the cache
  folder and loaded into `SoundPool`, which mixes overlapping sounds with low latency and
  never takes audio focus.
- **Haptics** use `View.performHapticFeedback`, which needs no permission and follows the
  user's system setting (AU-05, NF-01).
- **Reduced motion.** The UI reads the system animator duration scale and snaps instead of
  animating when it is 0 (UI-03).

## Platform and versions

Pinned in `android/gradle/libs.versions.toml`, stable releases only, checked against official
release pages on 2026-12-14 (the same set the Ahaarly repo verified on 2026-12-06, plus
`core-splashscreen`). Dependabot proposes updates weekly.

| Item | Value |
|---|---|
| Android Gradle Plugin | 9.5.3 (built-in Kotlin) |
| Gradle | 9.9.4 |
| Kotlin (Compose compiler, JVM plugin) | 2.5.0 |
| Compose BOM | 2026.12.00 |
| activity-compose | 1.13.0 |
| lifecycle (viewmodel-compose, runtime-compose) | 2.11.1 |
| datastore-preferences | 1.3.0 |
| core-splashscreen | 1.2.0 |
| JUnit | 4.13.2 |
| compileSdk / targetSdk / minSdk | 37.2 / 37 / 26 |
| Java / JVM target | JDK 21 to build, bytecode 17 |

minSdk 26 lets the launcher icon be a single adaptive vector icon with no PNG fallbacks.

## Build and verification

- Local: `cd android && ./gradlew :game:test :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`.
- CI (`.github/workflows/ci.yml`): public guard, the same Gradle tasks plus an unsigned
  minified `bundleRelease`, then `scripts/check_apk.py` (NF-01, NF-02, NF-04, NF-05).
- Release (`.github/workflows/release.yml`): see [04](04-release-and-play.md).
