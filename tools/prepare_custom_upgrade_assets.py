"""Resize/register approved custom artwork without copying stock hull pixels.

Stock input supplies canvas dimensions and alpha bounds only. Correspondences
are committed source-to-target measurements; no stock RGB reaches the output.
Needle II uses its separately approved expanded-hull preparation.
"""
from pathlib import Path
import json
import numpy as np
from PIL import Image
from scipy.spatial import Delaunay
from scipy.interpolate import LinearNDInterpolator
from scipy.ndimage import map_coordinates

ROOT=Path(__file__).resolve().parents[1]

def registration(ident):
    return json.loads((ROOT/'documentation/Upgrade_Custom_Registration.json').read_text())[ident]

def points(entry):
    width,height=entry['canvas'];fixed=entry.get('fixed',[[0,0],[width-1,0],[0,height-1],[width-1,height-1]])
    fixed=list(fixed)
    step=entry.get('boundaryStep',16)
    if step:
        for y in range(step,height-1,step):fixed += [[0,y],[width-1,y]]
        for x in range(step,width-1,step):fixed += [[x,0],[x,height-1]]
    source=np.vstack([fixed,[p[:2] for p in entry['controls']]])
    target=np.vstack([fixed,[p[2:] for p in entry['controls']]])
    return source,target

def signed_areas(triangles):
    return ((triangles[:,1,0]-triangles[:,0,0])*(triangles[:,2,1]-triangles[:,0,1])
           -(triangles[:,1,1]-triangles[:,0,1])*(triangles[:,2,0]-triangles[:,0,0]))

def prepare_custom(source,base,ident):
    entry=registration(ident)
    if tuple(entry.get('referenceCanvas',entry['canvas']))!=base.size:raise ValueError('Registration canvas changed: '+ident)
    master=Image.open(source).convert('RGBA')
    box=master.getchannel('A').point(lambda a:255 if a>32 else 0).getbbox()
    target=base.getchannel('A').getbbox()
    fitted=master.crop(box).resize((target[2]-target[0],target[3]-target[1]),Image.Resampling.LANCZOS)
    image=Image.new('RGBA',base.size);image.paste(fitted,target[:2])
    source_points,target_points=points(entry)
    triangles=Delaunay(target_points)
    if np.any(signed_areas(source_points[triangles.simplices])*signed_areas(target_points[triangles.simplices])<=0):
        raise ValueError('Registration folds the source artwork: '+ident)
    yy,xx=np.mgrid[:entry['canvas'][1],:entry['canvas'][0]]
    mapping=LinearNDInterpolator(triangles,source_points)(xx,yy)
    if 'sourceTransform' in entry:
        sx,sy,dx,dy=entry['sourceTransform']
        mapping[:,:,0]=(mapping[:,:,0]-dx)/sx;mapping[:,:,1]=(mapping[:,:,1]-dy)/sy
    raw=np.array(image)
    result=np.stack([map_coordinates(raw[:,:,channel],[mapping[:,:,1],mapping[:,:,0]],order=1,mode='constant') for channel in range(4)],axis=2).astype('uint8')
    result[result[:,:,3]<8]=0
    return Image.fromarray(result)
