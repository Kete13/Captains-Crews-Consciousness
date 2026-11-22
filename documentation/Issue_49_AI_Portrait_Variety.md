# Issue #49 - AI Officer Portrait Variety built into Notable Crews

> **Superseded in part by #62:** cores no longer receive a variety portrait automatically; portraits are worn by personalities (player and enemy). The art, sprite ids and temperament table below are unchanged. See `Issue_62_AI_Personalities.md`.

Refs #49. No version bump applied; **0.24.0 is proposed** (new feature). `gameVersion` stays `0.98.5a-RC8`.

## What was integrated

The supplied pack (AI Officer Portrait Variety, mod id `ai_officer_portrait_variety`, 0.5.3-prototype) is now part of Notable Crews. Nothing about the approved art or the approved portrait-to-personality table was redesigned.

| Item | Where |
| --- | --- |
| 60 portraits (Gamma / Beta / Alpha x 20) | `graphics/portraits/ai_variety/<tier>/<tier>_NN.png`, byte-identical to the pack (sha256 checked against the pack manifest) |
| Sprite registration | `data/config/settings.json`, ids `aipv_<tier>_NN` |
| Personality table | `data/config/kete_ai_portrait_personalities.json` (a different file name from the standalone's, so the two never collide) |
| Logic | `src/kete/fo/AiVariety.java`, hooked from `legendaryhulls.HeroPlugin` (`onApplicationLoad`, `onGameLoad`, `pickShipAI`) |
| Switches | Luna, Command Crew tab, "AI Portrait Variety" |
| Pack documents, contact sheet, manifest | `documentation/AI_Portrait_Variety/` |

## Behaviour preserved

- A Gamma, Beta or Alpha core draws one portrait from **its own tier** and keeps it. A core that already holds a portrait of its tier keeps it (the texture is reloaded each session).
- Each portrait has a fixed personality (timid, cautious, steady, aggressive, reckless). The AI core tooltip shows "Personality: ..." and "This core's behavioural profile is linked to its portrait."
- Combat AI follows the portrait personality (`pickShipAI` at `MOD_SET`). Fighters, stations, modules, Threat and Dweller ships and unsupported cores are left alone.
- Turning the personality switch off restores the personality the core had before. A personality changed by someone else in the meantime is not overwritten.
- If a texture cannot be loaded, nothing is assigned (no blank portrait) and it is retried.
- Gamma 19-20 (the feral-looking pair), Beta 20 and Alpha 20 keep their approved `reckless` personality.

## Human pools

Human officer portraits come from faction files and `kete_portrait_sources.json`; nothing there mentions the variety folder and `OfficerPortraits` does not consult it. A test enforces this, so AI portraits cannot leak into human or player pools.

## Fractured

The supplied pack has **no separate Fractured category**: only Gamma, Beta and Alpha, 20 each. The feral gamma portraits (gamma 19-20) remain in the Gamma pool, exactly as the pack ships them. The core-to-tier map (`coreTiers` in the config) is data, so a modded fractured-gamma core id can be assigned a tier without code. Tell me which portraits or core id should count as Fractured if you want different behaviour.

## Coexistence with the standalone mod

If `ai_officer_portrait_variety` is enabled together with Notable Crews, Notable Crews' variety hooks **stand down** (one line in `starsector.log`) and the standalone does all the work, so officers are never processed twice and the combat override is never applied twice. Asset paths and sprite ids are identical, so the duplicate registrations are harmless. Notable Crews has no dependency on the standalone.

## Existing saves and retirement of the standalone

Portrait paths, sprite ids and memory keys (`$aiPortraitVarietyAssigned`, `$aiPortraitVarietyVersion`, `$aiPortraitVarietyTier`, `$aipvOriginalPersonality`, `$aipvAppliedPersonality`) are the same as the standalone's. Existing captains therefore keep their portraits and personalities with no migration.

To retire the standalone: save, quit, disable or delete `ai_officer_portrait_variety`, keep Notable Crews enabled, load the save. Starsector may warn that a mod used by the save is missing; this is expected. Settings of the standalone are not carried over; use the Luna switches below.

## Switches (Luna, Command Crew tab)

| Setting | Default |
| --- | --- |
| Varied AI core portraits | on |
| Portrait-linked personalities | on |
| Portrait personality in combat | on (matches the standalone) |
| AI portrait debug log | **off** (the standalone logged by default) |

Settings are read when a game loads.

## For the Gamma subroutine portrait (issue #48)

`AiVariety.tierPortraits("gamma")` returns the 20 Gamma portraits, ready to replace the commodity icon pool. This is not done here (separate change).

## Provenance

The pack's `mod_info.json` gives its author as "Custom portrait pack". No authorship is claimed here beyond that.

## Verification performed

- `AiVarietyTests` (4175 checks): 60 files present, 256x256, distinct, sha256 equal to the manifest, each registered in `settings.json`, no other id points at the folder; config validity (invalid value, unknown tier, missing entries); selection stays in tier, all 20 reachable per tier, stable, existing portrait kept, wrong tier replaced, unsupported cores untouched, texture failure; personality apply/restore; `pickShipAI` exclusions, priority and toggles; standalone stand-down; no human-pool references; no dependency in `mod_info.json`; Luna rows have 9 columns.
- Mutation-checked (each makes the suite fail): wrong-tier pool, always rerolling, texture failure still assigning, no stand-down, modules/fighters not excluded, wrong priority, no restore, overwriting foreign changes, combat switch ignored, config validation removed.
- Compiled against the real API jar with `-source 8 -target 8` and `--release 8`.

## Not verified (no game engine launched)

Portraits actually rendering in game; the combat personality override (the pack README also lists it as untested); AI core tooltip layout; Luna display; behaviour with the standalone really installed; loading a save made with the standalone.

## In-game checklist

1. New game or load: install Gamma, Beta and Alpha cores; each captain shows a portrait from its tier, none blank.
2. Reload: same portraits. Check Fractured-looking Gamma 19-20 appear as Gamma.
3. Core tooltip shows "Personality: ..." matching the portrait table (`documentation/AI_Portrait_Variety/Portrait_Personalities.csv`).
4. Buy or find AI cores and enemy AI fleets: portraits appear; no AI portraits among human officers or in the player portrait picker.
5. Combat: a reckless-portrait ship behaves aggressively; fighters, stations, modules unaffected.
6. Turn the personality switch off, reload: personalities return to the originals.
7. Load a save made with the standalone, with the standalone disabled: portraits and personalities unchanged.
8. Enable both mods: log has the stand-down line, no duplicate behaviour.
9. `starsector.log`: no texture or AiVariety errors.
