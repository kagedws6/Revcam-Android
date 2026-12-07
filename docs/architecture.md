# Architecture

## Implemented bench milestone

The Android app monitors native USB CDC states from the ESP32-S3 firmware. A
GPIO4-to-GND switch simulates reverse. It includes a local demo and a user-started
foreground service; stale states show UNKNOWN. A separate user-started simulator
opens an empty camera screen over other apps; it is not connected to USB signals.
Live camera video is not implemented yet. See the [bench guide](bench-test.md) and
[camera-screen demo](camera-screen-demo.md). The installed-vehicle
behavior below describes the planned system.

## Independent video and trigger paths

```mermaid
flowchart LR
  Camera[ERT01 CVBS rear camera] -->|RCA video| Capture[USB UVC capture adapter]
  Capture --> Hub[Anker USB hub]
  MCU[ESP32-S3 Mini on carrier] -->|USB state messages| Hub
  Hub --> Tablet[A9+ tablet]
  Charger[USB-C charger] -->|PD input| Hub
  Reverse[Reverse-light signal] --> Protection[Protected optocoupler input]
  Protection --> MCU
  ACC[Fused accessory power] --> Camera
  Tablet -->|3.5 mm AUX audio| Radio[Kia radio and speakers]
  Phone[Pixel with separate fast charger] -. Wireless Android Auto .-> Tablet
```

The controller never carries camera video. The camera is intended to stay powered
with accessory power so it is available for automatic reverse display and manual
viewing while parked. The carrier has no camera-power output or switching stage.
ACC_SENSE is an input only; it cannot keep the tablet powered or wake a fully
powered-off tablet. The tablet uses its own battery and charger.

## Carrier intent

Four isolated input channels map to GPIO4 (reverse), GPIO5 (accessory sense),
GPIO6 and GPIO7 (future signals). Each input has its own vehicle return terminal.
Two short, local dry-contact buttons map to GPIO8 and GPIO9. Logic is powered by
the daughterboard's 3.3V output; USB supplies the daughterboard. USB VBUS on the
socket is not used to power anything else. Wi-Fi and Bluetooth are not required.

Optocouplers separate input returns from logic ground on this PCB. Whole-system
galvanic isolation is not claimed: vehicle chargers, AUX audio and capture hardware
can create other ground paths. No CAN, OBD, steering, brake or transmission-control
connection is part of this design.

## Planned Android behavior

Start an explicit car session while the companion app is visible. Establish USB
permissions and camera access before placing Open Headunit in front. An asserted
reverse input should reveal live video; deassertion should hide the overlay and
reveal the existing Open Headunit session. Manual front/rear controls are planned.

Android 16 foreground-service, activity-launch and camera restrictions require
device testing. No automatic overlay, boot startup, sleep wake-up or latency target
is currently verified. A foreground service alone does not bypass these restrictions.

Missing frames and stale controller state must be visible. A frozen last frame
must not appear to be live video. Leaving reverse does not prove Park, so a Park-only
interlock would require another independently verified source.
