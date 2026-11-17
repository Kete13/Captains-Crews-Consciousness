# Issue 29 — recruitment bar save serialization

## Problem and evidence

A retained DossierBar stored its active DossierDialog in a non-transient field. DossierDialog in turn held the live InteractionDialogAPI, callbacks and renderer-facing object graph. Starsector stores persistent bar events in campaign data, so saving after opening this encounter could serialize live UI state.

The supplied campaign had a 16,574,553-byte encounter subtree containing shared campaign objects as well as 6,740 Starsector UI/graphics objects. Blindly deleting that subtree would leave shared game references dangling. The diagnostic repair retained shared definitions and removed the runtime encounter, reducing campaign.xml from 37,125,041 to 22,688,989 bytes. The 265,002 retained serialized objects had unchanged payloads after reference-placement normalisation, unique IDs and no dangling references. All 32 player Command Crew records, their assignments and active missions were retained.

The owner confirmed that both the UI-only cleaned copy and the separate mission-free copy load. The UI-only result is the relevant isolation: active missions do not need to be cancelled to recover this reported save. This is owner testing of diagnostic saves, not an assistant game playtest of the mod fix.

## Change

- DossierBar.encounter is transient, matching BaseBarEvent's existing runtime dialog/text/options fields and the adjacent notable-captain bar delegates.
- On the existing bar exit callback, finishEncounter ends the event and clears the runtime delegate. Initialising another encounter still resets/recreates the delegate normally.
- Null-delegate stale option callbacks remain harmless.
- No changes to crew records, mission progress, market offer selection, assignment rules or reward logic.

Adjacent source audit: LegendBarEvent, LegendReturnBarEvent and LegendDebugBarEvent already declare their LegendDialog delegates transient. NamedCrewBar stores only a selected index beyond the inherited runtime UI fields. CrewBarEvent retains roster/pool selection data, not a separate interaction-dialog delegate. The inspected save had no remaining Starsector UI/graphics objects once DossierBar's encounter was removed.

## Verification

BarSaveSerializationTests uses the actual DossierBar class and XStream. It seeds an active delegate containing a renderer-facing dialog proxy and callback; a guard converter fails if serialization ever visits that delegate. The regression fails against the pinned original 0.22.0 JAR with "Save traversed live DossierDialog" and passes against the corrected JAR. It also round-trips active commission progress, stable offers, crew role/advancement, ship/captain assignment and familiarity, and checks loaded/stale-click/exit lifecycle behaviour.

Results: 13 serializer/lifecycle assertions plus 298 recruitment, 55 original named-crew, 45 captain-transfer and 279 auto-assignment assertions: **690 passing checks**. These ran against the final rebuilt JAR, not just loose class files. No assistant in-game launch claimed.

Build: DossierBar.java was compiled for Java 8 against the pinned main JAR (commit 8fef99998f0d4a203e4f761b318fac69cbdf74ec), available 0.98a-RC7 API and existing dependencies. Only kete/fo/DossierBar.class changes in the 340-class shipped JAR; all other entries remain byte-for-byte unchanged. Declared game compatibility remains 0.98.5a-RC4. Test-only classes are not packaged in the production JAR.

## Existing saves and in-game acceptance

This is prevention for newly written saves. It is not an automatic repair of a campaign that already contains a serialized live UI graph; failure may occur before the mod's load hooks run. Use the owner's confirmed working UI-cleaned copy for the affected campaign. Do not remove the mod or erase legitimate crew state as a workaround.

On a copy of a working/repaired campaign with this JAR installed:

1. Open a specialist personal commission in a portside bar. Leave it open for later, return to the bar, leave port, save, restart the game and load.
2. Repeat after accepting a commission. Verify its Intel, objective marker, portrait and progress survive. Reopen another specialist bar encounter and repeat save/reload.
3. Verify Escape/back, normal return to the bar, stable offers, and existing crew assignments/familiarity.
4. Optionally inspect campaign.xml: DossierBar must not contain an encounter/dialog subtree or UI renderer objects through that path.

Owner tested and approved this mod build on 2026-11-17: the named-officer dialog, generic officer bar dialog and separate main station recruitment interface each saved and loaded successfully. Approved patch release: **0.22.1**; mod_info.json is updated. Issue 29 may close after the approved merge. Author remains Kete. GitHub Project status access is unavailable; no Project status change claimed.
