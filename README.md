# U8 Cinema Launcher

A lightweight, landscape Android HOME launcher for the UMIIO U8 Pro profile supplied by the owner.

## Target profile
- Android 9 (API 28)
- ARMv7 / `armeabi-v7a` runtime compatibility
- HiSilicon H3751 / Mali-450 MP reported by AIDA64
- Designed for D-pad / remote navigation

## Features
- Premium dark home screen
- VLC quick launch (checks `org.videolan.vlc` and `org.videolan.vlc.tv`)
- Wi-Fi status and reminder to keep phone and projector on the same LAN
- App list and Android settings shortcuts
- Declares itself as a HOME app; user can select it as the default launcher

## DLNA behavior
This app does not implement a DLNA server or renderer. It launches VLC, and VLC continues to discover the phone under Local Network / UPnP. Both devices should be on the same local network.

## Build
Requires JDK 17+, Android SDK platform 34, and Android Gradle Plugin 8.2.2. From this directory run:

```bash
gradle assembleDebug
```

The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Install / make default
1. Install the APK on the projector.
2. Press Home and choose **U8 Cinema**; select **Always** if Android offers the choice.
3. If Android does not show a chooser, go to Settings > Apps > Default apps > Home app (wording varies by firmware).
4. To return to the original launcher, change the default Home app in Android settings.

No firmware flashing, root access, or system partition changes are required.
