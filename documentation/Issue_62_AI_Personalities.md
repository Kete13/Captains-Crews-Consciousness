# Issue #62 - AI Personalities: records, roster, invoke/detach and the AI Ships tab

Refs #62 (child of #55; design in `Issue_55_AI_Personalities_Design.md`). No version bump applied; **0.25.0 is proposed** (new feature; 0.24.0 was proposed for #49). `gameVersion` stays `0.98.5a-RC8`.

## What it does

**AI Ships tab.** The Crew board now has four tabs: Fleet & Crew, **AI Ships**, Officer Roster, Recruit / promote. A ship is listed in AI Ships if it is an automated hull or its captain is an AI core; every other ship stays in Fleet & Crew. AI cores cannot captain human-crewed ships, so no ship is in both. Fleet & Crew no longer shows the AI Subroutines panel; it moved to AI Ships, beside the new personality panel.

**Personalities.** A personality is a saved record: id, name, portrait, core type, temperament, status (Roster or Active), ship, history. It is not an inventory item and costs nothing to invoke.

| Action | Where | Result |
| --- | --- | --- |
| Invoke | AI Ships > select ship > "Invoke personality..." | Lists the personalities of this core type (available ones with an Invoke button, active ones greyed with their ship) and "Generate new personality" |
| Generate | same list | Three candidates (name, portrait, temperament); choosing one creates it and invokes it |
| Detach | AI Ships > "Detach personality" | Returns it to the roster; the core gets its own name, portrait and temperament back |

- **Overlay.** The vanilla core captain is re-skinned from the record (name, portrait, temperament); the core's own look is saved once and restored on detach. The record is authoritative and is reapplied on every check.
- **One ship at a time.** An active personality cannot be invoked elsewhere (the message names the ship). A ship takes one personality at a time.
- **Compatibility** is by core type id (Gamma, Beta, Alpha, Omega, Seraph, any modded type), never by commodity stack.
- **Generation.** Gamma/Beta/Alpha candidates draw portraits from their #49 tier (unused first) and take the approved portrait temperament, stored on the record. Other core types keep the core's own portrait and temperament (a new name only). Names never repeat; a number is added when the list of 48 is used up.
- **Core removed or replaced, or core type changed:** the personality is detached and returned to the roster, never lost; reinstalling a compatible core allows re-invoking (never automatic).
- **Storage:** a ship in storage keeps its personality. An unknown storage answer changes nothing.
- **Ship lost:** after 3 consecutive checks missing from fleet and storage the personality returns to the roster ("survived the loss"). It is never deleted.
- **Copies and orphans:** a captain carrying an id it does not own (a duplicate claim, or a deleted record) is cleaned; the owner keeps the personality.
- Save data: `nc_ai_personalities_v1` in the sector persistent data (plain XStream-safe fields, versioned, repaired on load, history capped at 20 entries each).

## Cores from the Intel screen (added after review)

The AI Ships tab also manages the **physical cores**, not just personalities.

- The right pane shows "AI cores in cargo" (counts per type, including modded cores).
- A ship with no core shows **Install <core>** buttons, one per type you hold. Installing takes one core from cargo and makes a core captain through the game's own core plugin, so portrait variety and modded cores apply. It is refused if the ship is not an automated hull (AI cores cannot captain human-crewed ships), if an officer is already captain (never replaced), if a core is already installed (remove it first) or if you hold none.
- A ship with a core shows **Remove <core> (return to cargo)**. The core goes back to cargo, any personality on it returns to the roster, and Subroutine sets are preserved and go inactive (as before).
- **Invoked personalities** is a list of every active personality with its ship, core type and temperament, with a button that selects that ship. **Available personalities** lists the rest.
- Core detection: the four vanilla ids, any commodity tagged `ai_core`, and any commodity whose id ends `_core`. The `ai_core` tag is an assumption (no game data here); the id rule covers modded cores such as Seraph either way.

## Not in this issue

- Subroutines are **not** re-bound yet (#63): they stay keyed by ship + core type, and a test confirms invoking and detaching leave Subroutine records untouched.
- No combat chatter (#64). Combat temperament is the existing #49 override.
- Enemy and NPC AI captains are unchanged.

## Interaction with #49

Portraits and temperaments come from the #49 tier pools and personality table, so the portrait and the in-combat temperament agree. If the #49 personality switch is turned off, #49 restores the core's original temperament and this feature then reapplies the personality's; harmless but visible as a repeated write.

## Verification performed

- `AiPersonalityTests` (159 checks): classification and the two tab lists (no ship in both); candidates (three distinct, tier portraits, table temperaments, modded types, uniqueness, unused first); invoke/detach (overlay, restore, no cargo or credit change); single assignment, compatibility, refusals; reconcile (core replaced, type changed, core removed, overlay reapplied); ship loss with the 3-check debounce, storage and unknown storage; Subroutine records untouched; duplicate and orphaned claims; save round trip and repair; tab wiring; core install/remove (cargo accounting, refusals, failing factory consumes nothing, personality and subroutines on removal, Intel wiring).
- Mutation-checked (each makes the suite fail): automated or AI-core classification dropped, double assignment, core type ignored, no restore on detach, detach deleting, no debounce, storage or unknown treated as loss, loss leaving it active, replaced core keeping the lock, duplicate claims kept, overlay name not applied, precheck dropped, history uncapped, temperament not from the table, tab split not applied; core not consumed or not returned, human ships taking cores, officer replaced, double core, no cargo check, consume-before-success, non-core captain accepted, unknown id accepted, personality kept on removal, empty types listed.
- Full sweep: same 18 pre-existing failures as `main`. Compiles with `--release 8`. Jar rebuilt with `build.sh`.

## Not verified (no game engine launched)

How the AI Ships tab and the personality panel draw and lay out; the clickability of the new buttons and rows; whether the vanilla core captain accepts a new name and portrait and keeps them across save/load, Refit and the fleet screen; whether installing through the core plugin and `setCaptain` behaves like the vanilla assign dialog (fleet sync, CR), the `ai_core` commodity tag, whether removing and reinstalling a core makes a new person object (the design does not depend on it); the real storage lookup; behaviour with other mods touching AI captains.

## In-game checklist

0. Carry a Gamma and a Beta core. AI Ships > an automated ship with no core: Install buttons list them; installing takes one from cargo and the ship shows the core. Remove returns it to cargo. A human-crewed ship never appears there.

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
