"""Validate all upgrade registrations, native artwork and recovery aliases."""
from pathlib import Path
from PIL import Image, ImageDraw
import csv, hashlib, json, re, struct, zipfile
import numpy as np

root=Path(__file__).resolve().parents[1]
manifest=json.loads((root/'data/config/ccc_hero_upgrades.json').read_text())
regions=json.loads((root/'documentation/Upgrade_Hardware_Regions.json').read_text())
originals=json.loads((root/'documentation/Upgrade_Original_Skins.json').read_text())
assert len(manifest)==36 and len({d['hullId'] for d in manifest})==36
assert len({(d['captainIndex'],d['stage']) for d in manifest})==36
paintjobs=list(csv.DictReader((root/'data/config/paintjobs/magic_paintjobs.csv').open()))
assert len(paintjobs)==83 and len({r['id'] for r in paintjobs})==83
assert len([r for r in paintjobs if r['id'].startswith('ccc_legacy_')])==47
lights=list(csv.DictReader((root/'data/lights/ccc_hero_texture_data.csv').open()))
assert len(lights)==83 and len({r['id'] for r in lights})==83
descriptions=list(csv.DictReader((root/'data/strings/descriptions.csv').open()))
phase_count=0
for d in manifest:
    ident=d['hullId'];base=Image.open(root/f"tools/upgrade_inputs/base/{d['baseHull']}.png").convert('RGBA')
    skin=json.loads((root/f'data/hulls/skins/{ident}.skin').read_text())
    assert skin['baseHullId']==d.get('geometryHullId',d['baseHull']) and skin['skinHullId']==ident
    assert d['shipName']==d['originalName']+(' II' if d['stage']==2 else ' III')
    original=originals[d['originalHeroId']]
    base_name=original['baseHullId'].replace('_',' ').title()
    assert original['hullName'].endswith(base_name)
    assert skin['hullName']==d['hullClassName']==original['hullName'][:-len(base_name)]+d['baseHull'].title()
    assert skin['incompatibleWithBaseHull'] and skin['tags']==['lh_hero','lh_upgrade','no_bp_drop']
    old=originals[d['originalHeroId']]
    assert skin['builtInMods']==old['builtInMods']
    signature_systems={'lh_afterimage':'displacer','lh_needle':'phaseteleporter','lh_jackdaw':'displacer'}
    assert skin.get('systemId')==signature_systems.get(d['originalHeroId'],old.get('systemId'))
    assert not (root/f'data/hulls/{ident}.ship').exists(), 'Inherit stock slots/engines/geometry'
    variant=json.loads((root/f"data/variants/{d['variantId']}.variant").read_text())
    assert variant['hullId']==ident and variant['variantId']==d['variantId']
    assert 'always_recoverable' in variant['tags'] and not variant['goalVariant']
    assert sum(r['id']==ident and r['type']=='SHIP' for r in descriptions)==1
    mask=Image.new('L',base.size);draw=ImageDraw.Draw(mask);region=regions[d['baseHull']]
    for x,y,r in region['circles']:draw.ellipse((x-r,y-r,x+r,y+r),fill=255)
    for rect in region['rects']:draw.rectangle(rect,fill=255)
    for x1,y1,x2,y2 in region['rects']:
        if y2>=base.height*.72:draw.rectangle((x1,y1,x2,base.height-1),fill=255)
    selected=np.array(mask)>0;stock=np.array(base)
    for kind,asset in d['assets'].items():
        source=root/asset['source'];path=root/asset['sprite'];sprite=Image.open(path)
        expected_size=base.size if kind=='paintjob' else tuple(d['size'])
        assert sprite.mode=='RGBA' and sprite.size==expected_size
        assert hashlib.sha256(source.read_bytes()).hexdigest()==asset['sourceSHA256']
        assert hashlib.sha256(path.read_bytes()).hexdigest()==asset['spriteSHA256']
        a=np.array(sprite)
        offset=d.get('hardwareOffset',[0,0]) if kind=='custom' else [0,0]
        hardware=a[offset[1]:offset[1]+base.height,offset[0]:offset[0]+base.width]
        if kind=='paintjob' or ident=='lh_needle_ii':
            assert np.array_equal(hardware[selected],stock[selected]),f'Hardware: {ident}/{kind}'
        else:
            assert asset['fixedRegionPixels']==0,f'Stock patches forbidden: {ident}'
        if kind=='paintjob':assert np.array_equal(a[:,:,3],stock[:,:,3]),f'Stock silhouette: {ident}'
        if d['baseHull'] in ['doom','harbinger']:
            for frame in [1,2]:
                companion=path.with_name(path.stem+f'_glow{frame}.png')
                assert Image.open(companion).size==expected_size;phase_count+=1
    row=next(r for r in paintjobs if r['id']=='ccc_upgrade_'+ident)
    assert row['hullIds']==d['baseHull'] and row['spriteId']==d['assets']['paintjob']['sprite']
    assert row['unlockedAutomatically']=='false'
    assert skin['spriteName']==d['assets']['custom']['sprite']
    custom=np.array(Image.open(root/skin['spriteName']))
    for kind in ['height','normal']:
        im=np.array(Image.open(root/f'graphics/ships/legendaryhulls/lighting/upgrades/{ident}_{kind}.png'))
        assert im.shape==custom.shape and np.array_equal(im[:,:,3],custom[:,:,3])
        if kind=='normal':
            norms=np.linalg.norm(im[:,:,:3]/255*2-1,axis=2)
            assert np.all(abs(norms[custom[:,:,3]>32]-1)<.02)
    light=next(r for r in lights if r['id']==ident)
    assert light['map']=='normal' and (root/light['path']).is_file()
assert phase_count==12
campaign=(root/'src/legendaryhulls/HeroCampaign.java').read_text()
assert 'int upgrade = HeroUpgradeHulls.heroIndex(hull);' in campaign
heroes=re.findall(r'"([^"]+)"',re.search(r'String\[\] HERO=\{(.*?)\};',campaign,re.S).group(1))
assert len(heroes)==47
with zipfile.ZipFile(root/'jars/HeroHulls.jar') as jar:
    for entry in ['legendaryhulls/HeroCampaign.class','legendaryhulls/HeroUpgradeHulls.class']:
        data=jar.read(entry);assert struct.unpack('>H',data[6:8])[0]==52
        assert b'HeroUpgradeHulls' in data
        assert b'java/lang/reflect/' not in data
    assert not any('UpgradeJarPatch' in name or 'CheckUpgradeRuntime' in name for name in jar.namelist())
print('PASS: 36 named hulls + 36 stock paintjobs; registered native/expanded canvases, stock livery alpha, source-only custom artwork; approved Needle/stock-paint hardware; 36 lighting pairs; 12 phase companions; Java 8 alias registry.')
