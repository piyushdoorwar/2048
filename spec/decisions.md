# Decisions

Newest last. Each entry: what was decided, why, and what it affects.

- **D-01 (2026-12-14) Native Kotlin and Compose, no web content in the app.** Piyush asked
  for a proper Android app with no web pages loaded inside it, like a browser. That rules out
  a WebView shell, a Trusted Web Activity and Capacitor. The game is rebuilt natively with the
  web version as the rules reference. Affects 02 and every story.
- **D-02 (2026-12-14) Android build lives in `/android`; the web game stays at the root.**
  The web game is published by GitHub Pages from this repo, so moving its files would change
  the live site. Separate folders keep both builds independent.
- **D-03 (2026-12-14) Own name, package, icon and tile palette.** Play has many 2048 apps and
  flags look-alikes. Working name "Twofold", package `com.piyushdoorwar.twofold`, an icon of
  four tiles in the app's accent colours, and a tile ramp built from the app's purple, cyan
  and yellow accents instead of the classic palette. Credit to Gabriele Cirulli's 2048 stays
  in the app, the listing and the README. Name and package await Piyush's confirmation (Q-01).
- **D-04 (2026-12-14) Pure Kotlin `:game` module.** Rules, saved-state encoding and sound
  synthesis need no Android APIs. A separate JVM module makes that a build rule and lets the
  tests run without the Android SDK.
- **D-05 (2026-12-14) CI is the Android build check.** The cloud sessions that write this
  code cannot download the Android SDK, so Android compilation, lint and packaging are
  verified in GitHub Actions; `:game` tests also run locally.
- **D-06 (2026-12-14) Android backup off.** The only data is a best score and a game in
  progress. Keeping it on the device makes the data safety answers simple and true.
  Revisit if players ask to keep their best score across phones.
- **D-07 (2026-12-14) Target audience 13+ for the first release.** Avoids Families policy
  review while learning the Play process. The game itself suits all ages.
- **D-08 (2026-12-14) Sounds through SoundPool from synthesised WAV files.** SoundPool mixes
  overlapping short sounds with low latency and never takes audio focus; synthesis keeps the
  web game's sounds without shipping audio assets.
- **D-09 (2026-12-14) A short-lived CI branch before `main`.** Because Android cannot be built
  in the writing session (D-05), new Android work is pushed to a temporary branch first; once
  CI is green the same commits are fast-forwarded onto `main` and the branch is deleted, so
  `main` only receives green commits.

## D-10 Short toolbar labels (2026-12-14)
Four buttons share one row on a 360 dp phone. "How to play" does not fit beside the others at
the default font size, so the button says "Rules" and opens the How to play dialog. Each label
stays a single word or two so larger system fonts wrap instead of clipping (A11Y-03, A11Y-04).

## D-11 The web game moves to its own address and folder (2026-12-30)
Piyush asked for the web version as an installable app at its own subdomain, good on phones and
laptops. It is rebuilt in `web/` with the PRD's rules and its own look ([05](05-web.md)). This
replaces the part of D-02 that kept it at the root. Reasons for a rebuild: the old board was
squashed on small phones and cut off on laptops, and the old service worker stored nothing, so it
did not work offline. Hosting stays on GitHub Pages: there is no server to run, his other
subdomains use it, and it answered from Mumbai in 0.03 s against 0.55 s for a Cloudflare Worker on
the same connection. The best score of the old address stays behind, because browsers keep each
address's data apart.

## D-12 The app looks like the web game, and ships from GitHub (2026-12-30)
Piyush wants the Android app to match the web game, still built from its own native components
(D-01 stands), and an installable package attached to every tagged release. Play is not planned
for now. So the app takes the shared look, is called 2048 like the web game, and each release
publishes a signed APK. The package id stays `com.piyushdoorwar.twofold`. If it does go to Play,
D-03 applies again and the listing needs a name of its own. The volume slider becomes an on and off
button, because phones already have volume keys, and the status line goes, because the sound and the
vibration already say that a move was refused.
