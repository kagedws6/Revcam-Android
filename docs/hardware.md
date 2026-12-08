# Hardware and sourcing

The next carrier revision must include **PWR (green)** and **REV (amber)** LEDs.
See [carrier requirements](carrier-requirements.md) for their meaning, reserved
GPIO10 output and enclosure visibility requirements. These are not in R0 yet.

## Shared shopping list

[Amazon parts list — diy android auto](https://www.amazon.com/hz/wishlist/ls/368V9A5JNCJUY?ref_=wl_share)

Use this list as a convenient shopping reference alongside the exact product
identifiers below. Listings, prices, availability and selected variants can change.
The list is maintained by the project owner and may include spare quantities or
optional prototyping stock; it does not establish compatibility or completeness.

For a repeatable build, record the exact purchased model/variant and quantity,
then record its test result. Any replacement camera/capture pair must match video
format and interface requirements; any replacement controller must preserve the
verified USB behavior, pinout and socket geometry. Carrier assembly parts belong
in the revision-specific BOM rather than being inferred from shopping-list contents.

## Selected candidates

The owner has ordered the hub, USB extensions, AV capture board and RCA adapter.
Owner-reported delivery estimate: Tuesday, December 8, 2026. Pico software work has
resumed ahead of arrival; see the [project checkpoint](project-status.md).
Confirm the delivered models/variants against the references below. Jumper wires
are already available. Tests will use fused vehicle power while parked, so no
separate bench power supply is required for this build.

The owner identified an unused **original Raspberry Pi Pico RP2040** by photo.
It has Micro-USB and bare header holes. It is now supported for initial bench
tests; see the [Pico guide](pico-bench-test.md). An unused camera from an Android
Auto-style kit may also be used; its model and voltage are still unknown.
The main-list Aideepen ESP32-S3 Mini and eRapta ERT01 remain planned purchasing
options once the prototype is proven. The R0 carrier still uses the S3 Mini
footprint; choosing Pico for a final carrier would need a separate mechanical
revision. Software support does not imply that the Pico fits the current socket.

Before borrowing the board, identify its exact chip/board and native USB port,
check pin assignments, and establish a way to restore its existing project
firmware/configuration before flashing. Before powering the camera, establish
its voltage, polarity, pinout and CVBS output from its label or kit documentation.
Do not apply the ERT01's voltage specification to an unidentified kit camera.

| Item | Exact reference | State |
| --- | --- | --- |
| Tablet | Samsung Galaxy Tab A9+, Android 16 / One UI 8 | User-owned |
| Hub | Anker 332 A8355, [B0BQLLB61B](https://www.amazon.com/dp/B0BQLLB61B/) | Ordered; simultaneous charging/video untested |
| Rear camera | eRapta ERT01 CVBS, [B074KZSVD6](https://www.amazon.com/dp/B074KZSVD6/) | Intended final camera; not ordered; temporary kit camera may be tested first |
| Capture | ATCCPYDM C2U USB-A, [B0CYBZR77Z](https://www.amazon.com/dp/B0CYBZR77Z/) | Arrived; UVC advertised; power and latency unverified |
| Controller | Aideepen S3 Mini, [B0H3PJD525](https://www.amazon.com/dp/B0H3PJD525/) | Main-list carrier candidate; not ordered; original Pico available for initial tests |
| Bench controller | Original Raspberry Pi Pico RP2040 | User-owned; identified by photo; firmware/app build support added; physical USB test pending |
| Bench optocoupler | PC817C DIP-4, [B0FND4D41V](https://www.amazon.com/dp/B0FND4D41V/) | Optional loose stock; verify actual parts before use |
| Video connector | Female RCA terminal adapter, [B09B1S56PD](https://www.amazon.com/dp/B09B1S56PD/) | Ordered; video signal plus shield/ground |
| USB extension | 12-inch USB-A extension, [B0HF8NJKG2](https://www.amazon.com/dp/B0HF8NJKG2/) | Ordered; strain relief / mounting convenience |

The capture board has now arrived. A [capture-board shell prototype](../hardware/enclosures/capture/r0-prototype/)
includes a removable lid and an external zip-tie/glue tab for the RCA adapter.
The owner measured its component envelope as 0.25in / 6.35mm; footprint estimates
still require a printed fit check. This shell is independent of the controller carrier.

The specified ERT01 needs vehicle-side 12–24V, not the capture board's 5V camera output.
Confirm any existing factory camera wiring before reuse: voltage, pinout and
signal format are not established. CVBS is standard-definition video even where
marketing advertises an HD sensor or upscaled USB output.

The hub's published USB-A allowance is 4.5W shared across its two ports. Measure
combined capture/controller load and battery behavior. Pixel charging is separate.

## Socket footprint hold

Seller imagery shows an 18 x 23mm board and two rows of nine pins. The proposed
2.54mm pitch / 15.24mm row spacing must be measured; row spacing is inferred.
Top view, USB at top: left TX, RX, 1, 2, 3, 4, 5, 6, 7; right 5V, GND, 3V3,
13, 12, 11, 10, 9, 8. Verify against the shipped PCB. GPIO3 is left unused because
the seller guide describes a battery-sense connection.

Measure body dimensions, row spacing, USB overhang, underside component height,
socket stack height and button access before final PCB and enclosure release.
Enclosure is planned for ASA with strain relief and screw-fastened lid; no STL
has been created yet. The placement outline is provisional, not a compactness target.

## Assembly and shopping

The factory assembly candidate uses the documented Vishay VO617A-3 DIP-4. The
owner's PC817C can be evaluated for bench use but is not blindly interchangeable
for sourcing/CTR qualification. The preliminary BOM explicitly records this.
Sockets and terminals can be factory assembled; the owner installs the ESP32.
Loose component packs/perfboard are optional prototyping stock, not a requirement
to ship parts to the assembler. Do not purchase a second set solely from the draft BOM.

Final assembler files will include Gerbers, drill files, confirmed BOM, SMT
placement file and assembly drawing. None have been released. PCBWay sourcing and
assembly review occurs after design checks and prototype validation.
