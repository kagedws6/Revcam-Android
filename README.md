# Revcam-Android

Add a wired reverse camera to an Android tablet used as an Android Auto display.
The controller reports reverse state over USB; the Android app includes a simulated
camera-screen overlay. Live video and vehicle integration are still in development.

**Pico software support added while awaiting parts, estimated Tuesday, December 8, 2026.**
See the [current checkpoint and resume steps](docs/project-status.md).

**Status: USB bench prototype. Android trigger-monitor source, a local demo and
Pico RP2040 and ESP32-S3 firmware are included. Manual screen and simulated overlay behavior have
been checked on the A9+; physical controller/capture USB behavior is not yet verified.
Live USB-camera preview and hardware-driven camera display remain outstanding. The PCB is
unrouted and has not passed KiCad ERC/DRC, fit checks, transient tests or vehicle
testing. Do not order or install the current carrier draft.**

Start with the [first bench test](docs/bench-test.md). Download build artifacts
from a successful [Bench prototype build](https://github.com/kagedws6/Revcam-Android/actions/workflows/bench-build.yml).
The Android demo can run before the controller arrives.
Try the [camera-screen and overlay demo](docs/camera-screen-demo.md) on the tablet.
For the owner's original Pico, use the [Pico UF2 and jumper-test guide](docs/pico-bench-test.md)
with Android app **0.3.0-pico** or later. Physical Pico USB tests are still pending.

The capture board has arrived. Download/print the [capture shell prototype](hardware/enclosures/capture/r0-prototype/)
with its external RCA mounting tab; start with the fit-check tray before the full case.

## Current system

- 2012 Kia Soul; factory radio receives tablet audio through its 3.5 mm AUX input.
- Samsung Galaxy Tab A9+, One UI 8 / Android 16, running Open Headunit.
- Pixel connects wirelessly and uses its own separate fast charger.
- Anker 332 A8355 hub is the proposed tablet charging/data hub; compatibility needs testing.
- eRapta ERT01 CVBS camera and ATCCPYDM USB-A UVC capture board are proposed video hardware.
- Aideepen ESP32-S3 Mini is the selected socketed controller candidate.

## Parts list

[Shared Amazon parts list — diy android auto](https://www.amazon.com/hz/wishlist/ls/368V9A5JNCJUY?ref_=wl_share)

This is the evolving shopping list for the prototype. For exact models, variants,
required specifications and validation status, see [Hardware and sourcing](docs/hardware.md).
The list may contain multipacks or optional bench supplies; it is not a verified
complete build BOM. The final carrier assembly BOM will be versioned with its PCB revision.

## Project files

| Location | Contents |
| --- | --- |
| [hardware/carrier/r0-draft](hardware/carrier/r0-draft/) | Editable KiCad schematic, unrouted PCB, netlist, preliminary BOM and validation notes |
| [Architecture](docs/architecture.md) | Video path, controller path, power and proposed behavior |
| [Hardware and sourcing](docs/hardware.md) | Exact selected products, assembly approach and missing measurements |
| [Validation plan](docs/validation.md) | Bench tests and gates before fabrication/installation |
| [Android app](android/) | USB trigger monitor and local demo; no camera video yet |
| [Controller firmware](firmware/) | ESP32-S3 native USB state sender and bench switches |
| [First bench test](docs/bench-test.md) | Installation, GPIO4 switch test and results checklist |
| [USB protocol](docs/usb-protocol.md) | Implemented v0 state/heartbeat format |
| [Roadmap](docs/roadmap.md) | Remaining hardware, firmware, Android and enclosure work |
| [tools](tools/) | Draft generation and consistency-check scripts |

![Preliminary placement, not a manufactured PCB](hardware/carrier/r0-draft/placement-preview.svg)

## Inspect and reproduce the draft

Use Python 3.11 or newer, ideally in a virtual environment:

```sh
python -m pip install -r requirements-dev.txt
python tools/check_carrier_draft.py
python tools/build_carrier_draft.py --out-dir build/carrier-r0-draft
python tools/check_carrier_draft.py --design-dir build/carrier-r0-draft --render
```

The builder writes to `build/` by default, preserving the checked-in draft.
Generation creates new KiCad UUIDs. The checks validate syntax and consistency
between generated pad nets and the manifest; they do not prove electrical safety,
KiCad compatibility, routing quality or component fit. All schematic pin types
are currently passive, so meaningful ERC requires pin-type review first.

Open the native files in KiCad for inspection; native-file loading has not yet
been verified. Read [READ-ME-FIRST.txt](hardware/carrier/r0-draft/READ-ME-FIRST.txt)
before using the files. Enclosure STL files and manufacturing outputs are not
available yet.

The repository's existing [GPLv3 license](LICENSE) is retained. Referenced product
documentation and external projects retain their own licenses; no third-party
application source or vendor datasheets are bundled here.
