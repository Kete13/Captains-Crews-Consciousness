"""Build Ninth Throne hull frames and native-hull cosmetic liveries.

Custom artwork: one uniform resize, no stock RGB, no pixel warping. Measured
correspondences move geometry instead. Paintjobs: native geometry/mask/hardware.
Run from any directory; source snapshots and registrations are committed.
"""
from pathlib import Path
import copy, csv, hashlib, json, math
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy.interpolate import LinearNDInterpolator, NearestNDInterpolator
from scipy.ndimage import binary_fill_holes, distance_transform_edt, gaussian_filter, map_coordinates
from matplotlib.figure import Figure
from prepare_needle_expanded import simplify, area

ROOT = Path(__file__).resolve().parents[1]
INPUT = ROOT / 'tools/ninth_throne_inputs'
SPRITES = Path('graphics/ships/legendaryhulls/ninth_throne')
LIGHTS = SPRITES / 'lighting'

def dump(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + '\n')

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def bbox(image):
    return image.getchannel('A').point(lambda a: 255 if a > 32 else 0).getbbox()

def pixel(hull, locations):
    p = np.asarray(locations, dtype=float).reshape(-1, 2)
    return np.column_stack([hull['center'][0]-p[:, 1], hull['height']-hull['center'][1]-p[:, 0]])

def world(image, center, pixels):
    p = np.asarray(pixels).reshape(-1, 2)
    return np.column_stack([image.height-center[1]-p[:, 1], center[0]-p[:, 0]])

def interpolator(source, target):
    # Fixed measured hull geometry; use affine continuation outside anchor mesh.
    linear = LinearNDInterpolator(source, target)
    affine = np.linalg.lstsq(np.column_stack([source, np.ones(len(source))]), target, rcond=None)[0]
    def convert(p):
        p = np.asarray(p, dtype=float).reshape(-1, 2)
        q = linear(p)
        missing = ~np.isfinite(q).all(axis=1)
        q[missing] = np.column_stack([p[missing], np.ones(missing.sum())]) @ affine
        return q
    return convert

def custom_sprite(master, base, area_filtered=False):
    box = bbox(master)
    crop = master.crop(box)
    # Preserve visual scale by opaque area, allowing a new canvas and silhouette.
    scale = math.sqrt(np.count_nonzero(np.array(base)[:, :, 3] > 32) /
                      np.count_nonzero(np.array(crop)[:, :, 3] > 32))
    size = tuple(max(1, round(n*scale)) for n in crop.size)
    result = Image.new('RGBA', (size[0]+12, size[1]+12))
    # Area filtering is useful for densely decorated small sprites: it averages
    # subpixel detail instead of sharpening it into high-frequency speckling.
    result.paste(crop.resize(size, Image.Resampling.BOX if area_filtered else Image.Resampling.LANCZOS), (6, 6))
    def scaled(p):
        return (np.asarray(p)-np.array(box[:2])) * np.array(size)/np.array(crop.size) + 6
    return result, scaled, scale

def frame(entry, donor, base, image, scaled):
    hull = copy.deepcopy(donor)
    controls = entry['controls']
    convert = interpolator(np.array([c[0] for c in controls]), np.array([c[1] for c in controls]))
    center_pixel = scaled(convert([[donor['center'][0], donor['height']-donor['center'][1]]]))[0]
    center = np.round([center_pixel[0], image.height-center_pixel[1]], 3).tolist()
    hull.update(hullId=entry['frameId'], hullName=entry['hullName'],
                spriteName=str(SPRITES/(entry['hullId']+'.png')),
                width=image.width, height=image.height, center=center)
    # Only minor interpolated mounts may need snapping off a new cutout. Record
    # every adjustment; explicit measured mounts are never silently shifted.
    inside = np.array(image)[:, :, 3] > 32
    _, nearest = distance_transform_edt(~inside, return_indices=True)
    adjustments = []
    exact = {tuple(c[0]): c[1] for c in controls}
    for slot in hull['weaponSlots']:
        old_pixels = pixel(donor, slot['locations'])
        targets = scaled(convert(old_pixels))
        for i, (old, q) in enumerate(zip(old_pixels, targets)):
            x, y = np.round(q).astype(int)
            if not (0 <= y < image.height and 0 <= x < image.width):
                x, y = np.clip([x, y], [0, 0], [image.width-1, image.height-1])
            if not inside[y, x] and slot['type'] not in ('LAUNCH_BAY', 'SYSTEM', 'DECORATIVE'):
                new = np.array([nearest[1, y, x], nearest[0, y, x]], dtype=float)
                adjustments.append(dict(slot=slot['id'], index=i, distance=float(np.linalg.norm(q-new))))
                targets[i] = new
        slot['locations'] = np.round(world(image, center, targets), 3).ravel().tolist()
    assert len(entry['enginePixels']) == len(hull['engineSlots'])
    for engine, p in zip(hull['engineSlots'], entry['enginePixels']):
        engine['location'] = np.round(world(image, center, scaled([p])), 3).ravel().tolist()
    hull['shieldCenter'] = np.round(world(image, center, scaled(convert(pixel(donor, donor['shieldCenter'])))), 3).ravel().tolist()
    mask = binary_fill_holes(inside)
    contour = max(Figure().subplots().contour(np.pad(mask, 1), levels=[.5]).allsegs[0], key=len)-1
    mid = len(contour)//2
    outline = np.concatenate([simplify(contour[:mid+1], 1.5)[:-1], simplify(contour[mid:], 1.5)[:-1]])
    polygon = world(image, center, outline)
    if area(polygon)*area(np.array(donor['bounds']).reshape(-1, 2)) < 0:
        polygon = polygon[::-1]
    hull['bounds'] = np.round(polygon, 2).ravel().tolist()
    yy, xx = np.where(inside)
    occupied = world(image, center, np.column_stack([xx, yy]))
    hull['collisionRadius'] = int(np.ceil(np.linalg.norm(occupied, axis=1).max()+3))
    hull['shieldRadius'] = max(donor['shieldRadius'], int(np.ceil(np.linalg.norm(occupied-np.array(hull['shieldCenter']), axis=1).max()+3)))
    return hull, adjustments

def paintjob(entry, donor, base, custom_master, paint_master):
    # Fit surface artwork around measured native hardware anchors. This path
    # is cosmetic only: the native hull geometry and alpha never change.
    # Custom hulls use the separate strictly proportional path above.
    native_box=np.array(bbox(base));source_box=np.array(bbox(paint_master))
    if entry.get('nativeProportionalPaintjob'):
        # A native-proportion source needs only a uniform scale and translation.
        # Never use the old correspondence warp on straight structural beams.
        crop=paint_master.crop(tuple(source_box))
        size=native_box[2:]-native_box[:2]
        ratio=min(size[0]/crop.width,size[1]/crop.height)
        resized=crop.resize(tuple(max(1,round(v*ratio)) for v in crop.size),Image.Resampling.BOX)
        fitted=Image.new('RGBA',base.size)
        offset=native_box[:2]+(size-np.array(resized.size))//2
        fitted.paste(resized,tuple(offset))
        a=np.array(fitted)
    else:
        src=[c[1] for c in entry.get('paintjobControls',[])]
        dst=[c[0] for c in entry.get('paintjobControls',[])]
        for x,y in [(0,0),(.5,0),(1,0),(0,.5),(1,.5),(0,1),(.5,1),(1,1)]:
            src.append((source_box[:2]+np.array([x,y])*(source_box[2:]-source_box[:2])).tolist())
            dst.append((native_box[:2]+np.array([x,y])*(native_box[2:]-native_box[:2])).tolist())
        convert=interpolator(np.array(dst),np.array(src))
        yy,xx=np.mgrid[:base.height,:base.width]
        q=convert(np.column_stack([xx.ravel(),yy.ravel()])).reshape(base.height,base.width,2)
        raw=np.array(paint_master)
        a=np.stack([map_coordinates(raw[:,:,c],[q[:,:,1],q[:,:,0]],order=1,mode='constant') for c in range(4)],axis=2).astype('uint8')
    stock=np.array(base)
    gaps=(a[:,:,3]<32)&(stock[:,:,3]>0)
    a[gaps]=stock[gaps]
    a[:,:,3]=stock[:,:,3]
    image=Image.fromarray(a)
    hardware = Image.new('L', base.size)
    draw = ImageDraw.Draw(hardware)
    for slot in donor['weaponSlots']:
        # Protect unarmed pads and native baked launch/built-in fittings. Keep
        # these compact so heraldic plating remains visible between hardware.
        radius = {'SMALL': 3, 'MEDIUM': 5, 'LARGE': 8}[slot['size']]
        if slot['type'] == 'SYSTEM':
            continue
        for x,y in pixel(donor, slot['locations']):
            draw.ellipse((x-radius,y-radius,x+radius,y+radius), fill=255)
    for engine in donor['engineSlots']:
        x,y = pixel(donor, engine['location'])[0]
        width = max(3, engine['width']*.5)
        draw.rectangle((x-width,y-7,x+width,base.height-1), fill=255)
    image.paste(base, (0,0), hardware)
    return image, hardware

def lights(image, ident):
    a = np.array(image); inside = a[:, :, 3] > 32
    scale = max(2., min(image.size)*.035)
    height = gaussian_filter(.6*np.sqrt(np.clip(distance_transform_edt(inside)/(scale*2.5), 0, 1)), .65)*inside
    h = np.uint8(height*255)
    Image.fromarray(np.dstack([h,h,h,a[:, :, 3]])).save(ROOT/LIGHTS/(ident+'_height.png'))
    dy,dx = np.gradient(height*scale*1.5)
    normal = np.dstack([-dx,dy,np.ones_like(dx)])
    normal /= np.linalg.norm(normal,axis=2)[:, :, None]
    n = np.uint8(np.clip((normal*.5+.5)*255,0,255)); n[~inside]=[128,128,255]
    Image.fromarray(np.dstack([n,a[:, :, 3]])).save(ROOT/LIGHTS/(ident+'_normal.png'))

def append_csv(path, rows, prefix, key='id'):
    with path.open(newline='') as f:
        reader = csv.DictReader(f); fields = reader.fieldnames
        old = [r for r in reader if not r[key].startswith(prefix)]
    with path.open('w',newline='') as f:
        writer = csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(old+rows)

def review(entry, custom, hull, painted, donor, hardware):
    sheet = Image.new('RGB',(960,700),(65,70,76)); draw=ImageDraw.Draw(sheet)
    draw.text((15,10),entry['hullName']+' — custom / geometry / vanilla paintjob',fill='white')
    for col, (image, geometry, overlay) in enumerate([(custom,hull,False),(custom,hull,True),(painted,donor,True)]):
        scale = min(290/image.width, 600/image.height)
        size = tuple(round(v*scale) for v in image.size)
        thumb=image.resize(size,Image.Resampling.NEAREST)
        x=col*320+(320-size[0])//2;y=50
        sheet.paste(thumb,(x,y),thumb)
        if overlay:
            for slot in geometry['weaponSlots']:
                if slot['type']=='SYSTEM':continue
                for px,py in pixel(geometry,slot['locations']):
                    px=x+px*scale;py=y+py*scale
                    draw.ellipse((px-3,py-3,px+3,py+3),outline=(80,255,110))
            for engine in geometry['engineSlots']:
                px,py=pixel(geometry,engine['location'])[0];px=x+px*scale;py=y+py*scale
                draw.line((px,py-3,px,py+6),fill=(50,210,255),width=2)
    folder=ROOT/'reviews/ninth_throne';folder.mkdir(parents=True,exist_ok=True)
    sheet.save(folder/(entry['key']+'.png'))

def main():
    donors=json.loads((INPUT/'donors.json').read_text())
    entries=json.loads((INPUT/'registration.json').read_text())
    for folder in [SPRITES,LIGHTS,Path('data/hulls/skins'),Path('data/variants')]:
        (ROOT/folder).mkdir(parents=True,exist_ok=True)
    stats=[];paints=[];textures=[];descriptions=[];manifest=[]
    for e in entries:
        base=Image.open(INPUT/(e['baseHull']+'.png')).convert('RGBA')
        donor=donors['hulls'][e['baseHull']]['geometry']
        master=Image.open(ROOT/e['customSource']).convert('RGBA')
        if e.get('nativeAspectTolerance') is not None:
            b=bbox(master);native=bbox(base)
            ratio=(b[2]-b[0])/(b[3]-b[1]);target=(native[2]-native[0])/(native[3]-native[1])
            if abs(ratio/target-1)>e['nativeAspectTolerance']:
                raise ValueError(e['key']+' custom source proportions diverge from donor')
        image,scaled,scale=custom_sprite(master,base,e.get('areaFilteredCustom',False))
        hull,adjustments=frame(e,donor,base,image,scaled)
        image.save(ROOT/SPRITES/(e['hullId']+'.png'))
        dump(ROOT/'data/hulls'/(e['frameId']+'.ship'),hull)
        skin=dict(baseHullId=e['frameId'],skinHullId=e['hullId'],hullName=e['hullName'],
                  descriptionId=e['hullId'],spriteName=hull['spriteName'],tech='Unique / Pirates',
                  incompatibleWithBaseHull=True,tags=['no_bp_drop','no_drop','ccc_ninth_throne'])
        dump(ROOT/'data/hulls/skins'/(e['hullId']+'.skin'),skin)
        dump(ROOT/'data/variants'/(e['hullId']+'_Hull.variant'),dict(variantId=e['hullId']+'_Hull',
             hullId=e['hullId'],displayName='Refit-ready',fluxCapacitors=0,fluxVents=0,goalVariant=False,
             hullMods=[],permaMods=[],sMods=[],weaponGroups=[],tags=['always_recoverable']))
        row=dict(donors['hulls'][e['baseHull']]['stats'])
        row.update(id=e['frameId'],name=e['hullName'],tags='no_bp_drop, no_drop',**{'codex variant id':''})
        stats.append(row)
        paint_master=Image.open(ROOT/e['paintjobSource']).convert('RGBA')
        painted,hardware=paintjob(e,donor,base,master,paint_master)
        paint_path=SPRITES/(e['paintjobId']+'.png');painted.save(ROOT/paint_path)
        paints.append(dict(id=e['paintjobId'],hullIds=e['baseHull'],name=e['hullName']+' — Livery',
              paintjobFamily='',spriteId=str(paint_path),unlockedAutomatically='false',tags='',
              unlockConditions='Acquire the corresponding Ninth Throne custom ship.',
              description='The royal pirate livery for the '+e['baseHull']+'. Cosmetic only; standard hull geometry.'))
        lights(image,e['hullId'])
        for ident in [e['frameId'],e['hullId']]:
            # Match the established GraphicsLib CSV contract: runtime normal
            # maps only; height companions are retained as build/source assets.
            for kind in ['normal']:
                textures.append(dict(id=ident,type='ship',frame='',magnitude='1',map=kind,path=str(LIGHTS/(e['hullId']+'_'+kind+'.png'))))
        descriptions.append(dict(id=e['hullId'],type='SHIP',text1='A bespoke '+e['baseHull']+' refit of the Ninth Throne pirate court. '+
            ('Swept armour and gilded serpent heraldry mark Valeria\'s influence.' if e['key'].startswith('valeria') else
             'Stepped ivory bastions and military heraldry mark Aurelian\'s influence.' if e['key'].startswith('aurelian') else
             'Blade armour and reinforced ivory bastions unite Valeria and Aurelian\'s ambitions.')))
        manifest.append(dict(key=e['key'],baseHull=e['baseHull'],hullId=e['hullId'],frameId=e['frameId'],
            paintjobId=e['paintjobId'],variantId=e['hullId']+'_Hull',size=list(image.size),scale=scale,
            customSource=e['customSource'],customSHA256=sha(ROOT/hull['spriteName']),
            paintjobSource=e['paintjobSource'],paintjobSprite=str(paint_path),paintjobSHA256=sha(ROOT/paint_path),
            customPreparation='uniform resize plus transparent padding; geometry remapped',
            paintjobPreparation='uniform native fit' if e.get('nativeProportionalPaintjob') else 'measured surface fit',
            interpolatedMountAdjustments=adjustments,hardwarePixels=int((np.array(hardware)>0).sum())))
        review(e,image,hull,painted,donor,hardware)
    append_csv(ROOT/'data/hulls/ship_data.csv',stats,'ccc_nt_')
    append_csv(ROOT/'data/config/paintjobs/magic_paintjobs.csv',paints,'ccc_nt_')
    append_csv(ROOT/'data/lights/ccc_hero_texture_data.csv',textures,'ccc_nt_')
    append_csv(ROOT/'data/strings/descriptions.csv',descriptions,'ccc_nt_')
    dump(ROOT/'data/config/ccc_ninth_throne_ships.json',manifest)
    print('Built seven custom hulls, seven vanilla liveries, geometry, lighting and review overlays')

if __name__=='__main__':main()
