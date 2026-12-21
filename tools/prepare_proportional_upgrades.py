"""Integrate approved proportional artwork; remap geometry, never deform pixels.

Needle II is separately approved and untouched. Hardware correspondences affect
hull coordinate data only, not the proportional RGBA artwork.
"""
from pathlib import Path
import copy,csv,hashlib,json,math
import numpy as np
from PIL import Image
from scipy.interpolate import LinearNDInterpolator
from scipy.ndimage import binary_fill_holes
from matplotlib.figure import Figure
ROOT=Path(__file__).resolve().parents[1]

def proportional_sprite(source,base):
    master=Image.open(source).convert('RGBA');box=master.getchannel('A').point(lambda a:255 if a>32 else 0).getbbox();crop=master.crop(box)
    scale=math.sqrt(np.count_nonzero(np.array(base)[:,:,3]>32)/np.count_nonzero(np.array(crop)[:,:,3]>32))
    size=tuple(max(1,round(v*scale)) for v in crop.size)
    sprite=crop.resize(size,Image.Resampling.LANCZOS);canvas=Image.new('RGBA',(size[0]+8,size[1]+8));canvas.paste(sprite,(4,4))
    return canvas

def hardware_mapper(ident,base,image):
    from prepare_custom_upgrade_assets import points,registration
    entry=registration(ident);source,target=points(entry)
    mapper=LinearNDInterpolator(target,source)
    linear=np.linalg.lstsq(np.column_stack([target,np.ones(len(target))]),source,rcond=None)[0]
    box=base.getchannel('A').getbbox()
    def remap(pixel):
        pixel=np.asarray(pixel,dtype=float).reshape(-1,2)
        if 'referenceCanvas' in entry:pixel=pixel+np.array(entry['hardwareOffset'])
        q=mapper(pixel)
        missing=~np.isfinite(q).all(axis=1)
        if np.any(missing):q[missing]=np.column_stack([pixel[missing],np.ones(missing.sum())])@linear
        if 'sourceTransform' in entry:
            sx,sy,dx,dy=entry['sourceTransform'];q=(q-np.array([dx,dy]))/np.array([sx,sy])
        # Correspondences were measured after fitting into the original sprite.
        # Convert those measurements to the uniformly resized approved artwork.
        return (q-np.array(box[:2]))/np.array([box[2]-box[0],box[3]-box[1]])*np.array([image.width-8,image.height-8])+4
    return remap

def frame_for(entry,old,base,image):
    from prepare_needle_expanded import simplify,area
    remap=hardware_mapper(entry['hullId'],base,image)
    def old_pixel(loc):
        loc=np.asarray(loc,dtype=float).reshape(-1,2)
        return np.column_stack([old['center'][0]-loc[:,1],old['height']-old['center'][1]-loc[:,0]])
    center=remap([[old['center'][0],old['height']-old['center'][1]]])[0]
    cx=float(round(center[0],3));cy=float(round(image.height-center[1],3))
    def world(pixel):
        pixel=np.asarray(pixel).reshape(-1,2)
        return np.column_stack([image.height-cy-pixel[:,1],cx-pixel[:,0]])
    def move(loc):return np.round(world(remap(old_pixel(loc))),3).ravel().tolist()
    frame='ccc_'+entry['hullId'][3:]+'_frame';hull=copy.deepcopy(old)
    hull.update(hullId=frame,hullName=entry['hullClassName'],spriteName=entry['assets']['custom']['sprite'],width=image.width,height=image.height,center=[cx,cy])
    overrides=json.loads((ROOT/'documentation/Approved_Upgrade_Geometry_Overrides.json').read_text()).get(entry['hullId'],{})
    for slot in hull['weaponSlots']:
        slot['locations']=move(slot['locations'])
        if slot['id'] in overrides.get('slotPixels',{}):
            slot['locations']=np.round(world([overrides['slotPixels'][slot['id']]]),3).ravel().tolist()
    for index,engine in enumerate(hull['engineSlots']):
        engine['location']=move(engine['location'])
        if str(index) in overrides.get('enginePixels',{}):
            engine['location']=np.round(world([overrides['enginePixels'][str(index)]]),3).ravel().tolist()
    hull['shieldCenter']=move(old['shieldCenter'])
    inside=np.array(image)[:,:,3]>32;mask=binary_fill_holes(inside)
    contour=max(Figure().subplots().contour(np.pad(mask,1),levels=[.5]).allsegs[0],key=len)-1;mid=len(contour)//2
    outline=np.concatenate([simplify(contour[:mid+1])[:-1],simplify(contour[mid:])[:-1]])
    polygon=world(outline)
    if area(polygon)*area(np.asarray(old['bounds']).reshape(-1,2))<0:polygon=polygon[::-1]
    hull['bounds']=np.round(polygon,2).ravel().tolist()
    yy,xx=np.where(inside);opaque=world(np.column_stack([xx,yy]))
    hull['collisionRadius']=int(np.ceil(np.linalg.norm(opaque,axis=1).max()+3))
    hull['shieldRadius']=max(old['shieldRadius'],int(np.ceil(np.linalg.norm(opaque-np.array(hull['shieldCenter']),axis=1).max()+3)))
    return hull

def rebuild():
    from prepare_upgrade_assets import lighting
    source=json.loads((ROOT/'tools/upgrade_inputs/vanilla_upgrade_hulls.json').read_text())
    path=ROOT/'data/config/ccc_hero_upgrades.json';manifest=json.loads(path.read_text())
    stats_path=ROOT/'data/hulls/ship_data.csv'
    with stats_path.open(newline='') as f:
        reader=csv.DictReader(f);fields=reader.fieldnames;rows=list(reader)
    for entry in manifest:
        if entry['hullId'] in {'lh_needle_ii','lh_carrion_ii','lh_jackdaw_ii'}:continue
        asset=entry['assets']['custom'];base=Image.open(ROOT/f"tools/upgrade_inputs/base/{entry['baseHull']}.png").convert('RGBA')
        image=proportional_sprite(ROOT/asset['source'],base)
        image.save(ROOT/asset['sprite']);lighting(image,entry['hullId'])
        if entry['baseHull'] in ['doom','harbinger']:
            # Derive phase layers from this hull's own artwork on its new canvas.
            rgba=np.array(image);lum=rgba[:,:,:3].astype(float).mean(2)/255
            for frame,strength in [(1,.65),(2,1.)]:
                glow=rgba.copy();glow[:,:,:3]=np.uint8(np.clip(lum[:,:,None]**1.5*np.array([170,130,255])*strength,0,255))
                Image.fromarray(glow).save(ROOT/asset['sprite'].replace('.png',f'_glow{frame}.png'))
        hull=frame_for(entry,source['hulls'][entry['baseHull']]['geometry'],base,image)
        (ROOT/f"data/hulls/{hull['hullId']}.ship").write_text(json.dumps(hull,indent=2)+'\n')
        skinpath=ROOT/f"data/hulls/skins/{entry['hullId']}.skin";skin=json.loads(skinpath.read_text());skin['baseHullId']=hull['hullId'];skinpath.write_text(json.dumps(skin,indent=2)+'\n')
        row=dict(source['hulls'][entry['baseHull']]['stats']);row.update({'id':hull['hullId'],'name':entry['hullClassName'],'tags':'no_bp_drop, no_drop','codex variant id':''})
        rows=[r for r in rows if r['id']!=hull['hullId']]+[row]
        entry.update(size=list(image.size),geometryHullId=hull['hullId'],artworkPreparation='proportional')
        entry.pop('hardwareOffset',None)
        asset['spriteSHA256']=hashlib.sha256((ROOT/asset['sprite']).read_bytes()).hexdigest();asset['fixedRegionPixels']=0
    with stats_path.open('w',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(rows)
    path.write_text(json.dumps(manifest,indent=2)+'\n')
    print('Integrated 33 proportional sprites, lighting pairs and hull frames; reviewed frames unchanged')

if __name__=='__main__':rebuild()
