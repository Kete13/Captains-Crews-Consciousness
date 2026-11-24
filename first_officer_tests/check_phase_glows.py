"""Catch implicit phase-glow dependencies when a skin's sprite directory changes."""
from pathlib import Path
from PIL import Image
import json
r=Path(__file__).resolve().parents[1]
phase_hulls=('lh_last_laugh','lh_dead_reckoning','lh_last_witness')
checked=0
for hull in phase_hulls:
    skin=json.loads((r/f'data/hulls/skins/{hull}.skin').read_text())
    sprite=r/skin['spriteName']
    size=Image.open(sprite).size
    for frame in (1,2):
        companion=sprite.with_name(sprite.stem+f'_glow{frame}.png')
        assert companion.is_file(),f'Missing implicit phase resource: {companion.relative_to(r)}'
        with Image.open(companion) as im:
            im.verify()
        with Image.open(companion) as im:
            assert im.size==size,f'Phase glow canvas differs from ship: {companion}'
            assert im.mode=='RGBA',f'Phase glow requires alpha: {companion}'
        checked+=1
# Also discover additional existing companions, so future redesigns cannot silently drop one.
for skin_path in (r/'data/hulls/skins').glob('*.skin'):
    skin=json.loads(skin_path.read_text())
    sprite_name=skin.get('spriteName','')
    if '/redesigns/' not in sprite_name:continue
    sprite=r/sprite_name
    for source in (r/'graphics/ships/legendaryhulls').glob(skin_path.stem+'_glow[12].png'):
        companion=sprite.with_name(source.name)
        assert companion.is_file(),f'Missing companion of {skin_path.name}: {companion}'
        assert companion.read_bytes()==source.read_bytes(),f'Existing phase effect was changed: {companion}'
print(f'PASS: {checked} implicit phase resources exist, decode, and match ship canvas; existing effects preserved')
