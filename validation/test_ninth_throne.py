"""Runtime asset checks; run python -m unittest discover -s validation -p test_ninth_throne.py."""
from pathlib import Path
import csv, json, sys, unittest
import numpy as np
from PIL import Image
from scipy.ndimage import distance_transform_edt

ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'tools'))
from prepare_ninth_throne import custom_sprite, pixel, paintjob, sha

def read_csv(path):
    with (ROOT/path).open(newline='') as f:return list(csv.DictReader(f))

class NinthThroneTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.entries=json.loads((ROOT/'data/config/ccc_ninth_throne_ships.json').read_text())
        cls.reg={x['key']:x for x in json.loads((ROOT/'tools/ninth_throne_inputs/registration.json').read_text())}
        cls.donors=json.loads((ROOT/'tools/ninth_throne_inputs/donors.json').read_text())['hulls']

    def test_seven_unique_registered_frames_skins_and_variants(self):
        self.assertEqual(len(self.entries),7)
        stats=read_csv('data/hulls/ship_data.csv');paints=read_csv('data/config/paintjobs/magic_paintjobs.csv')
        lights=read_csv('data/lights/ccc_hero_texture_data.csv');desc=read_csv('data/strings/descriptions.csv')
        for e in self.entries:
            with self.subTest(hull=e['hullId']):
                self.assertEqual(sum(r['id']==e['frameId'] for r in stats),1)
                self.assertEqual(sum(r['id']==e['paintjobId'] for r in paints),1)
                p=next(r for r in paints if r['id']==e['paintjobId'])
                self.assertEqual(p['hullIds'],e['baseHull']);self.assertEqual(p['unlockedAutomatically'],'false')
                skin=json.loads((ROOT/f"data/hulls/skins/{e['hullId']}.skin").read_text())
                self.assertEqual(skin['baseHullId'],e['frameId'])
                self.assertEqual(skin['skinHullId'],e['hullId'])
                variant=json.loads((ROOT/f"data/variants/{e['variantId']}.variant").read_text())
                self.assertEqual(variant['hullId'],e['hullId'])
                self.assertEqual(sum(r['id']==e['hullId'] for r in desc),1)
                for ident in [e['hullId'],e['frameId']]:
                    maps=[r for r in lights if r['id']==ident]
                    self.assertCountEqual([r['map'] for r in maps],['normal'])
                    for r in maps:
                        im=Image.open(ROOT/r['path']).convert('RGBA')
                        sprite=Image.open(ROOT/skin['spriteName']).convert('RGBA')
                        self.assertEqual(im.size,sprite.size)
                        np.testing.assert_array_equal(np.array(im)[:,:,3],np.array(sprite)[:,:,3])

    def test_donor_statistics_and_hardware_contract(self):
        stats={r['id']:r for r in read_csv('data/hulls/ship_data.csv')}
        for e in self.entries:
            with self.subTest(hull=e['hullId']):
                original=self.donors[e['baseHull']];donor=original['geometry']
                hull=json.loads((ROOT/f"data/hulls/{e['frameId']}.ship").read_text())
                for key,value in original['stats'].items():
                    if key not in ['id','name','tags','codex variant id']:
                        self.assertEqual(stats[e['frameId']].get(key,''),value)
                for key in ['builtInWeapons','builtInMods','builtInWings','style','hullSize']:
                    self.assertEqual(hull.get(key),donor.get(key),key)
                self.assertEqual(len(hull['weaponSlots']),len(donor['weaponSlots']))
                self.assertEqual(len(hull['engineSlots']),len(donor['engineSlots']))
                for old,new in zip(donor['weaponSlots'],hull['weaponSlots']):
                    self.assertEqual({k:v for k,v in old.items() if k!='locations'},
                                     {k:v for k,v in new.items() if k!='locations'})
                for old,new in zip(donor['engineSlots'],hull['engineSlots']):
                    self.assertEqual({k:v for k,v in old.items() if k!='location'},
                                     {k:v for k,v in new.items() if k!='location'})

    def test_proportional_custom_art_no_stock_rgb_overlay(self):
        for e in self.entries:
            reg=self.reg[e['key']]
            master=Image.open(ROOT/e['customSource']).convert('RGBA')
            base=Image.open(ROOT/f"tools/ninth_throne_inputs/{e['baseHull']}.png").convert('RGBA')
            a=np.array(base);a[:,:,:3]=[255,0,255]
            expected,_,_=custom_sprite(master,Image.fromarray(a),reg.get('areaFilteredCustom',False))
            actual=Image.open(ROOT/f"graphics/ships/legendaryhulls/ninth_throne/{e['hullId']}.png").convert('RGBA')
            np.testing.assert_array_equal(np.array(expected),np.array(actual))
            self.assertEqual(actual.size,tuple(e['size']))
            self.assertEqual(sha(ROOT/f"graphics/ships/legendaryhulls/ninth_throne/{e['hullId']}.png"),e['customSHA256'])
            alpha=np.array(actual)[:,:,3]
            self.assertFalse(alpha[:3,:].any());self.assertFalse(alpha[-3:,:].any())
            self.assertFalse(alpha[:,:3].any());self.assertFalse(alpha[:,-3:].any())

    def test_native_paintjob_mask_and_unarmed_hardware(self):
        for e in self.entries:
            with self.subTest(hull=e['hullId']):
                reg=self.reg[e['key']];donor=self.donors[e['baseHull']]['geometry']
                base=Image.open(ROOT/f"tools/ninth_throne_inputs/{e['baseHull']}.png").convert('RGBA')
                actual=Image.open(ROOT/e['paintjobSprite']).convert('RGBA')
                expected,hardware=paintjob(reg,donor,base,Image.open(ROOT/e['customSource']).convert('RGBA'),
                    Image.open(ROOT/e['paintjobSource']).convert('RGBA'))
                self.assertEqual(base.size,actual.size)
                np.testing.assert_array_equal(np.array(base)[:,:,3],np.array(actual)[:,:,3])
                mask=np.array(hardware)>0
                np.testing.assert_array_equal(np.array(actual)[mask],np.array(base)[mask])
                # Alpha and hardware above stay exact. Interpolated colour may round
                # by one level between NumPy/SciPy versions, so allow +/-1 per channel.
                np.testing.assert_allclose(np.array(actual).astype(int),np.array(expected).astype(int),rtol=0,atol=1)

    def test_eagle_onslaught_follow_measured_native_proportions(self):
        from prepare_ninth_throne import bbox
        for e in self.entries:
            if e['baseHull'] not in ['eagle','onslaught']:continue
            source=Image.open(ROOT/e['customSource']).convert('RGBA')
            base=Image.open(ROOT/f"tools/ninth_throne_inputs/{e['baseHull']}.png").convert('RGBA')
            s,b=bbox(source),bbox(base)
            ratio=(s[2]-s[0])/(s[3]-s[1]);native=(b[2]-b[0])/(b[3]-b[1])
            self.assertLessEqual(abs(ratio/native-1),.06 if e['baseHull']=='eagle' else .05,e['baseHull'])

    def test_corrected_skins_do_not_call_piecewise_warper(self):
        from unittest.mock import patch
        for e in self.entries:
            if e['baseHull'] not in ['invictus','retribution']:continue
            self.assertTrue(self.reg[e['key']]['nativeProportionalPaintjob'])
            base=Image.open(ROOT/f"tools/ninth_throne_inputs/{e['baseHull']}.png").convert('RGBA')
            with patch('prepare_ninth_throne.interpolator',side_effect=AssertionError('warping must not be used')):
                result,_=paintjob(self.reg[e['key']],self.donors[e['baseHull']]['geometry'],base,
                    Image.open(ROOT/e['customSource']).convert('RGBA'),Image.open(ROOT/e['paintjobSource']).convert('RGBA'))
            np.testing.assert_array_equal(np.array(result)[:,:,3],np.array(base)[:,:,3])

    def test_geometry_mount_support_engines_and_collision_polygon(self):
        def cross(a,b,c):return (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
        for e in self.entries:
            with self.subTest(hull=e['hullId']):
                hull=json.loads((ROOT/f"data/hulls/{e['frameId']}.ship").read_text())
                image=Image.open(ROOT/hull['spriteName']).convert('RGBA');inside=np.array(image)[:,:,3]>32
                distances=distance_transform_edt(~inside)
                centers=[]
                for slot in hull['weaponSlots']:
                    self.assertTrue(np.isfinite(slot['locations']).all())
                    for x,y in pixel(hull,slot['locations']):
                        self.assertTrue(0<=x<image.width and 0<=y<image.height,(slot['id'],x,y))
                        if slot['type'] not in ['SYSTEM','LAUNCH_BAY','DECORATIVE']:
                            self.assertLessEqual(distances[round(y),round(x)],1.5,slot['id'])
                            centers.append((round(x,1),round(y,1)))
                self.assertEqual(len(set(centers)),len(centers),'overlapping weapon centers')
                for engine in hull['engineSlots']:
                    x,y=pixel(hull,engine['location'])[0]
                    self.assertTrue(0<=x<image.width and 0<=y<image.height)
                    self.assertLessEqual(distances[round(y),round(x)],4.)
                polygon=np.array(hull['bounds']).reshape(-1,2)
                self.assertGreater(len(polygon),3);self.assertTrue(np.isfinite(polygon).all())
                for i in range(len(polygon)):
                    a,b=polygon[i],polygon[(i+1)%len(polygon)]
                    for j in range(i+2,len(polygon)):
                        if (j+1)%len(polygon)==i:continue
                        c,d=polygon[j],polygon[(j+1)%len(polygon)]
                        self.assertFalse(cross(a,b,c)*cross(a,b,d)<-1e-6 and cross(c,d,a)*cross(c,d,b)<-1e-6)
                yy,xx=np.where(inside)
                from prepare_ninth_throne import world
                occupied=world(image,hull['center'],np.column_stack([xx,yy]))
                self.assertGreaterEqual(hull['collisionRadius'],np.linalg.norm(occupied,axis=1).max())
                self.assertGreaterEqual(hull['shieldRadius'],np.linalg.norm(occupied-np.array(hull['shieldCenter']),axis=1).max())
                self.assertTrue(all(a['distance']<3 for a in e['interpolatedMountAdjustments']))

if __name__=='__main__':unittest.main()
