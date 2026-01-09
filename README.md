# Pool Timer (Android WebView wrapper)

This repository contains a minimal Android app that wraps a web app in a native WebView.

## How it works
- By default the app displays a bundled `index.html` (simple timer) stored in `app/src/main/assets/`.
- To load a remote site, set `remote_url` in `app/src/main/res/values/strings.xml` to an `https://...` URL.

## Build locally
1. Open the project in Android Studio (recommended) and run the `app` module.
2. Or, from command line (with Android SDK + Gradle installed):
   - ./gradle assembleDebug

## CI
A GitHub Actions workflow is included to build an APK on push to `main`.
