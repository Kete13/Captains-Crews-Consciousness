# Issue 10 — Crew Board alignment and effective bonus summaries

## Visible behaviour

Click anywhere on a ship row in the Command Crew Crew Board to inspect its bonuses in the right-hand panel. The default is the first shown ship; selecting an assigned officer or an empty department slot also selects the relevant ship. The ship summary combines that ship's local crew modifiers with fleet support it receives. A separate fleet-support section shows effective shared contributions and the number of ships receiving each result. Summaries show up to six effects each by default; **Expand bonuses** reveals the complete list.

Assigned and reserve officer portraits now use exact square panel bounds with a two-pixel inset, instead of a nested tooltip image with implicit padding. Borders and specialist badges use the same bounds, and portrait coordinates follow the panel while scrolling. Shared sprite size/alpha are restored after drawing. Existing non-board portrait layouts retain their previous rendering. Column positions and slot sizes respond to panel width.

## Calculation and scope

`CrewBonusSummary` reads stable crew modifier IDs from the ship's real `MutableStat`/`StatBonus` objects after the normal production sync. It does not sum the prose on officer cards or estimate hypothetical roles. This includes the production affinity, progression and familiarity factors already applied to each officer. Trait and named-signature stat modifiers are included; unrelated skill/hullmod modifiers are excluded.

Percent bonuses add, multiplier bonuses multiply, and flat contributions retain their units. Accuracy and salvage fraction modifiers display as percentage points. Survey reduction has the correct negative requirement sign. These are **combined crew modifiers**, not a replacement ship-stat calculator: vanilla caps, survey minimums, salvage diminishing returns, integer ammunition rounding and third-party processing can affect final gameplay outcomes.

The fleet section filters only strongest-provider fleet-support IDs and the existing temporary fleet navigation event. Different recipient scopes/results are grouped separately with ship counts; bonuses are never multiplied by ship counts or summed across providers. Mothballed recipients are excluded by the production modifier application. Ship-only roles do not become fleet providers. Existing provider-only survey/salvage/ECM rules remain visible as contributions affecting fewer ships, not falsely presented as fleetwide auras.

Fighter/bomber weapon damage and hull bonuses are evaluated from the same current local officers and strongest-provider functions used in the fighter-spawn callbacks. Strike Coordinator effects are restricted to the selected carrier's bomber wings; the displayed bomber damage total includes applicable shared Flight Officer support once. Wing results are labelled conditional on spawning and require fighter bays. The fleet section separately labels its spawned-wing contributions. Temporary maximum-CR and navigation stat effects are included in their real ship/fleet scopes. Named combat-trigger bursts and rare-event chance traits are listed as conditional notes rather than unconditional numeric stats.

## Refresh and compatibility

The board uses the existing non-forced production sync on page construction. Assignment actions refresh the Intel item as before. A small panel-local observer checks every 30 UI frames, including zero-time paused frames, for changes in ship/captain/assignment/progression/affinity/familiarity/traits/equipment and temporary-stat state. The signature uses one fleet-list snapshot rather than one copy per officer. Only the current board generation may request an external-change refresh; nothing is installed in campaign scripts or persisted as a calculated bonus cache.

No assignment rules, save keys, role bonuses, stacking rules or auto-assignment logic change. The new optional ship-selection/expanded-state fields default safely on an existing Intel object. Before merging, this branch was integrated with the approved PR #23 auto-assignment changes now on main. The new assignment solver and Unassign all button are retained alongside the row selection, scrolling and summaries.

## Verification

- Production and available tests compile targeting Java 8 against the local 0.98a-RC7 API/LunaLib. Declared compatibility remains 0.98.5a-RC4. Rebuilt `jars/HeroHulls.jar` included.
- **19 selected suites pass, 3,662 assertions.** `CrewBonusSummaryTests` supplies 44 focused checks for multiplier aggregation, exclusion of unrelated modifiers, flat/percentage-point units, temporary-event scopes, strongest providers, affinity/familiarity/progression, inactivity, captain moves, cache reconstruction, bomber scope, ship selection, paused external refresh and scroll-relative portrait geometry.
- Existing role, NPC, transfer, save-load, event, familiarity, combat UI and Intel layout checks pass. The established campaign refresh test retains one fleet-list copy per forced refresh and zero full stat rebuilds for familiarity-only changes.
- The final UI observer/signature and compact-summary change were followed by another production build and focused summary regression run. No Starsector launch or rendered in-game screenshot is claimed; headless geometry checks cannot prove the engine's visual clipping/render order.
- Historical full-suite capacity assumptions are not rewritten by this UI change. This is not a claim that every legacy test suite passes.
- Proposed coordinated release remains **0.21.0**. Current mod version **0.20.1**, author **Kete**, and gameVersion **0.98.5a-RC4** remain unchanged.

## Maintainer playtest

1. Load an existing save and open the Crew Board at wide and narrower UI sizes. Compare empty, partial and full department rows; scroll both columns. Check portraits, category borders, selection outlines and specialist badges.
2. Click different ship names, assigned officers and empty slots. Check selected ship headings and compact/expanded lists.
3. Assign/unassign/promote crew, move captains in Fleet/Refit, and return to Intel. Check that old/new ship totals and shared-provider counts update. Repeat after save/reload.
4. Compare duplicate fleet-support roles at different ranks and with Mentor; verify only the strongest provider is counted. Include reserves, mothballed ships, phase restrictions and ship-only roles.
5. Compare affinity matches and familiarity tiers, supply multipliers/traits, survey/salvage units, temporary event buffs and conditional named effects.
6. Check carriers with bombers and fighters against another carrier and a ship with no fighter bays. Verify local Strike Coordinator effects and shared Flight/Hangar support remain distinct.

Leave issue 10 open pending maintainer acceptance.

## Maintainer feedback follow-up

- Selecting a slot or ship, and automatic refreshes, preserve both pane scroll offsets. Capture happens before the old UI can reset its scroller; restoration is deferred to the new panel's first advance so layout/clamping has completed. Scroll component references are transient.
- The selected ship has a whole-row background highlight. Row-wide hit testing includes the portrait, name/class, captain, count and gaps. Actual department slot rectangles remain delegated to their assignment controls; those actions also select the target ship for stats.
- Ship effects now show `total (local bonus)` for every listed stat, including explicit zero-local values for fleet-only contributions. Local values filter out shared fleet-support/navigation effects, retaining assigned-role, trait, named-signature and local event modifiers. Multipliers are combined separately for total and local; the local number is not obtained by subtracting percentages. Wing totals likewise show their carrier-local contribution in brackets.
- Added regression checks simulate UI teardown resetting the old offsets, click row regions and slot boundaries, confirm one highlighted row, and verify total/local arithmetic. All 19 selected suites pass (3,662 assertions); rebuilt jar included. Actual in-game scrolling/highlight/clipping still require maintainer re-test.
