# Android app (Capacitor wrapper) — معبّر

Wraps the repo-root `index.html` into the Android app **معبّر** (`com.athargames.muabbir`).
`scripts/sync-web.sh` copies it into `www/` with bundled fonts (Amiri, Tajawal) and the
Quran text (`quran-json@3.1.2`). `OfflineAssetsWebViewClient` answers the page's Google Fonts and
quran-json requests from those copies. Back button: closes a dialog, else goes to the first tab,
else a second press sends the app to the background.

Inside the app only (`IN_APP` in index.html, via `Capacitor.isNativePlatform()`), the "buy credits"
buttons are hidden (Google Play payments policy); entering an existing credit code still works.
The browser version is unchanged.

CI: `.github/workflows/android.yml` (debug APK `Muabbir-debug-apk`, optional Appetize upload,
signed release AAB/APK when the 4 signing secrets exist). `create-keystore.yml` makes the upload key once.
