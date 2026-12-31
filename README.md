# mobile-demo-android

A tiny native Android app that ships through the same pipelines as [the Flutter one](https://github.com/clintmod/mobile-demo-flutter). They're in [mobile-workflows](https://github.com/clintmod/mobile-workflows).

Each platform has its own check and release workflow, and every release has the same steps: one build number, sign, prove where it came from, scan, approve, upload.

| File | When it runs |
|---|---|
| [check.yml](.github/workflows/check.yml) | Every pull request, and again on `main` after the merge |
| [release.yml](.github/workflows/release.yml) | When someone tags `main` with a version, like `v1.0.0` |
| [test-pipelines.yml](.github/workflows/test-pipelines.yml) | Before a change to the shared pipelines merges. `mise run test-release` in that repo starts it |

What this app keeps for itself: `Appfile`, its ID, and the lines in [build.gradle.kts](app/build.gradle.kts) that read the version and the signing key. Its [Fastfile](fastlane/Fastfile) is two lines.

## Trying it

```sh
mise install
mise run setup
mise run check
```

The tests run on a laptop or in CI, without a phone or an emulator:

- [BuildInfoTest](app/src/test/kotlin/com/clintmod/mobiledemo/android/BuildInfoTest.kt) checks the text for good and bad build numbers.
- [MainActivityTest](app/src/test/kotlin/com/clintmod/mobiledemo/android/MainActivityTest.kt) opens the real screen with [Robolectric](https://robolectric.org) and reads it. It runs on Android 15, the newest that Robolectric supports on Java 17.

The app uses one library, [Timber](https://github.com/JakeWharton/timber). When the app starts, it logs which build it is, so a bug report's log says so too.

Every library is pinned, with a checksum. After updating a library, Gradle or the Android plugin, run `mise run checksums`, or the build will refuse the new files. Dependabot doesn't do that part, so its pull requests for libraries fail until someone does.

## Releasing

`mise run release v1.0.0` tags `main`, and the tag starts the release. The tag is the version, so there's no file to raise first.

**It stops after the scan.** This app has no Play listing, so nothing is uploaded. The Flutter app shows the rest of the way, to TestFlight.
