# Validation plan

## Present evidence

The draft files parse as S-expressions. All 47 component pad-net sets match the
design manifest. The generated netlist contains no direct connection between
vehicle-side returns and logic ground. These are file-consistency checks only.
The schematic uses passive pin types throughout and must be corrected before
meaningful ERC. KiCad native-file loading, ERC and DRC have not been run.

Nominal input calculations assume a 1.2V LED drop and two 1k series resistors:
3.9mA at 9V, 5.4mA at 12V, 6.6mA at 14.4V and 7.4mA at 16V. Each 1k resistor
dissipates approximately 0.055W at 16V. These are typical calculations, not worst-case
guarantees or automotive transient validation. The pull-up/capacitor nominal RC is 1ms.

## Hardware gates

1. Verify actual controller dimensions, socket pinout and native USB enumeration.
2. Review KiCad symbols, pin electrical types, footprint pads, terminal drawings,
   optocoupler polarity, diode polarity, connector orientation and all net assignments.
3. Bench-test input voltage thresholds, low/high GPIO levels, temperature, leakage,
   reverse polarity and loss of either side's power. Confirm no unwanted LED backfeed.
4. Review coordinated input limiting, TVS behavior and resistor pulse energy against
   chosen automotive transient cases. No ISO 7637 or ISO 16750 compliance is claimed.
5. Complete routing; inspect copper/return boundaries and run ERC/DRC. Review fabrication
   outputs independently from the source CAD. Resolve all release-blocking findings.
6. Use a current-limited bench supply before vehicle wiring. Confirm all USB loads,
   board regulator behavior, connector heating and normal operation.

## Tablet/video gates

1. Start the tablet around 40–60% charge, below its configured charging limit.
2. Confirm USB data and charging simultaneously through the selected hub.
3. Run wireless Android Auto and active camera preview for 30–60 minutes at normal
   brightness; record battery change and combined USB accessory power.
4. Measure reverse-trigger-to-first-live-frame time separately from live-video delay.
   Test both warm operation and cold start; sub-second warm switching is a goal only.
5. Exercise charger removal/restoration, hub disconnect, controller reconnect, tablet
   sleep/wake, app restart and USB permission behavior on the actual Android 16 device.
6. Disconnect camera and trigger separately. Confirm clear unavailable/stale states and
   no misleading frozen image. Confirm automatic view does not restart Android Auto.
7. Test a stationary dark scene so valid rear video cannot be mistaken for no signal.

## Installation gate

Confirm the Kia's actual wiring with service information and measurement. Fuse
takeoffs at their source and secure the harness. Camera power remains separately
fused accessory power. Parking/manual view does not establish a Park interlock.
Only install after electrical, mechanical, power and software checks are complete.
