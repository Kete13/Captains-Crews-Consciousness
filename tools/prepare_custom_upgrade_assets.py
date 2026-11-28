"""Hardware correspondence helpers: coordinate data only; no pixel warping.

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

def prepare_custom(*args,**kwargs):
    raise RuntimeError('Pixel warping is retired. Use prepare_proportional_upgrades.py')
