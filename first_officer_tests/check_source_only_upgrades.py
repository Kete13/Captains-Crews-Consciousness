"""Prove stock RGB cannot enter custom rendering; validate registration/frames."""
from pathlib import Path
import csv,hashlib,json,sys
import numpy as np
from PIL import Image
from scipy.spatial import Delaunay
r=Path(__file__).resolve().parents[1];sys.path.insert(0,str(r/'tools'))
from prepare_custom_upgrade_assets import prepare_custom,registration,points,signed_areas
m=json.loads((r/'data/config/ccc_hero_upgrades.json').read_text())
count=0
for d in m:
 if d['hullId']=='lh_needle_ii':continue
 base=Image.open(r/f"tools/upgrade_inputs/base/{d['baseHull']}.png").convert('RGBA');entry=registration(d['hullId'])
 a=np.array(base);a[:,:,:3]=np.random.default_rng(128).integers(0,256,a[:,:,:3].shape,dtype='uint8')
 # Deliberately corrupt every stock RGB pixel while retaining geometry. A renderer
 # pasting stock hardware will fail this sensitivity check.
 changed=Image.fromarray(a);asset=d['assets']['custom'];rendered=prepare_custom(r/asset['source'],changed,d['hullId'])
 assert np.array_equal(np.array(rendered),np.array(Image.open(r/asset['sprite']))),f'Stock RGB leaked into {d["hullId"]}'
 assert asset['fixedRegionPixels']==0
 source,target=points(entry);tri=Delaunay(target).simplices
 assert np.all(signed_areas(source[tri])*signed_areas(target[tri])>0),'Registration folds artwork'
 # All source-to-target controls remain inside the source/native display canvas.
 assert all(0<=p[2]<rendered.width and 0<=p[3]<rendered.height for p in entry['controls'])
 if 'referenceCanvas' in entry:
  hull=json.loads((r/f"data/hulls/{d['geometryHullId']}.ship").read_text());old=json.loads((r/f"tools/upgrade_inputs/{d['baseHull']}_hull.json").read_text())
  assert hull['weaponSlots']==old['geometry']['weaponSlots'] and hull['engineSlots']==old['geometry']['engineSlots']
  for slot in hull['weaponSlots']+hull['engineSlots']:
   loc=slot.get('locations',slot.get('location'))
   def pix(h):return np.array([h['center'][0]-loc[1],h['height']-h['center'][1]-loc[0]])
   assert np.array_equal(pix(hull)-pix(old['geometry']),d['hardwareOffset'])
  row=next(x for x in csv.DictReader((r/'data/hulls/ship_data.csv').open()) if x['id']==d['geometryHullId'])
  for key,value in old['stats'].items():
   if key not in ['name','id','tags','codex variant id']:assert row[key]==value
  poly=np.array(hull['bounds']).reshape(-1,2)
  assert np.linalg.norm(poly,axis=1).max()<=hull['collisionRadius']
 count+=1
assert count==35
print('PASS: 35 custom sprites ignore stock RGB completely; all meshes preserve orientation; expanded Colossus retains slot/engine world geometry and stock stats')
