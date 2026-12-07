# Roadmap

## Completed draft work

- Record the user's tablet, radio, wireless phone and separate phone-charger setup.
- Select candidate camera, capture adapter, hub and compact controller.
- Draft four protected inputs, two local button inputs and socketed controller.
- Save native CAD drafts, netlist, preliminary BOM, placement preview and scripts.
- Check generated-file syntax and pad-net consistency.

## Next: prove the signal and video paths

- Measure the shipped ESP32 mini and verify native USB.
- Implement minimal controller firmware and an Android USB state receiver.
- Confirm hub charging plus camera preview on the A9+.
- Demonstrate button-simulated reverse overlay while Open Headunit stays connected.
- Measure both startup and frame delay, then test reconnect and failure behavior.

## Hardware release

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

No Android application, firmware binary, enclosure STL or manufacturing release
is included in the current revision. There is no verified Park signal.
