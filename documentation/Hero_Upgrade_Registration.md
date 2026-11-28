# Approved hero upgrade ships and paintjobs

Refs #120. Adds **36 distinct hero hull skins and 36 standard-hull MagicLib
paintjobs** from the 72 approved masters. `data/config/ccc_hero_upgrades.json`
is the complete stage-to-captain, hull, ship-name, variant and artwork manifest.
First upgrades use II; second upgrades use III. The original 47 hulls, encounter
roster and locked recruitment paintjobs are retained.

## Runtime setup

- Most custom `.skin` files inherit the donor hull's native weapon slots, engines,
  collision bounds, shields, stock statistics and built-ins. It has a separate
  hull ID, description, approved custom sprite, normal map and height map.
  Existing hero hullmods and explicitly customised systems carry over. Nyx and
  Jackdaw retain Phase Skimmer; Needle retains Phase Teleporter so their jump
  mechanics remain meaningful on the new hulls.
- `HeroCampaign.heroIndex` recognises upgrade aliases without extending the
  encounter arrays. Recovery protection, ownership, group identity and hullmods
  that resolve the hero index therefore see the original hero.
- `<hullId>_Hull` variants are deliberately **unarmed, refit-ready frames**, not
  combat loadouts. They carry the existing always-recoverable tag. The manifest
  supplies the intended ship name for the future mission grant; ordinary engine
  spawning may still choose a random ship name.
- The 36 new stock-hull liveries are earned when the corresponding custom upgrade
  is collected. Completed stages and owned custom upgrades are backfilled on
  load; previously unlocked liveries remain available.
  They are cosmetic only, with the stock alpha silhouette, mounts and exhausts.
  The 47 existing recruitment rewards remain locked under their existing rules.
  Without MagicLib the custom hull skins still exist, but the paintjob picker
  requires MagicLib. GraphicsLib lighting remains optional.
- Phase glow companions exist beside both sprites for the three phase stages.
  No existing hero IDs or sprites are replaced.

Timed upgrade missions are now implemented on the follow-on #122 branch; see
[mission flow and verification](Hero_Upgrade_Missions.md). The manifest supplies
the donor/custom hull and II/III name mappings. In-game acceptance remains pending.

## Reproduce the artwork

Run `python tools/prepare_upgrade_assets.py` with Pillow, NumPy and SciPy.
The script reads committed approved masters and native baseline sprites.
It fits native canvases, restores the declared original hardware regions and
clears aft exhaust regions. Standard liveries retain the exact stock alpha.
The custom Colossus uses piecewise affine registration to place its supporting
shoulders and narrower engine pods at the inherited mount/nozzle coordinates.
Its custom art is not just overlaid with detached stock fittings.

Lighting is derived from silhouette and plate regions rather than painted
brightness. The manifest records SHA-256 for all 72 masters and prepared sprites.
Custom silhouettes may extend beyond the inherited stock collision polygon;
collision geometry has not been redrawn. Full-size masters remain unchanged.

## Runtime jar and checks

A complete SDK source build uses the existing `build.sh` with Starsector,
LunaLib, MagicLib and GraphicsLib API jars. At initial registration those SDKs were unavailable. The follow-on mission
work located real API dependencies and recompiles the changed classes, including
the hero lookup, normally. A clean build of every unmodified source and a game
launch have **not** been performed.

The original registration Java 8 runtime was updated incrementally from the existing reviewed
jar: compile the dependency-free registry, then prepend its lookup to the
existing `HeroCampaign.heroIndex` method. All unrelated jar entries, all other
HeroCampaign methods, and its original roster initializer were checked to be
byte-for-byte unchanged. The offline patch tool is not bundled in the game jar.
This can be replaced by a normal SDK build without changing source behavior.

To reproduce that incremental update with an unmodified prior jar:

```sh
javac -source 8 -target 8 -d /tmp/ccc-upgrade-classes src/legendaryhulls/HeroUpgradeHulls.java
java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED tools/UpgradeJarPatch.java BEFORE.jar AFTER.jar /tmp/ccc-upgrade-classes
```

Verified checks:

```sh
python first_officer_tests/check_hero_upgrades.py
python first_officer_tests/check_hero_runtime_jar.py
java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED first_officer_tests/CheckUpgradeRuntime.java jars/HeroHulls.jar
```

The runtime test extracts the actual bundled pure lookup bytecode and static
roster into an isolated class, allowing JVM verification and execution without
game API fixtures. It tests all 36 upgrades, all 47 originals, damaged forms,
null and unknown IDs. It does not simulate combat or a game load.

## Required in-game acceptance

1. Load an existing save and a new campaign on 0.98.5a-RC8. Check no duplicate
   captain offers or missing assets. Confirm all original recruitment rewards
   remain locked/unlocked as before.
2. Spawn each manifest `variantId` through the developer console, refit it and
   inspect mount alignment, engine exhausts and custom lighting. These frames
   need weapons, vents/capacitors and carrier wings fitted before combat.
3. Preview the 36 liveries on their listed stock hulls in MagicLib. Confirm
   ordinary stock stats/slots and a clean silhouette, including phase effects.
4. Exercise original hero and group abilities on mixed original/upgrade fleets;
   check Nyx/Jackdaw skimming and Needle teleporting. Disable/recover upgrades
   after a won battle and confirm protection, ownership and persistent wrecks.

Keep #120 open for this acceptance. Suggested next release: **0.26.0**, subject
to maintainer approval; `mod_info.json` is unchanged at 0.25.0.

## Expanded hull exception and class names (#141)

Needle II uses a private Aurora-stat frame on a larger canvas, keeping its existing skin ID and world-space weapon/engine geometry. The manifest records its `geometryHullId` and `hardwareOffset`; its stock Aurora paintjob remains unchanged. See `Expanded_Needle_And_Hull_Names.md`. Upgrade classes retain the original descriptor plus the new donor class; II/III suffixes remain on personal ship names.

## Source-only custom rendering (#143)

The 35 non-Needle custom sprites now use concept-only resampling and registration, with no stock hardware overlays. Standard paintjobs and approved Needle II keep their accepted artwork. Dead Drop has a private expanded Colossus frame to preserve its transport concept while aligning hardware. See `Source_Only_Upgrade_Repair.md` and the four review sheets.
