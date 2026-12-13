"""Fit the approved group ship art (assets/*) to the vanilla hulls and emit game data.

For every entry in tools/group_ship_inputs/ships.json it builds, the same way as prepare_ninth_throne.py:
  * a custom hull: art resized by opaque area onto a new canvas, a .ship frame with every weapon, engine and
    bay remapped from the vanilla hull through bounding-box correspondences, a .skin and a variant;
  * a MagicLib paintjob: the standard-hull livery art fitted uniformly to the native hull's bounds, native alpha kept.
Slot positions are automatic (bbox correspondences, no hand measurement); review sheets in reviews/group_ships show
every mount and engine over the art so a person can spot a misfit. Run: python3 tools/prepare_group_ships.py [--out DIR]
"""
from pathlib import Path
import argparse, copy, csv, json, sys
import numpy as np
from PIL import Image
sys.path.insert(0, str(Path(__file__).resolve().parent))
import prepare_ninth_throne as nt

ROOT = Path(__file__).resolve().parents[1]
INPUT = ROOT / 'tools/group_ship_inputs'
SHIPS = ROOT / 'tools/upgrade_inputs/ships'
BASES = ROOT / 'tools/upgrade_inputs/base'

def load_stats(base):
    """Vanilla ship_data row for a hull: the full vanilla csv if supplied, else the older donor extracts."""
    full = ROOT / 'tools/upgrade_inputs/vanilla_ship_data.csv'
    if full.exists():
        with full.open(newline='', encoding='utf-8-sig') as f:
            for row in csv.DictReader(f):
                if row.get('id') == base: return row
    for name in ('tools/ninth_throne_inputs/donors.json', 'tools/upgrade_inputs/vanilla_upgrade_hulls.json'):
        d = json.loads((ROOT / name).read_text())['hulls']
        if base in d:
            return dict(d[base]['stats']) if 'stats' in d[base] else dict(d[base])
    return None

def box_controls(donor, base_img, master):
    """Nine bbox correspondences (corners, edge midpoints, centre): native pixels -> art pixels."""
    nb, ab = np.array(nt.bbox(base_img), float), np.array(nt.bbox(master), float)
    pairs = []
    for fx in (0, .5, 1):
        for fy in (0, .5, 1):
            pairs.append([(nb[:2] + np.array([fx, fy]) * (nb[2:] - nb[:2])).tolist(), (ab[:2] + np.array([fx, fy]) * (ab[2:] - ab[:2])).tolist()])
    return pairs

def _aspect(img):
    b = nt.bbox(img)
    return (b[2] - b[0]) / (b[3] - b[1])

def build(entry, out, stats_missing):
    base = entry['baseHull']
    donor = json.loads((SHIPS / (base + '.ship')).read_text())
    base_img = Image.open(BASES / (base + '.png')).convert('RGBA')
    master = Image.open(ROOT / entry['customSource']).convert('RGBA')
    controls = box_controls(donor, base_img, master)
    convert = nt.interpolator(np.array([c[0] for c in controls]), np.array([c[1] for c in controls]))
    engines = [convert(nt.pixel(donor, e['location']))[0].tolist() for e in donor['engineSlots']]
    e = dict(entry, controls=controls, enginePixels=engines)
    image, scaled, scale = nt.custom_sprite(master, base_img, entry.get('areaFilteredCustom', True))
    hull, adjustments = nt.frame(e, donor, base_img, image, scaled)
    # Hand-placed mounts (art pixels) where the custom silhouette moves the hardware away from the automatic fit.
    for slot in hull['weaponSlots']:
        if slot['id'] in entry.get('mountOverrides', {}):
            point = nt.np.array([entry['mountOverrides'][slot['id']]], dtype=float)
            slot['locations'] = nt.np.round(nt.world(image, hull['center'], scaled(point)), 3).ravel().tolist()
    sprite_dir = Path('graphics/ships/legendaryhulls/groups')
    for sub in (sprite_dir, Path('data/hulls/skins'), Path('data/variants')): (out / sub).mkdir(parents=True, exist_ok=True)
    image.save(out / sprite_dir / (entry['hullId'] + '.png'))
    nt.dump(out / 'data/hulls' / (entry['frameId'] + '.ship'), hull)
    nt.dump(out / 'data/hulls/skins' / (entry['hullId'] + '.skin'), dict(
        baseHullId=entry['frameId'], skinHullId=entry['hullId'], hullName=entry['hullName'], descriptionId=entry['hullId'],
        spriteName=hull['spriteName'], tech='Unique', incompatibleWithBaseHull=True, tags=['no_bp_drop', 'no_drop', 'ccc_group_ship']))
    nt.dump(out / 'data/variants' / (entry['hullId'] + '_Hull.variant'), dict(
        variantId=entry['hullId'] + '_Hull', hullId=entry['hullId'], displayName='Hull', fluxCapacitors=0, fluxVents=0,
        goalVariant=False, hullMods=[], permaMods=[], sMods=[], weaponGroups=[], tags=['always_recoverable']))
    for i, point in enumerate(entry.get('engineOverrides', [])):
        if point: hull['engineSlots'][i]['location'] = nt.np.round(nt.world(image, hull['center'], scaled(nt.np.array([point], dtype=float))), 3).ravel().tolist()
    # Rule: engines are left/right symmetrical about the hull axis (centre line, y == 0 in ship coordinates).
    eng = hull['engineSlots']
    for i, a in enumerate(eng):
        for j, b in enumerate(eng):
            if i < j and abs(a['location'][0] - b['location'][0]) < 0.5 and abs(a['location'][1] + b['location'][1]) < 0.5:
                pass
            elif i < j and abs(a['location'][1] + b['location'][1]) < 2.5 and abs(a['location'][0] - b['location'][0]) < 2.5:
                print('WARNING: %s engines %d/%d are not symmetrical (%s vs %s)' % (entry['hullId'], i, j, a['location'], b['location']))
    nt.dump(out / 'data/hulls' / (entry['frameId'] + '.ship'), hull)
    stats = load_stats(base)
    row = None
    if stats is None: stats_missing.append(base)
    else:
        row = dict(stats); row.update(id=entry['frameId'], name=entry['hullName'], tags='no_bp_drop, no_drop')
    paint_master = Image.open(ROOT / entry['paintjobSource']).convert('RGBA')
    painted, hardware = nt.paintjob(dict(entry, nativeProportionalPaintjob=True), donor, base_img, master, paint_master)
    paint_path = sprite_dir / (entry['paintjobId'] + '.png'); painted.save(out / paint_path)
    paint = dict(id=entry['paintjobId'], hullIds=base, name=entry['paintjobName'], paintjobFamily='', spriteId=str(paint_path),
                 unlockedAutomatically='false', tags='', unlockConditions=entry['unlock'], description=entry['paintjobDescription'])
    old = nt.ROOT; nt.ROOT = out
    try: nt.review(dict(entry, key=entry['hullId']), image, hull, painted, donor, hardware)
    finally: nt.ROOT = old
    return row, paint, dict(key=entry['hullId'], baseHull=base, scale=float(scale), size=list(image.size),
                            aspectArt=round(float(_aspect(master)), 3),
                            aspectNative=round(float(_aspect(base_img)), 3),
                            mountAdjustments=len(adjustments))

def main():
    ap = argparse.ArgumentParser(); ap.add_argument('--out', default=str(ROOT)); ap.add_argument('--only', default='')
    args = ap.parse_args(); out = Path(args.out)
    entries = json.loads((INPUT / 'ships.json').read_text())
    if args.only: entries = [e for e in entries if e['hullId'].startswith(args.only)]
    stats_missing, rows, paints, report = [], [], [], []
    for e in entries:
        row, paint, rep = build(e, out, stats_missing)
        if row: rows.append(row)
        paints.append(paint); report.append(rep); print(rep)
    nt.dump(out / 'data/config/ccc_group_ships.json', report)
    if rows: nt.append_csv(out / 'data/hulls/ship_data.csv', rows, 'ccc_grp_') if (out / 'data/hulls/ship_data.csv').exists() else None
    nt.append_csv(out / 'data/config/paintjobs/magic_paintjobs.csv', paints, 'ccc_team_') if (out / 'data/config/paintjobs/magic_paintjobs.csv').exists() else None
    if stats_missing: print('NO STATS for hulls (need vanilla ship_data.csv):', sorted(set(stats_missing)))

if __name__ == '__main__': main()
