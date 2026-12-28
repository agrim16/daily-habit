# FitLog 1.4.1

Updated: set-level progressive overload, RIR tracking, rest timer, charts, PRs, calendar, volume analytics, exercise guidance and JSON backup/restore.

A mobile-first workout dashboard and Android WebView app. The same HTML, CSS and JavaScript runs in both versions.

## Features
- Current weekday plan, week selector, set checkboxes, cardio completion
- Optional exercise load and actual reps logging
- Date-based workout history
- Optional weight, height and notes log, with deletion
- Local storage only; no account or server

## Android
Open Actions > Build FitLog APK, select a successful run and download the FitLog-APK artifact. Extract the ZIP and install app-debug.apk. This is a debug-signed build for personal use.

## Web
The standalone web app is at app/src/main/assets/index.html. Open it in a browser or deploy that assets directory to a static host. For GitHub Pages, enable GitHub Actions as the Pages source in repository Settings > Pages, then run the Publish FitLog Web workflow on the fitlog branch (the workflow must be on the default branch to appear in the Actions UI; alternatively merge the branch into the default branch first). Do not merge without reviewing existing files.

Data is stored locally in each browser or app installation and is not synced. Clearing app/browser data removes logs. Body measurements are optional; avoid frequent weighing and discuss growth concerns with a paediatrician.
