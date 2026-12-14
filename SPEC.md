# Inhale — product spec

**One line:** A box-breathing app in one screen. A rounded square grows on inhale, holds, shrinks on exhale, holds. Nothing else.

**Goal:** the smallest Android app that can still be published on Google Play. Target: release APK under 20 KB.

## Identity
- App name: `Inhale`
- Package / applicationId: `dev.abusayed.inhale`
- versionCode 1, versionName `1.0.0`
- Repo: github.com/abusayed0206/inhale (public), license MIT

## Behaviour
- Box-breathing cycle, 4 s per phase: Inhale → Hold → Exhale → Hold, repeating forever.
- Inhale: square scales smoothly from 40% to 100% of its max size (ease-in-out). Exhale: back to 40%. Hold: stays still.
- In the center: the phase word (`Inhale`, `Hold`, `Exhale`, `Hold`) and below it the whole-second countdown (4, 3, 2, 1).
- Tap anywhere to pause or resume. While paused, show `Tap to start` and the square rests at 40%. The app starts paused.
- Keep the screen on only while it is running.
- Pause when the app goes to the background (onPause).
- Screen readers: announce the phase word when it changes; the view's content description is "Box breathing. Tap to start or pause".

## Design
- Full-screen background `#0E1116`, edge to edge.
- Square: fill color `#7FD1B9` at 18% alpha, 3dp stroke `#7FD1B9`, corner radius 28% of its side. Max side = 70% of the shorter screen edge.
- Text: phase word 28sp, color `#E6EDF3`, system default font, medium weight. Countdown 18sp, color `#7FD1B9`.
- Works in portrait and landscape, phones and tablets. Dark only.
- Launcher icon: adaptive vector icon. Background `#0E1116`; foreground a rounded-square outline in `#7FD1B9` inside a smaller filled rounded square. Monochrome layer for themed icons.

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
