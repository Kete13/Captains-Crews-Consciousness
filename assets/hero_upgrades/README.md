# Runtime registration

All 36 approved upgrade stages now have native custom hull skins and standard-hull MagicLib paintjobs. See [registration notes](../../documentation/Hero_Upgrade_Registration.md) and the [stage manifest](../../data/config/ccc_hero_upgrades.json). Earlier approval notes below describe the artwork at concept review; full-size source masters are preserved. Timed missions are implemented in the follow-on #122 branch; see [mission notes](../../documentation/Hero_Upgrade_Missions.md). In-game acceptance remains outstanding.

# Approved hero upgrade ship concepts

Kete approved the Black Ledger and Ironbound pairs on 27 November 2026. Each upgraded ship requires TWO assets:

1. Standard-hull paintjob: preserve the existing base silhouette.
2. Captain-specific custom hull: may alter nonfunctional armour, fairings and silhouette. Every weapon hardpoint and engine must remain untouched, including position, orientation and size.

All supplied PNGs are source-resolution visual concepts, not final game sprites. Final implementation must register against the original hull and verify every weapon and engine location, bounds, sprite dimensions, transparency and lighting. Approval is visual; no in-game validation is claimed. No active gameplay files are modified here.

## Black Ledger (10 PNGs)

The five existing `*_concept.png` files without `_custom` are the standard-hull paintjob concepts. Chen uses the approved stronger crimson revision.

| Captain | Hull | Paintjob | Custom hull |
| --- | --- | --- | --- |
| Octavian Rehn | Odyssey | black_ledger/black_ledger_odyssey_concept.png | black_ledger/black_ledger_odyssey_custom_concept.png |
| Ilya Chen | Medusa | black_ledger/redacted_medusa_concept.png | black_ledger/redacted_medusa_custom_concept.png |
| Ilya Chen | Fury | black_ledger/redacted_fury_concept.png | black_ledger/redacted_fury_custom_concept.png |
| Dax Mercer | Hammerhead | black_ledger/final_notice_hammerhead_concept.png | black_ledger/final_notice_hammerhead_custom_concept.png |
| Dax Mercer | Eagle | black_ledger/final_notice_eagle_concept.png | black_ledger/final_notice_eagle_custom_concept.png |

## Ironbound (8 PNGs)

Olive green armour, worn ivory panels, burnt-orange markings. Broken Spear uses the approved stronger-green Heron revision.

| Captain | Ship | Progression | Asset stem (both `_paintjob_concept.png` and `_custom_concept.png`) |
| --- | --- | --- | --- |
| Roland Harker | Iron Oath | Mora → Legion | ironbound/iron_oath_legion |
| Branka Drazic | Last Bastion | Centurion → Enforcer | ironbound/last_bastion_enforcer |
| Branka Drazic | Last Bastion | Enforcer → Dominator | ironbound/last_bastion_dominator |
| Gideon Shaw | Broken Spear | Condor → Heron | ironbound/broken_spear_heron |

See `black_ledger/README.md` for the approved mission cycle. Upgrade timing and custom ship stats remain pending implementation. No mission code, version bump, build or playtest is included.

## Ghost Convoy (8 PNGs)

Approved on 27 November 2026. Navy panels, weathered sand/ivory framing, pale chevrons. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Rhea Vance | Ghostrunner | Falcon → Conquest | ghost_convoy/ghostrunner_conquest |
| Tomas Greaves | False Manifest | Mule → Venture | ghost_convoy/false_manifest_venture |
| Jett Halden | Needle's Eye | Kite → Falcon | ghost_convoy/needles_eye_falcon |
| Mavis Tolland | Dead Drop | Buffalo → Colossus | ghost_convoy/dead_drop_colossus |

Venture and Colossus custom concepts use the approved second revisions: Venture has a long split prow and broad cargo shoulders; Colossus has a wedge cargo bow and large side cargo pods. Superseded subtle custom variants are omitted.

The Conquest images retain a visible backdrop/halo and need background cleanup. All concepts require exact game-sprite fitting, original hardpoint/engine registration and edge/bounds checks before use. No claim of game readiness or playtesting.

## Drowned Choir (4 PNGs)

Approved 27 November 2026. Worn ivory armour, dark teal insets and cyan lights. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Selene Arct | First Voice | Aurora → Odyssey | drowned_choir/first_voice_odyssey |
| Unit ECHO-7 | Second Voice | Manticore → Eagle | drowned_choir/second_voice_eagle |

Custom Odyssey: split sensor prow and curved peripheral fairings. Custom Eagle: angular shoulder structures and neural-processing housing. Final sprite fitting must preserve original hardpoints/engines; these remain visual concepts, not tested game assets.

## Murder of Crows (10 PNGs)

Approved 27 November 2026. Charcoal armour, worn ivory wing markings, restrained crimson on Corvin/Vesper. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Corvin Rook | The Gallows | Eagle → Conquest | murder_of_crows/gallows_conquest |
| Vesper Kade | Carrion | Wolf → Fury | murder_of_crows/carrion_fury |
| Silas Venn | Raven | Wolf → Falcon | murder_of_crows/raven_falcon |
| Mira Quill | Jackdaw | Wolf → Fury | murder_of_crows/jackdaw_fury |
| Tamsin Grey | Magpie | Wolf → Falcon | murder_of_crows/magpie_falcon |

All custom hulls use the final approved raven-feather revisions: overlapping tapered metal feather armour, swept wing forms and beak-like prows inspired by the original Gallows Eagle. Earlier non-feather custom concepts are superseded and omitted. Hardpoints and engines must remain untouched during production fitting; exact alignment has not been validated. These are visual concepts, not game-ready sprites.

## Kade and Holt (4 PNGs)

Approved 27 November 2026. Oxblood-red panels, worn ivory framing and gunmetal mechanisms. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Esme Kade | Bloodhound | Wolf → Fury | kade_and_holt/bloodhound_fury |
| Darius Holt | Headsman | Sunder → Champion | kade_and_holt/headsman_champion |

Bloodhound uses the final approved canine revision: blunt muzzle-like prow, recessed sensor eyes and long swept ear-shaped fairings. Earlier long-spike Fury concept is superseded and omitted. Headsman uses broad axe-shaped shoulder armour. Exact hardpoint/engine alignment remains pending production sprite fitting. No gameplay integration or playtest is claimed.

## Individual captains: Sable, Mateo and Nyx (8 PNGs)

Approved 27 November 2026. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Sable Okonkwo | Widow's Wake | Omen → Medusa | individuals/sable/widows_wake_medusa |
| Sable Okonkwo | Widow's Wake | Medusa → Aurora | individuals/sable/widows_wake_aurora |
| Mateo Rook | Red Ledger | Hammerhead → Eagle | individuals/mateo/red_ledger_eagle |
| Nyx Serrano | Afterimage | Medusa → Aurora | individuals/nyx/afterimage_aurora |

Sable: near-black, smoky violet and silver web markings; custom hulls have arachnid-inspired sensor fairings. Mateo: weathered crimson, silver spine, reinforced mercenary armour. Nyx: lavender with offset layered blade-like armour and a split prow. Kete reselected the original layered custom Aurora after reviewing the wave variants; the exact selected image is now the approved custom asset. Sine-wave, bulky and slim wave revisions are superseded. Exact hardpoint/engine alignment remains pending production fitting. Concepts only, no gameplay integration.

## Individual captains: Juno, Elias and Petra (8 PNGs)

Approved 27 November 2026. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Juno Rask | Last Laugh | Afflictor → Harbinger | individuals/juno/last_laugh_harbinger |
| Juno Rask | Last Laugh | Harbinger → Doom | individuals/juno/last_laugh_doom |
| Elias Finch | Saint Elmo | Tempest → Fury | individuals/elias/saint_elmo_fury |
| Petra Korr | Undertow | Manticore → Dominator | individuals/petra/undertow_dominator |

Juno: amethyst phase livery and matching crescent custom armour across both stages. Elias: weathered copper/slate storm livery and induction-vane custom hull. Petra: deep teal/copper artillery livery and broad reinforced artillery shoulders. Production fitting must preserve exact hardpoint, engine and phase-coil alignment. Concepts only; not game-ready or playtested.

## Individual captains: Mei, Silas Wren, Ivo and Dacre (8 PNGs)

Approved 27 November 2026. Each stem has `_paintjob_concept.png` and `_custom_concept.png` versions.

| Captain | Ship | Upgrade | Stem |
| --- | --- | --- | --- |
| Mei Arakawa | Paper Tiger | Monitor → Eagle | individuals/mei/paper_tiger_eagle |
| Dr. Silas Wren | Needle | Hyperion → Aurora | individuals/silas_wren/needle_aurora |
| Dr. Ivo Reznik | The Last Witness | Harbinger → Doom | individuals/ivo/last_witness_doom |
| Commander Tamsin Dacre | The Quietus | Shrike → Fury | individuals/dacre/quietus_fury |

Paper Tiger: jade/ivory defensive folded armour. Needle: violet precision spatial-field vanes and split prow. Last Witness uses the final cohesive ivory research-hull revision with continuous faceted shells, recessed instrument channels and integrated archive housing; earlier bolted-on custom version is superseded. Quietus: slate-blue faceted signal-suppression fairings. Exact hardpoint, engine and phase-coil registration remains pending production fitting. Concepts only; not integrated or playtested.


## Ysabet: Saint of Ashes (4 PNGs)

Approved Enforcer II and Dominator III standard paintjobs and custom rescue hulls are under `individuals/ysabet/`. The Enforcer custom master is the final revision with clear aft exhausts; the superseded obstructed version is excluded. Native preparation retains stock weapon mounts and exhaust regions.

