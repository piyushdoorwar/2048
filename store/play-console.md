# Play Console answers (PL-03 to PL-08)

Form by form, in the order Play Console's "Set up your app" list shows them. Each answer is
what the app does today; if the app changes, update this file in the same change.

## Create app
- App name: Twofold
- Default language: English (United States) or English (United Kingdom)
- App or game: Game
- Free or paid: Free (a free app can never become paid later)
- Declarations: accept the Developer Program Policies and US export laws yourself; these are
  your attestations.

## App access
- All functionality is available without special access. No login.

## Ads
- No, the app does not contain ads.

## Content rating (IARC questionnaire)
- Category: Game (puzzle).
- Violence, blood, fear, sexuality, nudity, language, controlled substances, crude humour:
  none.
- Gambling or simulated gambling: no.
- User interaction or user-generated content: no. Shares location: no. Digital purchases: no.
- Expected result: the lowest rating in each region (for example PEGI 3, ESRB Everyone).

## Target audience and content
- Target age groups: 13 to 15, 16 to 17, 18 and over (D-07). Leave every group under 13
  unticked for the first release; those bring in the Families policy.
- Appeals to children: answer honestly; the design is a neutral number puzzle.

## News apps
- Not a news app.

## Data safety
- Does your app collect or share any of the required user data types? No.
- Encryption in transit and deletion requests do not apply because no data leaves the
  device and there is no account.
- The saved game, best score and volume stay on the phone, with Android backup turned off.

## Government apps, financial features, health
- Not a government app. No financial features. No health features.

## Privacy policy
- URL: https://piyushdoorwar.com/2048/privacy/ (served once Q-02 is approved and the Pages
  workflow publishes `privacy/`).

## Store settings
- Category: Puzzle. Contact email: your developer email.

## Main store listing
- Text from [listing.md](listing.md).
- App icon: `icon-512.png`, feature graphic: `feature-graphic-1024x500.png`, both from the
  latest CI run's `play-store-graphics` artifact.
- Phone screenshots: 2 to 8, taken on your phone from the debug APK (CI artifact
  `twofold-debug-apk`) or the internal test install. Use a game with invented progress only.

## Internal testing (PL-08)
1. Testing > Internal testing > Testers: create an email list with your own Google account
   (and up to 99 others).
2. Create new release. Play App Signing: use the Google-generated app signing key (default).
3. Upload `twofold-X.Y.Z.aab` from the draft GitHub release or the `twofold-play-upload`
   artifact. Release name: the version. Notes: a short line.
4. Save, review, roll out to internal testing.
5. Open the opt-in link on your phone with a tester account, accept, then install from Play.

## Later: closed testing and production
- A personal developer account created after 2023-11-13 needs a closed test with at least 12
  testers opted in for 14 days in a row before it can apply for production.
