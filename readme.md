BioLock

use BioLockerv1 if on an standard android os

ps - I don't release what I don't use, every build here was actively tested on my own Fairphone gen 6+ running /e/OS (including an earlier test build that almost soft-bricked my screen before I fixed it).

Offline, open-source Android app locker that uses only your fingerprint. No backup PINs, no setup passwords, no fallback keypads.
If a fingerprint scan fails, gets canceled, or someone hits Back, BioLock immediately triggers DevicePolicyManager.lockNow() to shut off your screen and kick the phone straight back to your main lock screen. BioLock also locks itself every time it opens.

Download

• Grab the pre-compiled .apk from Releases (or app/build/outputs/apk/debug/app-debug.apk).

Verify & Build the Code Yourself

Android throws scary warning popups for any sideloaded app using Device Admin and Accessibility Services. If you think this is a virus or don't trust the pre-compiled APK, read the source code yourself—the entire app is under 200 lines of Kotlin.
• No Internet Access: AndroidManifest.xml has zero INTERNET permissions. Android blocks the app from connecting to any network.
• No Screen Reading: accessibility_service_config.xml sets canRetrieveWindowContent="false". It cannot read text, passwords, or screen content.
To edit or reassemble the APK yourself, run this inside the root BioLock folder (requires JDK 17, Gradle, and Android SDK 34):
bash
gradle assembleDebug
Use code with caution.
(Or .\gradlew assembleDebug if using the Gradle wrapper).
Output path:
text
app/build/outputs/apk/debug/app-debug.apk
Use code with caution.

Change the App Icon

If you want to swap the default icon for your own image before compiling:
1. Delete app/src/main/res/drawable/ic_launcher_fg.xml (or replace your existing ic_launcher_fg.png).
2. Drop your PNG into app/src/main/res/drawable/ and name it ic_launcher_fg.png (lowercase letters and underscores only).
3. Ensure app/src/main/res/drawable/ic_launcher.xml has this adaptive wrapper so your image doesn't get cropped:
xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@android:color/black" />
    <foreground>
        <inset android:drawable="@drawable/ic_launcher_fg" android:inset="16%" />
    </foreground>
</adaptive-icon>
Use code with caution.
4. Ensure AndroidManifest.xml points to @drawable/ic_launcher inside <application>:
xml
android:icon="@drawable/ic_launcher"
Use code with caution.
5. Reassemble with gradle assembleDebug.

Setup

Android 13+ blocks Accessibility permissions on sideloaded APKs by default.
1. Allow Restricted Settings: Go to Settings → Apps → See all apps → BioLock → ⋮ (top right) → Allow restricted settings. (If the ⋮ menu isn't visible yet, open BioLock, tap 2. Enable App-Watch Service, tap BioLock so Android triggers the blocked popup once, then go back to App Info).
2. Grant Permissions: Open BioLock and enable both 1. Enable Screen-Lock Permission (Device Admin) and 2. Enable App-Watch Service (Accessibility).
3. Lock Your Apps: Check the apps you want locked. Check Settings too so nobody can force-stop BioLock or revoke its permissions.
4. Prevent Background Killing: Go to Settings → Apps → BioLock → Battery and set it to Unrestricted (or Don't optimize).

Requirements

• Android 10 (API 29) or higher (stock Android, /e/OS, LineageOS, GrapheneOS, etc.)
• At least one fingerprint registered on the device.
