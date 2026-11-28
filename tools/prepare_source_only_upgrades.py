"""Rebuild 35 custom sprites from approved artwork; never sample stock RGB.

Needle II is approved separately and deliberately left untouched.
"""
from pathlib import Path
import copy,csv,hashlib,json
import numpy as np
from PIL import Image
from scipy.ndimage import binary_fill_holes
from matplotlib.figure import Figure
from prepare_custom_upgrade_assets import prepare_custom,registration
from prepare_upgrade_assets import lighting
from prepare_needle_expanded import simplify,area
ROOT=Path(__file__).resolve().parents[1]

def expanded_frame(entry,image):
    ident=entry['hullId'];config=registration(ident);base=entry['baseHull'];frame='ccc_dead_drop_ii_frame'
    original=json.loads((ROOT/f'tools/upgrade_inputs/{base}_hull.json').read_text())
    old=original['geometry'];hull=copy.deepcopy(old);width,height=image.size;ox,oy=config['hardwareOffset']
    hull.update(hullId=frame,hullName=entry['hullClassName'],spriteName=entry['assets']['custom']['sprite'],width=width,height=height)
    cx=old['center'][0]+ox;cy=old['center'][1]+height-old['height']-oy;hull['center']=[cx,cy]
    mask=binary_fill_holes(np.array(image)[:,:,3]>32)
    contour=max(Figure().subplots().contour(np.pad(mask,1),levels=[.5]).allsegs[0],key=len)-1;mid=len(contour)//2
    outline=np.concatenate([simplify(contour[:mid+1])[:-1],simplify(contour[mid:])[:-1]])
    world=np.column_stack([height-cy-outline[:,1],cx-outline[:,0]])
    if area(world)*area(np.asarray(old['bounds']).reshape(-1,2))<0:world=world[::-1]
    hull['bounds']=np.round(world,2).ravel().tolist();hull['collisionRadius']=int(np.ceil(np.linalg.norm(world,axis=1).max()+3))
    hull['shieldRadius']=max(old['shieldRadius'],int(np.ceil(np.linalg.norm(world-np.array(old['shieldCenter']),axis=1).max()+3)))
    (ROOT/f'data/hulls/{frame}.ship').write_text(json.dumps(hull,indent=2)+'\n')
    statpath=ROOT/'data/hulls/ship_data.csv'
    with statpath.open(newline='') as f:
        reader=csv.DictReader(f);fields=reader.fieldnames;rows=[row for row in reader if row['id']!=frame]
    row=dict(original['stats']);row.update({'name':entry['hullClassName'],'id':frame,'tags':'no_bp_drop, no_drop','codex variant id':''})
    with statpath.open('w',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(rows+[row])
    path=ROOT/f'data/hulls/skins/{ident}.skin';skin=json.loads(path.read_text());skin['baseHullId']=frame;path.write_text(json.dumps(skin,indent=2)+'\n')
    entry.update(size=[width,height],geometryHullId=frame,hardwareOffset=[ox,oy])

def rebuild():
    path=ROOT/'data/config/ccc_hero_upgrades.json';manifest=json.loads(path.read_text())
    for entry in manifest:
        if entry['hullId']=='lh_needle_ii':continue
        asset=entry['assets']['custom'];base=Image.open(ROOT/f"tools/upgrade_inputs/base/{entry['baseHull']}.png").convert('RGBA')
        image=prepare_custom(ROOT/asset['source'],base,entry['hullId']);image.save(ROOT/asset['sprite']);lighting(image,entry['hullId'])
        asset['spriteSHA256']=hashlib.sha256((ROOT/asset['sprite']).read_bytes()).hexdigest();asset['fixedRegionPixels']=0
        if 'referenceCanvas' in registration(entry['hullId']):expanded_frame(entry,image)
    path.write_text(json.dumps(manifest,indent=2)+'\n')
    print('Prepared 35 source-only upgrade sprites; approved Needle II unchanged')

if __name__=='__main__':rebuild()
