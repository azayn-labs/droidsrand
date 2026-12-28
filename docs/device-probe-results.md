# Device probe results: Galaxy Z Fold7 (SM-F966B, Android 17), 2026-12-28

Closed (cover screen 1080x2520), wired charging, Samsung Always On Display setting left as it was (`aod_mode=1`).

| Question | Result |
|---|---|
| Accepted as screensaver | Yes when set over ADB. Also listed in Samsung settings: the owner selected it there (inferred from the changed setting) |
| Starts on screen timeout | Yes, both unlocked and from the lock screen |
| Starts on power button | No. Goes to Samsung's Always On Display, also when pressed during our screensaver |
| Appears over the lock screen | Yes |
| Rotates, auto-rotate on | Yes, by itself |
| Rotates, auto-rotate off | No. Phone lay at 90 degrees, screen stayed at 0. We must turn the content ourselves |
| Swipes, double-tap exit | Work (sent over ADB, not by finger) |
| Light sensor | Works (9-12 lux seen); dark room not tested |
| Window brightness | Set without error; visible effect not confirmed |
| Wireless charging | Not tested. No restriction set in the system configuration |
| Inner screen | Not tested |

Notes
- A newly installed app must be opened once before Android will start its screensaver.
- `cmd dreams start-dreaming` needs root on this phone; use a short screen timeout instead.
- `screencap` prints a multi-display warning before the PNG data; strip it or pass a display id.
