# DESIGN.md

One look for the web game and the Android app: a floor of handmade cement tiles. The web game
takes it from `web/styles.css` and `web/tiles.js`, the app from `ui/theme` and `TileArt.kt`. Change
both together. Neither has a colour outside these lists.

## Screen

Upright: the name with Score and Best beside it, a square board, then four buttons under it. The
web game also has a wide layout (WB-02). Nothing is said twice.

## Colours

| Token | Value | Use |
|---|---|---|
| `floor` | `#0E3B36` | background, splash, browser and system bars |
| `grout` | `#08292A` | the board, between the tiles |
| `empty` | `#14504A` | an empty cell |
| `line` | `#2F6F67` | outlines of buttons and scores |
| `paper` | `#F2F7F4` | text, dialogs |
| `soft` | `#A9CFC7` | labels |
| `faint` | `#6FA59B` | a button that cannot be used |
| `ink` | `#12302C` | text and the main button in dialogs |
| `sun` | `#F6C945` | points just won |

## Tiles

Base, pattern and number. The middle, a circle of 37 percent, always keeps the base colour so the
number is easy to read. The pattern gets richer as the value doubles.

| Value | Base | Pattern | Number | Drawing |
|---|---|---|---|---|
| 2 | `#EAF1EC` | `#C3D9CD` | `#163B36` | quarter circles in the corners |
| 4 | `#CBE5D8` | `#8CC4AA` | `#163B36` | rings and dots in the corners |
| 8 | `#F6C945` | `#DE9A12` | `#33240A` | corner triangles |
| 16 | `#F28C38` | `#C75A14` | `#2B1406` | dots at corners and sides |
| 32 | `#DC4B34` | `#9E2418` | `#FFFFFF` | four petals |
| 64 | `#A81F31` | `#F28C38` | `#FFFFFF` | petals and rings |
| 128 | `#2C74DB` | `#134394` | `#FFFFFF` | eight-pointed star |
| 256 | `#1B3C9C` | `#79B4FF` | `#FFFFFF` | ring of beads |
| 512 | `#5D2B87` | `#E6A0E8` | `#FFFFFF` | eight diamonds |
| 1024 | `#14161F` | `#F6C945` | `#F6C945` | twelve-pointed sun |
| 2048 | `#F6C945` | `#DC4B34`, `#14161F` | `#14161F` | sixteen-pointed sun, black corners |
| 4096 and up | `#FFFFFF` | `#DC4B34`, `#1B3C9C`, `#F6C945` | `#14161F` | the same sun, blue corners |

## Shape and size

The gap is 2.4 percent of the board. Tiles have a radius of 0.8 gaps, the board 1.6. Buttons and
scores have a radius of 10, a 1.5 outline, and buttons are at least 48 in both directions.

## Type

Anek Latin, under the Open Font License, weights 500 to 800. Numbers on tiles are 800 weight and
11.5, 11, 8.6, 6.3, 5.2 or 4.5 percent of the board for one to six digits (A11Y-04).

## Motion

| Motion | Duration |
|---|---|
| Tile slide | 110 ms |
| New tile grows, after the slide | 160 ms |
| Merged tile pops to 1.14, after the slide | 180 ms |
| Refused move: all tiles push 9 percent of a tile that way and spring back | 200 ms |
| Points won rise from the score | 700 ms |
| Hint: 6 percent toward the partner tile | 900 ms, back and forth |

Nothing moves with reduced motion on the web, or with the system animations off on Android (UI-03).

## Opening (UI-11)

One tile in the middle, 38 percent of the shorter side and at most 220. The next tile starts 2.2 tiles
away and arrives in 300 ms for the first, then 170, 150, 135, 120, 110, 100, 90, 85 and 80 ms, from the
left, top, right and bottom in turn. Each merge pops to 1.12, and 2048 to 1.3. The burst is 24 rays
of `sun` and `#DC4B34`. It opens behind the tile for 600 ms, then grows and fades for 400 ms.

## The sun (UI-09)

On a square of 100: twelve rays in `#DC4B34` from 38 to 49, a face of radius 35 in `sun`, eyes two
upright bars at 40 and 60, a smile, both 6.5 wide in `#14161F`. Out of the game: rays `#6FA59B`, face
`#CBE5D8`, eyes crosses, mouth turned down, tilted 14 degrees.

## Icon (UI-10)

On a square of 100: a circle of radius 27 at 50, 47, cut by the horizon at 64, filled `#DE9A12` and
outlined in `sun`; the horizon from 10 to 90, a line at 77 from 27 to 73, and rays at both sides and
both diagonals, none at the top; all lines 6 wide. +2 in `#14161F`. On `floor`. Android and the maskable
web icon keep it inside the safe middle. `web-tests/icons.mjs` draws the web and store sizes.
