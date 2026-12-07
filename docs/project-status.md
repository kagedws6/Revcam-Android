# Project checkpoint — December 7, 2026

Work is paused at the owner's request until the ordered parts arrive. Estimated
delivery: **Tuesday, December 8, 2026**, as reported by the owner; not a confirmed
delivery date. No further purchases or hardware changes are required while waiting.

## Ready now

- Revcam Bench **0.2.0-screen-demo** is installed on the Galaxy Tab A9+.
- Manual camera-unavailable screen and simulated reverse overlay work on the tablet.
- Overlay permission is enabled; demo sessions have been stopped after testing.
- 13 JVM tests, Android APK build/lint and ESP32-S3 firmware build passed.
- [Tablet test results](camera-screen-test-results.md) distinguish verified behavior
  from physical checks still outstanding. No live camera image has been tested.

## Parts and spending plan

Ordered: Anker hub, USB extensions, AV capture board and RCA adapter. Jumper wires
are already available. See [hardware and sourcing](hardware.md) for exact intended
models and their validation status.

The owner may borrow an ESP32-family board and an unused kit camera for initial
tests, deferring more spending until the prototype works. The main-list Aideepen
ESP32-S3 Mini and eRapta ERT01 remain the intended final hardware. The temporary
board/camera have not been identified and do not change the carrier design.

## Resume here

1. Identify the borrowed board and camera from markings, connectors and original
   kit documentation. Establish how to restore the board's existing project before
   flashing; confirm camera voltage, polarity and CVBS compatibility before power.
2. Confirm the delivered hub/capture/adapter variants, then check tablet charging
   and USB enumeration through the hub.
3. Build USB-camera discovery/preview support, then test actual video and measure
   startup/frame delay with the camera powered from a fused supply in the parked car.
4. Exercise the USB reverse receiver using GPIO4-to-GND jumpers on a compatible
   board. Vehicle reverse wiring requires the protected input circuit.
5. Test overlay transitions during a live wireless Android Auto phone session.
6. Integrate real trigger/video paths before completing the protected carrier PCB.

Carrier PWR/REV LEDs are recorded in [carrier requirements](carrier-requirements.md).
The current R0 PCB remains unrouted and unreleased; no fabrication order or enclosure
STL is ready. Real camera video, hardware-triggered display and Park detection are
not implemented/verified by the screen demo.
