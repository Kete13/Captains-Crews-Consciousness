"""Fit the approved group ship art (assets/*) to the vanilla hulls and emit game data.

For every entry in tools/group_ship_inputs/ships.json it builds, the same way as prepare_ninth_throne.py:
  * a custom hull: art resized by opaque area onto a new canvas, a .ship frame with every weapon, engine and
    bay remapped from the vanilla hull through bounding-box correspondences, a .skin and a variant;
  * a MagicLib paintjob: the standard-hull livery art fitted uniformly to the native hull's bounds, native alpha kept.
Slot positions are automatic (bbox correspondences, no hand measurement); review sheets in reviews/group_ships show
every mount and engine over the art so a person can spot a misfit. Run: python3 tools/prepare_group_ships.py [--out DIR]
"""
import math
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

PHASE_HULLS = {'shade', 'harbinger', 'afflictor', 'doom', 'tempest'}


def phase_glows(path):
    """Starsector loads <sprite>_glow1/2.png beside the sprite of every phase hull (and of each paintjob sprite), so they must exist."""
    rgba = np.array(Image.open(path).convert('RGBA')); lum = rgba[:, :, :3].astype(float).mean(2) / 255
    for frame, strength in ((1, .65), (2, 1.)):
        glow = rgba.copy(); glow[:, :, :3] = np.uint8(np.clip(lum[:, :, None] ** 1.5 * np.array([170, 130, 255]) * strength, 0, 255))
        Image.fromarray(glow).save(path.with_name(path.stem + '_glow%d.png' % frame))


def team_paintjobs(entry, out, sprite_dir, base_img, donor, master, custom_image, scaled_box=None):
    """Team versions are MagicLib paintjobs: one for the standard hull, one for the captain's custom hull."""
    group = entry['group']; who = entry['hullName']
    # standard hull: same native-proportional fit as the individual livery
    team_std = Image.open(ROOT / entry['teamPaintjobSource']).convert('RGBA')
    painted, _ = nt.paintjob(dict(entry, nativeProportionalPaintjob=True), donor, base_img, master, team_std)
    p1 = sprite_dir / (entry['teamPaintjobId'] + '.png'); painted.save(out / p1)
    # custom hull: crop the team art with the individual art's own box so size and silhouette match exactly
    team_custom = Image.open(ROOT / entry['teamCustomSource']).convert('RGBA')
    box = nt.bbox(master); crop_i = master.crop(box); crop_t = team_custom.crop(box)
    scale = math.sqrt(np.count_nonzero(np.array(base_img)[:, :, 3] > 32) / np.count_nonzero(np.array(crop_i)[:, :, 3] > 32))
    size = tuple(max(1, round(n * scale)) for n in crop_i.size)
    resample = Image.Resampling.BOX if entry.get('areaFilteredCustom', True) else Image.Resampling.LANCZOS
    ti = crop_t.resize(size, resample); ii = crop_i.resize(size, resample)
    ti.putalpha(ii.getchannel('A'))
    canvas = Image.new('RGBA', custom_image.size); canvas.paste(ti, (6, 6))
    assert canvas.size == custom_image.size, (canvas.size, custom_image.size)
    p2 = sprite_dir / (entry['teamCustomPaintjobId'] + '.png'); canvas.save(out / p2)
    base = entry['baseHull']; name = entry['paintjobName'].split(' - ')[0]
    cond = 'Bring the captains of this group together.'
    return [dict(id=entry['teamPaintjobId'], hullIds=base, name=name + ' - Team Livery', paintjobFamily='', spriteId=str(p1),
                 unlockedAutomatically='false', tags='', unlockConditions=cond, description=name + ' in the group team colours. Cosmetic only.'),
            dict(id=entry['teamCustomPaintjobId'], hullIds=entry['hullId'], name=who + ' - Team Livery', paintjobFamily='', spriteId=str(p2),
                 unlockedAutomatically='false', tags='', unlockConditions=cond, description=who + ' in the group team colours. Cosmetic only.')]

def build(entry, out, stats_missing, textures, upgrades):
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
    hull['spriteName'] = str(Path('graphics/ships/legendaryhulls/groups') / (entry['hullId'] + '.png'))  # sprites live in groups/, not ninth_throne/
    # Hand-placed mounts (art pixels) where the custom silhouette moves the hardware away from the automatic fit.
    for slot in hull['weaponSlots']:
        if slot['id'] in entry.get('mountOverrides', {}):
            point = nt.np.array([entry['mountOverrides'][slot['id']]], dtype=float)
            slot['locations'] = nt.np.round(nt.world(image, hull['center'], scaled(point)), 3).ravel().tolist()
    sprite_dir = Path('graphics/ships/legendaryhulls/groups')
    for sub in (sprite_dir, Path('data/hulls/skins'), Path('data/variants')): (out / sub).mkdir(parents=True, exist_ok=True)
    image.save(out / sprite_dir / (entry['hullId'] + '.png'))
    light_dir = sprite_dir / 'lighting'; (out / light_dir).mkdir(parents=True, exist_ok=True)
    old_root, old_lights = nt.ROOT, nt.LIGHTS; nt.ROOT, nt.LIGHTS = out, light_dir
    try: nt.lights(image, entry['hullId'])
    finally: nt.ROOT, nt.LIGHTS = old_root, old_lights
    textures.extend(dict(id=i, type='ship', frame='', magnitude='1', map='normal', path=str(light_dir / (entry['hullId'] + '_normal.png')))
                    for i in (entry['frameId'], entry['hullId']))
    nt.dump(out / 'data/hulls' / (entry['frameId'] + '.ship'), hull)
    tags = ['no_sell', 'lh_hero'] + (['lh_upgrade'] if entry['stage'] > 1 else []) + ['no_bp_drop']
    nt.dump(out / 'data/hulls/skins' / (entry['hullId'] + '.skin'), dict(
        baseHullId=entry['frameId'], skinHullId=entry['hullId'], hullName=entry['hullClassName'], descriptionId=entry['hullId'],
        spriteName=hull['spriteName'], tech=entry.get('tech', 'The Quiet Hours'), baseValueMult=1.5, incompatibleWithBaseHull=True, tags=tags,
        builtInMods=[entry['heroMod'], 'lh_ship_of_legend']))
    nt.dump(out / 'data/variants' / (entry['variantId'] + '.variant'), dict(
        variantId=entry['variantId'], hullId=entry['hullId'], displayName='Standard' if entry['stage'] == 1 else 'Hull',
        fluxCapacitors=0, fluxVents=0, goalVariant=entry['stage'] == 1, hullMods=[], permaMods=[], sMods=[], weaponGroups=[],
        tags=['always_recoverable']))
    for i, point in enumerate(entry.get('engineOverrides', [])):
        if point: hull['engineSlots'][i]['location'] = nt.np.round(nt.world(image, hull['center'], scaled(nt.np.array([point], dtype=float))), 3).ravel().tolist()
    # Rule: engines are left/right symmetrical about the hull's centre line. Pair them and mirror about the pair's own mean.
    eng = hull['engineSlots']; seen = set()
    for i, a in enumerate(eng):
        for j, b in enumerate(eng):
            if i < j and i not in seen and j not in seen and abs(a['location'][0] - b['location'][0]) < 2.5 and abs(a['location'][1] + b['location'][1]) < 2.5 and a['location'][1] * b['location'][1] < 0:
                half = (abs(a['location'][1]) + abs(b['location'][1])) / 2; x = round((a['location'][0] + b['location'][0]) / 2, 3)
                a['location'] = [x, round(half if a['location'][1] > 0 else -half, 3)]; b['location'] = [x, round(half if b['location'][1] > 0 else -half, 3)]
                seen.update((i, j))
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
    teams = team_paintjobs(entry, out, sprite_dir, base_img, donor, master, image, scaled_box=None)
    if entry['baseHull'] in PHASE_HULLS:
        for name in (entry['hullId'], entry['paintjobId'], entry['teamPaintjobId'], entry['teamCustomPaintjobId']): phase_glows(out / sprite_dir / (name + '.png'))
    old = nt.ROOT; nt.ROOT = out
    try: nt.review(dict(entry, key=entry['hullId']), image, hull, painted, donor, hardware)
    finally: nt.ROOT = old
    if entry['stage'] > 1:
        import hashlib
        sha = lambda path: hashlib.sha256(Path(path).read_bytes()).hexdigest()
        paint_sprite = out / sprite_dir / (entry['paintjobId'] + '.png'); hull_sprite = out / sprite_dir / (entry['hullId'] + '.png')
        first = next(e for e in ALL_ENTRIES if e['captainIndex'] == entry['captainIndex'] and e['stage'] == 1)
        upgrades.append(dict(captainIndex=entry['captainIndex'], originalName=first['shipName'], baseHull=base, stage=entry['stage'],
            stem='quiet_hours/' + entry['key'], hullId=entry['hullId'], originalHeroId=first['hullId'], shipName=entry['shipName'],
            variantId=entry['variantId'], hullClassName=entry['hullClassName'], size=list(image.size),
            assets=dict(paintjob=dict(source=entry['paintjobSource'], sprite=str(sprite_dir / (entry['paintjobId'] + '.png')),
                                      sourceSHA256=sha(ROOT / entry['paintjobSource']), spriteSHA256=sha(paint_sprite), fixedRegionPixels=0),
                        custom=dict(source=entry['customSource'], sprite=str(sprite_dir / (entry['hullId'] + '.png')),
                                    sourceSHA256=sha(ROOT / entry['customSource']), spriteSHA256=sha(hull_sprite), fixedRegionPixels=0)),
            geometryHullId=entry['frameId'], artworkPreparation='proportional'))
    return row, [paint] + teams, dict(key=entry['hullId'], baseHull=base, scale=float(scale), size=list(image.size),
                            aspectArt=round(float(_aspect(master)), 3),
                            aspectNative=round(float(_aspect(base_img)), 3),
                            mountAdjustments=len(adjustments))

def append_two(path, rows, key=("id",)):
    """Replace any earlier copy of these ids, keep every other row."""
    ids = {tuple(r[k] for k in key) for r in rows}
    with path.open(newline='') as f:
        reader = csv.DictReader(f); fields = reader.fieldnames; old = [r for r in reader if tuple(r[k] for k in key) not in ids]
    with path.open('w', newline='') as f:
        writer = csv.DictWriter(f, fieldnames=fields); writer.writeheader(); writer.writerows(old + rows)

def main():
    ap = argparse.ArgumentParser(); ap.add_argument('--out', default=str(ROOT)); ap.add_argument('--only', default='')
    args = ap.parse_args(); out = Path(args.out)
    entries = json.loads((INPUT / 'ships.json').read_text())
    if args.only: entries = [e for e in entries if e['hullId'].startswith(args.only)]
    global ALL_ENTRIES; ALL_ENTRIES = json.loads((INPUT / 'ships.json').read_text())
    stats_missing, rows, paints, report, textures, upgrades = [], [], [], [], [], []
    for e in entries:
        row, paint, rep = build(e, out, stats_missing, textures, upgrades)
        if row: rows.append(row)
        paints.extend(paint); report.append(rep); print(rep)
    nt.dump(out / 'data/config/ccc_group_ships.json', report)
    sd = out / 'data/hulls/ship_data.csv'
    if rows and sd.exists():
        with sd.open(newline='', encoding='utf-8-sig') as f: fields = csv.DictReader(f).fieldnames
        append_two(sd, [{k: r.get(k, '') for k in fields} for r in rows])
    append_two(out / 'data/config/paintjobs/magic_paintjobs.csv', paints) if (out / 'data/config/paintjobs/magic_paintjobs.csv').exists() else None
    lt = out / 'data/lights/ccc_hero_texture_data.csv'
    if textures and lt.exists(): append_two(lt, textures, key=('id', 'map'))
    um = out / 'data/config/ccc_hero_upgrades.json'
    if upgrades and um.exists():
        manifest = json.loads(um.read_text()); done = {u['hullId'] for u in upgrades}
        manifest = [m for m in manifest if m['hullId'] not in done] + upgrades
        um.write_text(json.dumps(manifest, indent=2) + '\n')
    if stats_missing: print('NO STATS for hulls (need vanilla ship_data.csv):', sorted(set(stats_missing)))

if __name__ == '__main__': main()
