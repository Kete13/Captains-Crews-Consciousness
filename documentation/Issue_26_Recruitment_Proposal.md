# Activity-driven recruitment — approval proposal for issue 26

Status: design and source audit only. No recruitment rates, pools, settings, dialogues or live gameplay have been changed by this branch. Approval is requested for the parameters and policy below before implementation, as required by #26. Implementation will build on #35's frozen origin selection if that PR has been accepted.

## Audited paths on main ac310ff

| Path | Current behaviour | Proposed treatment |
|---|---|---|
| Events.attempt | One recruitment roll per eligible captained, crewed, active ship; battle uses deployed survivors; 1/16 battle, 1/64 other; seven-day non-battle cooldown | One fleet-level roll per completed activity, maximum one offer; retain source eligibility, event claims and advancement/event logic |
| Survey/exploration role overrides | Four explicit roles | Weighted department, then uniform eligible role |
| Salvage role override | Six explicit roles | Weighted department, then uniform eligible role |
| Plugin.pool market | Monthly 0/1/2 candidates with 25/50/25 distribution | Shared station-visit decision and one shared candidate |
| CrewBarEvent/CrewBarCreator | Separate monthly pool of two; bar event weight 12 and timeouts | Shared candidate, no separate random roll/pool |
| CrewCommand military contacts | Independent monthly pool of three per contact | Referral to the same eligible station offer; no additional pool |
| CrewRosterView recruitment panel | Directly reads current market's personnel pool | Reads the same saved visit decision/candidate |
| Plugin.Sync/PromotionDialog | Opens a promotion dialog for each unannounced candidate | New spontaneous recommendations use portrait messages and queued review; retain explicit promotion/review controls |
| NamedCrewBar, DossierBar and notable-captain missions | Authored unique recruitment/quest channels | Retain their separate narrative availability; report separately from generic recruitment, no generic candidate generation through them |
| DebugRecruitment | Explicit debug switch, separate candidates | Remain separate, off by default; excluded from visit statistics |

The 10% target applies to **generic Command Crew opportunities across bar, personnel-office and military-referral channels together**. Authored named/unique missions are not ordinary station personnel pools; keeping their separate availability is part of this proposal and requires approval. They must not be used to generate extra generic recruits.

## Proposed activity weights

All entries are percentages, every row sums to 100, and all six departments have a positive weight in every activity.

| Activity | Command and Tactics | Engineering | Science and Intelligence | Navigation | Operations and Logistics | Medical and Personnel |
|---|---:|---:|---:|---:|---:|---:|
| Victorious battle | 30 | 20 | 15 | 10 | 10 | 15 |
| Salvage | 10 | 30 | 15 | 10 | 25 | 10 |
| Planetary survey | 10 | 15 | 35 | 15 | 15 | 10 |
| Exploration discovery | 10 | 15 | 35 | 20 | 10 | 10 |

Selection: successful activity roll → weighted department → **uniform eligible specialisation within that department**. No role rarity tier and no faction reweighting of roles inside the chosen department. Faction training/portraits and frozen origin selection remain separate. A new recruitable role automatically participates through `Role.recruitable()` and `Department.of(role)`.

Role eligibility is based on the contributing ships: active, captained and crewed; battle contributors must have actually deployed and survived. Carrier roles require an eligible contributing carrier; phase roles require an eligible contributing phase ship. After role selection, choose a compatible contributing source ship uniformly for the narrative. Existing roster capacity or occupied department slots do not block a reserve promotion offer. Every current department has unrestricted roles, so none disappears without a carrier or phase ship.

### Current category-to-specialisation mapping

This is an audit snapshot. Production selection must derive this mapping from the existing role/category APIs, not maintain another list.

| Department | Recruitable role IDs |
|---|---|
| Command and Tactics | GUNNERY, TACTICAL, FLIGHT, GROUND, BALLISTICS, MISSILES, EXECUTIVE, STRIKE_COORDINATOR, MISSILE_SPECIALIST |
| Engineering | ENGINEERING, DAMAGE_CONTROL, CHIEF_ENGINEER, SHIELDS, REPAIRS, HANGAR, REACTOR_SPECIALIST, PHASE_SYSTEMS, SHIELD_TECHNICIAN, DAMAGE_CONTROL_CHIEF |
| Science and Intelligence | SCIENCE, SIGNALS, FIRE_CONTROL, EW, SENSORS |
| Navigation | HELM, JUMP, PROPULSION_ENGINEER |
| Operations and Logistics | SALVAGE, QUARTERMASTER, FLIGHT_DECK, CARGO |
| Medical and Personnel | SURGEON, STEWARD |

PURSUIT is legacy-only and excluded by Role.recruitable(). Its category mapping remains for save compatibility. Future #24 roles inherit recruitment as soon as they become recruitable; The requested medical expansion can use the same mechanism.

## Proposed spontaneous frequency and volume limits

| Setting | Proposed default |
|---|---:|
| Victorious battle, one roll per battle | 30% |
| Completed salvage activity, one roll per target | 25% |
| Completed planetary survey, one roll per planet | 25% |
| Eligible exploration discovery, one roll per entity | 20% |
| Shared cooldown after any successful spontaneous recommendation | 3 campaign days |
| Maximum new officers per activity | 1 |

Failures do not consume the success cooldown. Activities occurring during cooldown are still claimed once and cannot be rerolled later. Existing advancement, trait and special-event checks are independent and must still run. Pending offers are never automatically recruited, assigned or discarded. Their accumulation is controlled by event volume, one-off claims and the shared cooldown, rather than a new hard roster/pending-offer cap.

This makes early small fleets viable without large-fleet multiplication. It is an initial tuning proposal, not a measured gameplay result. At most ten successful spontaneous recommendations fit in a 30-day half-open interval under the default cooldown; actual supply depends on completed eligible activities.

### Analytical comparison before cooldowns

The current expected-offer count is `ship count × per-ship chance`; current chance of at least one offer is `1 − (1 − chance)^ship count`. Proposed roll volume does not depend on ship count.

| Eligible ships | Current battle expected officers | Current battle chance of any | Proposed battle expected/chance | Current non-battle expected officers | Current non-battle chance of any | Proposed salvage/survey expected/chance |
|---:|---:|---:|---:|---:|---:|---:|
| 1 | 0.0625 | 6.25% | 0.30 / 30% | 0.0156 | 1.56% | 0.25 / 25% |
| 5 | 0.3125 | 27.58% | 0.30 / 30% | 0.0781 | 7.57% | 0.25 / 25% |
| 15 | 0.9375 | 62.02% | 0.30 / 30% | 0.2344 | 21.04% | 0.25 / 25% |
| 30 | 1.8750 | 85.57% | 0.30 / 30% | 0.4688 | 37.65% | 0.25 / 25% |

Exploration would use 0.20 / 20%. These are mathematical estimates, not a Starsector simulation or an assertion that all campaigns produce the same mix of activities. Sampling early/mid/late gameplay remains required to validate spontaneous recruitment as the main source.

## Proposed qualifying visit and combined 10% rule

- Use the supported `ColonyInteractionListener.reportPlayerOpenedMarket` hook. A qualifying visit is physical market access to an eligible size-3+ visible inhabited market, with **at least 30 campaign days since that market's previous qualifying visit**. Only the first opened-market callback for that visit can decide an offer.
- Remote contact screens, Intel-panel browsing, market/cargo updates, repeated dialog opens and close/reopen cycles do not qualify. Leaving and immediately returning to the same market does not reroll. Visiting a different eligible market can qualify independently.
- Store last qualifying visit time, visit sequence, result, candidate ID and venue by market in the save. Consume a qualifying visit on success or failure. Save/load preserves the decision; a declined or hired offer does not trigger a replacement roll.
- On a qualifying visit: one **10%** success roll. On success create **one** generic candidate, with **50% bar / 50% personnel-office** primary venue. This yields 5% + 5% opportunities, not two independent 10% rolls.
- Both venue types are also mirrored in the hub for review. A military contact may refer the same candidate, never generate another. Cross-channel recruitment removes/marks the shared candidate everywhere. If the bar event is not surfaced by the vanilla weighted bar scheduler, the saved offer remains accessible in the hub; no reroll or extra offer is created.
- A market with an outstanding new-system offer does not generate another until the prior offer is hired or declined and a later qualifying visit is due. Candidates do not disappear just because the month changes.
- Preserve all existing officers, promotions, assignments and saved pools. Legacy candidates remain available under an explicitly labelled existing-offers section during migration; do not silently delete them. They are a one-time transitional stock and can temporarily exceed the new target. New rolls use the shared tracker immediately; old independent pools are never refilled after migration.
- Apply reduced station supply only after the new spontaneous path is implemented and tested. The design-only branch changes neither system.

The API hook exists in the available 0.98a-RC7 API. Physical-access versus remote-contact filtering still requires implementation and an in-game check; no unsupported hook is assumed.

## Notification and review proposal

Use a portrait-bearing **Promotion Recommendation** message, not an automatic modal interruption. The existing CampaignUIAPI supports IntelInfoPlugin messages; the recommendation can be a transient message object without registering another standalone Intel item. Clicking it opens the existing Command Crew recruitment view. The durable officer/story remains in the saved promotion queue. Display name, exact role, activity, available source ship/target and the category-specific recommendation. Review, promote and decline remain explicit player actions.

The original 24 full drafts remain on #26. The following compact versions are proposed as safe initial templates; they avoid specific loot, injuries, terrain, machinery, tactical victories or rewards not verified by the trigger. `{target}` is a confirmed entity name when present; otherwise use “the recovery site”, “the surveyed world” or “the discovery site” as appropriate. `{name}` and `{role}` come from the generated officer. No raw placeholders may reach the UI.

| Activity | Department | Proposed recommendation text |
|---|---|---|
| Battle | Command | Following the engagement, {name}'s approach to coordinating the crew stood out. Their colleagues recommend considering them for {role} duties. |
| Battle | Engineering | After the engagement, the engineering team recommended {name} for senior duties. Their practical judgement could be put to good use as {role}. |
| Battle | Science | The bridge team took notice of {name}'s analytical approach during the engagement. They have been recommended for a {role} appointment. |
| Battle | Navigation | Following the engagement, {name} received a recommendation from the navigation watch. Their composure and spatial judgement suggest potential as {role}. |
| Battle | Operations | After the engagement, {name} was recommended for their approach to shipboard organisation. The captain is considering them for {role} duties. |
| Battle | Personnel | Following the engagement, {name} was recommended for their attention to crew welfare and readiness. A senior appointment as {role} is worth considering. |
| Salvage | Command | During recovery work at {target}, {name}'s talent for organising a team attracted attention. Their tactical background may have wider uses; a {role} appointment has been recommended. |
| Salvage | Engineering | Recovery work at {target} brought {name}'s practical technical judgement to the fore. The engineering team recommends them for {role} duties. |
| Salvage | Science | While supporting recovery work at {target}, {name} impressed colleagues with an analytical approach. They have been recommended for a {role} appointment. |
| Salvage | Navigation | Recovery work at {target} gave {name} an opportunity to demonstrate an eye for safe approaches. Their colleagues recommend considering them for {role} duties. |
| Salvage | Operations | During recovery work at {target}, {name}'s organisational instincts drew praise. The recovery team has recommended them for a senior appointment as {role}. |
| Salvage | Personnel | During recovery work at {target}, {name} stood out for their attention to the teams involved. Their colleagues recommend a senior appointment as {role}. |
| Survey | Command | The survey of {target} drew attention to {name}'s disciplined approach to team coordination. The expedition has recommended them for {role} duties. |
| Survey | Engineering | During the survey of {target}, {name}'s practical approach to technical work impressed the team. A senior appointment as {role} has been recommended. |
| Survey | Science | The survey of {target} highlighted {name}'s aptitude for interpreting field observations. Their colleagues recommend considering them for {role} duties. |
| Survey | Navigation | During the survey of {target}, {name}'s attention to expedition movements attracted praise. They have been recommended for a {role} appointment. |
| Survey | Operations | Survey work at {target} brought {name}'s organisational skills to the captain's attention. Their colleagues recommend considering them for {role} duties. |
| Survey | Personnel | During the survey of {target}, {name}'s attention to expedition readiness stood out. They have been recommended for senior duties as {role}. |
| Exploration | Command | Exploration at {target} drew attention to {name}'s measured approach to coordinating a team. A {role} appointment has been recommended. |
| Exploration | Engineering | While supporting exploration at {target}, {name} impressed colleagues with practical technical judgement. They have been recommended for {role} duties. |
| Exploration | Science | Exploration at {target} highlighted {name}'s curiosity and analytical judgement. The team recommends considering them for a {role} appointment. |
| Exploration | Navigation | During exploration at {target}, {name}'s approach to working in unfamiliar surroundings stood out. They have been recommended for {role} duties. |
| Exploration | Operations | Exploration work at {target} drew attention to {name}'s ability to organise personnel and equipment. A senior appointment as {role} has been recommended. |
| Exploration | Personnel | While supporting exploration at {target}, {name}'s attention to team readiness impressed colleagues. They have been recommended for a {role} appointment. |

Templates should be stored centrally by activity/category, with the full approved drafts or later variants supported by the same structure. Variants and specialisation-specific embellishments can be added later without changing role eligibility.

## Settings and compatibility plan (aligned with #21)

Expose the four fleet-level activity chances, shared spontaneous cooldown, combined station chance, bar share, market revisit interval and activity/category weights. Chance sliders use 0–100%; cooldown/revisit sliders use campaign days; category weights have a positive minimum and are normalised to sum to 100. Invalid/missing configuration uses approved safe defaults; an activity cannot acquire a zero/negative total weight. Debug remains separate/off.

Read settings consistently through one settings adapter with JSON fallbacks and LunaSettings overrides. Rate/weight changes apply to the next unclaimed activity or qualifying visit; they do not reroll decisions or regenerate saved candidates. Cooldown uses elapsed campaign time since the last successful recommendation. Venue split/visit settings affect future decisions only.

Do not silently reinterpret existing per-ship `promotionChance`/`nonBattleRecruitmentChance` overrides as fleet-level rates. Introduce explicitly named fleet-level keys and document the migration. This is a genuine behaviour/default change, subject to the approval requested here. #21 need not block the feature if these recruitment controls are delivered as its first settings subset; link both issues and avoid competing sources of truth.

## Implementation and verification after approval

1. Add pure activity/category selection using the existing role/category APIs, eligibility and normalised approved weights; validate all 33 currently recruitable roles are reachable in all appropriate fleet compositions.
2. Replace only recruitment rolls in Events.attempt; keep persistent claims, genuine battle participation and independent progression/events. Test duplicate callbacks, cooldown, invalid/empty fleets and small/large fleets.
3. Add persistent market visit decisions/shared candidate, wire physical visits/bar/office/contact/hub paths, preserve legacy offers and prove cross-channel recruitment deduplication. Test reopening, remote access, save/load, market removal, venue unavailability and timed revisits.
4. Add queued portrait recommendations and all 24 safe template combinations; test placeholders, target absence, text variation support, persistence and no automatic assignment/dialog interruption.
5. Expose and document the settings subset and migration. Test invalid values, missing keys and immediate-versus-future effects.
6. Run seeded distribution checks for the matrix and combined 10% target, plus a gameplay sampling checklist. Compare early (1–5 ships), mid (10–15) and late (25–30) fleets over matched counts of battles, surveys, discoveries, salvage actions and station visits. Record qualifying/nonqualifying visits, actual opportunities, venue and recruitment outcomes separately. Confirm spontaneous supply dominates without large-fleet flooding.

Approval requested: weights, per-fleet rates/shared three-day cooldown, 30-day per-market qualifying-visit policy, 10% shared chance with 50/50 primary venue and shared military referrals, legacy-stock transition, authored-mission exclusion, and portrait-message/queued-review treatment. No code changes activate these proposals before approval. A combined feature release would be a minor increment (proposed 0.23.0 from current main 0.22.1); metadata is unchanged.
