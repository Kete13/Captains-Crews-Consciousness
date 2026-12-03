# Installation and updates

## Requirements

| Item | Requirement |
|---|---|
| Starsector | 0.98.5a-RC8, as declared in current mod metadata |
| Dependency | LunaLib |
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

See [Troubleshooting](Troubleshooting.md) for missing Intel entries and load errors.
