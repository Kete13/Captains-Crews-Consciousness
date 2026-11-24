from pathlib import Path
from PIL import Image
from scipy.ndimage import distance_transform_edt, gaussian_filter
import numpy as np
import json
ROOT=Path(__file__).resolve().parents[1]
maps=ROOT/'graphics/ships/legendaryhulls/lighting'
for item in json.loads((ROOT/'documentation/Hero_Default_Validation.json').read_text()):
    ident=item['hullId']
    im=Image.open(ROOT/f'graphics/ships/legendaryhulls/redesigns/{ident}.png').convert('RGBA')
    a=np.array(im)
    alpha=a[:,:,3];inside=alpha>32
    dist=distance_transform_edt(inside)
    # Smooth domed hull envelope follows the new outline, including open rings/gaps.
    scale=max(2.,min(im.size)*.035)
    height=.52*np.sqrt(np.clip(dist/(scale*2.5),0,1))
    rgb=a[:,:,:3].astype(float)/255
    # Coarse chroma regions model panel bevels; ivory markings and baked light do not drive height.
    chroma=rgb.max(2)-rgb.min(2)
    plate=(chroma>.10)&inside
    edge=distance_transform_edt(plate)
    height+=.12*np.clip(edge/scale,0,1)
    height=gaussian_filter(height,.65)*inside
    h=np.uint8(np.clip(height*255,0,255))
    Image.fromarray(np.dstack([h,h,h,alpha])).save(maps/f'{ident}_height.png')
    dy,dx=np.gradient(height*scale*1.5)
    vec=np.dstack([-dx,dy,np.ones_like(dx)]);vec/=np.linalg.norm(vec,axis=2)[:,:,None]
    normal=np.uint8(np.clip((vec*.5+.5)*255,0,255))
    normal[~inside]=[128,128,255]
    Image.fromarray(np.dstack([normal,alpha])).save(maps/f'{ident}_normal.png')
    assert np.array_equal(np.array(Image.open(maps/f'{ident}_normal.png'))[:,:,3],alpha)
print("Regenerated", len(json.loads((ROOT/'documentation/Hero_Default_Validation.json').read_text())), "height and normal map pairs")
