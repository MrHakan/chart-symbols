# Chart Symbols

[![Downloads](https://img.shields.io/github/downloads/MrHakan/chart-symbols/total?style=for-the-badge&logo=github&label=downloads&color=a3217f)](https://github.com/MrHakan/chart-symbols/releases)
[![Latest release](https://img.shields.io/github/v/release/MrHakan/chart-symbols?style=for-the-badge&include_prereleases&label=release&color=15191c)](https://github.com/MrHakan/chart-symbols/releases/latest)

Learn the symbols on nautical charts, on Android, offline. 242 symbols in Turkish and English: the paper chart
in the order of INT 1, and the ECDIS display as a set of its own.

| My survey | Practice chart | Test | Card |
|---|---|---|---|
| ![Home screen with a chart of what has been learned](docs/today.webp) | ![An invented bay with symbols to find](docs/chart.webp) | ![A test question with four symbols](docs/quiz.webp) | ![The card of the east cardinal mark](docs/card.webp) |

**For learning only, not for navigation.**

## What it does

- **My survey.** The home screen is a chart of what you know. Every symbol has a fixed position. Symbols you have not
  met are land; as you learn, the sea comes in and gets deeper. Coastline and contours are computed from your progress.
- **Studying.** Spaced repetition: a symbol you know comes back after 1, 3, 7, 16, 35 and 90 days, one you miss comes back
  a few cards later. New symbols start with the study sheet unless you choose otherwise.
- **Study sheet.** The four lists of `Ezberlenecek.pdf` (14 seabed abbreviations, 28 symbols, 16 Admiralty dangers,
  7 Admiralty limits). Symbols that appear on two lists are one card.
- **Test, 60 seconds, find on the chart.** Wrong options come from the symbols most often confused with the right one.
  On the practice chart the symbols stand where they would in real life.
- **Lights blink.** Light and buoy cards show their character in real time.
- **Day, dusk and night** palettes, as on an ECDIS.
- No account, no network, no permissions. Progress is stored on the phone and included in Android's backup.

## The drawings

Every symbol is an original vector drawing made for this app from a small drawing vocabulary (`art/ArtBuilder.kt`).
Numbers, shapes and meanings follow IHO INT 1 and were checked against NOAA's public
[U.S. Chart No. 1](https://nauticalcharts.noaa.gov/publications/us-chart-1.html). They are not official IHO, UKHO or SHOD artwork, and
the PDF study sheet is not redistributed. Check the current official publication before relying on a detail.

Symbol names follow the INT 1 lettering rule: water features and anything afloat are set in sloping type, fixed things upright.

## Build

```sh
./gradlew assembleDebug                      # app/build/outputs/apk/debug
./gradlew testDebugUnitTest lintDebug        # logic, catalogue checks and a walk through all screens
```

Needs JDK 17 and the Android SDK (compile SDK 35, min SDK 26). The tests also write three things worth looking at:

- `app/build/symbols.html`: contact sheet of every drawing
- `app/build/practice.html`: the practice chart with its touch areas
- `app/build/screens/`: a picture of each screen

### Where things are

| Package | Contents |
|---|---|
| `art` | Drawing vocabulary: inks, paths, lettering and recurring parts such as danger rings, buoys and flares |
| `catalog` | The symbols by INT 1 section, study sheet lists, search |
| `study` | Repetition schedule, sessions, tests, look-alikes |
| `chart` | The knowledge survey (interpolation and contours) and the practice chart |
| `store` | Saved progress, one JSON file |
| `ui` | Palettes, texts in both languages, screens |

To add a symbol, add one `sym(...)` call to its section file. Tests check that its drawing is not used twice, that its name is unique
and that it is written in both languages.

## Release

Push a tag such as `android-v1.0.0`. The workflow tests, builds a signed APK and AAB and attaches them to a GitHub release.
The version code is derived from the tag, so each release installs over the one before.

That only works with a permanent signing key. Up to 0.5.0 each release was signed with a throwaway key, so those versions have to be
uninstalled once. Create a key and keep it safe:

```sh
keytool -genkeypair -v -keystore release.jks -alias chart-symbols -keyalg RSA -keysize 4096 -validity 10000
```

Then add four repository secrets: `KEYSTORE_BASE64` (output of `base64 -w0 release.jks`), `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.
Without them the workflow warns and falls back to a throwaway key.

## License

See [LICENSE](LICENSE). The Archivo typeface is under the SIL Open Font License, see [licenses/Archivo-OFL.txt](licenses/Archivo-OFL.txt).
