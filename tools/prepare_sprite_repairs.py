"""Export eight imagegen redraws proportionally; no stock overlays or pixel warping.

Run with --source-dir pointing to the directory containing the listed imagegen
outputs. Existing hull geometry/canvas sizes and gameplay data are preserved.
ImageMagick handles all sprite raster preparation; the existing repository
lighting builder derives matching maps from each exported runtime sprite.
"""
from pathlib import Path
import argparse, hashlib, json, subprocess, sys
from PIL import Image
ROOT=Path(__file__).resolve().parents[1]
JOBS={
 'lh_widows_wake': '71767c12-cfae-43c0-ab27-623158079516',
 'lh_afterimage': 'adaf0f21-9168-468e-b536-66a9dd962986',
 'lh_headsman': '1e9f4b7a-8ee3-4ba6-8794-648cf4b9af00',
 'lh_iron_oath_ii': '0114959b-7461-4fe4-97d5-943a4b5aaf60',
 'lh_last_bastion_ii': '3d5fdfde-901a-48f0-9405-7a77e03c0d91',
 'lh_last_bastion_iii': 'fc84079f-e4b4-4ae1-a075-5b4924340f04',
 'lh_broken_spear_ii': '5969a03b-b593-41f2-a910-702d18b8989d',
 'lh_last_meridian': 'edd8c09b-2e9a-493c-b6f8-b72db0600773',
}
def prepare(source_dir):
 import prepare_upgrade_assets as lighting
 report=[]
 for ident,source_id in JOBS.items():
  source=source_dir/f'exec-{source_id}.png'
  skin=json.loads((ROOT/f'data/hulls/skins/{ident}.skin').read_text())
  target=ROOT/skin['spriteName']
  with Image.open(target) as old:
   size=old.size;box=old.getchannel('A').point(lambda a:255 if a>32 else 0).getbbox()
  # Use the existing native occupied rectangle; fit with one uniform scale.
  # Threshold only near-transparent source fringe before downsampling, so tiny
  # low-opacity coloured edge specks do not become a new game-size outline.
  w,h=box[2]-box[0],box[3]-box[1]
  subprocess.run(['magick',str(source),'-channel','A','-threshold','12%','+channel','-trim','+repage','-filter','Lanczos','-resize',f'{w}x{h}','-gravity','center','-background','none','-extent',f'{w}x{h}','-gravity','northwest','-splice',f'{box[0]}x{box[1]}','-gravity','northwest','-extent',f'{size[0]}x{size[1]}','-define','png:color-type=6',str(target)],check=True)
  with Image.open(target) as image:
   assert image.mode=='RGBA' and image.size==size
   lighting.LIGHTS=Path('graphics/ships/legendaryhulls/lighting')/('upgrades' if '/upgrades/' in skin['spriteName'] else '')
   lighting.lighting(image,ident)
  report.append(dict(hullId=ident,sourceImage=source.name,sprite=skin['spriteName'],size=list(size),sha256=hashlib.sha256(target.read_bytes()).hexdigest(),preparation='uniform proportional fit; no old RGB overlays; same native canvas',geometry='unchanged; in-game alignment acceptance required'))
 (ROOT/'documentation/sprite_repairs/2026-12-03.json').write_text(json.dumps(report,indent=2)+'\n')
 print('Prepared',len(report),'sprites and matching height/normal pairs')
if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--source-dir',type=Path,required=True)
 prepare(parser.parse_args().source_dir)
