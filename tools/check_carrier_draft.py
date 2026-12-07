from pathlib import Path
import sys,json,zipfile,xml.etree.ElementTree as ET,re,argparse
import sexpdata
from PIL import Image,ImageDraw,ImageFont
parser=argparse.ArgumentParser(description='Check generated-file consistency; does not run KiCad ERC/DRC.')
parser.add_argument('--design-dir', default='hardware/carrier/r0-draft')
parser.add_argument('--render', action='store_true', help='Also render preview PNG and write a draft ZIP under build/')
args=parser.parse_args()
p=Path(args.design_dir)
def named(node,key):return [n for n in node if isinstance(n,list) and n and str(n[0])==key]
def one(node,key):return named(node,key)[0]
sch=sexpdata.loads((p/'carrier-r0.kicad_sch').read_text())
pcb=sexpdata.loads((p/'carrier-r0.kicad_pcb').read_text())
manifest=json.loads((p/'design-netlist.json').read_text())
instances=named(sch,'symbol');fps=named(pcb,'footprint')
assert len(instances)==len(manifest['parts'])==47
assert len(fps)==51
for part in manifest['parts']:
    fp=next(f for f in fps if any(str(q[1])=='Reference' and q[2]==part['ref'] for q in named(f,'property')))
    padnets={str(one(q,'net')[2]) for q in named(fp,'pad')}
    assert padnets==set(part['nets']),part['ref']
assert len(named(pcb,'segment'))==0
report=json.loads((p/'validation-status.json').read_text())
report['checks'].update(kicad_files_parse_as_sexpressions=True,parsed_PCB_pad_nets_match_manifest=True,schematic_instance_count=47,PCB_footprint_count_including_holes=51)
(p/'validation-status.json').write_text(json.dumps(report,indent=2))

print('Parsed native files and matched all 47 component pad nets. KiCad ERC/DRC and hardware tests NOT RUN.')
if not args.render: sys.exit(0)
# Rasterize this project's simple code-generated SVG for inline preview.
tree=ET.parse(p/'placement-preview.svg');root=tree.getroot()
im=Image.new('RGB',(1440,1160),'white');d=ImageDraw.Draw(im)
for el in root:
    k=el.tag.rsplit('}',1)[-1]; a=el.attrib
    if k=='rect':
        x,y,w,h=[float(a.get(q,0)) for q in ['x','y','width','height']]
        d.rounded_rectangle((x,y,x+w,y+h),radius=float(a.get('rx',0)),fill=a.get('fill'),outline=a.get('stroke'),width=max(1,int(float(a.get('stroke-width',1)))))
    elif k=='circle':
        x,y,r=[float(a[q]) for q in ['cx','cy','r']];d.ellipse((x-r,y-r,x+r,y+r),fill=a.get('fill'))
    elif k=='path':
        nums=list(map(float,re.findall(r'[0-9.]+',a['d'])));d.line((nums[0],nums[1],nums[0],nums[2]),fill=a.get('stroke'),width=2)
    elif k=='text':
        sz=int(a.get('font-size',{'tiny':12,'small':15,'label':18}.get(a.get('class'),16)))
        fontpath='C:/Windows/Fonts/segoeuib.ttf' if a.get('font-weight')=='700' or a.get('class')=='label' else 'C:/Windows/Fonts/segoeui.ttf'
        font=ImageFont.truetype(fontpath,sz) if Path(fontpath).exists() else ImageFont.load_default(size=sz)
        fill='white' if 'fill:white' in a.get('style','') else a.get('fill','#16263a')
        d.text((float(a['x']),float(a['y'])-sz),el.text or '',font=font,fill=fill)
im.save(p/'placement-preview.png')
Path('build').mkdir(exist_ok=True)
with zipfile.ZipFile('build/carrier-r0-design-draft.zip','w',zipfile.ZIP_DEFLATED) as z:
    for f in p.iterdir():z.write(f,'carrier-r0-draft/'+f.name)
print('Parsed native files; matched all 47 component pad nets; rendered preview; refreshed draft ZIP.')
