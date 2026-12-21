"""Rebuild collision and lighting from approved sprites without moving hardware."""
import csv, hashlib, json
from pathlib import Path

import numpy as np
from matplotlib.figure import Figure
from matplotlib.path import Path as Polygon
from PIL import Image
from scipy.ndimage import binary_fill_holes, label
import prepare_upgrade_assets as assets
from prepare_needle_expanded import simplify, area

ROOT = Path(__file__).resolve().parents[1]
LIGHTS = Path('graphics/ships/legendaryhulls/lighting')


def rebuild(ident, lights):
    skin = json.loads((ROOT / f'data/hulls/skins/{ident}.skin').read_text())
    assert skin['baseHullId'] == 'ccc_' + ident[3:] + '_frame'
    path = ROOT / 'data/hulls' / (skin['baseHullId'] + '.ship')
    hull = json.loads(path.read_text())
    assert hull['spriteName'] == skin['spriteName']
    sprite = ROOT / skin['spriteName']
    im = Image.open(sprite).convert('RGBA')
    assert im.size == (hull['width'], hull['height'])
    alpha = np.asarray(im)[:, :, 3]
    mask = binary_fill_holes(alpha > 32)
    assert label(mask)[1] == 1
    contour = max(Figure().subplots().contour(np.pad(mask, 1), levels=[.5]).allsegs[0], key=len) - 1
    mid = len(contour) // 2
    outline = np.concatenate([simplify(contour[:mid+1], 1.)[:-1], simplify(contour[mid:], 1.)[:-1]])
    cx, cy = hull['center']
    def world(x, y):
        return np.column_stack([im.height - cy - y, cx - x])
    poly = world(*outline.T)
    if area(poly) * area(np.array(hull['bounds']).reshape(-1, 2)) < 0:
        poly = poly[::-1]
    hull['bounds'] = poly.round(2).ravel().tolist()
    y, x = np.where(mask)
    opaque = world(x, y)
    def radius(center):
        return int(np.ceil(np.linalg.norm(opaque - center, axis=1).max() + 3))
    hull['collisionRadius'] = radius([0, 0])
    hull['shieldRadius'] = max(hull['shieldRadius'], radius(hull['shieldCenter']))
    overlap = Polygon(poly).contains_points(opaque).mean()
    assert overlap > .98 and abs(abs(area(poly)) / mask.sum() - 1) < .025
    path.write_text(json.dumps(hull, indent=2) + '\n')
    directory = LIGHTS if ident == 'lh_afterimage' else LIGHTS / 'upgrades'
    assert lights[ident] == str(directory / (ident + '_normal.png'))
    (ROOT / directory).mkdir(parents=True, exist_ok=True)
    old = assets.LIGHTS
    try:
        assets.LIGHTS = directory
        assets.lighting(im, ident)
    finally:
        assets.LIGHTS = old
    for kind in ['normal', 'height']:
        pixels = np.array(Image.open(ROOT / directory / f'{ident}_{kind}.png'))
        assert np.array_equal(pixels[:, :, 3], alpha)
        if kind == 'normal':
            normals = pixels[:, :, :3][alpha > 32] / 127.5 - 1
            assert np.max(abs(np.linalg.norm(normals, axis=1) - 1)) < .02
    print(ident, len(poly), hull['collisionRadius'], hull['shieldRadius'], round(overlap, 5))
    return hashlib.sha256(sprite.read_bytes()).hexdigest()


if __name__ == '__main__':
    with (ROOT / 'data/lights/ccc_hero_texture_data.csv').open() as f:
        lights = {r['id']: r['path'] for r in csv.DictReader(f) if r['map'] == 'normal'}
    for filename, ids in [('data/config/ccc_hero_upgrades.json', ['lh_carrion_ii','lh_jackdaw_ii']),
                          ('documentation/Hero_Default_Validation.json', ['lh_afterimage'])]:
        path = ROOT / filename
        rows = json.loads(path.read_text())
        for ident in ids:
            item = next(x for x in rows if x['hullId'] == ident)
            digest = rebuild(ident, lights)
            if ident == 'lh_afterimage':
                item.update(sha256=digest, artworkRevision='Reviewed angular Medusa',
                            hardwareAcceptance='Reviewed coordinates on ccc_afterimage_frame, pending in-game test')
            else:
                item['assets']['custom']['spriteSHA256'] = digest
        path.write_text(json.dumps(rows, indent=2, ensure_ascii=False) + '\n')
