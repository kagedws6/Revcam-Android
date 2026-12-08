# Revcam Bench Android app

An Android 8+ USB trigger monitor targeting Android 16. It shows reverse/accessory/
auxiliary/button states, frame age and rejected lines. The app includes a clearly
labeled local demo that stops when the screen leaves the foreground.

Version 0.2.0 adds a manual camera-unavailable screen and a five-minute simulated
reverse overlay. See the [camera-screen demo guide](../docs/camera-screen-demo.md).
The owner must grant Android's Appear on top permission for the overlay; the manual
screen works without it. The overlay's simulated trigger is independent of USB.

Version **0.3.0-pico** also recognizes the original Pico running this project's
Arduino-Pico firmware. See the [Pico bench guide](../docs/pico-bench-test.md).

**This revision does not display camera video or automatically start at boot.**
It requests USB-device access, optional notification permission and optional overlay
access. It has no camera, location, microphone or internet permission.

The live USB session uses a user-started `connectedDevice` foreground service with
a Stop notification action. Native Espressif (VID 303A) and Pico SDK serial
(VID 2E8A / PID 000A) devices exposing one CDC-ACM control/data pair are selectable.
The Pico BOOTSEL device and other Pico USB identities are excluded. Identity and
descriptors are selection hints; fresh, advancing Revcam protocol messages are
still required before any state is trusted. UVC capture adapters are not claimed.
The transport is deliberately narrow; CP210x/CH340 bridges and composite devices
with multiple serial functions need separate support rather than guessed interfaces.

## Build

JDK 17, Android SDK platform 36 and Build Tools 35.0.0 are required. Import this
directory in Android Studio, or run the checked-in Gradle 8.13 wrapper:

```sh
cd android
./gradlew :protocol:test :app:assembleDebug :app:lintDebug
```

On Windows use `gradlew.bat`. CI uploads `revcam-bench-apk` and test reports from
each successful build. It is a **debug-signed bench APK**, not a production release.
CI runners create temporary debug signing keys: an APK from a later CI run may
require uninstalling the earlier build. No user credentials or signing keys are
stored in the repository.

## Use

1. Install the APK on the tablet and open **Revcam Bench**.
2. With no hardware, choose **Run demo** and toggle simulated reverse.
3. For a real test, flash the controller and connect it through the Anker hub.
4. Refresh USB devices, select the board and tap **Connect selected controller**.
5. Grant Android's USB permission. Use **Allow session notification** if desired;
   notification permission is optional but helps make the active session visible.
6. A GPIO4-to-GND switch should change reverse after debounce. Release restores inactive.
7. Unplug the controller or stop advancing valid messages: reverse must become UNKNOWN.
8. Stop the session in the app or notification when finished.

The connection retries with a capped backoff while the session is active. Replugging
can revoke USB permission; return to the app and connect again if prompted by its
status. Multiple matching devices require explicit selection. Fresh valid advancing
state is required within 1000ms; invalid/duplicate/out-of-order frames do not refresh it.
The selected firmware leaves RTS deasserted to avoid triggering an ESP32 reset.

Tests cover framing, oversized lines, wrong schema/types, sequence rollover,
restarts, stale state and held-button behavior. Compilation/lint/unit tests do not
verify Samsung foreground-service policy or physical USB behavior.
