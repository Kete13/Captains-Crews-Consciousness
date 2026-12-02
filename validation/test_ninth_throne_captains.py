"""Data checks for the Ninth Throne captains (Valeria 47, Aurelian 48): every asset the code names must exist."""
import csv, json, re, unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src/legendaryhulls"


def java_strings(path, name):
    text = (SRC / path).read_text(encoding="utf-8")
    body = re.search(r"\b" + name + r"\s*=\s*\{(.*?)\};", text, re.S).group(1)
    return re.findall(r'"((?:[^"\\]|\\.)*)"', body)


class NinthThroneCaptainData(unittest.TestCase):
    def test_starting_hulls_and_variants(self):
        heroes = java_strings("HeroCampaign.java", "HERO")
        self.assertEqual(heroes[47:52], ["ccc_nt_valeria_enforcer", "ccc_nt_aurelian_hammerhead", "ccc_nt_joint_invictus",
                                         "ccc_nt_valeria_retribution", "ccc_nt_aurelian_onslaught"])
        for hull in heroes[47:52]:
            self.assertTrue((ROOT / f"data/hulls/skins/{hull}.skin").exists(), hull)
            variant = json.loads((ROOT / f"data/variants/{hull}_Standard.variant").read_text())
            self.assertEqual(variant["hullId"], hull)
            self.assertEqual(variant["variantId"], hull + "_Standard")

    def test_portraits(self):
        for name in java_strings("LegendaryCaptains.java", "PORTRAIT")[47:52]:
            self.assertTrue((ROOT / f"graphics/portraits/legendaryhulls/{name}.png").exists(), name)
        for mate in ("jill", "jack"):
            self.assertTrue((ROOT / f"graphics/portraits/ninth_throne_{mate}_first_mate.png").exists(), mate)

    def test_signature_skills(self):
        rows = {r["id"]: r for r in csv.DictReader((ROOT / "data/characters/skills/skill_data.csv").open(encoding="utf-8")) if r.get("id")}
        orders = [r["order"] for r in rows.values() if r.get("order")]
        self.assertEqual(len(orders), len(set(orders)), "skill order values are unique")
        for skill, script in (("lh_sig_venom_first", "S47"), ("lh_sig_count_the_cost", "S48"), ("lh_sig_ninth_throne", "S49"),
                              ("lh_sig_throne_endures", "S49b"), ("lh_sig_kick_them", "S50"),
                              ("lh_sig_keep_her_flying", "S51")):
            if skill != "lh_sig_throne_endures":  # second signature, added by NinthThroneCaptains
                self.assertIn(skill, java_strings("CaptainRoster.java", "SKILL_ID"))
            self.assertEqual(rows[skill]["tags"], "npc_only")
            self.assertTrue((ROOT / rows[skill]["icon"]).exists(), rows[skill]["icon"])
            data = json.loads((ROOT / f"data/characters/skills/{skill}.skill").read_text())
            self.assertEqual(data["effectGroups"][0]["effects"][0]["script"], "legendaryhulls.NinthThroneSkills$" + script)

    def test_upgrade_hulls_exist(self):
        text = (SRC / "HeroUpgradePlans.java").read_text(encoding="utf-8")
        plans = re.findall(r'new Plan\((4[78]), (\d), "(\w+)", "(\w+)", "(\w+)", "([^"]+)"\)', text)
        self.assertEqual(len(plans), 5)
        for captain, stage, base, hull, variant, name in plans:
            self.assertTrue((ROOT / f"data/hulls/skins/{hull}.skin").exists(), hull)
            self.assertTrue((ROOT / f"data/variants/{variant}.variant").exists(), variant)


if __name__ == "__main__":
    unittest.main()
