# First bench test — no vehicle wiring

## Before the hardware arrives

Open the latest successful **Bench prototype build** in the repository's Actions
tab, download **revcam-bench-apk**, extract it and install `app-debug.apk` on the
tablet. Android may ask you to allow installation from the app opening that file.
Open **Revcam Bench → Run demo**. The screen must explicitly say **DEMO**. Toggle
simulated reverse. This checks the UI only; it does not test USB or a camera.
Version 0.2.0 also includes a [camera-screen and overlay demo](camera-screen-demo.md).

## With the S3 Mini

For the owner's original Pico RP2040, use the [Pico bench guide](pico-bench-test.md)
instead. It uses a different firmware image, USB cable and physical pin numbering.

Flash the [controller firmware](../firmware/README.md) using Arduino IDE or the
documented pinned CLI configuration. Connect the controller's native USB-C port
to the Anker hub with a USB-A-to-USB-C data cable. Connect the hub to the tablet
and power the hub through PD. No carrier PCB or optocoupler is needed for this test.

Wire one normally-open momentary switch between **GPIO4 and GND**. Do not use the
5V, battery or 3.3V pin as the other switch terminal. Confirm the board's pin labels.

In the app, refresh devices, select the controller, tap Connect and grant USB
permission. The initial status should become fresh, with an advancing sequence.

| Test | Expected result | Actual / board / date |
| --- | --- | --- |
| Switch open | REVERSE: INACTIVE | Not yet tested |
| Hold switch | REVERSE: ACTIVE | Not yet tested |
| Release switch | REVERSE: INACTIVE | Not yet tested |
| Start with switch held | First valid snapshot reports active after debounce | Not yet tested |
| Unplug USB | REVERSE: UNKNOWN; no retained active/inactive assertion | Not yet tested |
| Replug USB | Reconnect if permission remains; otherwise tap Connect | Not yet tested |
| Restart controller | New boot identifier and full state; no phantom button edge | Not yet tested |
| Open Headunit over app | Service continues; return and inspect freshness | Not yet tested |
| Turn tablet screen off/on | Record actual Samsung behavior | Not yet tested |
| Hub power loss/restoration | Record charging and reconnection behavior | Not yet tested |

The display updates every 250ms. This is a trigger monitor, not a camera-latency
measurement. Test the capture adapter/video separately before integrating overlays.

Record Android/One UI version, board revision, cable/hub/charger models, firmware
commit and APK build when filling this table. Never connect vehicle voltage to
this bench-switch setup. The carrier design remains unreleased and unrouted.

## After this passes

Add a USB-camera preview, verify fresh-frame monitoring and measure video delay.
Then integrate the reverse event with a camera overlay while preserving the running
Android Auto session. Finalize/prototype the input circuit and carrier only after
the signal, video and power paths are proven.
