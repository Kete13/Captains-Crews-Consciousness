"""Keep the mission's finite plan table aligned with the approved hull manifest."""
from pathlib import Path
import json, re
root=Path(__file__).resolve().parents[1]
manifest=json.loads((root/'data/config/ccc_hero_upgrades.json').read_text())
source=(root/'src/legendaryhulls/HeroUpgradePlans.java').read_text()
plans=[json.loads('['+match+']') for match in re.findall(r'new Plan\(([^\n]+)\)',source)]
expected=[[d[k] for k in ['captainIndex','stage','baseHull','hullId','variantId','shipName']] for d in manifest]
assert plans==expected and len(plans)==36
for plan in plans:
    assert (root/f'data/hulls/skins/{plan[3]}.skin').is_file()
    assert (root/f'data/variants/{plan[4]}.variant').is_file()
print('PASS: all 36 mission stages match registered donor hulls, custom hulls, variants and II/III names.')
