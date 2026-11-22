# Issue #55 - AI Personalities: design proposal (spike)

Refs #55. **Proposal only. No game code is changed and nothing here is approved for implementation.** The issue asks for a design, feasibility, edge cases and balance recommendations before any build; this is that. Nothing was run in Starsector. Facts about the API come from the installed jar; engine behaviour I could not observe is marked **(unverified)**.

## 1. Summary and recommendation

An **AI Personality** is a persistent record (id, name, portrait, temperament, voice, history) that is *worn by* an interchangeable AI core. The core stays hardware; the personality is data in the save, never an inventory item.

Recommended shape: **opt-in overlay**. A core with no personality behaves exactly as today (Subroutines bound to ship + core type, #48; portraits and temperaments from #49). Invoking a personality on an installed core re-skins the core's captain and re-binds Subroutines to ship + personality id. This keeps #48/#49 intact, adds no new commodity, and is reversible.

Recommended order if approved: (0, optional and safe on its own) the AI Ships tab split; (1) personality records + roster + invoke/detach, with no chatter; (2) Subroutine re-binding and migration; (3) chatter, off by default. Each as its own issue and PR.

## 2. Data model

```
AiPersonality
  id            "aip_<n>"  never reused, never shown as a number to the player
  name          unique within the roster (suffix on clash)
  portrait      a graphics path (variety tier portrait, or the core's own for modded types)
  coreType      stable internal type id the personality was made on (gamma_core, seraph_core ...)
  temperament   timid | cautious | steady | aggressive | reckless   (stored, see 4)
  voice         chatter style id (see 6)
  status        ROSTER | ACTIVE | LOST
  shipId        set only while ACTIVE (the single-assignment lock)
  lastShip      shipId + shipName, for reunion messages
  created / history   short capped list, same retention rules as #53
```

Stored as one blob in `Global.getSector().getPersistentData()` (key e.g. `nc_ai_personalities_v1`), exactly as `AiSub` stores `nc_ai_subroutines_v1`. XStream-safe plain fields, versioned, repaired on load. The core person carries only a memory key `$kete_aip_id` pointing at the record, so the record is authoritative and nothing is duplicated.

## 3. How a personality becomes a captain

Vanilla gives each installed AI core a `PersonAPI` captain (`getAICoreId()` identifies the type; `FleetMemberAPI.setCaptain` exists). Two options:

- **A. Overlay (recommended).** Keep the vanilla core person. On invoke, write name, portrait and personality onto it and set `$kete_aip_id`. On any later sync, if the captain has the key, reapply from the record. The existing #49 code already sets portrait and personality on core persons this way, so this extends a proven pattern (still **unverified in game**).
- **B. Own PersonAPI per personality.** Cleaner identity, but we would own a person the engine also manages, with duplication and cleanup risks. Not recommended.

Open fact to confirm in game **(unverified)**: whether removing a core and reinstalling it produces a new person object. The design does not depend on the answer, because identity lives in our record, not the person.

## 4. Temperament and combat

Temperament is stored on the record (not looked up live) so later table edits never change an existing personality. New personalities take it from the portrait via the approved #49 table, so portrait and behaviour stay linked. Combat uses the already-built `pickShipAI` override (`personalityOverride`, `MOD_SET`), which replaces nothing in the core's own skills. Core grade keeps controlling skills; the personality only controls temperament.

## 5. Rules

**Single assignment.** `shipId` is the lock. A sync pass checks the invariant every 10th paused frame and each tick: a personality referenced by two ships keeps the earliest claim and the other core falls back to unbound. Invoke is refused if `status==ACTIVE` elsewhere (UI says where).

**Compatibility.** By internal type id, never commodity stack. A personality is invokable on a core of its own `coreType`. Gamma/Beta/Alpha/Omega, Seraph and any modded type are separate families; a mod type with no variety portraits keeps the core's own portrait and gets a generated name only. (Promoting a personality to a higher core type is a possible later feature; not proposed now.)

**Removal / swap.** Removing the core sets status ROSTER, clears `shipId`, keeps everything. Swapping to a different core type detaches. Reinstalling a compatible core allows re-invoke; it is never automatic.

**Storage, save/load.** A ship in storage with its core stays ACTIVE (same as #48). Missing-ship debounce of 3 checks as in #48 before any change.

**Ship destruction/loss.** Proposed: the ship's Subroutine sets are destroyed (as #48); the personality **survives** and returns to ROSTER, because the core hardware was lost, not the identity. Alternative, if you want stakes: a setting "personalities die with their ship" (LOST). Decision needed.

**Capture/recovery.** Not in v1. Enemy AI fleets keep today's behaviour (generated on sight, ephemeral). A recovered ship keeps whatever core is installed as an unbound core.

**Duplication guards.** IDs are never reused; roster is the only creator; invoke/detach are the only writers of `status/shipId`; sync repairs stale locks (ship gone, core gone).

## 6. Subroutines (#48) binding and migration

Per the approved conditional design: once personalities exist, a Subroutine set is keyed by **ship + personality id**; until then ship + core type stays.

- `AiSub.Record` gains `personalityId` (null = legacy, core-type bound). Lookup: if the captain has a personality, find (ship, personalityId); else (ship, coreType, personalityId==null).
- Sets are linked to the personality **and** the ship (maintainer decision). Moving a personality to another ship leaves its sets on the original ship, inactive; the new ship gets an empty set for that personality. Returning reunites them. Other personalities on a ship have independent sets.
- Removing/swapping cores never deletes personality-bound sets; they follow the existing preserve-on-removal and storage rules.
- **Migration.** First time a personality is invoked on a ship that has a legacy set for that core type, offer once: "Give this personality the existing subroutines?" Yes adopts the set (sets `personalityId`, one-way); No leaves the legacy set preserved for unbound cores. Only one personality can adopt a given set, so nothing is duplicated; no automatic change, so the existing saves are unaffected until the player acts.
- Stacking: personality adds no stat bonus in v1, so there is nothing to stack with Subroutines or the Automated penalty. Balance note: any future personality bonus should be small and not scale with Subroutine count.

## 7. UI proposal (wireframes, not built)

**Maintainer direction: separate automated ships from human-crewed ships.** Human-pilotable ships stay in the current "Fleet & Crew" tab. A new **"AI Ships"** tab (shown after it) works the same way for AI cores and automated ships. `CrewBoard` already has tab ids (`tab:fleet`, `tab:roster`, `tab:recruitment`), and the current fleet rows already carry the "AI n/3" marker, so this is a fourth tab id plus a filtered ship list.

Split rule (proposal): a ship is listed in AI Ships if it is automated (Automated hullmod / no human crew slots) **or** currently has an AI core captain; every other ship stays in Fleet & Crew. A ship that changes class moves tabs. A human-crewed ship with an AI core captain appears in AI Ships only, so it is never listed twice; to be confirmed.

- **AI Ships tab:** same layout as Fleet & Crew (ship list left, detail right). Per ship: personality (portrait, name, temperament) or "Unbound core"; Subroutine slots and development; buttons *Invoke...* and *Detach*. Invoke opens the roster list of compatible personalities (name, portrait, temperament, "Active on <ship>" greyed) plus *Generate new* (three candidate portraits and names). Search, sort and size filters behave as on the first tab; Command Crew assignment controls are hidden here because they do not apply.
- **Fleet & Crew tab:** loses its AI rows and the AI panel; Command Crew behaviour is otherwise unchanged. This also removes the current AI/human mixing in one list.
- **Personality roster:** a section of the AI Ships tab (or a sub-view) listing every personality, status, last ship and history. No inventory representation anywhere.
- **Refit:** the AI slot box shows the personality portrait and name; clicking opens the same invoke list. No change to human crew picking.
- Rough effort: tab split is small; roster and invoke UI is the bulk, similar in size to the #48 surfaces.

## 8. Combat chatter

**Feasibility (API checked).** `CombatEngineAPI.getCombatUI().addMessage(int, Object...)` writes to the combat message area; `addFloatingText` is available as an alternative. An `EveryFrameCombatPlugin` can read `ShipAPI.getHullLevel`, `isRetreating`, `isHulk`, `isAlly`, and `CombatFleetManagerAPI.getDestroyedCopy/getRetreatedCopy` to raise triggers. It is self-contained and does not touch other mods' messages. How it looks and reads on screen is **unverified**.

**Triggers:** engagement start, heavy damage (hull below 50 / 25 percent, once each), overload, ally lost, enemy flagship or large kill, retreat ordered, victory.

**Limits (to keep it non-intrusive):** off / sparse / normal setting, default **off** until tested; one line per personality per 25 s; one line total per 6 s; at most 12 lines a battle; only for ships on the player's side or deployed under player command; each line shown at most once per battle per personality.

**Draft banks (two contrasting styles, 3 lines per trigger shown here):**

*Clipped / reckless ("Edge")*
- Engage: "Target acquired. Closing." / "Weapons free." / "Do not slow down."
- Heavy damage: "Hull's just paper." / "Still firing." / "Pain is a data point."
- Ally lost: "Noted. Moving on." / "One less to cover." / "They were slow."
- Retreat: "Running? Fine. For now." / "Pulling back. Briefly." / "This is not over."
- Victory: "Next." / "Was that all?" / "Mark it and move."

*Measured / cautious ("Ledger")*
- Engage: "Beginning engagement. Probabilities favourable." / "Contact. Holding formation." / "Proceeding with care."
- Heavy damage: "Structural margin is shrinking." / "Recommend disengagement soon." / "Damage within tolerance. Barely."
- Ally lost: "Loss recorded. Adjusting plan." / "Their position is now open." / "Regrettable. Recalculating."
- Retreat: "Withdrawing to preserve assets." / "A sound decision." / "Fall back and regroup."
- Victory: "Objective met. Casualties acceptable." / "Engagement concluded." / "Resuming standard posture."

A voice is a data file of banks keyed by trigger, so more styles and per-personality quirks (a short list of extra lines) can be added without code. Mod-added core types default to a neutral voice.

## 9. Edge cases to test if built

Core removed in the Refit screen then reinstalled; same personality invoked while active elsewhere; ship sold, stored, lost; save mid-detach; two ships claiming one personality after a mod change; core type changed from gamma to beta (detach); modded core removed from the game (record kept, marked unusable); personality renamed to a clash; legacy set adopted twice; chatter in simulated battles, fast-forward, and with other message mods.

## 10. Risks and balance

- Identity lives in our data while the engine owns the person: mitigated by the record being authoritative and by repair-on-sync.
- Player attachment raises the cost of losing a ship; keep personality survival the default.
- Free re-invocation makes personalities a pure cosmetic layer; if you want a cost, a small credit fee per invoke is the lightest option.
- Chatter is the most subjective part; it ships off by default.

## 11. Decisions (confirmed by the maintainer)

1. **Overlay** approach (A).
2. A personality **survives** its ship being lost and returns to the roster.
3. Invoking is **free**.
4. A personality may move between ships; Subroutines are linked to personality **and** ship and stay behind.
5. Chatter **off by default**, with the sparse limits above.
6. **Split into three issues**: (a) records, roster, invoke/detach and the AI Ships tab; (b) Subroutine re-binding and migration; (c) combat chatter.
7. UI: **AI Ships tab** separate from Fleet & Crew (section 7).

Still open for the child issues: the exact AI Ships split rule for human-crewed ships with an AI captain, and whether the AI Ships tab can be built before personalities exist (it could ship first as a pure split, which is a safe first step).

## 12. Not done

The issue's acceptance mentions prototyping the invoke UI and two chatter styles. The chatter styles are drafted above; the UI is wireframed only, because a UI prototype cannot be judged without launching the game and this proposal is what the issue asks to review first. I can build a UI-only spike behind a debug switch if you want one.
