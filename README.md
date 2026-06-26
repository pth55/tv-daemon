# tv-daemon

A minimal Android APK for an old Android 5.1.1 (Lollipop) TV box. Goal: keep
a wifi hotspot always on with a fixed password, surviving reboots, using the
hidden `WifiManager.setWifiApEnabled()` reflection API (no root required on
non-carrier devices).

## Status: paused

Toolchain, build, and signing pipeline all work end-to-end (command-line
Gradle + Android SDK, no Android Studio). The app builds, signs, and
installs cleanly on the target device.

The hotspot itself did not turn on when tested. Cause not yet confirmed --
could be the reflection call failing silently on this TV's specific OEM
wifi stack, or something else. The last build adds a diagnostic `Toast`
that reports the exact failure reason on tap (no `adb logcat` needed), but
this hasn't been tested yet.

## Structure

- `BootReceiver` -- fires on `BOOT_COMPLETED`, restarts the service chain
- `WifiConfigService` -- `IntentService` that reasserts hotspot state,
  re-armed via `AlarmManager` every 5 minutes (there's no true persistent
  daemon on Android -- this poll-based reconciliation loop is the closest
  equivalent to a systemd timer unit)
- `HotspotManager` -- wraps the reflection calls to `isWifiApEnabled()` /
  `setWifiApEnabled()`, returns a human-readable diagnostic string instead
  of swallowing exceptions
- `MainActivity` -- minimal tappable activity. Exists for two reasons:
  (1) escapes Android's "stopped state," which otherwise blocks
  `BOOT_COMPLETED` delivery to apps that have never been launched once,
  (2) runs the hotspot logic immediately on tap and shows the result via
  Toast, for testing without ADB.

## Build

Command-line only, no Android Studio.

```powershell
.\gradlew.bat assembleRelease
```

Output: `app\build\outputs\apk\release\app-release-unsigned.apk`

## Sign

Needs a keystore generated once via `keytool` (JDK), kept **outside**
`app\build\` since that directory gets wiped on every rebuild:

```powershell
keytool -genkeypair -v -keystore tv-daemon.keystore -alias tvdaemon -keyalg RSA -keysize 2048 -validity 10000
```

```powershell
apksigner sign --ks tv-daemon.keystore --ks-key-alias tvdaemon --out app-release-signed.apk app-release-unsigned.apk
```

`tv-daemon.keystore` is gitignored on purpose -- never commit a signing key.

## Install

No Play Store, sideload only. Enable "Unknown sources" in Settings >
Security on the target device, transfer `app-release-signed.apk`, install,
tap the icon once.
