# The Ninth Throne — Jack and Jill, first mates and successors

Status: approved narrative direction and portrait appearances; design only, not implemented.

## Core premise

Valeria “The Red Viper” and Cassian “The Black Baron” begin as separately recruitable pirate captains who believe they deserve royalty. Their ambitions eventually converge on joint command of the Invictus **The Ninth Throne**.

Their first mates are the human connection behind that alliance:
- **Jill** serves Valeria and eventually inherits command of the Retribution.
- **Jack** serves Cassian and eventually inherits command of the Onslaught.

Jack and Jill join as command crew after their respective captain's first ship upgrade. They become captains when Valeria and Cassian complete their final progression and move together onto the Invictus.

## Character relationships

Jack and Jill already know each other. The approved story direction is that they were former crewmates who survived a disastrous job, then found berths under different captains. They have stayed in contact, exchanging favours and helping one another survive their employers' ambitions.

Their relationship should initially remain ambiguous. Affectionate insults, old debts and contradictory accounts of their last job establish familiarity without settling whether they are friends, former lovers or something still developing. A romantic outcome is possible, not decided.

The exact disastrous job, their previous ship, who owes whom, and any romantic resolution remain open for later writing.

## Progression and narrative beats

| Stage | Valeria / Jill | Cassian / Jack | Shared story |
| --- | --- | --- | --- |
| Initial recruitment | Valeria commands her Enforcer | Cassian commands his Hammerhead | Captains can be recruited independently; no first mate yet |
| First upgrade | Valeria moves to Dominator, The Gilded Viper; Jill joins as command crew | Cassian moves to Eagle, The Iron Baron; Jack joins as command crew | First-mate conversations mention a useful contact aboard another pirate ship |
| Both recruited | Jill recognises Jack in the fleet | Jack recognises Jill in the fleet | Their reunion creates the introduction between Valeria and Cassian |
| Shared royal progression | Valeria gains the Retribution, the Queen's ship | Cassian gains the Onslaught, the King's ship | Both main captains are required for these third-stage progressions; Jack and Jill manage practical cooperation |
| Final progression | Valeria joins Cassian aboard the Invictus; Jill becomes Retribution captain | Cassian joins Valeria aboard the Invictus; Jack becomes Onslaught captain | The Ninth Throne becomes the joint flagship; the former first mates receive their own commands |

The first-mate arrival is tied to each captain's own first upgrade, not to recruiting both captains. The shared third-stage and final progressions require both main captains.

## Introduction through Jack and Jill

Their reunion, rather than coincidence between two royal aspirants, provides the personal reason for the captains to meet. Each first mate has perhaps exaggerated how impressive—and reasonable—their employer is. That exaggeration is a proposed comic beat within the approved direction, not a fixed dialogue script.

Jack and Jill broker the practical alliance while Valeria and Cassian become increasingly absorbed in titles, heraldry and royal ambitions. The first mates understand the work needed to keep both crews functioning.

By the Invictus transition, Jack and Jill have effectively been running their respective ships. Their succession should therefore feel earned: Valeria and Cassian acquire a throne while their first mates acquire substantial warships and real authority.

## Tone and writing guidance

- Keep all four characters competent; royal pretensions can be funny without making their captains harmless fools.
- Give Jack and Jill their own chemistry and priorities, beyond acting as exposition for their employers.
- Use affectionate friction, shared shorthand and conflicting memories to reveal history gradually.
- Preserve uncertainty around romance until a later explicit decision.
- Treat the succession as a meaningful promotion, not a disposable replacement or loss of the first mates' identities.
- Dialogue above is narrative guidance; final conversations have not been authored.

## Approved visual identities

### Jill
A dark-skinned pirate veteran with side-swept braids, shaved temple and neural socket, an eyebrow scar, hoop earring and a sly gold-toothed grin. Burgundy associates her with Valeria.
- First mate: basic patched sleeveless burgundy work vest, charcoal undershirt, narrow dirty ivory neck rag; no ornate armour or rank insignia.
- Captain: burgundy naval coat, gold epaulette, ivory scarf, serpent clasp and ruby earring.

### Jack
A weathered East Asian pirate veteran with short salt-and-pepper hair, cheek scar, greying chin beard, brass ear interface and a dry-humoured half smile.
- First mate: basic charcoal work jacket with one sleeve missing, rough repairs and burgundy neck rag; no formal rank bars, armour or medals.
- Captain: battered ivory coat, charcoal underlayers, burgundy scarf, brass rank bars, skull-and-laurel badge and campaign medal.

### Portrait viewpoint
Command crew are viewed from slightly above, looking down at them, with naturally lowered chins. Their later captain portraits carry the more commanding presentation. Preserve facial identity across each pair. All portraits use solid black backgrounds, painterly Starsector styling and individual square compositions.

## Asset manifest

All four approved portraits are exported as 256×256 RGB PNGs:

| Character | Role | Repository path |
| --- | --- | --- |
| Jill | First mate / command crew | graphics/portraits/ninth_throne_jill_first_mate.png |
| Jill | Retribution captain | graphics/portraits/ninth_throne_jill_captain.png |
| Jack | First mate / command crew | graphics/portraits/ninth_throne_jack_first_mate.png |
| Jack | Onslaught captain | graphics/portraits/ninth_throne_jack_captain.png |

Earlier ornate first-mate drafts are superseded by the approved basic workwear appearances.

Ship paintjob concepts are under assets/concepts/ninth_throne; structural redesign concepts are under assets/concepts/ninth_throne/custom_hulls. The custom Invictus is approved as a concept only. Hull coordinates, engines, collision bounds and sprite fitting remain unverified.

## Implementation work still required

- Add persistent Jack and Jill character identities, portrait selection and history.
- Trigger each first mate's arrival after the respective first upgrade.
- Author introductions, reunion and progression conversations.
- Gate the shared progression on both main captains being recruited.
- Preserve Jack and Jill through role changes and switch to their captain portraits at succession.
- Transfer command of the existing Retribution and Onslaught coherently when the main pair move to the Invictus.
- Decide officer-capacity handling, crew-role specialisations, skills, salaries and assignment rules using existing CCC systems; none are specified by this document.
- Define recovery and interruption behaviour for dismissed officers, lost ships, unavailable assignments and save/load between progression steps.
- Validate narrative triggers and succession in game before treating the feature as implemented.

No gameplay changes, dialogue implementation or in-game verification are implied by this document.
