# Captain Ilyra Sable — Unbroken Vigil

Approved CCC notable Severed captain art, 2026-12-05. Former working name: Mara Venn; concept title: The Last Watch.

Read the [complete character, ship and encounter design](../../../documentation/Ilyra_Sable_Unbroken_Vigil_Design.md) for the backstory, recruitment clue and emergence scene, ability concept, visual direction and open implementation questions.

## Approved assets

### Ilyra Sable

Final fitted officer top with top button open; latest face composite, previous hair/body, stern scarred appearance.

![Captain Ilyra Sable](captain-portrait.png)

### Unbroken Vigil

Personalized base Severed Onslaught with ivory/burgundy paint, engineering armour, hazard-marked hatches and watch emblem. The previous blue/chrome and flesh-remnant trials are superseded.

![Unbroken Vigil](severed-onslaught.png)

### Shared ability crest

Approved for personal and ship abilities: a locked bulkhead, emerald light and broken alien lattice. Signature ability working concept: **Still Occupied**.

![Still Occupied crest](still-occupied-crest.png)

Full-resolution source PNGs; game-size exports and integration remain separate. Hashes in [manifest.json](manifest.json). Stable directory path retained from the working concept title.

## Game-size exports

Made 2026-12-05 from the approved sources above (Lanczos resize; the transparent ones resized with premultiplied alpha so no dark fringes).

| Source | Game file | Size |
|---|---|---|
| `captain-portrait.png` | `graphics/portraits/legendaryhulls/52_ilyra_sable.png` | 256×256 RGB, same as the other notable captains (52 is her planned roster index) |
| `still-occupied-crest.png` | `graphics/hullmods/crest_lh_ilyra_sable.png` | 64×64 RGBA, same as the other `crest_lh_*` skill/ship icons |
| `severed-onslaught.png` | Convergence repo: `graphics/ships/convergence/onslaught_base/unbroken_vigil.png` | 288×384 RGBA, the exact size of the base Severed Onslaught sprite |

The ship sprite shares the base Severed Onslaught's aspect ratio (3:4), so a uniform resize needs no padding. Its silhouette overlaps the base sprite by about 96 percent (mask IoU 0.961), so a skin of the base hull can inherit its hull geometry, weapon slots and engine slots without remapping. Not yet viewed in game.
