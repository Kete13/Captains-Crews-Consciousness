# Captain Ilyra Sable — Unbroken Vigil

Design record, 2026-12-05. For Captains • Crews • Consciousness (CCC), with a proposed Convergence recovery/severing encounter.

## Status and scope

Approved: character name **Captain Ilyra Sable**, ship name **Unbroken Vigil**, final portrait, personalized Severed Onslaught artwork, and shared ability crest. The previous working name was Mara Venn; “The Last Watch” was the original character concept title and remains a useful story motif.

The narrative and ability ideas below preserve the conversation's design proposal for later implementation. Exact mechanics, balance, prerequisites, integration APIs and encounter scripting remain to be designed and tested. This document and the art upload do not implement a recruitable officer, combat ability or playable custom hull.

## Character

Ilyra is a Severed human captain: physically liberated from the Convergence, with regained autonomy and permanent alien mechanical alterations. She formerly served as a damage-control commander aboard an Onslaught.

As the Convergence consumed her ship, she kept moving deeper into its machinery. She eventually became woven into its lattice, but retained one stubborn purpose: keeping the people aboard alive. She no longer knows whether anyone she protected survived.

Her defining quality is responsibility rather than helplessness. She is stern, attentive and capable of command, visibly scarred by what happened but still concerned with practical matters: who has command, which compartments remain unchecked and whether anyone is being left behind.

Her personal name and humanity matter; she is not simply a speaking ship or an interchangeable cyborg. Her former faction, exact age and detailed pre-assimilation history are not fixed.

## Approved portrait direction

Use the approved portrait linked below as visual authority.

- Mature, physically alluring woman with a stern commanding gaze; refined facial features contrast with visible scars and experience.
- Short swept silver-grey hair with dark roots and a closely cropped side.
- Grey-blue natural eyes, pink tired eyelid rims, restrained puffiness and dark under-eye shadows. Suffering remains visible without dominating her capability.
- Substantial dark gunmetal lattice across one cheek and temple, a small nasal bridge support, and neck/chin lattice reaching the bottom lip.
- Worn silver metal edges and small recessed emerald details; healed skin-metal interfaces.
- Tightly fitted, repaired charcoal officer top, muted olive collar lining, brass fasteners and simple shoulder tabs. The top front button is undone.
- Square painterly Starsector portrait on solid black.

## Ship: Unbroken Vigil

A unique personalized **Severed Onslaught**. The base Severed hull's three-pronged silhouette, weapon positions, engine arrangement and transformed alien lattice remain recognizable.

The final approved customization represents changes Ilyra made to her own ship:

- Dominant dark gunmetal and worn silver lattice, with emerald underglow.
- Worn ivory paint with a narrower burgundy accent over the viewer-left prong/shoulder lattice, plus a smaller matching marking on the opposite aft shoulder.
- Practical riveted armour, engineering reinforcement and protected access hatches near the aft machinery.
- Faded ochre/black hazard markings around those hatches.
- A personal radial watch emblem on the aft armour.

The approved image is the fresh personalization from the base Severed Onslaught. Earlier blue/chrome finishes, ivory patchwork variants and flesh-remnant experiments were superseded; do not mix them into the approved ship without a new request. The final image itself controls emblem details and paint placement.

The source PNG is concept artwork. Native game-size export, alpha/alignment, hardpoint and engine registration, custom hull data and gameplay integration remain separate work.

## Recruitment concept

### Core requested encounter

Give the player a hint to sever a particular capital ship type. After the relevant Onslaught is severed, the captain surfaces from its innards rather than appearing as an ordinary bridge survivor or bar recruit.

### Proposed clue and search

Recovered casualty reports from encounters with Converged Onslaughts contain the same obsolete human damage-control signal:

> CONTROL STATION NINE OCCUPIED. DO NOT VENT.

An engineer recognizes it as an emergency transmission. Someone is repeatedly isolating a compartment from inside the ship.

The lead points toward recovering and severing a Converged Onslaught, then investigating its internal signals. Proposed implementation: after the clue is acquired, the first qualifying ship contains Ilyra, avoiding an indefinite random search. Exact eligibility and how the encounter hooks into Convergence are unresolved.

### Proposed emergence scene

After severing, the boarding team reports movement from a space the plans identify as solid machinery. Maintenance hatches open in sequence as someone approaches from deep within.

A message arrives:

> “Please tell your people to stop cutting. I'm coming out.”

Ilyra emerges through a narrow service opening near reactor access, an officer's coat around her shoulders and dark lattice replacing parts of jaw and neck. Several connections still trail back into the vessel. She disconnects them herself, one at a time.

Her first concern is command and the people still aboard:

> “Who has command? There are compartments we haven't checked.”

These lines are draft encounter dialogue, not an implemented transcript.

### Proposed recruitment and rehabilitation

Recruit her with the newly Severed Onslaught. Rehabilitation can unlock further conversations and ability progression rather than simply erasing her alterations. The precise timing of officer availability, ship ownership, Academy requirements and CCC roster handling is open.

## Ability concept: Still Occupied

Theme: Ilyra can feel which parts of a vessel are about to fail and keep them functioning a little longer.

Proposed signature effect: a brief emergency window against otherwise fatal hull damage on her assigned ship. The intended identity is damage control and exceptional attachment to a vessel.

No values or final mechanism are approved. Duration, trigger, limits, cooldown, hull floor or mitigation, failure conditions, exploit prevention and whether it is active/passive remain open. Personal and ship abilities should share the approved crest; additional ability names/effects have not been established.

## Approved shared crest

A reinforced ivory bulkhead/shield secured by a heavy locking bar, with an emerald light still burning behind its aperture. Broken dark metallic alien lattice surrounds it; a burgundy diagonal stripe links it to the ship's livery.

Meaning: a compartment remains occupied, protected and alive after the alien connection is broken. Use one shared emblem for her personal and ship abilities.

The approved source is a square transparent PNG. Small UI exports and registration remain separate.

## Proposed later story

Some of the “crew” Ilyra believes she has been protecting may be residual voices in the lattice. Her later arc can explore what she owes them, whether they represent survivors or echoes, and how she chooses to respond. This is an unresolved narrative direction, not a settled factual explanation or predetermined moral choice.

## Implementation questions

- Convergence dependency: required integration, optional compatibility or fallback encounter.
- Reliable identification of a qualifying recovered/severed Onslaught and protection against duplicate recruitment.
- Save-safe encounter state and tracking of clue, recovery, emergence, rehabilitation and recruitment.
- Preservation of captain identity separately from ship assimilation/severing state.
- Officer-capacity/assignment handling through existing CCC patterns.
- Custom ship export, combat balancing and compatibility.
- Final ability design and validation in Starsector 0.98.5a-RC8.
- Conversation progression and treatment of residual voices.

## Approved asset links

- [Portrait](../assets/concepts/severed_last_watch/captain-portrait.png)
- [Unbroken Vigil hull concept](../assets/concepts/severed_last_watch/severed-onslaught.png)
- [Shared ability crest](../assets/concepts/severed_last_watch/still-occupied-crest.png)
- [Checksummed manifest](../assets/concepts/severed_last_watch/manifest.json)

The asset directory retains its stable working-title path, `severed_last_watch`, so existing links remain valid.
