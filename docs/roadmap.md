# Roadmap

Pico software support resumed ahead of parts, estimated December 8, 2026.
Follow the [project checkpoint](project-status.md) and [Pico bench guide](pico-bench-test.md).

## Completed draft work

- Record the user's tablet, radio, wireless phone and separate phone-charger setup.
- Select candidate camera, capture adapter, hub and compact controller.
- Draft four protected inputs, two local button inputs and socketed controller.
- Save native CAD drafts, netlist, preliminary BOM, placement preview and scripts.
- Check generated-file syntax and pad-net consistency.
- Implement ESP32-S3 USB firmware, Android trigger monitor and local demo.
- Add protocol tests, pinned build settings and downloadable CI artifacts.
- Add manual camera-unavailable screen and a timed simulated-reverse overlay.
- Add original Pico RP2040 firmware build and Android USB recognition.

## Next: prove the signal and video paths

- Measure the shipped ESP32 mini and verify native USB.
- Flash the identified Pico and verify GPIO/LED behavior plus USB state on the tablet.
- Exercise the included firmware and Android USB receiver on physical hardware.
- Confirm hub charging plus camera preview on the A9+.
- Test the simulated reverse overlay during an actual wireless Android Auto session.
- Measure both startup and frame delay, then test reconnect and failure behavior.

## Hardware release

- Add PWR/REV indicators and the GPIO10 firmware output per [carrier requirements](carrier-requirements.md).
- Review/prototype the protected input circuit and qualify component choices.
- Confirm socket geometry and replace provisional footprint geometry with verified parts.
- Correct symbol electrical types, complete routing, run ERC/DRC and review outputs.
- Create confirmed BOM, SMT centroid and assembly drawings for quotation.
- Build and validate initial boards; produce matching printable enclosure files.

## Later expansion

- Front parking camera selection, after rear view is reliable.
- Bluetooth OBD gauges through an existing app.
- Broadcast radio receiver/antenna experiments as a separate module.
- Dedicated dashcam integration, preserving independent recording.

The Android monitor and firmware are bench prototypes; build artifacts come from
CI. Camera preview, enclosure STL and a manufacturing release remain outstanding.
There is no verified Park signal.
