# 00 Product brief (BMAD: Analyst)

Status: Approved (2026-12-14)

## Problem

The 2048-style game in this repo runs only in a browser (and as a PWA). Piyush wants it as a
proper Android app on Google Play. The app is also a practice run: shipping it teaches the
Play Console flow (app creation, policy forms, signing, test tracks) before Ahaarly, a much
larger app, goes through the same steps.

## Goal

A small, polished, fully native Android puzzle game that reaches a Google Play internal or
closed test track within one week of 2026-12-14, built from a spec, with CI and a signed
release pipeline in place on `main`.

## Users

- Casual players who want a quick offline number puzzle with no ads, no account and no
  tracking.
- Piyush, as the developer learning the Play release process end to end.

## What it is

- One-screen sliding-tile number puzzle: merge equal tiles, reach 2048, keep going.
- Native Kotlin with Jetpack Compose. No web pages inside the app, no WebView, no browser
  wrapper (decision D-01).
- Works fully offline. No network access, no permissions, no data collection.
- Keeps the web game's rules and features: undo, best score, saved game, sounds with a volume
  control, haptics, hints, how-to-play help.
- Its own name, package and icon, so Play does not treat it as a copy of another 2048 app
  (D-03). The original 2048 by Gabriele Cirulli is credited in the app and the listing.

## Out of scope for the first release

Ads, in-app purchases, accounts, leaderboards, cloud save, other board sizes, themes,
tablet-specific layouts beyond centering, localisation beyond English, iOS.

## Success criteria

1. A signed AAB built by CI from a `v*.*.*` tag on `main`.
2. The app is live on a Play internal or closed test track, installed from Play on a phone.
3. Every Play Console declaration (content rating, data safety, target audience, ads, app
   access, privacy policy) is filled from the answers in
   [04-release-and-play.md](04-release-and-play.md).
4. No crash in the first week of testing; game state survives process death.

## Risks

- Copycat or impersonation flags on Play: mitigated by a distinct name, icon and palette
  and clear attribution (D-03).
- Personal-account production rule (12 testers for 14 days): applies to production only, not
  to internal or closed testing, so it does not block the one-week goal.
- Android SDK downloads are blocked in the cloud sessions that write this code, so CI is the
  build check (D-05).
