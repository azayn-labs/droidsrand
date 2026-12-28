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
- [ ] Pure logic with tests: `NightDetector`, `shouldOpen`, `isSideways`, `sunPosition`/`isDaylight`/`terminatorLatitude`, `offsetLabel`, weather parsing
- [ ] Power-button service, activity, boot restart
- [ ] Square analog, condensed digital, Float, World, Weather, Photos
- [ ] Pagers with remembered position; night colours and brightness
- [ ] Setup screen: power button, city, units, night, world cities, photos
- [ ] Checked on the Fold7 against each reference

Left for later: music, next event, battery and alarm widgets; inner-screen layout.
