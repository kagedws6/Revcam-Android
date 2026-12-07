# Camera-screen verification — December 6, 2026

Build: `0.2.0-screen-demo`, version code 2; source commit
`c39cbb004dbfe5bd3a1d2fc5f5ca5d570b9dc580`.
Device: user-owned Galaxy Tab A9+ SM-X210, Android 16 / One UI 8.
Installation: updated the existing locally debug-signed APK over authorized USB ADB.
The owner enabled overlay permission using Android's settings; no ADB permission
grant or app-op modification was used.

| Check | Observed result |
| --- | --- |
| Build and lint | Passed locally and in GitHub Actions; lint warnings remain |
| JVM tests | 13 passed: 8 protocol + 5 camera-presentation transition tests |
| Manual camera screen | Opens in landscape and portrait; unavailable/no-live-image labels and close control visible |
| Manual close / Android Back | Returns to Revcam Bench |
| Floating demo | Starts a specialUse foreground service and displays simulated controls |
| Reverse ON above Headunit Reloaded | Camera-unavailable overlay appears; headunit remains the resumed activity underneath |
| Dismiss while reverse active | Small control shows ACTIVE; full view stays dismissed |
| Reverse OFF then ON | Full view reopens |
| Lose automatic trigger | Full view closes; control shows UNKNOWN |
| Manual view after trigger loss | Opens with UNKNOWN; remains visible through another ON/lost-trigger sequence |
| Stop demo | Overlay service removed; no remaining demo window |
| Headunit process | Same process before and after overlay transitions |
| Crash buffer | No crashes observed during these checks |
| Rotation setting | Restored to the original free/auto mode after layout checks |

Headunit Reloaded was on its wireless connection/waiting screen. A connected
Android Auto phone session, navigation/audio continuity, real USB capture video,
physical reverse events and actual switching/video latency were **not tested**.
Five-minute expiry, device-lock cleanup, permission-revocation cleanup and the
notification action paths are implemented but have not been physically exercised
in this verification. No vehicle wiring was connected.

The observed overlay controls responded promptly, but screenshots and manual ADB
input do not establish a measured latency figure.

[Successful code-build run](https://github.com/kagedws6/Revcam-Android/actions/runs/47751736576)
