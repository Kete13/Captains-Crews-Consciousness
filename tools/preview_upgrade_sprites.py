"""Build review sheets of the 35 revised custom sprites; no runtime assets edited."""
from pathlib import Path
import json
from PIL import Image,ImageDraw,ImageFont
root=Path(__file__).resolve().parents[1]
manifest=json.loads((root/'data/config/ccc_hero_upgrades.json').read_text())
items=[d for d in manifest if d['hullId']!='lh_needle_ii']
font=ImageFont.truetype('DejaVuSans.ttf',14)
folder=root/'documentation/reviews/issue-143';folder.mkdir(parents=True,exist_ok=True)
for page in range(4):
 sheet=Image.new('RGB',(1500,855),(15,19,24));draw=ImageDraw.Draw(sheet)
 draw.text((18,12),f'Upgrade sprites — source artwork only — review {page+1}/4',font=font,fill='white')
 for j,d in enumerate(items[page*10:(page+1)*10]):
  x=(j%5)*300;y=45+(j//5)*400
  image=Image.open(root/d['assets']['custom']['sprite']).convert('RGBA');scale=min(260/image.width,325/image.height)
  image=image.resize((round(image.width*scale),round(image.height*scale)),Image.Resampling.NEAREST)
  sheet.paste(image,(x+(300-image.width)//2,y+65+(325-image.height)//2),image)
  draw.text((x+10,y+5),d['shipName'],font=font,fill='white');draw.text((x+10,y+25),d['hullClassName'],font=font,fill=(160,195,210))
 sheet.save(folder/f'upgrades-{page+1}.png')
print('Prepared four review sheets')
