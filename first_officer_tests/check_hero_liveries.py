from pathlib import Path
from PIL import Image, ImageDraw
import csv,json,re,numpy as np
r=Path(__file__).resolve().parents[1]
report=json.loads((r/'documentation/Hero_Default_Validation.json').read_text());assert len(report)==47
rows=[row for row in csv.DictReader((r/'data/config/paintjobs/magic_paintjobs.csv').open()) if row['id'].startswith('ccc_legacy_')];assert len(rows)==47
assert len({x['id'] for x in rows})==47
assert len({x['hullId'] for x in report})==47
source=(r/'src/legendaryhulls/HeroCampaign.java').read_text()
def arr(name):return re.findall(r'"([^"]+)"',re.search(r'String\[\] '+name+r'=\{(.*?)\};',source,re.S).group(1))
assert {x['hullId'] for x in report}==set(arr('HERO'))
for hero,base,row in zip(arr('HERO'),arr('BASE'),rows):
 assert row['id']=='ccc_legacy_'+hero and row['hullIds']==base
 assert row['unlockedAutomatically']=='false' and row['tags']==''
 assert row['spriteId']==f'graphics/ships/legendaryhulls/{hero}.png'
for item in report:
 hero=item['hullId'];skin=json.loads((r/f'data/hulls/skins/{hero}.skin').read_text())
 assert skin['incompatibleWithBaseHull'] and skin['spriteName']==f'graphics/ships/legendaryhulls/redesigns/{hero}.png'
 sprite=Image.open(r/skin['spriteName']).convert('RGBA');assert list(sprite.size)==item['size']
 alpha=np.array(sprite)[:,:,3];assert alpha.min()==0
 for kind in ['height','normal']:
  im=Image.open(r/f'graphics/ships/legendaryhulls/lighting/{hero}_{kind}.png');assert im.size==sprite.size
  assert np.array_equal(np.array(im)[:,:,3],alpha)
 normal=np.array(Image.open(r/f'graphics/ships/legendaryhulls/lighting/{hero}_normal.png'))[:,:,:3]/255*2-1
 norm=np.linalg.norm(normal,axis=2);assert np.all(np.abs(norm[alpha>32]-1)<.02)
lighting=[row for row in csv.DictReader((r/'data/lights/ccc_hero_texture_data.csv').open()) if row['id'] in set(arr('HERO'))];assert len(lighting)==47
for row in lighting:assert row['map']=='normal' and row['type']=='ship' and (r/row['path']).is_file()
assert 'HeroLiveries.syncUnlocks();' in (r/'src/legendaryhulls/LegendRecruitment.java').read_text()
assert 'HeroLiveries.onGameLoad();' in (r/'src/legendaryhulls/HeroPlugin.java').read_text()
assert 'HeroLiveries.loadLighting();' in (r/'src/legendaryhulls/HeroPlugin.java').read_text()
print('PASS: 47 default sprites + matching height/normal alpha and normalized vectors; 47 locked base-hull rewards; lifecycle hooks')

# Engine-inferred phase companions are not explicit spriteName references.
import runpy
runpy.run_path(str(r/'first_officer_tests/check_phase_glows.py'),run_name='__main__')

# Fixed hardware restoration must remain intact after final PNG serialization.
regions=json.loads((r/'documentation/Hero_Fixed_Regions.json').read_text())
for hero,region in regions.items():
 original=Image.open(r/f'graphics/ships/legendaryhulls/{hero}.png').convert('RGBA')
 prepared=Image.open(r/f'graphics/ships/legendaryhulls/redesigns/{hero}.png').convert('RGBA')
 mask=Image.new('L',original.size);draw=ImageDraw.Draw(mask)
 for x,y,radius in region['circles']:draw.ellipse((x-radius,y-radius,x+radius,y+radius),fill=255)
 for box in region['rects']:draw.rectangle(box,fill=255)
 a=np.array(original);b=np.array(prepared);visible=(np.array(mask)>0)&(a[:,:,3]>=8)
 assert np.array_equal(a[visible],b[visible]),f'Original hardware changed: {hero}'
print(f'PASS: {len(regions)} prepared hulls retain selected original hardware pixels')

runpy.run_path(str(r/'first_officer_tests/check_hero_runtime_jar.py'),run_name='__main__')

