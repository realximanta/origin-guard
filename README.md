# Origin Guard

An unofficial Android convenience app locker for vivo OriginOS / Android 11 and newer. No network permission or password database. Android's genuine device-credential prompt returns authentication success/failure only.

## Install and use
1. Set a device screen lock in Android settings.
2. Install the APK and open Origin Guard.
3. Enable the Origin Guard accessibility service after reviewing its disclosure.
4. Enable protection. Eligible launcher apps are included by default.
5. Open a protected app and authenticate using Android's own prompt.
6. Disable protection, disable the service or uninstall to stop it.

## Release
Publish a release (e.g. v1.0.0) on a commit containing the source, then run Actions → Build and attach APK to latest release. The workflow builds the tagged source, uploads a debug-signed APK and SHA-256 checksum, and refuses to overwrite existing assets.

## Development
JDK 17, Gradle 8.9, Android SDK 35. Run gradle :app:lintDebug :app:assembleDebug.

## Limitations
Prototype, not a security boundary. Foreground detection occurs after a window opens; content may briefly appear. Recents, split screen, notifications and OEM restrictions may bypass protection. Settings, launcher, phone, emergency, installer and Origin Guard remain accessible. Accessibility observes package identifiers only, not screen contents or passwords. No device administrator or uninstall resistance. Build and real-device testing remain unverified. Debug signing keys may change between CI runs.
