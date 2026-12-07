# Carrier requirements for the next design revision

## On-board indicators

| Silkscreen | Color | Meaning | Circuit intent |
| --- | --- | --- | --- |
| PWR | Green | Controller's 3.3V logic rail is present | 3.3V rail → dedicated resistor → LED → logic ground |
| REV | Amber | Controller has detected reverse after debounce | GPIO10 → dedicated resistor → LED → logic ground; active high |

PWR indicates rail power, not successful firmware execution or a live USB session.
REV follows the same debounced reverse state sent to Android, independently of
whether the tablet is connected. It must start off and remain off until the input
has passed startup debounce. Reverse inactive does not establish Park.

Reserve GPIO10 for REV; GPIO4 remains the reverse input. Keep both LED circuits
on the logic side. Do not put an indicator in series with an optocoupler or load
the reverse-sense collector node. Target roughly 1mA per LED, with resistor values
selected against actual LED forward voltage, visibility and GPIO limits. A 1kΩ
resistor is a starting candidate, not a released BOM value.

Place the LEDs together near an accessible board edge with PWR/REV labels, clear
of the socketed controller and connectors. Provide viewing holes or light-pipe
locations in the eventual printed enclosure; position those after placement and
mechanical measurements are confirmed.

## Implementation status

This records the requested final-board behavior. The checked-in R0 draft predates
these indicators and does not contain their circuits. Current bench firmware does
not drive GPIO10 yet. Add the circuits, firmware output and checks together in the
next carrier revision. Confirm startup-off behavior, switch response, operation
without a USB host and acceptable brightness during bench validation.
