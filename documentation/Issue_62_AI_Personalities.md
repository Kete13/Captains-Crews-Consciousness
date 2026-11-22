# Issue #62 - AI Personalities: records, roster, invoke/detach and the AI Ships tab

Refs #62 (child of #55; design in `Issue_55_AI_Personalities_Design.md`). No version bump applied; **0.25.0 is proposed** (new feature; 0.24.0 was proposed for #49). `gameVersion` stays `0.98.5a-RC8`.

## What it does

**AI Ships tab.** The Crew board now has four tabs: Fleet & Crew, **AI Ships**, Officer Roster, Recruit / promote. A ship is listed in AI Ships if it is an automated hull or its captain is an AI core; every other ship stays in Fleet & Crew. AI cores cannot captain human-crewed ships, so no ship is in both. Fleet & Crew no longer shows the AI Subroutines panel; it moved to AI Ships, beside the new personality panel.

**Personalities.** A personality is a saved record: id, name, portrait, core type, temperament, status (Roster or Active), ship, history. It is not an inventory item and costs nothing to invoke.

### How personalities come about (revised after review)

- **Unbound cores keep the default captain portrait.** Nothing hands out portraits automatically any more; a core only wears a variety portrait while it wears a personality.
- **Personalities develop.** A core that has served **30 days** on a ship without a personality (Luna setting "Service days before a personality develops", 1-365) triggers an event: a dialog shows **three directions** side by side (face, name, temperament and a line describing it). The player picks one; that personality is created, joins the roster and takes command. "Not now" leaves a **Develop a personality...** button on the ship's panel in AI Ships. Service counts per core (a replacement core starts again), not while mothballed, and stops once the core wears a personality. Each personality therefore takes one period; the previous "Generate new" button is gone.
- **Existing personalities are assigned at once.** Once you have a few, "Invoke an existing personality..." puts any compatible one on any ship with a matching core immediately, with no waiting.
- **Directions steer.** The three directions have different temperaments by slot: **option 1 is aggressive or reckless, option 2 is steady or cautious, option 3 is any remaining temperament**. Every portrait has a fixed temperament and a direction always wears a matching face: Gamma/Beta/Alpha use the approved table, and all 152 modded portraits (14 pools) now have one too, assigned by how each face looks (`temperaments` in `data/config/kete_ai_core_portraits.json`, validated on load; an incomplete table disables the modded pools only). Unused faces come first, and a temperament that has an unused face is preferred. A temperament no face in the pool wears is not offered. Cores with no pool (for example Omega) keep their own portrait and receive a name and temperament.
- **Modded AI portraits are built in** (moved from the Modded Portrait Variety pack, author Kete): 152 portraits in 14 pools for Chronos, Cosmos, Seraph, Primordial, Neuro, Exo, Daemon, Archdaemon, the three Zea boss cores, Sliver, Echo and Annex cores (`data/config/kete_ai_core_portraits.json`, paths identical to the pack). By default a Chronos core shows its normal Chronos portrait; after development it takes a pool portrait. These portraits are never in human or player pools (test-enforced).
- **The development dialog shows the ship.** Beside the three faces, the dialog names the ship and hull and shows the hull sprite (scaled to fit, never distorted; the dialog works without it if the sprite cannot load).
- **Each notable captain adds an officer slot.** Recruiting a notable (Legendary) captain raises your officer limit by one (a stat modifier per captain, applied once), so they join active, take their ship and can be reassigned later. Existing saves get the slots on load. If the fleet is still over the limit (older saves, other mods), the limit is raised to cover the excess so no officer is locked out of reassignment; the cover shrinks as officers leave. The 0.16.0 reserve-on-overflow rule no longer applies.
- **More tier portraits.** 56 further Gamma/Beta/Alpha portraits (24/15/17, including 9 Fractured-style ones spread across the tiers) continue the numbering from 21 (`documentation/AI_Portrait_Variety/Expansion_56.md`), so Gamma offers 44, Beta 35 and Alpha 37. Each has a fixed temperament in the table; the original 60 are unchanged. Tier sizes are read from the table, so more can be added the same way.
- **Timid is removed.** The temperaments are cautious, steady, aggressive and reckless. No portrait is timid (the 4 Gamma/Beta/Alpha and 21 modded portraits that were timid are now cautious), it is never offered, and older saves that stored timid read as cautious.
- **Named characters keep themselves.** Named characters (Sierra and Seraph of the Dustkeepers, from Secrets of the Frontier) never develop a personality: no 30-day event, no portrait overlay, no roster personality can be invoked onto them, and as enemies they keep their own name, portrait and temperament. They still develop subroutines like any AI core. A core counts as named when its id contains a token in `namedCoreTokens` (default `sierra`), is listed in `namedCoreIds`, or its captain is called exactly one of `namedCoreNames` (default Sierra, Seraph, Sierra-Nought-Bravo, Ardent-Annex-Seraph). The **Seraph Core** item (RAT) is an ordinary core with its own portrait pool; the exact-name match avoids catching it. I could not read the real ids from the mod, so edit these lists if a character is missed.
- **Enemy AI captains have personalities.** Non-player AI core captains in the player's current location receive one on sight, once: a name, a portrait from their core's pool (Gamma/Beta/Alpha/modded) or their own portrait (other cores), and a temperament that drives their combat AI. Seeded by the core person's id so it is stable across reloads, never on the player's roster. Enemy cores that already carry a standalone-mod portrait keep it.
- **Saves.** Player cores that earlier versions of this mod (or the standalone variety mod) already gave a portrait become personalities on load, so saved captains keep their look; detaching one returns the core to its default portrait, name and original temperament.

| Action | Where | Result |
| --- | --- | --- |
| Develop | event dialog, or AI Ships > "Develop a personality..." | Choose one of three directions; the personality takes command |
| Invoke | AI Ships > "Invoke an existing personality..." | Lists the personalities of this core type; available ones have an Invoke button |
| Detach | AI Ships > "Detach personality" | Back to the roster; the core wears its default look again |

- **Overlay.** The vanilla core captain is re-skinned from the record (name, portrait, temperament); the core's own look is saved once and restored on detach. The record is authoritative and is reapplied on every check.
- **One ship at a time.** An active personality cannot be invoked elsewhere (the message names the ship). A ship takes one personality at a time.
- **Compatibility** is by core type id (Gamma, Beta, Alpha, Omega, Seraph, any modded type), never by commodity stack.
- **Core removed or replaced, or core type changed:** the personality is detached and returned to the roster, never lost; reinstalling a compatible core allows re-invoking (never automatic).
- **Storage:** a ship in storage keeps its personality. An unknown storage answer changes nothing.
- **Ship lost:** after 3 consecutive checks missing from fleet and storage the personality returns to the roster ("survived the loss"). It is never deleted.
- **Copies and orphans:** a captain carrying an id it does not own is cleaned; the owner keeps the personality.
- Save data: `nc_ai_personalities_v1` (roster and service counters) in the sector persistent data; history capped at 20 entries each.

### Intel screen faces

Faces are large on the AI Ships tab: 140 px for the selected ship's captain and for the three development choices, 96 px in the ship list and in the invoked and available lists (previously 40 px). The Fleet & Crew and Officer Roster tabs are unchanged in this issue.

## Cores from the Intel screen (added after review)

The AI Ships tab also manages the **physical cores**, not just personalities.

- The right pane shows "AI cores in cargo" (counts per type, including modded cores).
- A ship with no core shows **Install <core>** buttons, one per type you hold. Installing takes one core from cargo and makes a core captain through the game's own core plugin, so portrait variety and modded cores apply. It is refused if the ship is not an automated hull (AI cores cannot captain human-crewed ships), if an officer is already captain (never replaced), if a core is already installed (remove it first) or if you hold none.
- A ship with a core shows **Remove <core> (return to cargo)**. The core goes back to cargo, any personality on it returns to the roster, and Subroutine sets are preserved and go inactive (as before).
- **Invoked personalities** is a list of every active personality with its ship, core type and temperament, with a button that selects that ship. **Available personalities** lists the rest.
- Core detection: the four vanilla ids, any commodity tagged `ai_core`, and any commodity whose id ends `_core`. The `ai_core` tag is an assumption (no game data here); the id rule covers modded cores such as Seraph either way.

## Not in this issue

- Subroutines are **not** re-bound yet (#63): they stay keyed by ship + core type, and a test confirms invoking and detaching leave Subroutine records untouched.
- No combat chatter (#64). Combat temperament is the #49 override, now driven by the personality's temperament (player and enemy). If the standalone AI Officer Portrait Variety mod is enabled the combat override stands down, and that mod will still hand out its own portraits; disable it to use this system.
- Machine-faction officer pools of the Modded Portrait Variety pack (Enigma, Domain Resurgent, The Mess, Abyssal Horror, Dawn/Dusk/Elysians, Allmother, Dustkeepers) are not moved: they are faction officers, not AI cores. Say if you want them too.

## Interaction with #49 (changed)

#49 gave every Gamma, Beta and Alpha core a random variety portrait on arrival. That is replaced: unbound cores show the default captain portrait, and variety portraits belong to personalities (player and enemy). The portrait art, sprite ids and the temperament table are unchanged. Saves made with #49 or the standalone mod are carried over (see Saves above).

## Verification performed

- `AiPersonalityTests` (684 checks) and `AiVarietyTests` (1536 checks, including the 152 modded portraits): classification and the two tab lists (no ship in both); candidates (three distinct, slot rules 1/2/3 for every core type, portrait matches temperament for tiers and all modded pools, uniqueness, unused first); invoke/detach (overlay, restore, no cargo or credit change); single assignment, compatibility, refusals; reconcile (core replaced, type changed, core removed, overlay reapplied); ship loss with the 3-check debounce, storage and unknown storage; Subroutine records untouched; duplicate and orphaned claims; save round trip and repair; tab wiring; core install/remove (cargo accounting, refusals, failing factory consumes nothing, personality and subroutines on removal, Intel wiring); the 30-day development event (counter, event once, steering, choice applied, no service while mothballed or bound, replacement core restarts, roster personalities invoked at once); enemy personalities (stable, pools, legacy portraits kept, never replacing a player's); legacy migration and default restore; modded pool integrity (152 files, 256x256, distinct, registered, mapped, never in human sources).
- Mutation-checked (each makes the suite fail): automated or AI-core classification dropped, double assignment, core type ignored, no restore on detach, detach deleting, no debounce, storage or unknown treated as loss, loss leaving it active, replaced core keeping the lock, duplicate claims kept, overlay name not applied, precheck dropped, history uncapped, temperament not from the table, tab split not applied; core not consumed or not returned, human ships taking cores, officer replaced, double core, no cargo check, consume-before-success, non-core captain accepted, unknown id accepted, personality kept on removal, empty types listed; same temperament offered thrice, option 1 not aggressive/reckless, option 2 not steady/cautious/timid, modded temperament table ignored or unvalidated, portrait ignoring temperament, used faces repeated, no modded pool, mothballed or bound cores serving, development without service, counter not consumed, offer repeated, stale counters, enemy personality repeated, replacing a player's personality, enemy master switch, non-core captains, legacy portrait overwritten, legacy keys kept on detach, default not restored, unbound core getting combat AI, updater dropping enemies.
- Full sweep: same 18 pre-existing failures as `main`. Compiles with `--release 8`. Jar rebuilt with `build.sh`.

## Not verified (no game engine launched)

The development dialog (three faces via the second and third person slots), how the enlarged faces lay out, whether an enemy AI captain's new name and portrait show in fleet and encounter screens, whether enemy captains created outside the player's current location are reached when you arrive, whether the combat AI override takes enemy temperaments, and the `ai_core` assumption. How the AI Ships tab and the personality panel draw and lay out; the clickability of the new buttons and rows; whether the vanilla core captain accepts a new name and portrait and keeps them across save/load, Refit and the fleet screen; whether installing through the core plugin and `setCaptain` behaves like the vanilla assign dialog (fleet sync, CR), the `ai_core` commodity tag, whether removing and reinstalling a core makes a new person object (the design does not depend on it); the real storage lookup; behaviour with other mods touching AI captains.

## In-game checklist

0. Install a core and wait 30 days (or lower the Luna setting): the event dialog shows three faces; pick one and check the captain changes everywhere. Before that the core shows its default portrait. Look at enemy Remnant/Chronos AI captains: each has a name, face and behaviour.
0b. Carry a Gamma and a Beta core. AI Ships > an automated ship with no core: Install buttons list them; installing takes one from cargo and the ship shows the core. Remove returns it to cargo. A human-crewed ship never appears there.

1. Open Intel > Command Crew: four tabs. Fleet & Crew lists only human-crewed ships; AI Ships lists automated ships and AI-captained ships, none in both.
2. AI Ships > select an AI-captained ship > Invoke personality... > Generate new: three choices with portraits; Choose one. The captain's name and portrait change everywhere (fleet screen, Refit, tooltip, combat) and stay after save/load.
3. The roster section lists it as Active on that ship. Try invoking it on a second ship of the same core type: refused with the ship's name.
4. Detach: the core's original name and portrait return; the personality shows Available.
5. Invoke the same personality again on the same or another matching ship.
6. Remove the core in Refit: the personality returns to the roster with a message. Put a core back: nothing is invoked automatically.
7. Swap to a different core type: the personality detaches. Beta/Alpha/Gamma candidates use their own portraits; Omega/Seraph keep the core's portrait.
8. Store the ship, then retrieve: still active. Lose or scrap the ship: after a few checks the personality is back on the roster.
9. AI Subroutines panel: still shown on AI Ships, authorise and portraits work as before; Fleet & Crew no longer shows it.
10. `starsector.log`: no AiPersonality exceptions.
