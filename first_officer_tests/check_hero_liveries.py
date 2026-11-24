from pathlib import Path
from PIL import Image
import csv,json,re,numpy as np
r=Path(__file__).resolve().parents[1]
report=json.loads((r/'documentation/Hero_Default_Validation.json').read_text());assert len(report)==39
rows=list(csv.DictReader((r/'data/config/paintjobs/magic_paintjobs.csv').open()));assert len(rows)==47
assert len({x['id'] for x in rows})==47
source=(r/'src/legendaryhulls/HeroCampaign.java').read_text()
def arr(name):return re.findall(r'"([^"]+)"',re.search(r'String\[\] '+name+r'=\{(.*?)\};',source,re.S).group(1))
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
lighting=list(csv.DictReader((r/'data/lights/ccc_hero_texture_data.csv').open()));assert len(lighting)==39
for row in lighting:assert row['map']=='normal' and row['type']=='ship' and (r/row['path']).is_file()
assert 'HeroLiveries.syncUnlocks();' in (r/'src/legendaryhulls/LegendRecruitment.java').read_text()
assert 'HeroLiveries.onGameLoad();' in (r/'src/legendaryhulls/HeroPlugin.java').read_text()
assert 'HeroLiveries.loadLighting();' in (r/'src/legendaryhulls/HeroPlugin.java').read_text()
print('PASS: 39 default sprites + matching height/normal alpha and normalized vectors; 47 locked base-hull rewards; lifecycle hooks')

# Engine-inferred phase companions are not explicit spriteName references.
import runpy
runpy.run_path(str(r/'first_officer_tests/check_phase_glows.py'),run_name='__main__')
