"""Prepare approved upgrade concepts on native inherited hull canvases.

Run from any directory. Requires Pillow, NumPy and SciPy. Source concepts stay
unchanged. Hardware masks restore original RGBA, including engine clearances.
"""
from pathlib import Path
from PIL import Image, ImageDraw
from scipy.ndimage import distance_transform_edt, gaussian_filter, map_coordinates
from scipy.interpolate import LinearNDInterpolator
import csv, hashlib, json, shutil
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
DESIGNS = json.loads((ROOT/'documentation/Upgrade_Designs.json').read_text())
HEROES = json.loads((ROOT/'documentation/Upgrade_Hero_Ids.json').read_text())
ORIGINALS = json.loads((ROOT/'documentation/Upgrade_Original_Skins.json').read_text())
REGIONS = json.loads((ROOT/'documentation/Upgrade_Hardware_Regions.json').read_text())
# These signature hullmods explicitly describe a jump, rather than the new
# donor hull's ordinary system. Keep that mechanic on the custom hull only.
SIGNATURE_SYSTEMS = {'lh_afterimage':'displacer', 'lh_needle':'phaseteleporter',
                     'lh_jackdaw':'displacer'}
SPRITES = Path('graphics/ships/legendaryhulls/upgrades')
LIGHTS = Path('graphics/ships/legendaryhulls/lighting/upgrades')

def mask_for(base):
    mask = Image.new('L', base.size)
    return mask, ImageDraw.Draw(mask)

def prepare(source, base, region, standard, register_colossus=False, register_needle=False):
    master = Image.open(source).convert('RGBA')
    box = master.getchannel('A').point(lambda a: 255 if a > 32 else 0).getbbox()
    target = base.getchannel('A').getbbox()
    fitted = master.crop(box).resize((target[2]-target[0], target[3]-target[1]), Image.Resampling.LANCZOS)
    result = Image.new('RGBA', base.size)
    result.paste(fitted, target[:2])
    if register_colossus or register_needle:
        # Register the approved transport's moved shoulder mounts and narrower
        # aft pods to stock coordinates. Piecewise affine registration moves the
        # surrounding hull with the hardware rather than leaving floating pads.
        fixed=[(0,0),(183,0),(0,223),(183,223),(92,0),(92,130),
               (92,183),(72,55),(112,55),(72,105),(112,105)]
        source_points=fixed+[(48,48),(132,48),(48,106),(132,106),(58,214),(126,214)]
        target_points=fixed+[(15,26),(168,26),(15,92),(168,92),(32,216),(149,216)]
        if register_needle:
            # Fit the approved blade silhouette without leaving its drawn sockets
            # behind when stock hardware is restored. Register every visible mount
            # to the inherited Aurora coordinates, with stern and outline anchors.
            fixed=[(0,0),(127,0),(0,279),(127,279),(0,140),(127,140),
                   (0,200),(127,200),(64,279),(24,265),(104,265),
                   (75,8),(82,8),(2,175),(12,244),(113,218)]
            source_points=fixed+[(83.3,76.6),(101,111.4),(42,122.7),(98.7,140.3),
                                 (38.6,143.8),(43.5,206.3),(87.7,195.9),(78.9,252.3),
                                 (56.5,90),(76.6,53.2),(20.2,126.7),(38.3,94),(106.5,92.7)]
            target_points=fixed+[(85,41),(108,82),(37,96),(103,112),
                                 (30,123),(35,196),(89,187),(80,252),
                                 (53,54),(80,16),(12,93),(35,60),(112,59)]
        yy,xx=np.mgrid[:base.height,:base.width]
        mapping=LinearNDInterpolator(np.array(target_points),np.array(source_points))(xx,yy)
        a=np.array(result)
        warped=np.stack([map_coordinates(a[:,:,c], [mapping[:,:,1],mapping[:,:,0]],order=1,mode='constant') for c in range(4)],axis=2)
        result=Image.fromarray(warped.astype('uint8'))
    a = np.array(result); original = np.array(base)
    if standard:
        # Livery alpha is exactly the stock alpha; fill any unsupported concept
        # gaps with the stock hull instead of cutting holes in a standard hull.
        gaps = (a[:,:,3] < 32) & (original[:,:,3] > 0)
        a[gaps] = original[gaps]
        a[:,:,3] = original[:,:,3]
    else:
        a[a[:,:,3] < 8] = 0
    result = Image.fromarray(a)
    mask, draw = mask_for(base)
    for x,y,r in region['circles']:
        draw.ellipse((x-r,y-r,x+r,y+r),fill=255)
    for rect in region['rects']:
        draw.rectangle(rect,fill=255)
    # Continue nozzle rectangles aft through the canvas. Restoring transparent
    # stock pixels here prevents custom fins from obstructing exhaust exits.
    for x1,y1,x2,y2 in region['rects']:
        if y2 >= base.height*.72:
            draw.rectangle((x1,y1,x2,base.height-1),fill=255)
    result.paste(base,(0,0),mask)
    assert np.array_equal(np.array(result)[np.array(mask)>0],original[np.array(mask)>0])
    return result,mask

def lighting(im, ident):
    a=np.array(im);alpha=a[:,:,3];inside=alpha>32
    scale=max(2.,min(im.size)*.035)
    height=.52*np.sqrt(np.clip(distance_transform_edt(inside)/(scale*2.5),0,1))
    rgb=a[:,:,:3].astype(float)/255
    plate=((rgb.max(2)-rgb.min(2))>.10)&inside
    height+=.12*np.clip(distance_transform_edt(plate)/scale,0,1)
    height=gaussian_filter(height,.65)*inside
    h=np.uint8(np.clip(height*255,0,255))
    Image.fromarray(np.dstack([h,h,h,alpha])).save(ROOT/LIGHTS/f'{ident}_height.png')
    dy,dx=np.gradient(height*scale*1.5)
    normal=np.dstack([-dx,dy,np.ones_like(dx)])
    normal/=np.linalg.norm(normal,axis=2)[:,:,None]
    normal=np.uint8(np.clip((normal*.5+.5)*255,0,255));normal[~inside]=[128,128,255]
    Image.fromarray(np.dstack([normal,alpha])).save(ROOT/LIGHTS/f'{ident}_normal.png')

def append_csv(path, rows, prefix):
    with path.open(newline='') as f:
        reader=csv.DictReader(f);fields=reader.fieldnames
        existing=[row for row in reader if not row['id'].startswith(prefix)]
    with path.open('w',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(existing+rows)

def main():
    for directory in [SPRITES,LIGHTS,Path('data/hulls/skins'),Path('data/variants')]:
        (ROOT/directory).mkdir(parents=True,exist_ok=True)
    manifest=[];paintjobs=[];lights=[]
    for design in DESIGNS:
        hero=HEROES[design['captainIndex']]
        numeral='II' if design['stage']==2 else 'III'
        ident=hero+'_'+numeral.lower();name=design['originalName']+' '+numeral
        hull=design['baseHull'];base=Image.open(ROOT/f'tools/upgrade_inputs/base/{hull}.png').convert('RGBA')
        stem=ROOT/'assets/hero_upgrades'/design['stem']
        paint=Path(str(stem)+'_paintjob_concept.png')
        if not paint.exists():paint=Path(str(stem)+'_concept.png')
        custom=Path(str(stem)+'_custom_concept.png')
        entries={}
        for kind,source in [('paintjob',paint),('custom',custom)]:
            sprite_id=ident+('_paintjob' if kind=='paintjob' else '')
            im,mask=prepare(source,base,REGIONS[hull],kind=='paintjob',
                            hull=='colossus' and kind=='custom',
                            ident=='lh_needle_ii' and kind=='custom')
            path=SPRITES/f'{sprite_id}.png';im.save(ROOT/path)
            if kind=='custom':lighting(im,ident)
            if hull in ['doom','harbinger']:
                original='lh_dead_reckoning' if hull=='doom' else 'lh_last_witness'
                for frame in [1,2]:
                    shutil.copyfile(ROOT/f'tools/upgrade_inputs/{original}_glow{frame}.png',ROOT/SPRITES/f'{sprite_id}_glow{frame}.png')
            entries[kind]={'source':str(source.relative_to(ROOT)),'sprite':str(path),
                           'sourceSHA256':hashlib.sha256(source.read_bytes()).hexdigest(),
                           'spriteSHA256':hashlib.sha256((ROOT/path).read_bytes()).hexdigest(),
                           'fixedRegionPixels':int((np.array(mask)>0).sum())}
        original=ORIGINALS[hero]
        skin={key:original[key] for key in ['tech','baseValueMult','builtInMods'] if key in original}
        skin.update(baseHullId=hull,skinHullId=ident,hullName=name,descriptionId=ident,
                    spriteName=str(SPRITES/f'{ident}.png'),incompatibleWithBaseHull=True,
                    tags=['lh_hero','lh_upgrade','no_bp_drop'])
        # Preserve explicit hero systems, otherwise inherit the new stock hull's.
        if 'systemId' in original:skin['systemId']=original['systemId']
        if hero in SIGNATURE_SYSTEMS:skin['systemId']=SIGNATURE_SYSTEMS[hero]
        (ROOT/f'data/hulls/skins/{ident}.skin').write_text(json.dumps(skin,indent=2)+'\n')
        variant={'variantId':ident+'_Hull','hullId':ident,'displayName':'Refit-ready',
                 'fluxCapacitors':0,'fluxVents':0,'goalVariant':False,'hullMods':[],
                 'permaMods':[],'sMods':[],'weaponGroups':[],
                 'tags':['always_recoverable']}
        (ROOT/f'data/variants/{ident}_Hull.variant').write_text(json.dumps(variant,indent=2)+'\n')
        paintjobs.append(dict(id='ccc_upgrade_'+ident,hullIds=hull,name=name,
                             paintjobFamily='',spriteId=entries['paintjob']['sprite'],
                             unlockedAutomatically='false',tags='',unlockConditions='Receive the corresponding upgraded hero ship.',
                             description=f'{name} livery for the standard {hull.title()} hull. Cosmetic only. Unlocked by receiving the corresponding upgraded hero ship.'))
        lights.append(dict(id=ident,type='ship',frame='',magnitude='1',map='normal',path=str(LIGHTS/f'{ident}_normal.png')))
        manifest.append(dict(design,hullId=ident,originalHeroId=hero,shipName=name,
                             variantId=ident+'_Hull',size=list(base.size),assets=entries))
    append_csv(ROOT/'data/config/paintjobs/magic_paintjobs.csv',paintjobs,'ccc_upgrade_')
    # Only replace our explicit IDs: preserve the original lighting registrations.
    path=ROOT/'data/lights/ccc_hero_texture_data.csv'
    with path.open(newline='') as f:
        reader=csv.DictReader(f);fields=reader.fieldnames;rows=[r for r in reader if r['id'] not in {d['hullId'] for d in manifest}]
    with path.open('w',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=fields);writer.writeheader();writer.writerows(rows+lights)
    path=ROOT/'data/strings/descriptions.csv'
    with path.open(newline='') as f:
        reader=csv.reader(f);rows=list(reader)
    ids={d['hullId'] for d in manifest};rows=[row for row in rows if not row or row[0] not in ids]
    for d in manifest:
        rows.append([d['hullId'],'SHIP',f"{d['shipName']}: a captain-specific {d['baseHull'].title()} conversion, carrying the identity and built-in abilities of {d['originalName']}.",'','','','',''])
    with path.open('w',newline='') as f:csv.writer(f).writerows(rows)
    (ROOT/'data/config/ccc_hero_upgrades.json').write_text(json.dumps(manifest,indent=2)+'\n')
    # Registry stays separate from the original roster: no duplicate recruits.
    pairs=',\n        '.join('"'+d['hullId']+'"' for d in manifest)
    indexes=', '.join(str(d['captainIndex']) for d in manifest)
    java='''package legendaryhulls;

/** Upgrade aliases only; never add upgrades to the encounter roster. */
public final class HeroUpgradeHulls {
    private HeroUpgradeHulls() {}
    private static final String[] HULLS = {
        %s
    };
    private static final int[] CAPTAINS = {%s};
    public static int heroIndex(String hull) {
        if (hull == null) return -1;
        if (hull.endsWith("_default_D")) hull = hull.substring(0, hull.length()-10);
        for (int i=0; i<HULLS.length; i++) if (HULLS[i].equals(hull)) return CAPTAINS[i];
        return -1;
    }
}
''' % (pairs,indexes)
    (ROOT/'src/legendaryhulls/HeroUpgradeHulls.java').write_text(java)
    print(f'Prepared {len(manifest)} custom hulls, {len(paintjobs)} standard liveries, and native lighting/phase companions.')

if __name__=='__main__':main()
