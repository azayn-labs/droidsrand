# Stage 2: First Standby Screen Implementation Plan

**Goal:** The round analog clock beside the month calendar (reference 4), running as the screensaver on the Fold7 cover screen.
**Architecture:** `StandbyDreamService` only hosts `StandbyScreen`. The screen turns itself using the orientation sensor, because Android won't when auto-rotate is off. Logic is in pure functions; drawing is Compose Canvas.
**Tech Stack:** Kotlin, Jetpack Compose, Inter variable font (OFL).
**Spec:** `docs/superpowers/specs/2026-12-28-landscape-standby-design.md`; probe results in `docs/device-probe-results.md`

## Tasks
- [x] Tests, then logic: `Rotation.kt`, `BurnInShift.kt`, `HandAngles.kt`, `MonthGrid.kt`
- [x] `RoundAnalogClock`, `MonthCalendar`, `PortraitClock`, `StandbyScreen`
- [x] `StandbyDreamService` (double-tap exits) and `SetupActivity` (status, settings link, preview)
- [x] Remove the probe
- [x] On the Fold7: starts on timeout while locked, sideways with auto-rotate off, no crash, compared with reference 4

Burn-in shift is pulled forward from step 3 because this version may be left on overnight.
Not here: night mode, swiping, other widgets, a layout for the inner screen.

## Result, 2026-12-28
Checked on the Fold7 cover screen, wired charging: upright with auto-rotate off and on, over the lock screen, double-tap exits, no crash.
Not checked: portrait layout, wireless charging, inner screen, a full night, burn-in shift by eye.
Compose is held at BOM 2026.09.00: 2026.12.00 needs Android SDK 37.1, and 37.0 is installed.
