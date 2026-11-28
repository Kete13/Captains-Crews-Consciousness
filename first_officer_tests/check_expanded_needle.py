"""Check expanded geometry, world-space mount invariance and stock frame stats."""
from pathlib import Path
import csv,json,math
import numpy as np
from PIL import Image
from scipy.ndimage import distance_transform_edt
r=Path(__file__).resolve().parents[1]
source=json.loads((r/'tools/upgrade_inputs/aurora_hull.json').read_text())
old=source['geometry'];new=json.loads((r/'data/hulls/ccc_needle_ii_frame.ship').read_text())
manifest=json.loads((r/'data/config/ccc_hero_upgrades.json').read_text());d=next(x for x in manifest if x['hullId']=='lh_needle_ii')
assert new['weaponSlots']==old['weaponSlots'],'Slot IDs, world positions, sizes, types, arcs and angles must stay identical'
assert new['engineSlots']==old['engineSlots'],'Engine world locations, angles, widths and styles must stay identical'
assert new['shieldCenter']==old['shieldCenter'] and new['shieldRadius']>=old['shieldRadius']
assert new['width']==160 and new['height']==336 and new['center']==[86,127]
assert d['geometryHullId']==new['hullId']=='ccc_needle_ii_frame'
assert d['baseHull']=='aurora' and d['hullId']=='lh_needle_ii'
def pixel(h,loc):return [h['center'][0]-loc[1],h['height']-h['center'][1]-loc[0]]
for slot in old['weaponSlots']+old['engineSlots']:
 loc=slot.get('locations',slot.get('location'))
 assert np.allclose(np.array(pixel(new,loc))-pixel(old,loc),[16,52])
rows=list(csv.DictReader((r/'data/hulls/ship_data.csv').open()));row=next(x for x in rows if x['id']==new['hullId'])
for key,value in source['stats'].items():
 if key not in ['name','id','tags','codex variant id']:assert row[key]==value,f'Stock stat changed: {key}'
assert row['name']=='Spatial Aurora' and 'no_bp_drop' in row['tags']
image=np.array(Image.open(r/new['spriteName']))
assert tuple(image.shape[:2])==(336,160) and np.any(image[:52,:,3]>32),'Full prow must extend beyond former canvas'
assert np.all(image[332:,35:126,3]==0),'Stern exhaust corridor must remain transparent'
world=np.array(new['bounds']).reshape(-1,2);assert 4<=len(world)<=160 and np.isfinite(world).all()
assert max(world[:,0])>max(np.array(old['bounds']).reshape(-1,2)[:,0])+30,'Collision boundary must include extended prow'
assert np.linalg.norm(world,axis=1).max()<=new['collisionRadius']
assert np.linalg.norm(world-np.array(new['shieldCenter']),axis=1).max()<=new['shieldRadius']
# Collision vertices follow the new alpha silhouette rather than old Aurora bounds.
distance=distance_transform_edt(image[:,:,3]<=32)
for pt in world:
 x,y=pixel(new,pt);assert 0<=x<160 and 0<=y<336
 assert distance[int(round(y)),int(round(x))]<=2.5
# A self-crossing polygon is unsafe for campaign/combat collision routines.
def cross(a,b,c):return (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
for i in range(len(world)):
 a,b=world[i],world[(i+1)%len(world)]
 for j in range(i+2,len(world)):
  if i==0 and j==len(world)-1:continue
  c,e=world[j],world[(j+1)%len(world)]
  assert not (cross(a,b,c)*cross(a,b,e)<-1e-8 and cross(c,e,a)*cross(c,e,b)<-1e-8),'Collision polygon crosses itself'
assert len({x['hullId'] for x in manifest})==36
for x in manifest:
 skin=json.loads((r/f"data/hulls/skins/{x['hullId']}.skin").read_text())
 assert skin['hullName']==x['hullClassName'] and not skin['hullName'].endswith((' II',' III'))
 assert x['shipName'].endswith((' II',' III'))
print('PASS: expanded silhouette/collision bounds; 14 weapon slots and 15 engines unchanged in world space; all frame stats preserved; 36 descriptor-based class names')
