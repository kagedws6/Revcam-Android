# Camera-screen demo (0.2.0)

This milestone tests display behavior before the USB camera and controller arrive.
The screen always says **DEMO ONLY / No camera feed**. No video, generated scene,
parking guidelines, camera recording or actual reverse detection is provided here.
The existing USB monitor remains separate from this simulator.

## Manual screen — no new permission

Open **Revcam Bench → Open camera screen**. The dark camera screen shows
**Camera unavailable / No live image**. **Close view** or Android Back returns to
the monitor. The layout adapts to landscape and portrait; no device rotation
setting is changed. The tablet stays awake while this screen is visible.
Manual view does not establish that the vehicle is in Park.

## Over another app

1. Tap **Allow camera overlay**. Android opens its **Appear on top** settings.
2. The owner enables **Revcam Bench**, then returns to the app. Permission is
   never granted through ADB or automatically. Denial leaves the manual screen usable.
3. Tap **Start overlay demo (5 minutes)** while Revcam Bench is visible.
4. Open Headunit Reloaded / the headunit app normally. A small **DEMO** control
   remains above it. It does not launch, stop or send commands to that app.
5. Tap **Reverse ON**: the large camera-unavailable screen covers the app.
6. Tap **Simulate reverse OFF**: the camera screen closes to the small control,
   exposing the same underlying app. **Manual view** opens the screen without a
   reverse assertion and stays open until explicitly closed.
7. **Close view** dismisses the current reverse assertion. It stays dismissed
   until simulated reverse goes OFF then ON again, or Manual view is chosen.
8. **Lose trigger** makes reverse UNKNOWN and closes an automatically opened
   view. An explicitly opened manual view stays until closed.
9. **Stop demo**, the notification Stop action or **Stop overlay demo** in the app
   removes all demo windows. The session also stops after five minutes, on device
   lock or when overlay permission is revoked. It never resumes automatically.

The five-minute simulator is a user-started `specialUse` foreground service on
Android 14+, with a manifest subtype explaining its purpose. It does not request
fake USB, camera, media playback or network access to keep itself running.
Notification permission remains optional; if denied, the on-screen Stop controls
and Android's foreground-service controls still apply. Some apps/system screens
can hide overlays; the permission is not a guarantee that every app permits them.

## Checks

See [recorded tablet results](camera-screen-test-results.md) for tested behavior
and the remaining physical checks.

- Manual screen opens/closes in both orientations without covering system controls.
- Overlay permission denial keeps the app usable and does not start the simulator.
- Reverse ON/OFF opens/closes the view above the headunit app.
- Close during active reverse does not immediately reopen on the same assertion.
- Lose trigger closes only the automatic view; manual view requires explicit close.
- Stop removes both the small control and the large view.
- Five-minute expiry, permission revocation and device lock remove the overlay.
- Check for crashes and confirm the underlying app remains available afterward.

JVM tests cover the presentation state transitions. Device checks of these controls
do not prove a wireless Android Auto session remains connected, camera startup
time, capture latency or operation with a real reverse signal. These require the
hardware and a running phone projection session.

## Android references

- [Overlay permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW)
- [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types#special-use)
- [Android 15 background-start restrictions](https://developer.android.com/about/versions/15/behavior-changes-15#fgs)
