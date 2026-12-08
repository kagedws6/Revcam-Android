# Capture shell R0 — first-print prototype

Two-piece cover for the ATCCPYDM-style CVBS USB capture board, plus an open RCA
adapter tab. **Physical fit is not verified. Print the fit tray first.** The shell
is splash/dust open and vented; it is not waterproof or electrically shielded.

## Files and printing

- `capture-fit-tray.stl`: small open tray; check PCB width, placement, solder-joint
  clearance and the four edge supports before printing the full enclosure.
- `capture-base-rca-tab.stl`: base with four screw pilots, wire exit, pigtail tie
  slots and external RCA mounting tab. Flat underside goes on the bed.
- `capture-lid.stl`: outer flat face goes on the bed, locating lip/retainers face
  upward. Flip the lid over to assemble. Three vent slots remain open.
- `capture-shell.scad`: editable OpenSCAD source; dimensions are in mm.
- `preview.png`: exploded illustration; the blue PCB/grey USB blocks are envelopes,
  not a measured component model. `mesh-validation.json`: exported-mesh checks.

Start with **0.4mm nozzle, 0.2mm layers, 4 walls, 20–30% infill, supports off**.
These are starting settings, not a tested slicer profile. Keep scale at **100% / mm**.
Use your filament manufacturer's profile. PLA is suitable for a room-temperature
fit check. ASA is the project's intended in-car material, subject to your printer
and heat testing; its temperature resistance is higher than PLA. See
[Prusa ASA guidance](https://help.prusa3d.com/article/asa_1809) and
[PLA guidance](https://help.prusa3d.com/article/pla_2062).

## Size and hardware

- Main body: **51 × 34.2 × 14.35mm** assembled.
- Including RCA tab: **85 × 34.2mm** footprint; excludes projecting USB/RCA plugs.
- RCA tab: **34 × 18mm**, 3mm floor, with side lips and two pairs of tie slots.
- Closure: **four M2 × 8mm screws** into printed plastic. Pilots are 1.7mm,
  lid clearance holes 2.4mm. Start by hand and stop when seated; no inserts/nuts
  are modeled. Actual screw engagement/tightness depends on print and screw thread.
- Small cable ties up to **2.5mm wide** fit the nominal slots. Do not cinch around
  a bare PCB, USB solder joints or individual wires.

## Assembly

1. Test the open tray with the board unplugged. The four ledges support only the
   outer 0.5mm of PCB at its corners. Confirm solder joints/components do not hit
   these or the floor. Do not bend the board or use screws to force it into place.
2. Place the board in the base, USB through the front notch. Plug in its supplied
   white pigtail and route the wires through the rear opening. No board cutting or
   snapping at the slotted joints is required. Optionally restrain the insulated
   bundle using the pair of floor slots behind the board.
3. Place the lid without screws and confirm it sits flush without pressing on
   components. The retaining fingers align with the bare-edge supports. Check the
   USB plug still inserts fully into the short USB extension.
4. Fasten the lid gently. Zip-tie, foam-tape or glue the RCA adapter to the external
   tab with its jack facing outward; leave its screw terminals and wiring accessible.
   The tab is a universal platform, not a measured snap-fit for the adapter body.
5. Support the case in the car and use the USB extension for strain relief. Do not
   hang the case/RCA tab from the tablet's USB socket. Verify temperature and cable
   pull behavior before leaving it installed. No heat, vibration or load test is claimed.

## Measurement provenance and limits

The owner supplied actual board/pigtail photos beside an inch tape, and measured
the maximum component envelope as **0.25in = 6.35mm**. PCB length is **approximately
38mm** from photos, width **19mm** from listing/consistent appearance. PCB laminate
thickness **1.6mm**, underside clearance **3mm** and exact USB/component offsets are
assumptions, not caliper measurements. The seller's 54mm label appears to include
the USB projection and was not used as PCB length. Seller images show more than one
component layout; they do not establish the shipped board's exact geometry.

Side clearance is 0.6mm per side; lid locating clearance is 0.3mm. Internal top
clearance is derived from the owner's height with an extra 1mm; underside solder
clearance is separately assumed. Connector apertures are deliberately generous.
There is no claim of verified component or connector clearance. If the tray or
lid does not fit freely, adjust the source and re-export rather than forcing it.

## Reproduce and check

Generated with OpenSCAD **2021.01** from its official Windows portable package,
verified against the publisher's SHA256. No external CAD libraries are required.

```sh
openscad -o capture-base-rca-tab.stl -D 'part="base"' capture-shell.scad
openscad -o capture-lid.stl -D 'part="lid"' capture-shell.scad
openscad -o capture-fit-tray.stl -D 'part="fit-tray"' capture-shell.scad
```

Use `part="exploded"` or `part="assembled"` in OpenSCAD to inspect assembly. STL
orientation is already arranged for printing. From the repository root run:

```sh
python tools/check_capture_mesh.py hardware/enclosures/capture/r0-prototype/*.stl
```

On shells that do not expand globs, pass the three filenames explicitly. All
exports passed closed-edge, orientation, single-component and positive-volume
checks. The modeled base/assembled-lid intersection was empty. These checks do
not prove printer tolerances, real-board fit, screw fit or automotive suitability.
