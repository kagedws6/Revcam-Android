# Project checkpoint — December 7, 2026

December 8 update: the capture device has arrived. A [printable capture shell](../hardware/enclosures/capture/r0-prototype/)
now includes a removable lid, RCA mounting tab and an open fit tray. CAD/mesh
checks passed; actual board/connector/screw fit and heat/load tests remain pending.

Pico software work resumed at the owner's request after identifying an unused
original Raspberry Pi Pico RP2040. Other hardware testing awaits parts. Estimated
delivery: **Tuesday, December 8, 2026**, as reported by the owner; not a confirmed
delivery date. No further purchases or hardware changes are required while waiting.

## Ready now

- Revcam Bench **0.2.0-screen-demo** was installed/tested on the Galaxy Tab A9+.
- **0.3.0-pico** adds Pico USB recognition; its APK and Pico UF2 are ready to build
  from the repository. Installation/flashing and physical Pico tests are pending.
- Manual camera-unavailable screen and simulated reverse overlay work on the tablet.
- Overlay permission is enabled; demo sessions have been stopped after testing.
- 13 JVM tests, Android APK build/lint and ESP32-S3 firmware build passed.
- Pico update: 17 JVM tests and APK/lint pass locally; both original Pico and
  ESP32-S3 firmware compile. Pico UF2 structure/family/address checks pass.
  Physical enumeration, jumper response and Android CDC communication remain untested.
- [Tablet test results](camera-screen-test-results.md) distinguish verified behavior
  from physical checks still outstanding. No live camera image has been tested.

## Parts and spending plan

Ordered: Anker hub, USB extensions, AV capture board and RCA adapter. Jumper wires
are already available. See [hardware and sourcing](hardware.md) for exact intended
models and their validation status.

The owner will use the identified Pico and may use an unused kit camera for initial
tests, deferring more spending until the prototype works. The main-list S3 Mini and
ERT01 remain purchasing options. The kit camera is still unidentified. The Pico
does not fit the S3 carrier draft; final carrier module selection remains separate.

## Resume here

1. Install the updated app and flash/test the identified original Pico using the
   [Pico guide](pico-bench-test.md). Identify the camera from its markings and kit
   documentation; confirm voltage, polarity and CVBS compatibility before power.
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
