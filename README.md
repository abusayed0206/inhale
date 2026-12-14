# Inhale

Follow a dot around a square for one 16-second breath.

<p>
  <img src="docs/paused.png" width="30%" alt="Paused on the teal start screen">
  <img src="docs/inhale.png" width="30%" alt="Inhale as the square grows">
  <img src="docs/exhale.png" width="30%" alt="Exhale as the rose square shrinks">
</p>

[`Signed APK · 7,332 bytes`](https://github.com/abusayed0206/inhale/actions/runs/49358015508) · `Android 7+` · `No permissions`

## Get it

[Download APK](https://github.com/abusayed0206/inhale/releases/latest) · Google Play coming soon

1. To join the closed test, [join the Google Group](https://groups.google.com/g/inhale-testers).
2. [Opt in on Google Play](https://play.google.com/apps/testing/dev.abusayed.inhale) once the test goes live.

## Box breathing

Tap anywhere to start. Breathe in for four seconds, hold for four, breathe out for four, then hold for four. Tap again to pause or resume in place.

The dot traces one side per phase. The fullscreen background fades from teal to blue, rose and amber just before each change. The square grows and shrinks with your breath.

## Keeping it small

- One Java activity and one custom Canvas view use only Android framework APIs.
- R8 shrinks the code and resources. The launcher shares one vector across icon layers.
- The [packaging tools](tools/) check the DEX instructions after stripping debug data, recompress with Zopfli and remove optional signing padding.

## Build and signing

[GitHub Actions](.github/workflows/build.yml) builds the APK and Android App Bundle with JDK 17, Gradle 8.14.3 and Android SDK 36. Open a pull request or push to main, then download the **inhale** artifact. Pull requests and builds missing any secret produce unsigned files.

| Artifact | Repository secrets |
| --- | --- |
| GitHub APK · EC P-256 | `APK_KEYSTORE_BASE64`, `APK_KEYSTORE_PASSWORD`, `APK_KEY_ALIAS` |
| Play bundle · RSA upload key | `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` |

Google signs Play installs separately. Uninstall the current version before switching between GitHub and Play.

Inhale collects no data and has no network access. [Privacy policy](PRIVACY.md) · [MIT license](LICENSE)
