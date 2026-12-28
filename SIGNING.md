# Signing — Shabakty

Every delivered APK must be signed with the one permanent release keystore,
so updates install over the previous version without uninstalling.

- Keystore + password: `signing/shabakty-release.keystore` and
  `signing/keystore.pass` in the local workspace copy only.
  **Never commit them** (this repo is public) and never share the password.
- GitHub Actions regenerates the `android/` scaffold on every build, which
  wipes any signing config and signs with a fresh debug key each run.
  That is why updates used to fail with a package conflict.
- Fix in place: after each CI build, download the artifact and re-sign it
  locally before delivering:

  ```sh
  signing/sign-apk.sh app-release.apk shabakty-flutter.apk
  ```

  Tools: Temurin JRE 17 + Android build-tools 34 in
  `~/workspace/tools/android-signing/`.
- `android/app/build.gradle` also reads `android/key.properties` when present
  (local builds), falling back to debug signing otherwise.
- Bump `version:` in `pubspec.yaml` on every release so `versionCode`
  increases.
- First install signed with the permanent key requires uninstalling the old
  debug-signed app once; every update after that installs in place.
