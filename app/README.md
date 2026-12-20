# Android app (Capacitor wrapper) — معبّر

Wraps the repo-root `index.html` into the Android app **معبّر** (`com.athargames.muabbir`).
`scripts/sync-web.sh` copies it into `www/` with bundled fonts (Amiri, Tajawal) and the
Quran text (`quran-json@3.1.2`). `OfflineAssetsWebViewClient` answers the page's Google Fonts and
quran-json requests from those copies. Back button: closes a dialog, else goes to the first tab,
else a second press sends the app to the background.

Inside the app (`IN_APP` in index.html, via `Capacitor.isNativePlatform()`), "buy credits" shows a
short dialog and opens the web purchase page (`?buy=1` opens the buy dialog there) in the phone's
browser; the code is then entered in Settings. Note: Google Play's payments policy may not allow
linking to an outside payment page for digital credits.

CI: `.github/workflows/android.yml` (debug APK `Muabbir-debug-apk`, optional Appetize upload,
signed release AAB/APK when the 4 signing secrets exist). `create-keystore.yml` makes the upload key once.
