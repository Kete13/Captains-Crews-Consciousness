"""Reject a release whose bundled Java runtime predates the livery source changes."""
from pathlib import Path
import argparse,zipfile,struct
r=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--jar',type=Path,default=r/'jars/HeroHulls.jar');args=p.parse_args()
with zipfile.ZipFile(args.jar) as jar:
 assert jar.testzip() is None,'Broken runtime jar'
 expected={
  'legendaryhulls/HeroLiveries.class':(b'syncUnlocks',b'MagicLibBridge'),
  'legendaryhulls/HeroLiveries$GraphicsLibBridge.class':(b'readTextureDataCSV',),
  'legendaryhulls/HeroLiveries$MagicLibBridge.class':(b'unlockPaintjob',b'getUnlockedPaintjobIds'),
  'legendaryhulls/HeroPlugin.class':(b'HeroLiveries',b'loadLighting'),
  'legendaryhulls/HeroCampaign.class':(b'HeroLiveries',b'syncUnlocks',b'HeroUpgradeHulls'),
  'legendaryhulls/HeroUpgradeHulls.class':(b'lh_black_ledger_ii',b'lh_saint_of_ashes_iii'),
  'legendaryhulls/LegendRecruitment.class':(b'HeroLiveries',b'syncUnlocks')}
 for name,refs in expected.items():
  assert name in jar.namelist(),f'Stale bundled jar: missing {name}'
  data=jar.read(name)
  assert struct.unpack('>H',data[6:8])[0]==52,f'Wrong Java target for {name}'
  for ref in refs:assert ref in data,f'Stale bundled jar: {name} lacks {ref.decode()}'
  assert b'backfillOwnedShipsOnLoad' not in data and b'unlockOwnedHero' not in data,f'Temporary ownership migration still bundled in {name}'
  assert b'java/lang/reflect/' not in data and b'getMethod' not in data and b'forName' not in data,f'Script-forbidden reflection in {name}'
 allowed_rule='com/fs/starfarer/api/impl/campaign/rulecmd/KeteBridgeCrew.class'
 assert not any(name.startswith(('org/magiclib/','org/dark/')) or (name.startswith('com/fs/') and name.endswith('.class') and name!=allowed_rule) or 'HeroLiveryTests' in name for name in jar.namelist()),'Runtime must not bundle API or test fixtures'
print('PASS: bundled Java 8 jar contains load/recruitment hooks; temporary ownership backfill removed; no reflection/API/test fixtures')

