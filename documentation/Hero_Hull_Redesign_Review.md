# Hero hull redesigns — character review

Forty-four first-pass concepts for the remaining registered hero hulls. Red Ledger and Far Horizon are already approved and implemented separately.

These are **visual review concepts**, not registered paintjobs. Native-size RGBA previews are provided to judge readability and silhouette. Generated art is not proof of functional alignment: before implementation, every approved ship needs mount/engine/hangar registration against its original sprite, restoration of fixed hardware where necessary, transparent-edge cleanup, phase-glow/deco compatibility checks, and an in-game check. No gameplay statistics, default sprites or hull definitions change in this review branch.

The directions use the current `data/strings/descriptions.csv`, `CaptainRoster.java` and `HeroCampaign.java`. Designs preserve existing palettes and express the ship’s role through engineering. Crows deliberately retain familiar base-hull identity, as their descriptions specify.

## Numbered comparison sheets

Each pair is original on the left and concept on the right. Display magnification is equal within each pair; different ships are not shown at a shared physical scale. Refer to the numbers below when giving feedback.

### Sheet 1 — concepts 1–8

![Sheet 1](../assets/hero_hull_redesigns/review_page_1.jpg)

### Sheet 2 — concepts 9–16

![Sheet 2](../assets/hero_hull_redesigns/review_page_2.jpg)

### Sheet 3 — concepts 17–24

![Sheet 3](../assets/hero_hull_redesigns/review_page_3.jpg)

### Sheet 4 — concepts 25–32

![Sheet 4](../assets/hero_hull_redesigns/review_page_4.jpg)

### Sheet 5 — concepts 33–40

![Sheet 5](../assets/hero_hull_redesigns/review_page_5.jpg)

### Sheet 6 — concepts 41–44

![Sheet 6](../assets/hero_hull_redesigns/review_page_6.jpg)

## Design index

| No. | Hero hull | Base | Design direction | Preview |
|---:|---|---|---|---|
| 1 | The Unbroken | onslaught | Patchwork bulwarks and deliberate gold welds: Voss’s convoy shield. | [PNG](../assets/hero_hull_redesigns/lh_unbroken_concept.png) |
| 2 | Widow's Wake | omen | Charcoal emitter shells and silver conductors for Okonkwo’s electronic hunter. | [PNG](../assets/hero_hull_redesigns/lh_widows_wake_concept.png) |
| 3 | Lamplighter | heron | Protected flight approaches and amber guidance details for Imani’s returning pilots. | [PNG](../assets/hero_hull_redesigns/lh_lamplighter_concept.png) |
| 4 | Crown of Tides | conquest | Flowing pearl-and-gold broadside armour for Valcourt’s exiled flagship. | [PNG](../assets/hero_hull_redesigns/lh_crown_of_tides_concept.png) |
| 5 | Afterimage | medusa | Staggered violet fairings and exposed capacitors for Serrano’s skimmer prototype. | [PNG](../assets/hero_hull_redesigns/lh_afterimage_concept.png) |
| 6 | Bloodhound | wolf | Lean tracking shoulders and energy feeds for Kade’s relentless pursuit. | [PNG](../assets/hero_hull_redesigns/lh_bloodhound_concept.png) |
| 7 | Headsman | sunder | Heavy focusing collars and power conduits for Holt’s finishing blow. | [PNG](../assets/hero_hull_redesigns/lh_headsman_concept.png) |
| 8 | Dead Reckoning | doom | Compass-like phase shells and bearing lines for Vale’s unsettling navigator. | [PNG](../assets/hero_hull_redesigns/lh_dead_reckoning_concept.png) |
| 9 | The Ark | astral | Sheltering habitation and service housings for Sayegh’s evacuation carrier. | [PNG](../assets/hero_hull_redesigns/lh_the_ark_concept.png) |
| 10 | King's Ransom | atlas | Brass cargo rails and extravagant fittings for Quill’s luxury freighter. | [PNG](../assets/hero_hull_redesigns/lh_kings_ransom_concept.png) |
| 11 | Iron Testament | dominator | Layered ivory bastion plates for Thorne’s principled, slow defence. | [PNG](../assets/hero_hull_redesigns/lh_iron_testament_concept.png) |
| 12 | Pale Equation | paragon | Faceted containment geometry and cooling channels for Vey’s constrained AI. | [PNG](../assets/hero_hull_redesigns/lh_pale_equation_concept.png) |
| 13 | Gilded Lie | odyssey | Swept lacquered shell and open trusses for Marr’s stripped, theatrical Odyssey. | [PNG](../assets/hero_hull_redesigns/lh_gilded_lie_concept.png) |
| 14 | Penitent | retribution | Scorched protective plating and repaired evacuation veteran’s armour for Venn. | [PNG](../assets/hero_hull_redesigns/lh_penitent_concept.png) |
| 15 | Hollow Crown | executor | Chipped navy-and-gold command bulwarks for Corven’s diminished royalty. | [PNG](../assets/hero_hull_redesigns/lh_hollow_crown_concept.png) |
| 16 | Carrion Saint | legion | Patched teal workshop panels and rescue markings for Sol’s salvage carrier. | [PNG](../assets/hero_hull_redesigns/lh_carrion_saint_concept.png) |
| 17 | Last Laugh | afflictor | Violet split-shell phase fairings for Rask’s improbable survivor. | [PNG](../assets/hero_hull_redesigns/lh_last_laugh_concept.png) |
| 18 | Saint Elmo | tempest | Copper buses, capacitor housings and scorch marks for Finch’s electrical experiment. | [PNG](../assets/hero_hull_redesigns/lh_saint_elmo_concept.png) |
| 19 | Undertow | manticore | Recoil bracing and calibrated stabiliser rails for Korr’s deliberate artillery. | [PNG](../assets/hero_hull_redesigns/lh_undertow_concept.png) |
| 20 | Paper Tiger | monitor | Nested jade regulator shells for Arakawa’s carefully maintained survivor. | [PNG](../assets/hero_hull_redesigns/lh_paper_tiger_concept.png) |
| 21 | Needle | hyperion | Light open calibration struts for Wren’s fragile teleport prototype. | [PNG](../assets/hero_hull_redesigns/lh_needle_concept.png) |
| 22 | Wretched | enforcer | Overweight mismatched repair plates for Black’s unfinished Enforcer. | [PNG](../assets/hero_hull_redesigns/lh_wretched_concept.png) |
| 23 | The Last Witness | harbinger | Protected recorder housing and ivory tally bands for Reznik’s memory keeper. | [PNG](../assets/hero_hull_redesigns/lh_last_witness_concept.png) |
| 24 | Widowmaker | eradicator | Orange yard armour and recoil braces for Flint’s direct ballistic doctrine. | [PNG](../assets/hero_hull_redesigns/lh_widowmaker_concept.png) |
| 25 | The Carrion King | venture | Numbered green salvage modules and workshop frames for Pike’s rescue Venture. | [PNG](../assets/hero_hull_redesigns/lh_carrion_king_concept.png) |
| 26 | The Quietus | shrike | Clean blue communication baffles for Dacre’s disciplined covert Shrike. | [PNG](../assets/hero_hull_redesigns/lh_quietus_concept.png) |
| 27 | Saint of Ashes | vanguard | Soot-stained defensive layers and rescued-family memorial details for Ysabet. | [PNG](../assets/hero_hull_redesigns/lh_saint_of_ashes_concept.png) |
| 28 | Black Ledger | fury | Severe corporate-security facets crossed by Rehn’s crimson correction stripe. | [PNG](../assets/hero_hull_redesigns/lh_black_ledger_concept.png) |
| 29 | Redacted | scarab | Nested temporal shells and erased contractor bars for Chen’s covert intrusions. | [PNG](../assets/hero_hull_redesigns/lh_redacted_concept.png) |
| 30 | Final Notice | brawler | Scarred blunt armour for Mercer’s former corporate debt enforcer. | [PNG](../assets/hero_hull_redesigns/lh_final_notice_concept.png) |
| 31 | Iron Oath | mora | Carefully restored flight approaches within Harker’s worn carrier bulwarks. | [PNG](../assets/hero_hull_redesigns/lh_iron_oath_concept.png) |
| 32 | Last Bastion | centurion | Compact stepped protective armour for Drazic’s evacuation rearguard. | [PNG](../assets/hero_hull_redesigns/lh_last_bastion_concept.png) |
| 33 | Broken Spear | condor | Repaired carrier service housings for Shaw’s orphaned flight crews. | [PNG](../assets/hero_hull_redesigns/lh_broken_spear_concept.png) |
| 34 | Ghostrunner | falcon | Light indigo-and-cream fairings for Vance’s blockade-running Falcon. | [PNG](../assets/hero_hull_redesigns/lh_ghostrunner_concept.png) |
| 35 | False Manifest | mule | Innocuous expanded cargo modules for Greaves’s concealed passenger refuge. | [PNG](../assets/hero_hull_redesigns/lh_false_manifest_concept.png) |
| 36 | Needle's Eye | kite | Light clipped fairings and renewed copper stripes for Halden’s precision scout. | [PNG](../assets/hero_hull_redesigns/lh_needles_eye_concept.png) |
| 37 | Dead Drop | buffalo | Orderly cargo saddles and service lockers for Tolland’s convoy quartermaster. | [PNG](../assets/hero_hull_redesigns/lh_dead_drop_concept.png) |
| 38 | First Voice | aurora | Flowing laboratory shells and paired amber link traces for Arct’s Aurora. | [PNG](../assets/hero_hull_redesigns/lh_first_voice_concept.png) |
| 39 | Second Voice | manticore | Processor housings and matching amber links for ECHO-7’s artillery platform. | [PNG](../assets/hero_hull_redesigns/lh_second_voice_concept.png) |
| 40 | The Gallows | eagle | Restrained command and fire-control changes, preserving Rook’s reliable Eagle identity. | [PNG](../assets/hero_hull_redesigns/lh_gallows_concept.png) |
| 41 | Carrion | wolf | Restrained striker collars and energy channels for Kade’s armour-finishing Wolf. | [PNG](../assets/hero_hull_redesigns/lh_carrion_concept.png) |
| 42 | Raven | wolf | Restrained emitter shoulders for Venn’s interference Wolf. | [PNG](../assets/hero_hull_redesigns/lh_raven_concept.png) |
| 43 | Jackdaw | wolf | Restrained light fairings for Quill’s nimble skimmer Wolf. | [PNG](../assets/hero_hull_redesigns/lh_jackdaw_concept.png) |
| 44 | Magpie | wolf | Restrained tracking housings for Grey’s watchful point-defence Wolf. | [PNG](../assets/hero_hull_redesigns/lh_magpie_concept.png) |

## Implementation status

- Red Ledger — Battle-Worn: merged in PR #103.
- Far Horizon — The Long Return: approved and merged in PR #106.
- Concepts 1–44 above: awaiting end-of-batch visual feedback; not applied to ships.

## Validation

All 44 previews passed checks for matching source canvas dimensions, an RGBA alpha channel with transparent pixels, and readable PNG data. Uploaded Git blob hashes match the local files. Images are inspected through the comparison sheets. Exact hardpoint and engine alignment is explicitly **unverified for these concepts**; these assets are stored outside runtime graphics and are not referenced by MagicLib.

No jar rebuild or combat tests are needed for this review-only asset change. No release version bump is proposed until approved designs are selected for implementation.

The full character briefs and shared generation constraints are recorded in [Hero_Hull_Design_Briefs.json](Hero_Hull_Design_Briefs.json).
