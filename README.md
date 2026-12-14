# Inhale

A one-screen box breathing timer for Android 7.0 and newer. Tap to begin.
Inhale, hold, exhale and hold for four seconds each. The dot traces one side of the track per phase. Tap again to pause or resume.

## Screenshot

_Screenshot coming soon._

## Size and build

The [signed 1.0.0 build](https://github.com/abusayed0206/inhale/actions/runs/49354428350)
measured 5,413 bytes. ECDSA signatures vary slightly in size.
Each [Actions run](https://github.com/abusayed0206/inhale/actions/workflows/build.yml)
reports the exact byte count in its job summary.

Push to main or open a pull request to build on GitHub Actions. The workflow
uses Temurin 17, Android SDK 36 and Gradle 8.14.3 to run
`gradle assembleRelease bundleRelease`. Download the APK and Android App Bundle
from the **inhale** artifact.

## Signing and updates

Google signs the builds installed through Google Play. GitHub APKs use a
separate P-256 signing key. **GitHub APKs and Play installs cannot update
each other.** Uninstall the current version before switching sources.

The workflow signs the Play bundle with the RSA upload key using
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.
The APK uses `APK_KEYSTORE_BASE64`, `APK_KEYSTORE_PASSWORD` and `APK_KEY_ALIAS`.
Pull requests and builds missing any secret produce unsigned artifacts.
Version tags matching `v*` publish signed artifacts to GitHub Releases.

[Privacy policy](PRIVACY.md) · [MIT license](LICENSE)
