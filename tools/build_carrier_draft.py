from pathlib import Path
import uuid, json, csv, math, zipfile, html, argparse

parser=argparse.ArgumentParser(description='Generate a preliminary, unrouted carrier design; not fabrication files.')
parser.add_argument('--out-dir', default='build/carrier-r0-draft')
args=parser.parse_args()

OUT=Path(args.out_dir); OUT.mkdir(parents=True,exist_ok=True)
uid=lambda: str(uuid.uuid4())
root=uid()
parts=[]
def add(ref,value,kind,nets,sch,pcb,mpn='',note=''):
    parts.append(dict(ref=ref,value=value,kind=kind,nets=nets,sch=sch,pcb=pcb,mpn=mpn,note=note))

# Electrical intent: each optocoupler input has an independent vehicle-side return.
# No vehicle-side return is connected to LGND in this netlist.
for i,name in enumerate(['REVERSE','ACC_SENSE','AUX1','AUX2'],1):
    y=56+(i-1)*46; py=15+(i-1)*18
    ret=f'VRET{i}'; raw=f'{name}_12V'; clamp=f'CLAMP{i}'; led=f'LED{i}'; sense=f'SENSE{i}'; gpio=f'GPIO{i+3}'
    add(f'J{i}',name+' / RETURN','J2',[raw,ret],(18,y),(6,py),'1715721','Vehicle signal input only; pin 2 is vehicle return, never logic ground')
    add(f'R{i}1','1k 1W','R',[raw,clamp],(55,y-5),(19,py),'PR01000101001JA100','Input limiting, pulse qualification pending')
    add(f'D{i}1','SMBJ18CA','TVS',[clamp,ret],(84,y+9),(29,py+6),'SMBJ18CA','Bidirectional; protected node AFTER first series resistor')
    add(f'R{i}2','1k 1W','R',[clamp,led],(110,y-5),(35,py),'PR01000101001JA100','LED current limiting')
    add(f'D{i}2','1N4007','D',[led,ret],(139,y+9),(40,py+8),'1N4007-E3/54','Pin 1 cathode to LED anode; antiparallel LED protection')
    add(f'U{i}','VO617A-3 / PC817C','OPTO',[led,ret,'LGND',sense],(175,y),(49,py),'VO617A-3','Documented factory candidate; user PC817C for bench, verify device and CTR')
    add(f'R{i}3','10k','R',['+3V3',sense],(213,y-7),(65,py),'MFR-25FBF52-10K','Logic pull-up')
    add(f'C{i}','100nF 50V','C',[sense,'LGND'],(244,y+9),(72,py+7),'K104K15X7RF5TL2','1 ms nominal RC with pull-up; firmware debounce also required')
    add(f'R{i}4','1k','R',[sense,gpio],(275,y-5),(79,py),'MFR-25FBF52-1K','GPIO series resistor')

left=['UART_TX_NC','UART_RX_NC','GPIO1_NC','GPIO2_NC','GPIO3_NC','GPIO4','GPIO5','GPIO6','GPIO7']
right=['VBUS_NC','LGND','+3V3','GPIO13_NC','GPIO12_NC','GPIO11_NC','GPIO10_NC','GPIO9','GPIO8']
add('J5','ESP32 LEFT SOCKET','HDR9',left,(323,65),(99,9),'TBD: female 1x9 2.54mm','Owner installs ESP32 mini; row spacing 15.24mm ASSUMED, must measure')
add('J6','ESP32 RIGHT SOCKET','HDR9',right,(371,65),(114.24,9),'TBD: female 1x9 2.54mm','USB end toward top edge; do not connect VBUS to vehicle power')
for j in range(2):
    i=7+j; gp=f'GPIO{8+j}'; bn=f'BTN{j+1}'; sy=128+j*43; py=45+j*19
    add(f'J{i}',f'BUTTON {j+1}','J2',[bn,'LGND'],(320,sy),(105,py),'1715721','Dry contact only; short internal/local wiring, not a vehicle voltage input')
    add(f'R{i}1','1k','R',[bn,gp],(353,sy-4),(93,py),'MFR-25FBF52-1K')
    add(f'R{i}2','10k','R',['+3V3',gp],(388,sy-4),(93,py+7),'MFR-25FBF52-10K')
    add(f'C{i}','100nF 50V','C',[gp,'LGND'],(355,sy+12),(104,py+8),'K104K15X7RF5TL2')
add('C9','100nF 50V','C',['+3V3','LGND'],(350,221),(100,77),'K104K15X7RF5TL2','Local rail bypass; ESP32 regulator and USB are on daughterboard')

pin_defs={
 'R':[('1','1',-5.08,0,0),('2','2',5.08,0,180)],
 'C':[('1','1',-5.08,0,0),('2','2',5.08,0,180)],
 'D':[('1','K',-5.08,0,0),('2','A',5.08,0,180)],
 'TVS':[('1','1',-5.08,0,0),('2','2',5.08,0,180)],
 'OPTO':[('1','A',-7.62,2.54,0),('2','K',-7.62,-2.54,0),('3','E',7.62,-2.54,180),('4','C',7.62,2.54,180)],
 'J2':[('1','SIGNAL',5.08,1.27,180),('2','RETURN',5.08,-1.27,180)],
 'HDR9':[(str(i+1),str(i+1),5.08,10.16-i*2.54,180) for i in range(9)]}

def effects(size=1,justify=''):
    return f'(effects (font (size {size} {size})) {justify})'
libs=[]
for k,pins in pin_defs.items():
    h=12 if k=='HDR9' else (5 if k=='OPTO' else 2.54)
    w=5.08 if k=='OPTO' else 2.54
    graphic=f'(rectangle (start {-w} {h}) (end {w} {-h}) (stroke (width 0.254) (type default)) (fill (type none)))'
    if k=='C': graphic='(polyline (pts (xy -0.8 2.54) (xy -0.8 -2.54)) (stroke (width 0.254) (type default)) (fill (type none))) (polyline (pts (xy 0.8 2.54) (xy 0.8 -2.54)) (stroke (width 0.254) (type default)) (fill (type none)))'
    ps=''.join(f'(pin passive line (at {x} {y} {a}) (length 2.54) (name "{name}" {effects()}) (number "{num}" {effects()}))' for num,name,x,y,a in pins)
    libs.append(f'(symbol "Carrier:{k}" (pin_names (offset 0.254)) (in_bom yes) (on_board yes) (property "Reference" "X" (at 0 5.08 0) {effects()}) (property "Value" "{k}" (at 0 -5.08 0) {effects()}) (symbol "{k}_0_1" {graphic}) (symbol "{k}_1_1" {ps}))')

sch=[f'(kicad_sch (version 20231120) (generator eeschema) (uuid {root}) (paper "A3") (title_block (title "Vehicle Interface Carrier R0 - ELECTRICAL DRAFT") (date "2026-12-06") (rev "R0-DRAFT") (comment 1 "NOT FOR FABRICATION: footprint, ERC/DRC and bench validation pending")) (lib_symbols {" ".join(libs)})']
sch.append(f'(text "FOUR INDEPENDENT VEHICLE INPUTS | USB POWER ONLY | NO VEHICLE POWER OUTPUTS" (at 15 15 0) {effects(1.5,"(justify left)")} (uuid {uid()}))')
sch.append(f'(text "Named labels connect electrically. VRET1..4 remain separate from LGND. USB uses the ESP32 connector directly." (at 15 23 0) {effects(1.1,"(justify left)")} (uuid {uid()}))')
for p in parts:
    x,y=p['sch']; ref=p['ref']; k=p['kind']; u=uid()
    sch.append(f'(symbol (lib_id "Carrier:{k}") (at {x} {y} 0) (unit 1) (in_bom yes) (on_board yes) (dnp no) (uuid {u}) (property "Reference" "{ref}" (at {x} {y-6 if k!="HDR9" else y-15} 0) {effects()}) (property "Value" "{p["value"]}" (at {x} {y+6 if k!="HDR9" else y+15} 0) {effects(.85)}) (instances (project "carrier-r0" (path "/{root}" (reference "{ref}") (unit 1)))))')
    for (num,name,px,py,a),net in zip(pin_defs[k],p['nets']):
        sx=x+px; sy=y-py; ex=sx+(-3 if px<0 else 3)
        sch.append(f'(wire (pts (xy {sx} {sy}) (xy {ex} {sy})) (stroke (width 0) (type default)) (uuid {uid()}))')
        sch.append(f'(label "{net}" (at {ex} {sy} 0) {effects(.75,"(justify left bottom)")} (uuid {uid()}))')
sch.append(')'); (OUT/'carrier-r0.kicad_sch').write_text('\n'.join(sch),encoding='utf-8')

# Mechanical/placement draft only: no copper routing or fabrication outputs.
nets=sorted({n for p in parts for n in p['nets']}); ni={n:i+1 for i,n in enumerate(nets)}
pcb=['(kicad_pcb (version 20240108) (generator pcbnew) (general (thickness 1.6)) (paper "A4") (layers (0 "F.Cu" signal) (31 "B.Cu" signal) (35 "F.Paste" user) (37 "F.SilkS" user) (39 "F.Mask" user) (44 "Edge.Cuts" user) (49 "F.Fab" user)) (setup (pad_to_mask_clearance 0)) (net 0 "")']
pcb += [f'(net {ni[n]} "{n}")' for n in nets]
def rect(a,b,layer='F.SilkS'):
    return f'(fp_rect (start {a[0]} {a[1]}) (end {b[0]} {b[1]}) (stroke (width 0.15) (type default)) (fill none) (layer "{layer}"))'
for p in parts:
    x,y=p['pcb']; k=p['kind']; ref=p['ref']
    if k=='OPTO': pads=[(0,0),(0,2.54),(7.62,2.54),(7.62,0)]; box=((-1.4,-1.4),(9,4)); drill=.8; size=1.8
    elif k=='HDR9': pads=[(0,i*2.54) for i in range(9)]; box=((-1.3,-1.3),(1.3,21.62)); drill=1.; size=1.8
    elif k=='J2': pads=[(0,0),(5.08,0)]; box=((-2.54,-4.5),(7.62,4.5)); drill=1.3; size=2.5
    elif k=='TVS': pads=[(-2.15,0),(2.15,0)]; box=((-2,-2.2),(2,2.2)); drill=None; size=2.3
    elif k=='C': pads=[(0,0),(5.08,0)];box=((-1,-1.5),(6.08,1.5));drill=.8;size=1.6
    else: pads=[(0,0),(10.16 if p['value']=='1k 1W' else 7.62,0)];box=((1.8,-1.5),(pads[1][0]-1.8,1.5));drill=.9;size=1.8
    p['pad_locations']=pads
    pcb.append(f'(footprint "CarrierDraft:{k}" (layer "F.Cu") (at {x} {y}) (descr "DRAFT geometry: confirm component drawing before release") (property "Reference" "{ref}" (at 0 -3.5) (layer "F.SilkS") {effects(.9)}) (property "Value" "{p["value"]}" (at 0 3.5) (layer "F.Fab") {effects(.7)}) {rect(*box)}')
    for i,((px,py),net) in enumerate(zip(pads,p['nets']),1):
        if drill:
            pcb.append(f'(pad "{i}" thru_hole {"rect" if i==1 else "oval"} (at {px} {py}) (size {size} {size}) (drill {drill}) (layers "*.Cu" "*.Mask") (net {ni[net]} "{net}"))')
        else: pcb.append(f'(pad "{i}" smd rect (at {px} {py}) (size 2.3 2.5) (layers "F.Cu" "F.Paste" "F.Mask") (net {ni[net]} "{net}"))')
    pcb.append(')')
for i,(x,y) in enumerate([(3,3),(117,3),(117,85),(3,85)],1):
    pcb.append(f'(footprint "CarrierDraft:MountingHole_3.2mm" (layer "F.Cu") (at {x} {y}) (property "Reference" "H{i}" (at 0 -3) (layer "F.SilkS") {effects(.8)}) (pad "" np_thru_hole circle (at 0 0) (size 3.2 3.2) (drill 3.2) (layers "*.Cu" "*.Mask")))')
pcb.append('(gr_rect (start 0 0) (end 120 88) (stroke (width 0.05) (type default)) (fill none) (layer "Edge.Cuts"))')
pcb.append(f'(gr_text "R0 DRAFT - UNROUTED - DO NOT FABRICATE" (at 60 83) (layer "F.SilkS") {effects(1)})')
pcb.append(')'); (OUT/'carrier-r0.kicad_pcb').write_text('\n'.join(pcb),encoding='utf-8')

# A single source of truth for design review and future routing.
(OUT/'design-netlist.json').write_text(json.dumps(dict(status='PRELIMINARY_UNROUTED_NOT_FOR_FABRICATION',parts=parts,controller= dict(asin='B0H3PJD525',size_mm=[18,23],socket_row_spacing_mm=15.24,row_spacing_status='ASSUMED_NOT_MEASURED',pitch_mm=2.54,pins_per_row=9)),indent=2),encoding='utf-8')
with (OUT/'preliminary-bom.csv').open('w',newline='',encoding='utf-8-sig') as f:
    w=csv.writer(f);w.writerow(['Reference','Quantity','Value','Proposed MPN','Package / assembly','Note'])
    for p in parts:w.writerow([p['ref'],1,p['value'],p['mpn'],'SMB / SMT' if p['kind']=='TVS' else 'Through-hole / verify footprint',p['note']])

svg=['<svg xmlns="http://www.w3.org/2000/svg" width="1440" height="1160" viewBox="0 0 1440 1160"><rect width="1440" height="1160" fill="#f4f7fb"/><style>text{font-family:Segoe UI,Arial,sans-serif;fill:#16263a}.tiny{font-size:12px}.small{font-size:15px}.label{font-size:18px;font-weight:600}</style>', '<text x="50" y="45" font-size="28" font-weight="700">Vehicle interface carrier · R0 placement draft</text>','<text x="50" y="76" font-size="17" fill="#b23622">UNROUTED — NOT FOR FABRICATION — socket spacing and parts need verification</text>']
sc=10;ox=110;oy=120
svg.append(f'<rect x="{ox}" y="{oy}" width="1200" height="880" rx="15" fill="#174f43" stroke="#092d27" stroke-width="3"/>')
for x,y in [(3,3),(117,3),(117,85),(3,85)]:svg.append(f'<circle cx="{ox+x*sc}" cy="{oy+y*sc}" r="16" fill="#f4f7fb"/>')
svg += [f'<path d="M {ox+54*sc} {oy+8*sc} V {oy+78*sc}" stroke="#f5d47a" stroke-width="2" stroke-dasharray="8 7"/>',f'<text x="{ox+12*sc}" y="{oy+7*sc}" font-size="16" style="fill:white">VEHICLE SIGNALS</text>',f'<text x="{ox+66*sc}" y="{oy+7*sc}" font-size="16" style="fill:white">USB / 3.3V LOGIC</text>']
for p in parts:
    x,y=p['pcb'];sx=ox+x*sc;sy=oy+y*sc;k=p['kind']
    if k=='HDR9':w,h=26,229;xx,yy=sx-13,sy-13
    elif k=='J2':w,h=102,90;xx,yy=sx-25.4,sy-45
    elif k=='OPTO':w,h=104,54;xx,yy=sx-14,sy-14
    elif k=='TVS':w,h=40,44;xx,yy=sx-20,sy-22
    else:w=(p['pad_locations'][-1][0]+2)*sc;h=30;xx,yy=sx-10,sy-15
    color='#65b894' if k=='J2' else ('#242c3a' if k in ['OPTO','HDR9'] else '#d9d2b4')
    svg.append(f'<rect x="{xx}" y="{yy}" width="{w}" height="{h}" rx="3" fill="{color}" stroke="#b8dbcb"/>')
    for px,py in p['pad_locations']:svg.append(f'<circle cx="{sx+px*sc}" cy="{sy+py*sc}" r="5" fill="#e7c474"/>')
    svg.append(f'<text x="{sx}" y="{yy-6}" font-size="12" style="fill:white">{p["ref"]}</text>')
for i,name in enumerate(['REVERSE','ACC SENSE','AUX 1','AUX 2']):svg.append(f'<text x="{ox+5}" y="{oy+(15+i*18)*sc-60}" font-size="14" style="fill:white">{name}</text>')
svg += ['<text x="50" y="1040" class="label">Controller: Aideepen ESP32-S3 Mini · socketed · USB-C powers the controller directly</text>','<text x="50" y="1072" class="small">4 optocoupler input channels → GPIO4 / 5 / 6 / 7. Two dry-contact buttons → GPIO8 / 9.</text>','<text x="50" y="1102" class="small">120 × 88 mm provisional board. Camera capture remains separate. No CAN, OBD or 12V output circuitry.</text>','<text x="50" y="1132" class="small">Placement is a starting point; component courtyards, routing, isolation spacing and mechanical fit are not yet signed off.</text></svg>']
(OUT/'placement-preview.svg').write_text('\n'.join(svg),encoding='utf-8')

readme='''VEHICLE INTERFACE CARRIER — R0 DESIGN DRAFT
2026-12-06 | NOT FOR FABRICATION OR VEHICLE INSTALLATION

WHAT IS INCLUDED
Editable KiCad 8-format schematic with embedded symbols; an UNROUTED PCB placement
draft with embedded provisional footprints; electrical netlist; preliminary BOM;
placement preview; nominal electrical calculations. No Gerbers or ordering ZIP.

INTENT
USB-only controller power through the Aideepen S3 Mini USB-C connector. Two 1x9
female sockets hold the owner's board. No extra USB connector or USB hub is built
into this carrier. The independent USB video capture adapter remains separate.
Four positive-going vehicle signal inputs: REVERSE, ACC_SENSE, AUX1, AUX2. These
are voltage-presence inputs, not precision voltage measurements or gear decoding.
Two short local dry-contact button inputs. No vehicle voltage on button terminals.

INPUT CIRCUIT (REPEATED FOUR TIMES)
J signal -> R_A 1k 1W -> CLAMP -> R_B 1k 1W -> optocoupler LED anode.
LED cathode -> J return (VRETn). SMBJ18CA from CLAMP to VRETn (bidirectional).
1N4007 cathode -> LED anode; diode anode -> VRETn (antiparallel LED protection).
Optocoupler emitter -> LGND; collector -> SENSE. 10k pulls SENSE to +3V3;
100nF from SENSE to LGND; 1k series from SENSE to the GPIO. Active-low logic.
VRET1..4 are not joined to LGND or to each other on the carrier. This prevents
a direct carrier ground bridge, but does NOT guarantee whole-system isolation:
USB chargers, AUX audio, capture equipment and the vehicle can create other paths.

CONTROLLER CONNECTIONS (TOP VIEW, USB END UP)
LEFT row from USB end: TX, RX, 1, 2, 3, 4, 5, 6, 7.
RIGHT row from USB end: 5V, GND, 3V3, 13, 12, 11, 10, 9, 8.
GPIO4 REVERSE; GPIO5 ACC_SENSE; GPIO6 AUX1; GPIO7 AUX2;
GPIO8 BUTTON1; GPIO9 BUTTON2. GPIO3 is deliberately unused (battery sensing
is mentioned by the seller guide). Native USB GPIO19/20 are not repurposed.
VBUS/5V and unused socket pins are no-connects, not expansion power outputs.
All symbol pins use passive electrical types in this generated draft: the
schematic is NOT suitable for meaningful ERC until pin types are reviewed.

MECHANICAL ASSUMPTIONS — MUST MEASURE
Seller image says 23 x 18mm. Two rows of nine holes at 2.54mm pitch are visible.
15.24mm row spacing is inferred, NOT dimensioned by the seller. Confirm row
spacing, pad numbering/order, underside clearance, socket height, USB overhang,
and actual board outline on the purchased board before fabrication. Terminal,
socket and component footprints also need manufacturer drawing checks.
Carrier outline 120 x 88mm, 1.6mm two-layer FR4 is provisional. Four 3.2mm holes
at (3,3),(117,3),(117,85),(3,85) mm. Enclosure STL is deferred until fit is known.

FACTORY ASSEMBLY
VO617A-3 is the documented proposed sourcing part (DIP-4). The owner's PC817C
parts may be evaluated on a bench prototype; do not authorize unknown substitute
parts for factory assembly without CTR, pinout and footprint review. Owner installs
the ESP32 daughterboard. Remaining MPNs are proposed, not sourcing-approved.
No centroid is issued because the PCB placement is provisional. After routing and
review, export Gerbers/drills, BOM, SMT placement file and assembly drawings.

VALIDATION STILL REQUIRED
1. Measure the actual S3 board and verify its pinout and USB behavior.
2. Bench-test each optocoupler input at supply extremes and temperature; measure
   digital low/high levels, leakage, input threshold and filtering.
3. Design-review resistor pulse energy and TVS coordination against selected
   automotive transient waveforms. This draft has NOT passed ISO 7637/16750 tests.
4. Complete PCB routing, copper keepouts, clearance/courtyard review and KiCad ERC/DRC.
   KiCad is not installed in the current environment; native-file loading has not
   been verified. All pads are currently unrouted. Do not submit these files to fab.
5. Verify normal hub current, USB reconnect, Android 16 background operation,
   real video latency and reverse-overlay behavior before installation.
6. Camera power stays separately fused on accessory power; input terminals do
   not supply or switch camera power. Fuse signal takeoffs near their source to
   protect wiring. Exact wire/fuse values depend on the installed harness.
7. Firmware must report full state on reconnect, debounce inputs, use a heartbeat,
   identify stale state and fail visibly. Not-in-reverse never implies Park.

SHOPPING IMPLICATION
Keep the S3 mini, USB data cable, camera, capture adapter, hub and RCA hardware.
Loose components/perfboard are optional for bench prototyping if factory assembly
is the chosen path. Do not buy different parts solely to match this preliminary BOM.
'''
(OUT/'READ-ME-FIRST.txt').write_text(readme,encoding='utf-8')
sources=[('Selected board listing / pinout images','https://www.amazon.com/dp/B0H3PJD525/'),('Seller board guide','https://m.media-amazon.com/images/I/A1a9NgqHzuL.pdf'),('Vishay optocoupler datasheet','https://www.vishay.com/docs/83430/vo617a.pdf'),('Resistor sourcing candidate','https://www.mouser.com/en/ProductDetail/Vishay-BC-Components/PR01000101001JA100'),('TVS sourcing reference','https://www.lcsc.com/product-detail/C83327.html'),('Terminal candidate','https://www.phoenixcontact.com/en-us/products/printed-circuit-board-terminal-mkds-15-2-508-1715721'),('PCBWay assembly files','https://www.pcbway.com/smt_ordering_guide.html')]
(OUT/'sources.txt').write_text('\n\n'.join(f'{t}\n{u}' for t,u in sources),encoding='utf-8')

calcs=[]
for v in [9,12,14.4,16]:
    current=(v-1.2)/2000; power=current**2*1000
    calcs.append(dict(input_V=v,assumed_LED_V=1.2,LED_mA=round(current*1000,2),each_input_resistor_W=round(power,4)))
report=dict(status='NOMINAL_CALCULATIONS_ONLY_NOT_TRANSIENT_VALIDATION',inputs=calcs,pullup_mA=.33,nominal_RC_ms=1.0,component_count=len(parts),unrouted=True,geometry_assumptions=['15.24mm controller socket row spacing','all provisional footprints'],checks={})
refs=[p['ref'] for p in parts];assert len(refs)==len(set(refs))
assert all(len(p['nets'])==len(pin_defs[p['kind']])==len(p['pad_locations']) for p in parts)
assert all(not ('LGND' in p['nets'] and any(n.startswith('VRET') for n in p['nets'])) or p['kind']=='OPTO' for p in parts)
assert [p for p in parts if p['ref']=='J5'][0]['nets'][5:]==['GPIO4','GPIO5','GPIO6','GPIO7']
report['checks']={'unique_references':True,'symbol_pad_pin_counts_match':True,'no_direct_vehicle_logic_ground_bridge_in_netlist':True,'four_signal_GPIO_assignments_match':True,'kicad_ERC_DRC':'NOT RUN','hardware_test':'NOT RUN'}
(OUT/'validation-status.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
with zipfile.ZipFile(str(OUT.parent/'carrier-r0-design-draft.zip'),'w',zipfile.ZIP_DEFLATED) as z:
    for f in OUT.iterdir():z.write(f,'carrier-r0-draft/'+f.name)
print(json.dumps(dict(files=[str(f) for f in OUT.iterdir()],parts=len(parts),calculations=calcs),indent=2))
