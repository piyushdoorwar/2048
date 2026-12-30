# Open questions

- **Q-01 App name and package id for Play.** The app is called 2048 while it ships only from GitHub
  (D-12). For Play the choice was "Twofold", `com.piyushdoorwar.twofold`.
  The package id is permanent once the first AAB is uploaded to Play. To change, edit
  `applicationId` and `namespace` in `android/app/build.gradle.kts`, `app_name` in
  `strings.xml`, the listing and the privacy page. Waiting on Piyush.
- **Q-02 Publish the privacy page.** It is ready at `privacy/index.html`. Publishing it adds
  `https://piyushdoorwar.com/2048/privacy/` to Piyush's public site (RL-11). Waiting on
  Piyush.
- **Q-03 Does an internal test release count for the Play account activity notice?** The
  account notice asks for an app or update to be published by 2027-02-11. Check the notice's
  own wording in Play Console; a closed or production release may be needed.
