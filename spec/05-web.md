# 05 The web game

Status: Built (2026-12-30)

The browser version, at `https://2048.piyushdoorwar.com`, for phones and computers. It runs
entirely in the browser: no server, no account. It lives in `web/`. The rules are those of the
PRD (GM-01 to GM-12); this file says what is different or extra on the web. Criteria marked
*(test)* have a test named with the ID in `web-tests/`.

## Look

- **WB-01** Each value is a patterned floor tile, in the spirit of handmade cement tiles. The
  pattern gets richer as the value doubles and the colours differ, so tiles can be told apart
  without colour alone. The number is always the largest thing on the tile.
- **WB-02** The whole game is in view without scrolling, with a square board, from 320 by 568
  pixels up to a large monitor, upright or sideways. *(test)* Upright: scores above the board
  and buttons below it, near the thumb. Wide or low: the board on the left at full height, and
  everything else beside it.
- **WB-03** Nothing is said twice on a screen, and nothing is explained that the controls
  already show. The move keys are listed only for people with a mouse or trackpad.
- **WB-04** Tiles slide, merge with a pop and arrive as UI-03 says. A move made during an
  animation counts at once (IN-04). *(test)* A move that cannot be made shows as GM-04 says.
  *(test)* With reduced motion nothing moves.

## Playing

- **WB-05** Swipe anywhere on the page, or use the arrow keys or W A S D. A swipe counts as
  soon as it is long enough, without waiting for the finger to lift. *(test)* The page itself
  never scrolls, zooms or refreshes from a swipe.
- **WB-06** Undo goes back one move (GM-09), also after the game is over.
- **WB-07** New game asks first only when there is a score to lose. *(test)*
- **WB-08** Sound is on or off, remembered on the device. Sounds are the ones in AU-01.
  Phones that can also vibrate lightly on a merge.
- **WB-09** The game, best score and sound setting are kept in the browser and restored,
  including the undo. Broken saved data starts a new game. *(test)*

## App

- **WB-10** It can be installed: a manifest, icons for Android and iPhone, and an Install
  button in Help where the browser offers it, or the steps on an iPhone.
- **WB-11** After one visit it works with no connection. *(test)* All files are stored together
  under the version that published them, so versions never mix, and a new version is used the
  next time the game is opened.
- **WB-12** Screen readers hear the board as A11Y-01 describes it after each move, and every
  button has a name. *(test)*

## Publishing

- **WB-13** GitHub Pages publishes `web/` from `main`, only after the web tests pass. The old
  address, `piyushdoorwar.com/2048`, forwards to the new one.
