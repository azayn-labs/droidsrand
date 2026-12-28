# Stage 3: Power-Button Start and Remaining Screens Implementation Plan

**Goal:** Pressing power while charging sideways opens Standby, and every reference screen exists and can be swiped to.
**Architecture:** `PowerButtonService` (foreground, opt-in) sees the screen turn off and opens `StandbyActivity` over the lock screen. The screensaver stays as the second way in. Both host the same `StandbyScreen`.
**Tech Stack:** as stage 2, plus Bebas Neue (OFL), Natural Earth (public domain), Open-Meteo (non-commercial tier).
**Spec:** `docs/superpowers/specs/2026-12-28-landscape-standby-design.md`

## Rules
- Open only when: enabled, charging, sideways, and Standby was not just on screen. So a second press turns the screen off.
- Unplugging or turning the screen off closes `StandbyActivity`.
- Night: below 3 lux for 5 s; back above 10 lux for 5 s. Setting: auto, always, never.
- Settings use SharedPreferences, not DataStore: a handful of small values read once at start.

## Tasks
- [x] Pure logic with tests: `NightDetector`, `shouldOpen`, `isSideways`, `sunPosition`/`isDaylight`/`terminatorLatitude`, `offsetLabel`, weather parsing
- [x] Power-button service, activity, boot restart
- [x] Square analog, condensed digital, Float, World, Weather, Photos
- [x] Pagers with remembered position; night colours and brightness
- [x] Setup screen: power button, city, units, night, world cities, photos
- [x] Checked on the Fold7 against each reference

Left for later: music, next event, battery and alarm widgets; inner-screen layout.

## Result, 2026-12-28
Checked on the Fold7 cover screen over ADB, phone locked: power opens Standby (0.25-0.5 s), a second press turns the screen off,
double-tap returns to the lock screen still locked, simulated unplugging closes it, power while unplugged does nothing,
the service restarts after an app update, every clock and widget in day and night colours, live weather, short swipes.
Not checked: setup screen by eye, photo picker and photo page, automatic night switching, portrait layout, a phone restart,
wireless charging, inner screen, power press while unlocked, a full night.
Flicks are not recognised inside turned content, so pages change after a 15% drag. Cause not investigated.
The colon's frosted look is a gradient, not a blur of the digits as the design proposed.
