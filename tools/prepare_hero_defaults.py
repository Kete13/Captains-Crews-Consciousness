"""Reproducible native-canvas preparation and geometry-derived lighting maps.
Run from a working directory containing the approved source inputs (see manifest).
Height is derived from silhouette/plate regions, not sprite brightness or markings.
"""
from pathlib import Path
from PIL import Image, ImageDraw
from scipy.ndimage import distance_transform_edt, gaussian_filter, label
import numpy as np
import json, csv, re, shutil, hashlib
ROOT=Path(__file__).resolve().parents[1]
WORK=ROOT.parent
ART=WORK/'hero-redesigns'
manifest=json.loads((ROOT/'documentation/Approved_Hero_Defaults.json').read_text())
regions=json.loads((ROOT/'documentation/Hero_Fixed_Regions.json').read_text())
ready={x['id']:ART/'approved-runtime'/f"{x['id']}_character.png" for x in json.loads((ART/'approved_ids.json').read_text())}
ready['lh_red_ledger']=WORK/'red-ledger-paintjob/graphics/ships/legendaryhulls/paintjobs/lh_red_ledger_battleworn.png'
ready['lh_last_meridian']=ROOT/'graphics/ships/legendaryhulls/lh_last_meridian.png'
ready['lh_far_horizon']=ART/'implementation/graphics/ships/legendaryhulls/paintjobs/lh_far_horizon_long_return.png'
out=ROOT/'graphics/ships/legendaryhulls/redesigns';out.mkdir(parents=True,exist_ok=True)
maps=ROOT/'graphics/ships/legendaryhulls/lighting';maps.mkdir(parents=True,exist_ok=True)
report=[]
for ident in list(ready)+list(manifest):
    restored=0
    if ident in ready:
        im=Image.open(ready[ident]).convert('RGBA')
    else:
        old=Image.open(ART/'originals'/f'{ident}.png').convert('RGBA')
        master=Image.open(WORK/'generated_images'/f'exec-{manifest[ident]}.png').convert('RGBA')
        box=master.getchannel('A').point(lambda a:255 if a>32 else 0).getbbox()
        # Keep source canvas, fill its occupied bounds; fixed hardware is restored below.
        target=old.getchannel('A').getbbox()
        resized=master.crop(box).resize((target[2]-target[0],target[3]-target[1]),Image.Resampling.LANCZOS)
        im=Image.new('RGBA',old.size);im.paste(resized,target[:2])
        mask=Image.new('L',old.size);d=ImageDraw.Draw(mask)
        for x,y,r in regions[ident]['circles']:d.ellipse((x-r,y-r,x+r,y+r),fill=255)
        for rect in regions[ident]['rects']:d.rectangle(rect,fill=255)
        im.paste(old,(0,0),mask)
        m=np.array(mask)>0
        assert np.array_equal(np.array(im)[m],np.array(old)[m])
        restored=int(m.sum())
    a=np.array(im);a[a[:,:,3]<8]=0;im=Image.fromarray(a);im.save(out/f'{ident}.png')
    # Starsector resolves phase glows relative to the selected ship sprite basename.
    for companion in (ROOT/'graphics/ships/legendaryhulls').glob(f'{ident}_glow[12].png'):
        shutil.copyfile(companion,out/companion.name)
    alpha=a[:,:,3];inside=alpha>32
    dist=distance_transform_edt(inside)
    # Smooth domed hull envelope follows the new outline, including open rings/gaps.
    scale=max(2.,min(im.size)*.035)
    height=.52*np.sqrt(np.clip(dist/(scale*2.5),0,1))
    rgb=a[:,:,:3].astype(float)/255
    # Coarse chroma regions model panel bevels; ivory markings and baked light do not drive height.
    chroma=rgb.max(2)-rgb.min(2)
    plate=(chroma>.10)&inside
    edge=distance_transform_edt(plate)
    height+=.12*np.clip(edge/scale,0,1)
    height=gaussian_filter(height,.65)*inside
    h=np.uint8(np.clip(height*255,0,255))
    Image.fromarray(np.dstack([h,h,h,alpha])).save(maps/f'{ident}_height.png')
    dy,dx=np.gradient(height*scale*1.5)
    vec=np.dstack([-dx,dy,np.ones_like(dx)]);vec/=np.linalg.norm(vec,axis=2)[:,:,None]
    normal=np.uint8(np.clip((vec*.5+.5)*255,0,255))
    normal[~inside]=[128,128,255]
    Image.fromarray(np.dstack([normal,alpha])).save(maps/f'{ident}_normal.png')
    assert np.array_equal(np.array(Image.open(maps/f'{ident}_normal.png'))[:,:,3],alpha)
    skin=ROOT/'data/hulls/skins'/f'{ident}.skin';s=json.loads(skin.read_text())
    s['spriteName']=f'graphics/ships/legendaryhulls/redesigns/{ident}.png';skin.write_text(json.dumps(s,indent=2)+'\n')
    report.append(dict(hullId=ident,size=list(im.size),fixedRegionPixels=restored,heightmap=f'{ident}_height.png',normalmap=f'{ident}_normal.png',alphaMatches=True,sha256=hashlib.sha256((out/f'{ident}.png').read_bytes()).hexdigest()))
# Preserve the separately registered upgrade maps when refreshing the originals.
upgrade_manifest=ROOT/'data/config/ccc_hero_upgrades.json'
upgrade_ids={x['hullId'] for x in json.loads(upgrade_manifest.read_text())} if upgrade_manifest.exists() else set()
light_path=ROOT/'data/lights/ccc_hero_texture_data.csv'
with light_path.open(newline='') as f:
    upgrade_lights=[row for row in csv.reader(f) if row and row[0] in upgrade_ids]
with light_path.open('w') as f:
    w=csv.writer(f);w.writerow(['id','type','frame','magnitude','map','path'])
    for item in report:w.writerow([item['hullId'],'ship','',1,'normal',f"graphics/ships/legendaryhulls/lighting/{item['normalmap']}"])
    w.writerows(upgrade_lights)
# Every captain's original livery is a locked reward on the corresponding base hull.
source=(ROOT/'src/legendaryhulls/HeroCampaign.java').read_text()
def arr(name):return re.findall(r'"([^"]+)"',re.search(r'String\[\] '+name+r'=\{(.*?)\};',source,re.S).group(1))
paint_path=ROOT/'data/config/paintjobs/magic_paintjobs.csv'
with paint_path.open(newline='') as f:
    upgrade_liveries=[row for row in csv.reader(f) if row and row[0].startswith('ccc_upgrade_')]
with paint_path.open('w') as f:
    w=csv.writer(f);w.writerow(['id','hullIds','name','paintjobFamily','spriteId','unlockedAutomatically','tags','unlockConditions','description'])
    for hero,base,name in zip(arr('HERO'),arr('BASE'),arr('NAME')):
        w.writerow(['ccc_legacy_'+hero,base,name+' — Original','',f'graphics/ships/legendaryhulls/{hero}.png','false','','Recruit the captain and their ship, '+name+'.','Original '+name+' livery for the '+base+' hull. Recruitment unlocks this cosmetic paintjob.'])
    w.writerows(upgrade_liveries)
(ROOT/'documentation/Hero_Default_Validation.json').write_text(json.dumps(report,indent=2)+'\n')
print('Prepared',len(report),'approved native defaults with matching height and normal maps; registered',len(arr('HERO')),'locked base-hull liveries')
