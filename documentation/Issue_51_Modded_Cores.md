# Issue #51 - Modded AI cores in the AI Subroutine system

Refs #51. No version bump is included; the maintainer decides (suggest 0.23.1).

## Behaviour
- Any AI core is eligible, whatever mod adds it. Eligibility is "the captain is an AI core with a core id"; there is no list
  of vanilla cores. Sets are keyed by ship and core type id, so each modded type gets its own set and the preserve/reactivate
  rules from #48 apply to it. (The old wording of this issue, "removal destroys the pairing", is superseded by that rule.)
- Player and NPC AI ships both work. Unknown core types are generated as the top NPC tier (2 to 3).
- Native skills, personalities and automation of any core are never read or written; subroutines only add their own
  `kete_ai_*` stat entries.
- **Strength by grade** (the three-slot cap never changes): gamma 1.0, beta 1.25, alpha 1.5, **omega 1.75** (new, above
  alpha by the maintainer's decision), any other modded core such as Seraph 1.0.

## Maintainer testing
The maintainer reports Seraph and the other modded cores as tested in game and approved. Oddish's Omega Cores Everywhere
was not named in that report, and I could not find documentation for it, so its behaviour is not independently confirmed.

## Verification
- Builds with `build.sh`; `--release 8` compile is clean.
- `AiSubroutineTests`: strength ordering (omega above alpha, Seraph and unknown at base), the exact omega and Seraph
  bonuses, and every specialisation at omega strength leaving all multipliers positive.
- Full sweep: same pre-existing failures as `main`.

## Not verified (game not launched)
The omega values in game, and Omega cores obtained through Oddish's mod.
