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
  change and undo is not affected. *(test for the engine part)* The player can see that it was
  refused, also with sound off: all tiles push a little in that direction and spring back. With
  motion off, the edge of the board lights up for a moment instead. It has its own soft sound and,
  in the app, its own vibration (AU-01, AU-05). No message.
- **GM-05** After every valid move one new tile spawns in a uniformly random empty cell:
  value 2 with probability 0.9, otherwise 4. *(test)*
- **GM-06** Each merge adds the value of the new tile to the score. *(test)* The best score is
  the highest score ever reached on this device and never goes down, including after undo or
  a new game. *(test)*
- **GM-07** The first time a 2048 tile appears in a game, a win dialog shows once, with
  "Keep going" and "New game". Playing on can reach 4096 and beyond. *(test for once)*
- **GM-08** When the board has no empty cell and no two neighbours with equal values, the
  game is over: a dialog shows, from the top, "Game over", the sun of UI-09 falling over, "No more
  moves", then "New game" and "Look at the board". The last one leaves the finished board visible,
  where Undo still works. *(test for detection)*
- **GM-09** Undo restores the board and score from before the last valid move. It is one
  level deep: after an undo, after a new game and after restoring a saved game it is
  unavailable until the next valid move. *(test)*
- **GM-10** New game asks for confirmation ("You will lose this game.") when the score is above
  0; otherwise it starts at once. *(test for when to ask)*
- **GM-11** After 4 seconds without input, tiles that can merge with a neighbour show a
  subtle hint pointing toward that neighbour. Any input hides the hints and restarts the
  timer. *(test for which tiles get a hint)*
- **GM-12** The engine takes its random source as a parameter so tests are deterministic.

## Screen and look (UI)

- **UI-01** One screen, the same as the web game upright (WB-01 to WB-03): the name 2048 with Score and
  Best beside it, the board, and below it, near the thumb, four buttons with an icon and a
  word: Undo, New game, Sound and Help. No status line and nothing said twice.
- **UI-02** The look comes from [DESIGN.md](../DESIGN.md) tokens only, which both versions share; no
  colour is hard-coded in a composable. Tiles are the patterned tiles of WB-01, drawn by the
  app itself from shapes. There are no pictures and no web content.
- **UI-03** Tiles slide to their new cell (about 110 ms), new tiles scale in, merged tiles
  pop, and the score counts up. With the system "Remove animations" setting on, changes
  appear without motion.
- **UI-04** Portrait on phones. On large screens (where Android may ignore the orientation
  lock) the content stays a centered column, with a board no wider than 600 dp and always small enough
  for the whole screen to fit.
- **UI-05** Edge to edge: backgrounds draw behind the system bars, content stays inside the
  safe insets, system bar icons are light.
- **UI-06** The system splash shows the app icon on the green background and leaves as soon as
  the first frame is ready.
- **UI-07** Help is a dialog with the same picture and words as the web game, and the credit "Based on
  2048 by Gabriele Cirulli."
- **UI-09** The game has one small character: the sun of the 2048 tile with a face. Its eyes are an
  equals sign on its side above a smile, because two equal tiles make it happy. On winning it pops up with its rays turning. On game over it drops in, tips
  over, loses its colour and its eyes turn to crosses. With motion off only the last picture
  shows. It appears nowhere else.
- **UI-10** The app icon and the favicon are a yellow sun, darker yellow inside, sitting on the
  horizon with one line below it and +2 in its middle, on the green background.
- **UI-11** The game opens like a film studio's banner, and shows what the game is about. On the
  empty green floor two 2s slide together and become a 4, another 4 slides in and makes 8, and so on
  from every side, faster each time, up to 2048. A sunburst opens behind it, grows over the whole
  screen and leaves the board. It takes about two and a half seconds. A tap or a key ends it
  at once and does nothing else. It plays when the app starts, and on the web once for each tab, so not
  after a reload. With motion off it does not play. The app plays the merge sounds with it when sound
  is on; browsers allow no sound before the first tap.
- **UI-08** No emojis in any UI text.

## Input (IN)

- **IN-01** Swipe anywhere on the screen outside the buttons: the dominant axis of a drag decides
  the direction, as soon as it is 24 dp long, without waiting for the finger to lift. One swipe is
  one move; shorter drags are ignored. *(test for the classifier)*
- **IN-02** Hardware keyboard: arrow keys and W, A, S, D move.
- **IN-03** Back closes the open dialog first. With nothing open, back
  does what the system does by default (leaves the app); predictive back is supported.
- **IN-04** A move made while tiles are still animating is applied at once; animations
  retarget to the newest state.

## Saved data (PS)

- **PS-01** The current game (tiles, score, whether 2048 was already reached) is saved after
  every valid move, undo and new game, and restored on the next launch, including after the
  system kills the process. *(test for the encoding round trip)*
- **PS-02** The best score is saved.
- **PS-03** Whether sound is on is saved. It starts on.
- **PS-04** Saved data that cannot be read (missing, corrupt, from an unknown version) starts
  a new game and never crashes the app. *(test)*
- **PS-05** Saved data stays on the device: Android backup is off (D-06).

## Sound and haptics (AU)

- **AU-01** Sounds are short tones synthesised in the app from the web game's sound table
  (move, spawn, merge per value, combo, invalid, undo, new game, milestones at 512, 1024 and
  2048, win, game over). The app ships no audio files. *(test for the synthesiser output)*
- **AU-02** The Sound button turns sound on or off, and its icon shows which. How loud it is follows
  the phone's media volume.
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
