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
- Start paused at 40%. Tap anywhere to pause or resume. Freeze the square and dot in place while paused and show only `Tap to breathe` below the track. Resume from the same point.
- Keep the screen on only while running. Pause in onPause.
- Announce the phase word when it changes. The view's content description is "Box breathing. Tap to start or pause".

## Design
- Center the drawing on an edge-to-edge #0E1116 background. Support portrait and landscape on phones and tablets, dark only.
- Track side is 62% of the shorter edge capped at 400dp. Draw a 1.5dp #7FD1B9 stroke at 30% opacity. Both squares have a corner radius of 28% of their own side.
- Draw the breathing square over the track with #7FD1B9 fill at 18% opacity and a 2dp solid #7FD1B9 stroke. Draw the #E6EDF3 dot on top with a 5dp radius.
- Use centered regular system text with 0.04em letter spacing. Phase word is #E6EDF3 at 28sp capped at 9% of the track side, baseline 1sp above center. Countdown is #7FD1B9 at 18sp, baseline 28sp below center.
- The one-line paused prompt is #E6EDF3 at 70% opacity, 16sp with its baseline 40dp below the track. Leave the center empty.
- Adaptive icon with #0E1116 background and a #7FD1B9 rounded outline, inner filled square and dot at the start of the top edge. Share the vector with themed and legacy icons.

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
