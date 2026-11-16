# Issue 6 — first passive-specialisation batch

## Approved scope

The maintainer approved preserving existing officers, department IDs/colours and configurable capacity, implementing clearly specified passive bonuses first, and documenting unusual roles/events for a later design decision. The original `Senior_Officer_Role_Expansion_Monday.docx` remains the proposal source, not a claim that all 26 concepts are implemented.

The current six departments and 1–6 player capacity setting are unchanged. The previously merged captain-transfer and NPC capacity behaviour is also unchanged. Legacy enum names, order, save classes, keys, officer portraits, traits, advancement and familiarity histories remain intact. Seven enum constants are appended. Existing officers keep their original specialisation and bonuses; none is converted or upgraded into a new role. The maintainer explicitly clarified that the three missile/shield/hull bonuses must be separate recruitable roles. Existing recruitment pools refresh on their normal schedule.

## New recruitable roles

Values below are base bonuses before existing advancement, hull affinity and captain familiarity scaling. The current 50-day familiarity tiers are retained.

| Role / stable enum | Existing category | Assigned-ship effect | Eligibility |
|---|---|---|---|
| Reactor specialist / `REACTOR_SPECIALIST` | Engineering, gold | +4% flux capacity; +2% flux dissipation | Ordinary crew-eligible ships |
| Propulsion engineer / `PROPULSION_ENGINEER` | Navigation, green | +3% acceleration, deceleration, turn acceleration and maximum turn rate | Ordinary crew-eligible ships; no extra top speed |
| Phase systems specialist / `PHASE_SYSTEMS` | Engineering, gold | -4% phase activation cost; +3% phased movement speed | Phase hulls only |
| Strike coordinator / `STRIKE_COORDINATOR` | Command and Tactics, red | +5% bomber weapon damage; +3% bomber maximum speed | Ships with fighter bays; only their BOMBER-role wing craft benefit |
| Missile specialist / `MISSILE_SPECIALIST` | Command and Tactics, red | +3% missile maximum speed | Ordinary crew-eligible ships |
| Shield technician / `SHIELD_TECHNICIAN` | Engineering, gold | -3% shield upkeep | Ordinary crew-eligible ships |
| Damage control chief / `DAMAGE_CONTROL_CHIEF` | Engineering, gold | +5% hull integrity | Ordinary crew-eligible ships |

All seven enter the existing standard recruitment pool, faction portraits, department borders, management UI, NPC generation and battle advancement. Reactor/propulsion engineers also use existing engineering-related salvage advancement opportunities. Existing affinity rules supply heavy-hull, escort, phase and carrier training as appropriate. No new event frequency, notification art or special portrait asset is introduced.

These seven roles have **no fleet-support contribution**, avoiding unspecified fleetwide stacking. Reactor, phase and propulsion effects apply only on the assigned ship. Strike effects apply only in its fighter-spawn callback, with stable modifier IDs so repeated callbacks do not stack. Existing non-bomber fighters and other carriers are unaffected. This batch adds no per-frame combat search.

Phase eligibility is checked in Intel assignment, Refit assignment, captain transfers, active crew and NPC generation. Transfers to non-phase ships retain the specialist in reserve with a visible reason. A manually edited/legacy incompatible placement is inactive and has an explanatory status. Carrier requirements remain enforced for Strike Coordinators.

## Existing roles remain separate

| Existing stable role | Unchanged bonus | Separate new role |
|---|---|---|
| `MISSILES` / Missile officer | +5% missile ammunition | `MISSILE_SPECIALIST` supplies missile speed only |
| `SHIELDS` / Shield officer | -3% shield damage taken | `SHIELD_TECHNICIAN` supplies upkeep reduction only |
| `REPAIRS` / Damage-control officer | -5% disabled engine/weapon repair time | `DAMAGE_CONTROL_CHIEF` supplies hull integrity only |

The three new roles do not inherit the old officers' bonuses. Each enters recruitment independently, has its own saved enum/key and uses the existing category conflict rule. The previous experimental extensions are removed from the old roles, including their fleet support. Cleanup also removes their obsolete modifier IDs when loading a save tested with the first PR build. Existing assignments, advancement, traits and familiarity remain unchanged. New roles use normal advancement/affinity/familiarity scaling and have no fleetwide contribution.

## Mapping the 20 standard proposals

| Proposed role | This batch |
|---|---|
| Gunnery Chief | Existing Weapons officer (`GUNNERY`) retains +3% ballistic/energy/missile damage. Ammunition-conservation chance deferred. |
| Fire Control Officer | Existing `FIRE_CONTROL` retains +5 percentage points autofire accuracy; no nerf to the proposed +3%. Target acquisition needs a defined mechanic. |
| Missile Specialist | New `MISSILE_SPECIALIST` grants +3% missile speed only; existing `MISSILES` retains its separate +5% ammunition. This follows the maintainer clarification rather than bundling both perks. |
| Point Defence Coordinator | Existing `TACTICAL` retains PD range. PD tracking/damage proposal deferred: define whether tracking means weapon turning, autofire accuracy or a different mechanic, and which weapons count. |
| Shield Technician | New `SHIELD_TECHNICIAN` grants -3% upkeep only; existing `SHIELDS` retains its separate damage reduction. No extra efficiency effect is inferred. |
| Reactor Specialist | New role, separate from the existing dissipation-focused Reactor engineer. |
| Damage Control Chief | New `DAMAGE_CONTROL_CHIEF` grants +5% hull only; existing `REPAIRS` retains its separate repair-time bonus. Rare D-mod prevention deferred. |
| Propulsion Engineer | New role with four thruster response stats, retaining existing Helm officers. |
| Electronic Warfare Officer | Existing `EW` retained. The proposed +3% contribution needs a decision about relative percentage versus flat ECM points. Sensor benefit lacks a value. |
| Sensor Analyst | Existing `SENSORS` retains +5% sensor strength. Hidden-fleet detection bonus is not a separate defined effect. |
| Navigation Officer | Existing `HELM` retains +3% maximum speed and +5% manoeuvrability; existing fleet benefit retained. |
| Communications Officer | Deferred pending command-recovery applicability and stacking rules: flagship-only multiplier, deployed-ship contribution, or fleet commander bonus. The available vanilla ship hook is a flat rate, not an established ship-local +5% recovery multiplier. |
| Fighter Operations Officer | Existing `FLIGHT_DECK` retains -5% replacement time rather than being reduced to the proposed 4%. Engagement-range amount is unspecified. |
| Strike Coordinator | New role with bomber-only damage/speed. |
| Hangar Chief | Existing `HANGAR` retains +5% fighter hull. Repair behaviour/value unspecified. |
| Robotics Engineer | Deferred: define “readiness” (maximum CR, recovery, degradation), automated/AI captain eligibility and the “better systems” bonus. Current automated-ship exclusion retained. |
| Phase Systems Specialist | New role with vanilla phase activation/speed modifiers. |
| Salvage Coordinator | Existing `SALVAGE` retains its +5 percentage-point gantry contribution, rather than replacing it with +3%. Extra machinery rewards deferred. |
| Quartermaster | Existing `QUARTERMASTER`/`CARGO` roles retain supply and cargo effects; do not merge or reroll saved officers. |
| Medical Officer | Existing `SURGEON` retains -10% ship/fighter crew casualties, rather than reducing it to -5%. Recovery amount unspecified. |

## Rare roles and event proposals awaiting design

| Concept | Decisions still needed |
|---|---|
| Xenoarchaeologist | Survey-result/reward value; eligible ruins; chance, cooldown, reward cap and depletion rules |
| Combat Psychologist | Readiness-recovery and casualty values; ship versus fleet scope; overlap with Steward/Surgeon |
| Systems Hacker | Automated-enemy definition; weakness mechanics/value/duration; intercepted-transmission eligibility and cooldown |
| Ordnance Artificer | Ammunition types/percentage; component reward type, value and frequency |
| Field Researcher | Exploration reward table/value; eligible systems; discovery limits and cooldown |
| Intelligence Officer | Intelligence stat/value; lead target eligibility, spoiler boundaries, reveal duration and cooldown |

Rare-role recruitment weights, events for drones/fighters/emergency repairs, portrait notifications and fleetwide caps must be defined before their implementation. These concepts are not placed in recruitment as empty placeholder roles. No unrelated objects, credits, discoveries or mission targets are created by this batch.

## Verification and release

- Production and available tests compile targeting Java 8 against the locally available 0.98a-RC7 API/LunaLib. Declared compatibility remains 0.98.5a-RC4; an engine playtest against that version remains required.
- Selected final run: **17/17 suites pass; 3,590 assertions**. The current jar was rebuilt from the tested production sources.
- RoleExpansionTests exercise stat scaling, cleanup, category conflicts, phase/Refit restrictions, captain-transfer reserve/retry, recruitment generation and bomber-only spawn effects.
- NPC tests include phase and ordinary hulls and verify category uniqueness/phase eligibility. Existing role/affinity, save-load, captain-transfer, combat and familiarity suites are included in validation.
- Existing RefitIntegrationTests' hull-capacity expectation also fails against the unchanged main JAR; it is outside this scope. No claim is made that all historical suites pass.
- New modifier application uses the existing refresh path and direct/full parity tests. No combat scanning or campaign event polling is added.
- Rebuilt `jars/HeroHulls.jar` is included. Proposed release: **0.21.0**, coordinated with the already merged captain-transfer feature. Current **0.20.1** is unchanged pending release-version approval.

### Maintainer playtest

1. Refresh recruitment normally or use the existing debug menu temporarily; recruit each new role, then turn debug off. Verify names, portraits, colours and full/compact bonus text.
2. Assign reactor and propulsion roles; inspect stats, advance ranks/familiarity, then unassign. Confirm stats restore and other hullmods retain their effects.
3. Assign phase specialists through Intel and Refit; reject ordinary hulls. Move their captain to an ordinary ship, then back to a phase ship; verify reserve explanation/rejoin and preserved relationship history.
4. Deploy a carrier with bomber and interceptor/fighter wings. Confirm only its bombers gain Strike Coordinator damage/speed. Compare another carrier; repeat spawns and save/reload.
5. Recruit Missile Specialist, Shield Technician and Damage Control Chief independently. Verify their new bonuses, then inspect existing Missile, Shield and Damage-control officers to confirm their original bonuses remain unchanged. Check category conflicts, configurable capacity, save/reload, NPC phase eligibility and combat stability.

Leave issue 6 open until maintainer acceptance of this scoped passive batch; rare/event work remains explicitly deferred.
