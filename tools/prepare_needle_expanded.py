"""Prepare Needle II on an expanded canvas while preserving Aurora world-space hardware.

Requires the same image dependencies as prepare_upgrade_assets plus matplotlib.
The .skin retains the save-facing ID; its private frame provides custom geometry.
"""
from pathlib import Path
import copy, csv, hashlib, json
import numpy as np
from PIL import Image, ImageDraw
from scipy.interpolate import LinearNDInterpolator
from scipy.ndimage import map_coordinates, binary_fill_holes
from matplotlib.figure import Figure

ROOT=Path(__file__).resolve().parents[1]
FRAME='ccc_needle_ii_frame'
SIZE=(160,336)
OFFSET=(16,52)  # vanilla top-left in the expanded image

def simplify(points, epsilon=1.25):
    if len(points)<3:return points
    a,b=points[0],points[-1];delta=b-a
    distance=np.linalg.norm(points-a,axis=1) if np.linalg.norm(delta)<1e-8 else np.abs(delta[0]*(a[1]-points[:,1])-(a[0]-points[:,0])*delta[1])/np.linalg.norm(delta)
    index=int(distance.argmax())
    if distance[index]<=epsilon:return np.array([a,b])
    return np.concatenate([simplify(points[:index+1],epsilon)[:-1],simplify(points[index:],epsilon)])

def area(points):
    a=np.asarray(points);return .5*np.sum(a[:,0]*np.roll(a[:,1],-1)-a[:,1]*np.roll(a[:,0],-1))

def prepare():
    from prepare_upgrade_assets import lighting, REGIONS
    source=ROOT/'assets/hero_upgrades/individuals/silas_wren/needle_aurora_custom_concept.png'
    master=Image.open(source).convert('RGBA')
    # Scale from the interior mechanical layout, not the silhouette bounding box.
    # The extra prow length is retained above the stock sprite's former boundary.
    sx,sy=.1514,.1835
    shift=np.array([18.,8.8])
    mounts=np.array([(547,459),(664,687),(274,761),(649,876),(252,899),
                     (284,1308),(576,1240),(518,1609),
                     (370,548),(503,306),(130,787),(250,573),(700,565)],dtype=float)
    stock=np.array([(85,41),(108,82),(37,96),(103,112),(30,123),(35,196),
                    (89,187),(80,252),(53,54),(80,16),(12,93),(35,60),(112,59)],dtype=float)
    # Frame-edge anchors preserve the blade outline; mounting controls shift only
    # their surrounding panels, rather than squeezing the entire hull onto Aurora.
    fixed=np.array([(0,0),(159,0),(0,335),(159,335),(80,0),(0,168),
                    (159,168),(80,335),(18,180),(140,220)],dtype=float)
    src=np.vstack([fixed,mounts*np.array([sx,sy])+shift])
    dst=np.vstack([fixed,stock+np.array(OFFSET)])
    yy,xx=np.mgrid[:SIZE[1],:SIZE[0]]
    points=LinearNDInterpolator(dst,src)(xx,yy)
    mx=(points[:,:,0]-shift[0])/sx;my=(points[:,:,1]-shift[1])/sy
    raw=np.array(master)
    warped=np.stack([map_coordinates(raw[:,:,c],[my,mx],order=1,mode='constant') for c in range(4)],axis=2).astype('uint8')
    warped[warped[:,:,3]<8]=0
    image=Image.fromarray(warped)
    base=Image.open(ROOT/'tools/upgrade_inputs/base/aurora.png').convert('RGBA')
    hardware=Image.new('L',base.size);draw=ImageDraw.Draw(hardware);region=REGIONS['aurora']
    for x,y,r in region['circles']:draw.ellipse((x-r,y-r,x+r,y+r),fill=255)
    for rect in region['rects']:draw.rectangle(rect,fill=255)
    for x1,y1,x2,y2 in region['rects']:
        if y2>=base.height*.72:draw.rectangle((x1,y1,x2,base.height-1),fill=255)
    # Restore transparent exhaust clearance as well as the original engine pixels.
    image.paste(base,OFFSET,hardware)
    tail=ImageDraw.Draw(image);tail.rectangle((OFFSET[0]+19,OFFSET[1]+base.height,OFFSET[0]+109,SIZE[1]-1),fill=(0,0,0,0))
    sprite=ROOT/'graphics/ships/legendaryhulls/upgrades/lh_needle_ii.png';image.save(sprite);lighting(image,'lh_needle_ii')
    original=json.loads((ROOT/'tools/upgrade_inputs/aurora_hull.json').read_text())
    hull=copy.deepcopy(original['geometry']);hull['hullId']=FRAME;hull['hullName']='Spatial Aurora'
    hull['spriteName']=str(sprite.relative_to(ROOT));hull['width'],hull['height']=SIZE
    cx=original['geometry']['center'][0]+OFFSET[0]
    cy=original['geometry']['center'][1]+SIZE[1]-base.height-OFFSET[1]
    hull['center']=[cx,cy]
    mask=binary_fill_holes(np.array(image)[:,:,3]>32)
    contour=max(Figure().subplots().contour(np.pad(mask,1),levels=[.5]).allsegs[0],key=len)-1
    # Split the closed trace at opposite vertices before simplification.
    mid=len(contour)//2
    outline=np.concatenate([simplify(contour[:mid+1])[:-1],simplify(contour[mid:])[:-1]])
    world=np.column_stack([SIZE[1]-cy-outline[:,1],cx-outline[:,0]])
    if area(world)*area(np.asarray(original['geometry']['bounds']).reshape(-1,2))<0:world=world[::-1]
    hull['bounds']=np.round(world,2).ravel().tolist()
    hull['collisionRadius']=int(np.ceil(np.linalg.norm(world,axis=1).max()+3))
    shield=np.asarray(hull['shieldCenter']);hull['shieldRadius']=max(hull['shieldRadius'],int(np.ceil(np.linalg.norm(world-shield,axis=1).max()+3)))
    (ROOT/f'data/hulls/{FRAME}.ship').write_text(json.dumps(hull,indent=2)+'\n')
    # Only the frame identity and discovery tags differ from stock combat/logistics
    # stats; the hero skin retains its original built-ins and system override.
    row=dict(original['stats']);row.update({'name':'Spatial Aurora','id':FRAME,'tags':'no_bp_drop, no_drop','codex variant id':''})
    statpath=ROOT/'data/hulls/ship_data.csv'
    others=[];fields=list(original['statFields'])
    if statpath.exists():
        with statpath.open(newline='') as f:
            reader=csv.DictReader(f)
            for key in reader.fieldnames:
                if key not in fields:fields.append(key)
            others=[entry for entry in reader if entry['id']!=FRAME]
    with statpath.open('w',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(others+[row])
    skinpath=ROOT/'data/hulls/skins/lh_needle_ii.skin';skin=json.loads(skinpath.read_text());skin['baseHullId']=FRAME;skin['hullName']='Spatial Aurora';skinpath.write_text(json.dumps(skin,indent=2)+'\n')
    path=ROOT/'data/config/ccc_hero_upgrades.json';manifest=json.loads(path.read_text());entry=next(d for d in manifest if d['hullId']=='lh_needle_ii')
    entry.update(size=list(SIZE),geometryHullId=FRAME,hardwareOffset=list(OFFSET),hullClassName='Spatial Aurora')
    entry['assets']['custom']['sourceSHA256']=hashlib.sha256(source.read_bytes()).hexdigest()
    entry['assets']['custom']['spriteSHA256']=hashlib.sha256(sprite.read_bytes()).hexdigest()
    path.write_text(json.dumps(manifest,indent=2)+'\n')
    print(f'Prepared expanded Needle II: {SIZE}, center {hull["center"]}, {len(world)} collision vertices')

if __name__=='__main__':prepare()
