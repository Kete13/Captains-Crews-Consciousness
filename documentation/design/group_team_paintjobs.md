# Captain groups and team paintjobs

Status: design agreed in discussion on 13 December 2026. Nothing here is implemented. Applies to The Unclaimed (4 captains), The Last Word (3) and The Quiet Hours (3). Art is tracked in `assets/unclaimed/` and `assets/last_word_quiet_hours/`.

## Ships and paintjobs

- **Custom hulls are the captains' own ships.** They are handled the way existing hero ships are: each captain's upgrade path carries their custom hull at every stage.
- **Standard-hull recolours are paintjobs.** Each individual livery is a MagicLib paintjob for the standard hull type, unlocked when that captain's ship is unlocked (as the `ccc_legacy_*` and `ccc_upgrade_*` entries in `data/config/paintjobs/magic_paintjobs.csv` already are).
- **Team versions are paintjobs too.** There are team paintjobs for the standard hulls and team paintjobs for the custom hulls. They are separate MagicLib entries from the individual ones.
- Paintjobs are MagicLib's; unlocking goes through `MagicPaintjobManager.unlockPaintjob` as in `HeroLiveries`.
- Ship progression never depends on teammates, and an unrecruited group member blocks nothing.

## When a group forms

Two or more members of the same group are **together** when each captain is one of:

1. recruited and in the roster of unassigned captains, or
2. currently piloting a ship in the player's fleet, or
3. both are assigned to the same autonomous fleet. A captain in an autonomous fleet counts as together only with other members of that same fleet, not with captains elsewhere.

The third case covers recruiting a second member and adding them to the fleet that already holds the first: the conversation starts as soon as that Fleet Command action completes.

## Conversations

A conversation fires **every time a new member becomes together with the group**:

- **Founding.** The first time two members are together, they meet and agree to start the group. This unlocks **all team paintjobs for that group**: every member's standard-hull and custom-hull team paintjobs, including those of members not yet recruited.
- **Joining.** Each later member who becomes together with the existing group gets their own conversation that brings them in. It repeats for the third and fourth member.
- A member who already joined does not trigger another conversation, and separating captains never takes unlocks away.

Open points:
- If the conversation cannot open (battle, other dialog, hostile encounter), it should wait in a queue and open at the next safe moment, like the other captain conversations.
- Joining conversations unlock nothing extra by default, since the founding conversation unlocks the whole group. Say so if later members should unlock their own team paintjobs on joining instead.

## Hooks to build

- Captain recruitment complete (roster or fleet).
- Fleet Command assignment changes: assigning a captain to or removing one from an autonomous fleet, and moving captains between fleets.
- Move between unassigned and player fleet.
- A periodic check as a safety net, wrapped in the usual `Safe.run`.

## Art gaps to track

Team custom hulls exist only for upgraded stages. Starter hulls (Bridget's Enforcer, Felix's Wolf, Priya's Lasher, Oksana's Condor, and the Last Word and Quiet Hours first stages) have no team art. Last Word and Quiet Hours also lack many later-stage ships. A team paintjob can only be registered where its art exists.

## Not decided

Mission text for recruiting each captain, ship names, upgrade conditions, ability numbers, and the conversation scripts.
