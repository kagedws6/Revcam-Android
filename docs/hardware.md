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

| Item | Exact reference | State |
| --- | --- | --- |
| Tablet | Samsung Galaxy Tab A9+, Android 16 / One UI 8 | User-owned |
| Hub | Anker 332 A8355, [B0BQLLB61B](https://www.amazon.com/dp/B0BQLLB61B/) | Proposed; simultaneous charging/video untested |
| Rear camera | eRapta ERT01 CVBS, [B074KZSVD6](https://www.amazon.com/dp/B074KZSVD6/) | Proposed; includes long RCA cable |
| Capture | ATCCPYDM C2U USB-A, [B0CYBZR77Z](https://www.amazon.com/dp/B0CYBZR77Z/) | Listing advertises UVC/Android; power and latency unverified |
| Controller | Aideepen S3 Mini, [B0H3PJD525](https://www.amazon.com/dp/B0H3PJD525/) | Selected candidate; native USB advertised |
| Bench optocoupler | PC817C DIP-4, [B0FND4D41V](https://www.amazon.com/dp/B0FND4D41V/) | Optional loose stock; verify actual parts before use |
| Video connector | Female RCA terminal adapter, [B09B1S56PD](https://www.amazon.com/dp/B09B1S56PD/) | Video signal plus shield/ground |
| USB extension | 12-inch USB-A extension, [B0HF8NJKG2](https://www.amazon.com/dp/B0HF8NJKG2/) | Strain relief / mounting convenience |

The camera needs vehicle-side 12–24V, not the capture board's 5V camera output.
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
