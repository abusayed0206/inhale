# Inhale — product spec

**One line:** A box-breathing app in one screen. A rounded square grows on inhale, holds, shrinks on exhale, holds. Nothing else.

**Goal:** the smallest Android app that can still be published on Google Play. Target: release APK under 20 KB.

## Identity
- App name: `Inhale`
- Package / applicationId: `dev.abusayed.inhale`
- versionCode 1, versionName `1.0.0`
- Repo: github.com/abusayed0206/inhale (public), license MIT

## Behaviour
- Repeat Inhale, Hold, Exhale, Hold for four seconds each. Show the phase and a 4, 3, 2, 1 countdown while running.
- Grow the square from 40% to 100% on inhale, hold it still, shrink to 40% on exhale and hold again. Ease the size with smoothstep `t*t*(3-2*t)`.
- A dot travels clockwise at constant speed along the fixed track. Start at the left end of the straight top edge. Each phase covers one straight segment and its following quarter circle.
- Start paused at 40%. Tap anywhere to pause or resume. Freeze the colors, square and dot in place while paused and show only `Tap to breathe` below the track. Resume from the same point.
- Keep the screen on only while running. Pause in onPause.
- Announce the phase word when it changes. The view's content description is "Box breathing. Tap to start or pause".
- Hide system bars whenever the window regains focus. Edge swipes reveal temporary overlays. Use sticky immersive mode on API 24–29 and WindowInsetsController on API 30+. Draw into short-edge cutouts on API 28+.

## Design
- Center the fullscreen drawing in portrait and landscape. Use a dithered radial gradient with radius 60% of the screen diagonal. Crossfade the center, edge and accent in sRGB with smoothstep over the last 1.2 seconds of each phase. Start in Lagoon.

| Phase | Center | Edge | Accent |
| --- | --- | --- | --- |
| Inhale · Lagoon | #0C3F4D | #051A22 | #6FE3C4 |
| Full hold · Deep sky | #1A3675 | #09132E | #9DBAFF |
| Exhale · Wine rose | #5A1E3D | #200716 | #FF9EC0 |
| Empty hold · Ember | #5C3210 | #200F04 | #FFC27A |

- Draw a radial accent glow from 14% opacity to transparent at 95% of the moving square's side.
- The fixed track spans 62% of the shorter edge capped at 400dp. Use a 1.5dp white stroke at 22% opacity. Both squares have corner radii of 28% of their own side.
- Draw the breathing square with a 10% accent fill and solid 2dp accent stroke. Draw a white dot of radius 5dp over the track.
- Center regular system text with 0.04em letter spacing in #F7F9FB. Set the phase word at 28sp capped at 9% of the track side, baseline 1sp above center. Place the 18sp countdown at 85% opacity with its baseline 28sp below center.
- When paused, leave the center empty. Draw the one-line 16sp prompt at 80% opacity with its baseline 40dp below the track.
- The adaptive icon fades diagonally from #0F4C5C to #6A2448. Use a 60% white ring, #6FE3C4 square and white dot. Reuse the foreground for monochrome and legacy icons.

## Tech constraints (to keep it tiny)
- Plain Java, no Kotlin, **no AndroidX, no dependencies at all**. Framework `android.app.Activity` and one custom `View` drawn with `Canvas`. Animate with `postInvalidateOnAnimation` / `SystemClock.uptimeMillis` (no Animator objects needed).
- Single module `app`. AGP 8.11.x, Gradle 8.14.x, compileSdk 36, targetSdk 36, minSdk 24.
- Release: `minifyEnabled true`, `shrinkResources true`. Strip unused locales: `resourceConfigurations += ["en"]`. `android:allowBackup="false"`. No permissions.
- Theme: `@android:style/Theme.DeviceDefault.NoActionBar` (or Material NoActionBar) with dark window background to avoid a white flash.

## Build & release (GitHub Actions only)
- Workflow `.github/workflows/build.yml`: on push to main, pull_request, and tags `v*`.
  - JDK 17 (temurin), `gradle/actions/setup-gradle` with `gradle-version: 8.14.3` (no wrapper jar committed), run `gradle assembleRelease bundleRelease`.
  - Signing from secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Decode to a file at build time. If the secrets are missing (forks, PRs), build unsigned and do not fail.
  - Print the APK size in the job summary.
  - Upload APK and AAB as artifacts.
  - On a `v*` tag: create a GitHub Release with the signed APK and AAB attached.
- Never commit a keystore or passwords. `.gitignore` covers `*.jks`, `*.keystore`, `local.properties`, `build/`, `.gradle/`.

## Play Store readiness
- `PRIVACY.md`: the app collects no data, needs no permissions, has no network access.
- `fastlane/metadata/android/en-US/`: `title.txt`, `short_description.txt` (≤80 chars), `full_description.txt`, `changelogs/1.txt`.
- README: what it is, screenshot placeholder, size, how to build, license.
