# Installation and updates

## Requirements

| Item | Requirement |
|---|---|
| Starsector | 0.98.5a-RC8, as declared in current mod metadata |
| Required dependency | LunaLib |
| Optional | MagicLib for manual livery application and unlocks; Convergence for Ilyra Sable's external recruitment |
| CCC | A packaged build containing `mod_info.json`, `jars/HeroHulls.jar`, `data` and `graphics` |

1. Install LunaLib in `Starsector/mods`.
2. Extract the packaged CCC mod into `Starsector/mods`.
3. Check that `mod_info.json` is directly inside the mod's folder, rather than inside an extra nested folder.
4. Enable **LunaLib** and **Captains, Crews & Consciousness** in the launcher.
5. Load your campaign and open **Intel → Fleet management → Command Crew**.

The internal mod ID remains `legendary_hero_hulls`. Older folders and resources may still use HeroHulls or Notable Crews names; do not install those as separate copies of CCC.

## Updating an existing campaign

Back up your save, quit Starsector, replace the old mod folder with the new packaged version, and enable only one copy. Campaign services register when a save loads; a new campaign is not required by that registration. Follow any release-specific migration notes.

Avoid mixing files from multiple releases. Removing CCC from a save after its ships or other content have entered the campaign is unsupported.

The source archive is intended for development; prefer the packaged build linked by the maintainer. [Build instructions](https://github.com/Kete13/Captains-Crews-Consciousness/blob/main/documentation/BUILDING.txt) explain rebuilding from source. The metadata declares LunaLib as the required dependency; optional integrations should not be confused with installation requirements.

See [Troubleshooting](Troubleshooting) for missing Intel entries and load errors.

## Version and current main

The repository metadata is **0.84.0**, which includes the expanded AI personality pools, personality-linked Remnant liveries, the new groups and the voice playback hook. A zip with an older version label will not contain them, and `main` can be ahead of the latest zip. Use [Recent changes](Recent-Changes) to see what this wiki includes, and check the maintainer's packaged release rather than assuming every source-branch feature is already in your installation.

Eight captains moved from cautious/timid to steady, and already-saved copies are migrated once. Aurelian also settles to steady after his first upgrade. Replacing CCC updates the artwork and mission-marker presentation without changing the identity of your recruited captains. Sol Renn's saved display name is an exception: existing recruited copies may retain his old title.

AI artwork updates include reassigned pools and revised temperament assignments. New personality draws follow the current configuration; existing saved portraits, matrices and roster identities are preserved. Base-game Remnant paint requirements follow core type rather than old portrait filenames. See [AI personalities](AI-Personalities) and [AI liveries](AI-Liveries).
