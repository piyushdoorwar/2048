# 2048

Slide the tiles, join the same numbers and make 2048.

**Play it: [2048.piyushdoorwar.com](https://2048.piyushdoorwar.com)**. It works on phones and
computers, can be installed, and needs no connection after the first visit. No ads, no account.

## What is here

| Folder | What |
|---|---|
| `web/` | The web game: plain HTML, CSS and JavaScript, with no build step |
| `web-tests/` | Its tests: the rules, then the real page in Chrome |
| `android/` | The same game as a native Android app, in Kotlin and Jetpack Compose |
| `spec/` | What both versions do. Start at [spec/README.md](spec/README.md) |
| `store/` | Play Console answers and listing, for later |

## Android app

Each [release](https://github.com/piyushdoorwar/2048/releases) has an APK to install on Android 8 or newer.
It has no ads, asks for no permissions and works with no connection.

## Run the web game

Needs Node 24 and Chrome.

```bash
cd web-tests
npm ci
npm test
node serve.mjs
```

A push to `main` tests the web game and, if everything passes, publishes it with GitHub Pages.
For the Android app, see [CLAUDE.md](CLAUDE.md).

## Credits

Based on [2048](https://github.com/gabrielecirulli/2048) by Gabriele Cirulli. The font is
[Anek Latin](https://github.com/EkType/Anek), under the [Open Font License](web/fonts/OFL.txt).
The icon is redrawn from [Sun Fog](https://www.svgrepo.com/svg/529973/sun-fog/) by Solar Icons, under
[CC Attribution](https://creativecommons.org/licenses/by/4.0/).
