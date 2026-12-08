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
The existing v1.0.0 release receives OriginGuard-v1.0.0.apk, checksum and source provenance. The workflow builds the triggering commit rather than the original tag so the updated icon is included without moving the tag. Each run generates a fresh private signing key and deletes it after signing. Existing installations signed with another key must be uninstalled before installation. Re-running replaces the versioned assets.

## Development
JDK 17, Gradle 8.9, Android SDK 35. Run gradle :app:lintDebug :app:assembleDebug.

## Limitations
Prototype, not a security boundary. Foreground detection occurs after a window opens; content may briefly appear. Recents, split screen, notifications and OEM restrictions may bypass protection. Settings, launcher, phone, emergency, installer and Origin Guard remain accessible. Accessibility observes package identifiers only, not screen contents or passwords. No device administrator or uninstall resistance. Build and real-device testing remain unverified. Release signing keys are ephemeral and change between CI runs.
