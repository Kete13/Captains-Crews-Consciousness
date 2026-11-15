"""Check every registered standalone mission in a directory or release ZIP."""
import csv
import io
import json
from pathlib import Path
import sys
import zipfile

def check(root):
    root = Path(root)
    if root.is_file():
        with zipfile.ZipFile(root) as archive:
            files = {n.removeprefix('HeroHulls/'): archive.read(n)
                     for n in archive.namelist() if not n.endswith('/')}
    else:
        files = {p.relative_to(root).as_posix(): p.read_bytes()
                 for p in root.rglob('*') if p.is_file()}
    classes = set()
    for name, data in files.items():
        if name.startswith('jars/') and name.endswith('.jar'):
            with zipfile.ZipFile(io.BytesIO(data)) as jar:
                classes.update(jar.namelist())
    ids = [row['mission'] for row in csv.DictReader(
        io.StringIO(files['data/missions/mission_list.csv'].decode('utf-8-sig')))]
    assert len(ids) == len(set(ids)), 'Duplicate mission IDs'
    for mission in ids:
        prefix = 'data/missions/' + mission + '/'
        for name in ('descriptor.json', 'mission_text.txt'):
            assert files.get(prefix + name, b'').strip(), 'Missing/empty: ' + prefix + name
        descriptor = json.loads(files[prefix + 'descriptor.json'])
        icon = descriptor.get('icon', 'icon.jpg')
        icon_path = icon if icon.startswith('graphics/') else prefix + icon
        assert files.get(icon_path), 'Missing icon: ' + icon_path
        assert prefix + 'MissionDefinition.class' in classes, 'Missing compiled mission: ' + mission
    return {'missions_checked': len(ids), 'briefings': 'passed',
            'descriptors': 'passed', 'icons': 'passed', 'compiled_definitions': 'passed'}

if __name__ == '__main__':
    print(json.dumps(check(sys.argv[1]), indent=2))
