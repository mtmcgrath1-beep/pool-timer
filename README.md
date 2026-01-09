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
A GitHub Actions workflow is included to build an APK on push to `main`. The workflow now builds and uploads a **debug APK** artifact.

## Features added
- In-app **Settings** to set a remote URL at runtime (Menu → Settings). 🔁
- A **JS bridge** (`Android.startTimer()` / `Android.stopTimer()`) so the web UI can start a native background timer. 🔌
- A **foreground TimerService** that keeps counting in background and shows persistent notifications with elapsed time. 🔔
- **Deep link** support via custom scheme `pooltimer://open?url=https://...`. 🔗
- Simple launcher **icon** and splash screen. 🎨

## How to use the native timer
- Press Start in the bundled page to start both the web and native timers; the native timer posts a notification and continues when the app is backgrounded.
- The web page receives ticks via `window.onNativeTick(seconds)`.

## Deep links
To open a URL in the WebView from outside the app, use a link like:

`pooltimer://open?url=https%3A%2F%2Fexample.com`

This will load the encoded URL into the WebView when the app opens.

