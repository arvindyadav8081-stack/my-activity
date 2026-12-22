# My Activity Monitor (Android 15/16 starter project)

## What it does
- Reads Android UsageStats for daily / 7-day / 30-day app foreground-time totals.
- Displays app names, package names, and time used.
- Requires the user to explicitly enable Android Usage Access in system settings.
- Does not upload data or capture screen contents, keystrokes, messages, passwords, or browsing content.

## Important limitations
Android's standard UsageStats API does not reveal the exact website URLs visited or the specific Instagram Reels / YouTube videos watched. Browser history and individual media-view history are not available to an ordinary app through Usage Access. This project intentionally does not use hidden monitoring, Accessibility-based surveillance, or notification scraping.

## Build
1. Install Android Studio (recent stable version) and Android SDK Platform 36.
2. Open this folder in Android Studio.
3. Allow Gradle sync.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).
5. Install the generated APK on your own phone.
6. Open the app, tap Enable Usage Access, allow access for My Activity Monitor, return and tap Refresh report.

Package: `com.example.myactivitymonitor`
Min SDK: 26
Target SDK: 36

## Opening the app (no home-screen icon)
This build has no launcher icon — it shows up in Settings > Apps as "Device Report" but
nothing appears on the home screen or app drawer. To open it, go to the Phone app's
dialer and type: `*#*#7246#*#*` (dial it like a phone number, don't press call — it
triggers as soon as the full code is entered).

You can change the code: edit `host="7246"` in `AndroidManifest.xml` to any 4+ digit
number, and update this note to match. Note: some phone makers (notably older Samsung/
MIUI dialers) filter secret codes before Android sees them, so test this on your own
phone after installing — if dialing does nothing, tell Claude which phone/dialer you
have and it can add a backup way to open it.

## Game & app blocking
Inside the app there's a "Game & app blocking" section:
1. Tap **Enable Blocker Permission** → it opens Settings > Accessibility. Find
   "Device Report" in the list and turn it on (Android will show a standard
   warning about accessibility permissions — that's expected, accept it).
2. **Auto-block apps marked as games** is on by default — it blocks any app
   the Play Store tags with the "Game" category. Not every game app sets this
   tag, so pair it with manual blocking.
3. **Manage Blocked Apps** opens a checklist of every installed app; tick any
   you want blocked (works for any app, not just games).

When a blocked app is opened, the phone is immediately sent back to the home
screen. This only blocks apps, not individual websites — for browser-based
gaming sites, turn on a filtering Private DNS instead:
Settings > Network & internet > Private DNS > Private DNS provider hostname →
enter `dns.adguard.com` (free, blocks known gaming/ad domains network-wide,
no extra app needed).

Note: This is a starter implementation source project, not a precompiled APK. The current workspace does not have the Android SDK / Gradle build environment installed.

## APK online build (bina Android Studio)
GitHub par naya repo banao, is folder ki saari files upload karo (`.github` folder ke saath). Actions tab > "Build APK" > run hone ke baad Artifacts se `MyActivityMonitor-apk` download karo (zip ke andar `app-debug.apk`).
