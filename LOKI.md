# Loki

A personal fork of Kotatsu-Redo 9.9.2 (https://github.com/Kotatsu-Redo/Kotatsu-Redo), licensed GPL-3.0 like the original.

## Build in Android Studio
1. Unzip, then File > Open and choose the `Loki` folder. Use a recent Android Studio.
2. Let Gradle sync finish (it downloads the Android SDK 37 and libraries; accept any SDK install prompts).
3. Build > Generate Signed App Bundle / APK > APK > create a new keystore > variant `release`.
4. Copy `app/release/app-release.apk` to your phone and install it.
Keep the keystore file and its password: updates must be signed with the same one.

## Build on GitHub
Open the Actions tab, pick "Build Loki APK", and download `Loki-apk` from a finished run.
This is a test build ("Loki Dev"). Each run signs it with a new temporary key, so back up and uninstall before installing a newer one.

## Updates from inside the app
With the repository secrets LOKI_KEYSTORE_BASE64 and LOKI_KEYSTORE_PASSWORD set, every push to `loki` publishes a
signed release, and the installed app offers it. Never commit the keystore. Losing it means reinstalling.

## Move your library
In the old app: Settings > Backup and restore > create a backup. In Loki: restore that file.
A restored backup may bring the old theme and settings with it; pick the Loki theme under Appearance.

## Fixes (29 December 2026)
- Test build no longer reuses the original app's sync IDs (could block installing next to Kotatsu)
- Sleep timer counts from when you turn it on, not from the start of the reading session
- A full phone no longer crashes the password screen
- GitHub build also runs the unit tests

## Changes (27 December 2026)
- Name, app ID (app.loki.reader), icon; installs next to the original
- Loki dark teal neon theme, dark mode by default
- Shorter settings screen, with the rest under "More settings"
- Defaults: floating navigation bar, exit confirmation, page numbers
- Reader: Night dimmer and Warm light sliders (Settings > Reader; comic reader only, not text books)
- App updates come from this repository's releases
- Cyberpunk theme (default) with cut corners, scanlines and a neon sweep; switch under Appearance
- "Show hentai section" switch on the main settings screen
- LeakCanary removed from test builds
- Access password asked on first launch (hash in main/ui/protect/PassKey.kt)
- Reader: dim only at night, eye break reminder, sleep timer
- Removed the original project's Discord workflows
- Downloaded source (parser) updates turned off, as the original asks of forks. Sources built into the app still work.
  To get newer ones, bump `parsers` in gradle/libs.versions.toml and rebuild.
