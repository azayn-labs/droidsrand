<p align="center"><img src="docs/logo.svg" width="150" alt="Night owl logo, one eye open and one asleep"></p>
<h1 align="center">droidstand</h1>
<p align="center">Lay your phone on its side while it charges, and it becomes a standby screen for your bedside or desk.</p>
<p align="center"><a href="https://github.com/azayn-labs/droidstand/releases/latest"><b>Download the latest version</b></a></p>

<p align="center"><img src="docs/screenshots/float-violet.png" width="800" alt="Large overlapping violet and pink digits showing 20:58"></p>

## What it shows

Swipe left and right to change page. Swipe up and down to change the clock, or either half of the widget page.

**Widgets:** a clock on the left, the month or the weather on the right.

| | |
|---|---|
| ![Round clock with month calendar](docs/screenshots/round-month.png) | ![Square clock with weather](docs/screenshots/square-weather.png) |
| Round clock and month | Square clock and weather |
| ![Digital clock with weather](docs/screenshots/condensed-weather.png) | ![Large white digital clock](docs/screenshots/condensed-full.png) |
| Digital clock and weather | Large digital clock |

**Full-screen clocks:** big digits that roll when the time changes, and a world map showing where it is day and night.

| | |
|---|---|
| ![Large overlapping coral digits](docs/screenshots/float-coral.png) | ![Dotted world map with city times](docs/screenshots/world.png) |
| Float, in coral | World clock: tap the map for the next city |

**Photos:** add your own pictures in the app to get a photo page with a small clock.

## At night

The screen dims and turns red, so it doesn't light up the room. You can choose:

- **When:** when the room is dark, on a schedule, always, or never.
- **Look:** red and dim, or dim only with the normal colors.
- **Brightness:** from 1% to 30%.

| | |
|---|---|
| ![Large red digits](docs/screenshots/night-float.png) | ![Red square clock with month calendar](docs/screenshots/night-square-month.png) |
| ![Red round clock with weather](docs/screenshots/night-round-weather.png) | ![Red world map](docs/screenshots/night-world.png) |

## Install

You need Android 12 or later. droidstand is built for and tested on the Samsung Galaxy Z Fold7 (cover screen); other
phones should work but are untested.

1. Download the `.apk` file from the [latest release](https://github.com/azayn-labs/droidstand/releases/latest) and
   open it on your phone. Android may ask you to allow installs from your browser.
2. Open **droidstand** and choose how it starts. You can use both:
   - **Screen saver:** tap **Open screen saver settings** and pick droidstand. It appears when the screen times out
     while charging.
   - **Power button:** turn it on and allow droidstand to appear on top. Pressing the power button then opens droidstand
     while the phone is charging on its side. Press again to turn the screen off.
3. Optionally choose a city for the weather, your world clock cities, and photos.

Double-tap the screen to leave droidstand.

## Privacy

There are no accounts, ads or analytics, and your photos stay on your phone. droidstand only goes online for the weather:
it sends the city name you search for, or the position of the city you chose, to [Open-Meteo](https://open-meteo.com).
It never asks for your location.

## Build it

For Azayn Labs developers. You need JDK 21 and the Android SDK with platform 37.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

To publish a version, raise `versionCode` and `versionName` in `app/build.gradle.kts`, then push a matching tag such as
`v0.3`. GitHub Actions tests, builds, signs and releases it.

## License

Proprietary, all rights reserved. You may install the official builds for personal, non-commercial use, but not copy,
modify or redistribute the app or its code. See [LICENSE](LICENSE) and the
[third-party notices](docs/licenses/THIRD_PARTY_NOTICES.txt).

Weather data by [Open-Meteo.com](https://open-meteo.com), used under CC BY 4.0.
