"""Verify approved proportional pixels, private hull data and fitting compatibility."""
from pathlib import Path
import csv,json,sys,hashlib
import numpy as np
from PIL import Image
from scipy.ndimage import distance_transform_edt
r=Path(__file__).resolve().parents[1];sys.path.insert(0,str(r/'tools'))
from prepare_proportional_upgrades import proportional_sprite
manifest=json.loads((r/'data/config/ccc_hero_upgrades.json').read_text())
vanilla=json.loads((r/'tools/upgrade_inputs/vanilla_upgrade_hulls.json').read_text())['hulls']
stats=list(csv.DictReader((r/'data/hulls/ship_data.csv').open()))
assert len({x['id'] for x in stats})==len(stats)
approved_hashes=json.loads((r/'documentation/Approved_Proportional_Sprites.json').read_text())
count=0
for d in manifest:
 if d['hullId']=='lh_needle_ii':continue
 asset=d['assets']['custom'];base=Image.open(r/f"tools/upgrade_inputs/base/{d['baseHull']}.png").convert('RGBA')
 sprite=Image.open(r/asset['sprite']).convert('RGBA')
 assert hashlib.sha256((r/asset['sprite']).read_bytes()).hexdigest()==approved_hashes[d['hullId']],f'Approved artwork changed: {d["hullId"]}'
 # A stock-pixel compositing regression must fail this independent sensitivity check.
 corrupt=np.array(base);corrupt[:,:,:3]=np.random.default_rng(141).integers(0,256,corrupt[:,:,:3].shape,dtype='uint8')
 assert np.array_equal(np.array(proportional_sprite(r/asset['source'],Image.fromarray(corrupt))),np.array(sprite))
 assert asset['fixedRegionPixels']==0 and d['artworkPreparation']=='proportional'
 hull=json.loads((r/f"data/hulls/{d['geometryHullId']}.ship").read_text());old=vanilla[d['baseHull']]['geometry']
 assert hull['hullId']==d['geometryHullId'] and (hull['width'],hull['height'])==sprite.size
 assert np.isfinite(hull['center']).all()
 assert len(hull['weaponSlots'])==len(old['weaponSlots']) and len(hull['engineSlots'])==len(old['engineSlots'])
 distance=distance_transform_edt(np.array(sprite)[:,:,3]<128)
 def pixel(loc):
  f,s=loc[:2];return hull['center'][0]-s,hull['height']-hull['center'][1]-f
 for slot,before in zip(hull['weaponSlots'],old['weaponSlots']):
  assert {k:v for k,v in slot.items() if k!='locations'}=={k:v for k,v in before.items() if k!='locations'},'Slot identity/type/arc/angle changed'
  assert len(slot['locations'])==len(before['locations']) and np.isfinite(slot['locations']).all()
  if slot['mount']=='HIDDEN':continue
  x,y=pixel(slot['locations']);assert 0<=round(x)<sprite.width and 0<=round(y)<sprite.height
  assert distance[round(y),round(x)]<=3,'Visible mount detached from artwork'
 for engine,before in zip(hull['engineSlots'],old['engineSlots']):
  assert {k:v for k,v in engine.items() if k!='location'}=={k:v for k,v in before.items() if k!='location'},'Engine count/style/angle changed'
  x,y=pixel(engine['location']);px=max(0,min(sprite.width-1,round(x)));py=max(0,min(sprite.height-1,round(y)))
  assert distance[py,px]+abs(px-x)+abs(py-y)<=12,'Engine nozzle detached from artwork'
 row=next(x for x in stats if x['id']==hull['hullId'])
 for key,value in vanilla[d['baseHull']]['stats'].items():
  if key not in ['name','id','tags','codex variant id']:assert row[key]==value,(d['hullId'],key)
 poly=np.array(hull['bounds']).reshape(-1,2);assert len(poly)>=4 and np.isfinite(poly).all()
 assert np.linalg.norm(poly,axis=1).max()<=hull['collisionRadius']
 def cross(a,b,c):return (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
 for i in range(len(poly)):
  a,b=poly[i],poly[(i+1)%len(poly)]
  for j in range(i+2,len(poly)):
   if i==0 and j==len(poly)-1:continue
   c,e=poly[j],poly[(j+1)%len(poly)]
   assert not(cross(a,b,c)*cross(a,b,e)<-1e-8 and cross(c,e,a)*cross(c,e,b)<-1e-8),'Collision boundary crosses itself'
 if d['baseHull'] in ['doom','harbinger']:
  for n in [1,2]:
   glow=Image.open(r/asset['sprite'].replace('.png',f'_glow{n}.png'))
   assert glow.size==sprite.size and np.array_equal(np.array(glow)[:,:,3],np.array(sprite)[:,:,3])
 count+=1
assert count==35
print('PASS: all 35 approved sprites pixel-identical; no stock RGB; slot IDs/types/arcs, engine definitions and stock stats retained; fitted mounts/nozzles on artwork; collision polygons and custom phase layers valid')
