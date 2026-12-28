# Landscape standby screen for Android (Galaxy first)

## Context

When the phone sits sideways, it still shows the usual portrait-style clock. You want the
iPhone StandBy experience: phone on its side and charging becomes a screen *designed* for landscape.

`aod/` is empty, so this is a new app. Android reserves the true low-power always-on display for
the system (`DreamService.startDozing()` is hidden; no public "Min Mode" API found in SDK 37), so
this is a **screensaver** (`DreamService`) that runs while charging.

**Decided by you:** charging only; iOS-like landscape; Samsung Galaxy; screensaver route.
**My calls (correct any):** native Kotlin + Compose; personal use/sideload first, Play Store later;
no ads, accounts or analytics; working name "Standby", package `com.azayn.standby`.

## Approaches considered

- **A. Screensaver (picked):** official, few permissions. Depends on Samsung's trigger and rotation.
- **B. App opens its own page over the lock screen:** full control, but needs a permanent
  notification and restricted permissions. Kept as fallback; the UI is independent of its host.
- **Expo/React Native:** ruled out; nearly everything here is Android system code.

## What it does

```
 Page 1: Widgets              Page 2: Photos         Page 3: Full clock
┌───────────┬───────────┐   ┌─────────────────────┐   ┌─────────────────────┐
│  ◷ clock  │  MON 28   │   │    (your photo)     │   │     10 : 42         │
│   10:42   │  Standup  │   │              10:42  │   │                     │
└───────────┴───────────┘   └─────────────────────┘   └─────────────────────┘
  ↕ swipe each side           ↔ swipe between pages     ↕ swipe clock styles
```

- **Widgets page:** two independent stacks. Left: round analog, square analog, condensed digital.
  Right: month calendar, weather, next event, music, battery, next alarm. Default pair: round analog +
  month calendar (neither needs a permission). A widget without its permission shows a short
  "set up in app" state, never a blank or a crash.
- **Photos page:** photos chosen in the system photo picker, slow crossfade, small clock.
- **Clock page:** Float, World, and full-width digital and analog.
- **Night:** in a dark room everything becomes dim red on black; returns when light does.
- **Portrait:** one simple large clock. A screensaver can't hand back to Samsung's own display
  without restarting in a loop, so it cannot fully "stay out of the way".
- **Screen care:** black background; content shifts a few pixels every minute.
- **Exit:** double-tap or the power button. Last page and styles are remembered.
- **Companion app:** setup checklist (opens Android's screensaver settings, says whether Standby is
  selected), permissions, photos, city, 12/24h, night mode auto/on/off, and a live preview.

### Visual targets (your reference images)

Image files 1–7 are in the session scratchpad's sibling folder
`/tmp/claude-1000/-home-ghost-work-azayn-aod/d5859c29-dcbe-512a-9995-c02eb3f78121/images/`.
That folder is temporary: copy them to `docs/reference/` first, and keep them out of any public repo.

| Ref | Screen | What must match |
|---|---|---|
| 1, 6 | **Float clock** | Huge, fat, round-ended digits filling the screen; each slightly tilted and overlapping its neighbour; overlaps turn *lighter*; two frosted balls as the colon that pick up colour from the digits beside them. Palettes: violet/pink/indigo/plum and two-tone coral |
| 4 | **Round analog + month** | White numerals 1–12; 60 ticks with brighter hour ticks; round-ended hands on thin stems; thin orange second hand with a ringed hub. Month name and today's circle in red, weekends grey |
| 2 | **Square analog + month, night** | Ticks follow a rounded square; only 12, 3, 6, 9 |
| 3 | **Condensed digital + month, night** | Tall narrow digits inside a faint rounded-square ring of ticks that marks the seconds |
| 5 | **Round analog + weather, night** | City, very large temperature, condition icon and text, high/low |
| 7 | **World clock** | Dotted world map; night side dimmer with a curved day/night line; amber city dots, chosen one enlarged; its name, large time and "Today, −6 h" at left; local time at top |

Shared rules: pure black, no cards or borders, two equal halves, generous margins clear of the camera
hole. **Night is one red at a few strengths, not a tint over the day colours**: today's date becomes
dark text on a red circle.

How the harder parts are drawn:
- **Float:** our own ten digit shapes as vector paths, overlaps computed as path intersections and
  filled with a lighter colour, colon balls using a blurred copy of the digits (`RenderEffect`, API 31+).
  Digits animate when the minute changes.
- **World:** dot grid generated once from Natural Earth land data (public domain); day/night line
  calculated from date and time. Cities chosen in the companion app from a bundled list.
- **Type:** Apple's San Francisco font can't be used on Android, so Inter plus an open condensed face
  (both open licence, bundled). Very close, not identical. We match the style with our own drawings
  and don't copy Apple's artwork.

**Not in v1:** running on battery, other apps' widgets, notifications, a free-form layout editor,
smart widget rotation, Play Store release.

## Step 0: test on your Galaxy before building the rest

A throwaway screensaver showing the time, orientation, light level and charge type. It answers:

1. Can Standby be selected in Settings > Display > Screen saver?
2. What starts it: screen timeout, power button, or both? (Android normally starts it on timeout,
   so expect a delay after plugging in, unlike iPhone.)
3. Does it start on **wireless** as well as wired charging? A Samsung forum user reports wired only.
4. Does it appear over the lock screen, and what happens with Samsung's Always On Display on?
5. Does the screen rotate, including with auto-rotate off?
6. Do swipes, the light sensor and window brightness work inside it?

**Gate:** I report the results. If 1, 3 or 4 fails in a way that spoils the experience, we stop and
decide on approach B before continuing. Rotation has a fallback (below), so it does not block.
This step needs the phone connected with USB debugging; none is connected now.

## Structure

Single `:app` module, Kotlin DSL, version catalog. minSdk 31, compile/targetSdk 37.
AGP 9.5.x (supports API 37, needs Gradle 9.6+; 9.8.2 is already cached). Confirm Kotlin/JDK
requirements on the AGP release page, and that `javac` is present in the installed JDK 25.

Under `app/src/main/java/com/azayn/standby/`:

| Path | Responsibility |
|---|---|
| `dream/StandbyDreamService.kt` | Thin host: interactive, full-screen, supplies the lifecycle and saved-state owners Compose needs, exit |
| `standby/StandbyScreen.kt` | Pager and portrait/landscape choice; knows nothing about its host, so preview and B reuse it |
| `standby/Rotation.kt` | Pure function: device angle + display rotation → content rotation. Turns the content itself if the system won't |
| `standby/NightMode.kt` | Light level → day/night, with separate thresholds and a delay so it doesn't flicker |
| `standby/BurnInShift.kt` | Minute → small pixel offset |
| `clocks/`, `widgets/` | One file per clock or widget, each drawing from plain state |
| `data/` | One source per kind of data, plus DataStore settings |
| `settings/` | Companion activity |

Data sources:
- **Month calendar:** worked out from the date, first weekday from the phone's region. No permission.
- **Next event:** `CalendarContract` with `READ_CALENDAR`.
- **Music:** `MediaSessionManager`, which requires notification access; explained before asking.
- **Weather:** Open-Meteo for a city you type in, so no location permission. Cached, refreshed every
  30 min; stale data shows its age. Its free tier is non-commercial: revisit before any paid release.
- **Battery / alarm:** battery broadcast; `AlarmManager.getNextAlarmClock()`. No permission.
- **Photos:** shrunk copies in app storage, so access never expires.

Clocks update once a minute (once a second only where seconds show). All sources stop when the
screensaver stops.

## Order of work

After approval: `git init`, save this design to
`docs/superpowers/specs/2026-12-28-landscape-standby-design.md`, then write the detailed task plan.

1. Project setup and Step 0 test → **gate**
2. Host, rotation, round analog + month calendar (ref 4), portrait clock: *already usable on the phone*
3. Night mode and burn-in shift; square analog and condensed digital (refs 2, 3)
4. Pager and Float clock (refs 1, 6)
5. Widget stacks: weather (ref 5), next event, music, battery, alarm
6. World clock (ref 7)
7. Photos page
8. Companion app and setup checklist
9. Visual polish on the phone: spacing, motion, legibility from across the room

Logic is written test-first. For each reference, I show you our screenshot beside your image before
moving on.

## Verification

- **Unit tests** (`./gradlew testDebugUnitTest`): rotation at every angle/display combination, night
  thresholds, burn-in bounds, next-event selection (all-day, overlapping, none), weather parsing and
  staleness, 12/24h formatting, month grid (4–6 rows, Sunday/Monday start), day/night line at
  solstices and equinoxes, world-clock day offsets, hand angles.
- **Emulator** (`Medium_Phone_API_37.0`): install, set `screensaver_components` through
  `adb shell settings put secure`, start with `adb shell cmd dreams start-dreaming`, rotate, change
  the light sensor, and capture both orientations in day and night.
- **Your Galaxy:** wired and wireless charging, auto-rotate on and off, every permission denied,
  no network, reboot, and one full night checking for crashes, heat, burn-in shift and that
  charging still completes.
- **Done when:** the phone goes on the charger sideways and, once the screen times out, the landscape
  standby screen appears without touching anything.
