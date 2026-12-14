# DESIGN.md (BMAD: UX front-end spec)

The Android app's look, in tokens. Composables read these from `ui/theme`; no colour, size or
shape is hard-coded in a composable (UI-02). The web game's dark look is the starting point;
the tile ramp is the app's own (D-03).

## Screen

One column, centred, at most 560 dp wide, 16 dp side margins inside the safe insets:

1. Wordmark "Twofold" in the accent gradient.
2. Two pills: SCORE and BEST.
3. Toolbar: New game (primary), Sound (opens a volume slider popup), How to play, Undo.
4. Status line, one line high, for short messages ("No move that way", "Swipe to begin").
5. Board: square, as wide as the column allows while the whole screen still fits.

Dialogs (win, game over, new game confirmation, how to play) are Material 3 alert dialogs
on the panel colour.

## Colour tokens

| Token | Value | Use |
|---|---|---|
| `bg` | `#0D0D0D` | window, splash, system bar area |
| `panel` | `#1A1A1A` | board, pills, dialogs |
| `panel2` | `#242424` | buttons, slider track |
| `cell` | `#FFFFFF0A` | empty cell |
| `border` | `#FFFFFF0F` | 1 dp outlines on panels |
| `accent` | `#6C63FF` | primary button, focus, slider |
| `accent2` | `#00D9FF` | gradient end, hints |
| `accentYellow` | `#FFD93D` | best score, win |
| `text` | `#FFFFFF` | primary text |
| `textSecondary` | `#A0A0A0` | labels |
| `muted` | `#666666` | disabled |

## Tile ramp

| Value | Background | Number |
|---|---|---|
| 2 | `#2A2F4A` | `#E6E8FF` |
| 4 | `#353B66` | `#E6E8FF` |
| 8 | `#4B44B8` | `#FFFFFF` |
| 16 | `#6C63FF` | `#FFFFFF` |
| 32 | `#7F5AF0` | `#FFFFFF` |
| 64 | `#9B4DFF` | `#FFFFFF` |
| 128 | `#0096C7` | `#FFFFFF` |
| 256 | `#00B4D8` | `#0D0D0D` |
| 512 | `#00D9FF` | `#0D0D0D` |
| 1024 | `#FFC93D` | `#0D0D0D` |
| 2048 | `#FFD93D` | `#0D0D0D` |
| 4096 and up | `#D9465F` | `#FFFFFF` |

## Shape and size

| Token | Value |
|---|---|
| `boardRadius` | 20 dp |
| `tileRadius` | 12 dp |
| `pillRadius` | 14 dp |
| `gap` | 10 dp between cells and around the grid |
| `minTouch` | 48 dp |
| `maxWidth` | 560 dp |

## Type

System sans (Roboto). Wordmark 40 sp black. Score values 22 sp bold. Labels 11 sp, letter
spacing 1.5 sp. Tile numbers bold, sized to the tile: 45 percent of the tile for one or two
digits, 36 percent for three, 28 percent for four and more (A11Y-04).

## Motion

| Motion | Duration |
|---|---|
| Tile slide | 110 ms, fast-out-slow-in |
| New tile scale 0 to 1 | 140 ms after the slide |
| Merge pop 1 to 1.12 to 1 | 160 ms after the slide |
| Score count-up | 300 ms |
| Hint pulse | 900 ms loop, 6 percent nudge toward the partner tile |

All motion snaps when the system animator duration scale is 0 (UI-03).

## Icon

Adaptive icon: `bg` background; foreground of four rounded tiles in a 2 by 2 grid (accent,
accent2, accent2, accentYellow), inside the 66 dp safe zone. A one-colour monochrome layer
for themed icons. No text in the icon.
