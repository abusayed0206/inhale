# Inhale

A one-screen box breathing timer for Android 7.0 and newer. Tap to begin.
Inhale, hold, exhale and hold for four seconds each. Tap again to pause or resume.

## Screenshot

_Screenshot coming soon._

## Size and build

The [signed 1.0.0 build](https://github.com/abusayed0206/inhale/actions/runs/49349278076)
measured 9,347 bytes. Each [Actions run](https://github.com/abusayed0206/inhale/actions/workflows/build.yml)
reports the exact byte count in its job summary.

Push to main or open a pull request to build on GitHub Actions. The workflow
uses Temurin 17, Android SDK 36 and Gradle 8.14.3 to run
`gradle assembleRelease bundleRelease`. Download the APK and Android App Bundle
from the **inhale** artifact.

Push builds sign when the repository has all four secrets `KEYSTORE_BASE64`,
`KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Pull requests and builds
without those secrets produce unsigned artifacts. Version tags matching `v*`
publish signed artifacts to GitHub Releases.

[Privacy policy](PRIVACY.md) · [MIT license](LICENSE)
