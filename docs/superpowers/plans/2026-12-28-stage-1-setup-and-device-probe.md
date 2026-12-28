# Stage 1: Project Setup and Device Probe Implementation Plan

**Goal:** A buildable project and a throwaway screensaver that shows how a real Galaxy treats screensavers.
**Architecture:** Single `:app` module. Everything under `spike/` is deleted after the gate; the Gradle setup stays.
**Tech Stack:** AGP 9.5.3 (built-in Kotlin), Gradle 9.8.2, JDK 21, framework views only.
**Spec:** `docs/superpowers/specs/2026-12-28-landscape-standby-design.md` (Step 0)

Later stages are planned after the gate, because its result decides the host.

## Global Constraints
- Package `com.azayn.standby`, minSdk 31, compileSdk/targetSdk 37. No network, ads or analytics.

### Task 1: Buildable project and probe
**Files:** Gradle files, `AndroidManifest.xml`, `spike/ProbeDreamService.kt`, `spike/ProbeActivity.kt`, `spike/ProbeLog.kt`
- [ ] Probe screensaver shows live: time, display rotation, device angle, lux, charger type, locked state,
      last gesture. Swiping up/down changes window brightness. Double-tap exits.
- [ ] Each start and stop is appended to a log the app can show and share, so USB debugging is optional.
- [x] `./gradlew assembleDebug lintDebug` succeeds.
- [ ] On the emulator: starts via `cmd dreams start-dreaming`, readings change with rotation and light,
      double-tap exits, log has the entry, no crash in logcat.
      BLOCKED 2026-12-28: emulator 37.2.12 segfaults about 6 s into guest boot (headless, any GPU mode,
      camera off, Bluetooth/UWB off, Vulkan off). Windowed with default GPU stays up but adb is offline.

### Task 2: Galaxy test (needs the phone's owner) - GATE
- [ ] Answer the six questions in the spec's Step 0 and record them in `docs/device-probe-results.md`.
- [ ] Decide: screensaver, or fallback B. Then write the stage 2 plan.

Build needs a full JDK: `JAVA_HOME=~/.local/share/jdk/jdk-21.0.13+9` (the system Java 25 has no compiler).
