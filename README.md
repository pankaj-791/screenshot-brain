# Screenshot Brain

Your screenshots. Your memories. One intelligent brain.

An Android app that helps you organize, search and act on what is in your screenshots. Text is read on the phone, and the app has no internet permission.

## Status

Work in progress. The app builds on GitHub's servers and runs on real phones as a debug APK. It has not been published to Google Play.

## What works

- Import screenshots with the Android photo picker (no storage permission)
- On-device text reading (ML Kit) with titles, categories and prices
- Library: search, filters, favourites, notes, sharing, removing
- AI Brain: local search that answers from your own screenshots, with the reason for each match. This is keyword search, not a language model.
- Collections, Reminders (with date suggestions you confirm), Compare prices, Notes and checklists
- Smart cleanup: duplicates, look-alikes, blurry, old and unused. Nothing is removed without confirmation, and the original photo is never touched.
- Settings: theme, accent color, notification status, privacy summary, export, delete all app data

## Not built yet

- Private collections (biometric lock and encryption)
- Online AI (would need a backend and the internet permission)
- Play Store release: current target SDK, signed bundle, store listing

## Privacy

- Screenshots are read on the device and are not uploaded
- The app blocks the internet permission that libraries would otherwise add, and every build fails if that permission comes back
- Images are not copied. The app stores references to them, plus the text, titles and notes it creates
- "Remove" and "Delete all app data" only affect the app. Original photos stay in the gallery

## Build it from your phone (no computer needed)

1. Edit files in the GitHub web editor: Add file, then Create new file, or the pencil icon on an existing file.
2. Every commit to the main branch starts the workflow in .github/workflows/android.yml.
3. Open the Actions tab and tap the newest run. A green tick means success.
4. Scroll to Artifacts and download screenshot-brain-debug. Extract the zip and install app-debug.apk. Allow installs from your browser or Files app once.
5. If a run is red, open the failed step and copy the lines starting with "e:" or "error". They name the file and line to fix.

## Signing

Builds are signed with a fixed debug key stored as text in ci/debug.keystore.txt, so each new build installs over the previous one and keeps your data. It is a debug-only key and is public in this repository. Never use it for a release. The workflow checks every APK against this key.

## Checks on every build

- Unit tests for question parsing, dates, categories, prices, notes, search, comparison and cleanup
- Signing key check
- Permission list printed on the run summary
- Build fails if the internet permission appears

## Project layout

The code is under app/src/main/java/com/screenshotbrain:

- data: settings and data export/delete tools
- database: Room tables and queries
- domain: rules and calculations without Android screens
- ocr: text reading and analysis
- repository: the single place for saving and loading
- workers: background jobs (text reading, reminders, cleanup analysis)
- notifications: reminder notifications
- ui: screens, grouped by feature
- navigation: bottom tabs and full-screen routes
- utils: image analysis helpers

## Database

Room, currently version 6. Every schema change needs a migration in AppDatabase.kt. Schema export is off for now.

## Known limits

- Text reading is tuned for Latin scripts and is weak on handwriting
- Blur detection is a rough estimate, so check before removing
- Reminders use background jobs and can arrive late in battery saver mode
- No automated screen or emulator tests yet, only unit tests of the logic
- Notification delivery and the photo picker were checked by hand on real phones

## License

Not chosen yet.

