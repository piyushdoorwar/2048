# 01 Product requirements (BMAD: PM)

Status: Approved (2026-12-14)

The first web game (`scripts.js`, in git history before 2026-12-30) was the reference for rules
and behaviour. This PRD now holds them for both versions; [05](05-web.md) says what is different
on the web.
Criteria marked *(test)* have a JVM unit test named with the ID.

## Game rules (GM)

- **GM-01** The board is 4 by 4.
- **GM-02** A new game starts with score 0 and exactly two tiles of value 2 in two different
  random empty cells. *(test)*
- **GM-03** A move has one of four directions. Every tile slides as far as it can in that
  direction. Two tiles of equal value that meet merge into one tile of double the value. A
  tile takes part in at most one merge per move, and the pair nearest the wall the move
  points at merges first: a row `2 2 2 2` moved left becomes `4 4 . .`; `2 2 2 .` becomes
  `4 2 . .`; `4 4 8 .` becomes `8 8 . .`. *(test)*
- **GM-04** A move that changes no tile is not a move: no tile spawns, the score does not
  change, undo is not affected, and the player gets the invalid-move feedback (AU-05, a toast
  "No move that way"). *(test for the engine part)*
- **GM-05** After every valid move one new tile spawns in a uniformly random empty cell:
  value 2 with probability 0.9, otherwise 4. *(test)*
- **GM-06** Each merge adds the value of the new tile to the score. *(test)* The best score is
  the highest score ever reached on this device and never goes down, including after undo or
  a new game. *(test)*
- **GM-07** The first time a 2048 tile appears in a game, a win dialog shows once, with
  "Keep playing" and "New game". Playing on can reach 4096 and beyond. *(test for once)*
- **GM-08** When the board has no empty cell and no two neighbours with equal values, the
  game is over: a dialog shows the final score with "Try again" and "Close". Close leaves the
  finished board visible; New game is still available. *(test for detection)*
- **GM-09** Undo restores the board and score from before the last valid move. It is one
  level deep: after an undo, after a new game and after restoring a saved game it is
  unavailable until the next valid move. *(test)*
- **GM-10** New game asks for confirmation ("You'll lose your current progress.") when the
  score is above 0 or there are more than two tiles; otherwise it starts at once. *(test for
  when to ask)*
- **GM-11** After 4 seconds without input, tiles that can merge with a neighbour show a
  subtle hint pointing toward that neighbour. Any input hides the hints and restarts the
  timer. *(test for which tiles get a hint)*
- **GM-12** The engine takes its random source as a parameter so tests are deterministic.

## Screen and look (UI)

- **UI-01** One screen, top to bottom: wordmark, Score and Best, a toolbar (New game, Undo,
  Sound, Rules; Rules opens How to play), a short status line for toasts, and the board.
- **UI-02** Dark look from [DESIGN.md](../DESIGN.md) tokens only; no colour is hard-coded in a
  composable. Tile colours use the app's own ramp (D-03), not the classic 2048 palette.
- **UI-03** Tiles slide to their new cell (about 110 ms), new tiles scale in, merged tiles
  pop, and the score counts up. With the system "Remove animations" setting on, changes
  appear without motion.
- **UI-04** Portrait on phones. On large screens (where Android may ignore the orientation
  lock) the content stays a centered column no wider than 560 dp.
- **UI-05** Edge to edge: backgrounds draw behind the system bars, content stays inside the
  safe insets, system bar icons are light.
- **UI-06** The system splash shows the app icon on the dark background and leaves as soon as
  the first frame is ready.
- **UI-07** How to play is a dialog with four short rules and the credit line "Twofold is
  based on 2048 by Gabriele Cirulli."
- **UI-08** No emojis in any UI text.

## Input (IN)

- **IN-01** Swipe on the board: the dominant axis of a drag of at least 24 dp decides the
  direction; shorter drags are ignored. *(test for the classifier)*
- **IN-02** Hardware keyboard: arrow keys and W, A, S, D move.
- **IN-03** Back closes the open dialog or the volume popup first. With nothing open, back
  does what the system does by default (leaves the app); predictive back is supported.
- **IN-04** A move made while tiles are still animating is applied at once; animations
  retarget to the newest state.

## Saved data (PS)

- **PS-01** The current game (tiles, score, whether 2048 was already reached) is saved after
  every valid move, undo and new game, and restored on the next launch, including after the
  system kills the process. *(test for the encoding round trip)*
- **PS-02** The best score is saved.
- **PS-03** The sound volume is saved, 0 to 100 in steps of 5, default 20.
- **PS-04** Saved data that cannot be read (missing, corrupt, from an unknown version) starts
  a new game and never crashes the app. *(test)*
- **PS-05** Saved data stays on the device: Android backup is off (D-06).

## Sound and haptics (AU)

- **AU-01** Sounds are short tones synthesised in the app from the web game's sound table
  (move, spawn, merge per value, combo, invalid, undo, new game, milestones at 512, 1024 and
  2048, win, game over). The app ships no audio files. *(test for the synthesiser output)*
- **AU-02** The Sound control opens a slider from 0 to 100 percent. 0 means silent.
- **AU-03** Sounds play on the media stream with game usage, never request audio focus and
  never stop other audio.
- **AU-04** Sound work never blocks the main thread.
- **AU-05** Haptics use the system haptic feedback API (no vibrate permission): a light tick
  on a valid move and a distinct reject pattern on an invalid move. They follow the system
  haptics setting.

## Accessibility (A11Y)

- **A11Y-01** The board exposes a description with the score and the tiles row by row (for
  example "Row 1: 2, empty, empty, 4").
- **A11Y-02** The board offers four accessibility actions, Move up, Move down, Move left and
  Move right, so TalkBack users can play without swiping.
- **A11Y-03** Every control has a label and a touch target of at least 48 dp.
- **A11Y-04** Tile numbers size to fit their tile; other text follows the system font size.

## Non-functional (NF)

- **NF-01** The app declares no permissions: no internet, no network state, no vibrate. The
  only permission entry allowed in the built APK is AndroidX's app-private
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. CI fails otherwise.
- **NF-02** No WebView, no web content, no analytics, no ads, no crash reporter, no
  third-party SDK beyond AndroidX, Kotlin and Compose. CI fails if the APK references
  `android.webkit.WebView`.
- **NF-03** Every feature works with no network.
- **NF-04** The target SDK meets Google Play's current requirement (API 36 or higher since
  2026-08-31). CI fails below 36.
- **NF-05** Release builds are minified and resource-shrunk; the AAB stays under 10 MB.
- **NF-06** The board responds to a swipe within one frame of the gesture ending.
- **NF-07** The game engine has no Android imports and runs its tests on the plain JVM.
