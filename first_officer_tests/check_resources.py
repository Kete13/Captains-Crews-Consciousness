"""Check resource references against a specific installed Starsector core."""
import csv,json,re,sys
from pathlib import Path
root=Path(__file__).resolve().parents[1]
core=Path(sys.argv[1])
checked=set()
def require(relative):
    assert (root/relative).is_file() or (core/relative).is_file(), 'Missing required resource: '+relative
    checked.add(relative)
for sheet in (root/'data').rglob('*.csv'):
    with sheet.open(encoding='utf-8-sig',newline='') as f:
        for row in csv.DictReader(f):
            for value in row.values():
                if value and value.startswith('graphics/'):
                    require(value)
for source in (root/'src').rglob('*.java'):
    text=source.read_text()
    for resource in re.findall(r'"((?:graphics|data)/[^"\r\n]+\.(?:png|jpg|json))"',text):
        require(resource)
    for skill in re.findall(r'getSkillSpec\("([^"\r\n]+)"\)',text):
        sheet=core/'data/characters/skills/skill_data.csv'
        with sheet.open(encoding='utf-8-sig',errors='replace',newline='') as f:
            matches=[r for r in csv.DictReader(f) if r['id']==skill]
        assert len(matches)==1, 'Missing/ambiguous skill '+skill
        require(matches[0]['icon'])
info=json.loads((root/'mod_info.json').read_text())
for jar in info['jars']:
    assert (root/jar).is_file(), 'Missing mod jar '+jar
assert not (core/'graphics/hullmods/auxiliary_thrusters.png').exists(), 'Update the regression fixture: upstream filename changed'
print('PASS: '+str(len(checked))+' mandatory resources and all mod jars exist; group art is optional')
