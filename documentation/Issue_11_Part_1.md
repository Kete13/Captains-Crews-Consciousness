# Issue 11 part one

This first part implements the 16 officer records (17 people), extracted portraits and signature abilities. The Calders remain one inseparable record. Recruitment missions, personal quests and conversations are reserved for parts two and three. Definitions retain the narrative source and future event data, but those systems are not activated by this part.

## Access for testing

Enable the existing debug mode in LunaLib, open the bar debug console and choose **Recruit all dossier specialists (Calders together)**. This is the only recruitment route in part one. Each identity joins at most once per campaign. Assign them through the existing Command Crew board. Debug mode remains off by default. Normal campaign offers follow in part two.

## Character checklist

| Record | Ordinary role | Fixed signature | Portrait and visible skill | Recruitment / narrative |
| --- | --- | --- | --- | --- |
| Dr. Iona Vey | SCIENCE | Echoes of the Domain | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Garrick "Sparks" Holt | REACTOR_SPECIALIST | Overclocked | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Nyra "Ghost" Sable | SENSORS | Ghost Network | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Brother Malach | SURGEON | No One Left Behind | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Kira "Deadeye" Voss | FIRE_CONTROL | Perfect Solution | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Unit K-47 "Patch" | FLIGHT_DECK | Machine Whisperer | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Captain Emeritus Sol Renn | JUMP | Pathfinder | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Tamsin "Rivet" Cole | DAMAGE_CONTROL_CHIEF | Too Stubborn to Die | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Dr. Selka Marr | EW | Backdoor | Packaged and registered; headless verified | Parts 2 / 3 pending |
| "Lucky" Jax Moreno | SALVAGE | One More Look | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Professor Barnaby "Fizz" Wexler | REACTOR_SPECIALIST | It Should Work! | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Marigold "Magpie" Finch | SALVAGE | Finders Keepers | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Zadie "Static" Kwon | EW | Ghost in the Network | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Lyssara "Lys" Venn | SCIENCE | Adaptive Biology | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Mei-Lin "Cipher" Tan | SENSORS | Listening to the Void | Packaged and registered; headless verified | Parts 2 / 3 pending |
| Darius and Rhea Calder | REPAIRS | Two Heads, One Wrench | Packaged and registered; headless verified | Parts 2 / 3 pending |

All portraits were extracted from the three DOCX packages, associated using their paragraph/image relationships, visually inspected, and resized to 256 by 256 without altering composition. All three downloaded documents match their GitHub blob hashes exactly. The mapping JSON records the source document, image relationship, exported asset, hash and skill registration. No new portraits were generated.

## Agreed mechanics and balance choices

- Patch: +3 percentage points maximum CR for automated fleet ships while actively assigned to an eligible crewed ship. Drone-only bay replacement-rate benefit is +5%, bounded by the game rate cap; human wings are excluded.
- Lyssara: the player fleet survey-cost multiplier is multiplied by 0.9 while interacting with a planet whose hazard is at least 150%, while she is actively assigned. Vanilla flat costs, integer rounding and minimum requirements still apply, so individual displayed quantities can remain unchanged at a rounding boundary. Discount is not duplicated. Each newly surveyed qualifying planet has a 20% chance to yield 5–15 organics, once.
- Iona: on a newly completed survey, a 15% chance to add surveyed scattered technological ruins to an uninhabited planet without existing ruins; separately a 10% chance to reveal an existing eligible undiscovered salvage site in another system at least ten light-years away. These are the owner-agreed replacement mechanics, not the original survey-data sale proposal. Discovery adds coordinates; it does not recover the site remotely. If no eligible distant site remains, no replacement site is fabricated. Tagged mission targets, core and hidden systems are excluded.
- Wexler: one experiment per deployed ship per battle, with 40 / 35 / 25 percent branch weights. Repeated advancement does not compound the experiment.
- Tamsin: one 3%-of-maximum-hull emergency repair per battle below 30% hull. Calders: one 2% repair; the future Mara quest upgrades it to 3%. The permanent +5% integrity and 4% faster component repair operate now.
- Nyra and Mei share a nonstacking +5% fleet sensor signature. Sol grants a nonstacking 3% fleet fuel reduction. Fixed signatures do not multiply with captain familiarity; ordinary role talent retains the existing progression and familiarity rules.
- Zadie: one 5-percentage-point local enemy autofire-accuracy disruption within 1,200 units; overlapping sources use one modifier, with source cleanup. Her local ECM contribution is +3 percentage points.
- Salvage cache chance: one eighth per eligible activity and active specialist, with a seven-day individual cooldown. Intelligence leads from non-Iona signatures have a fourteen-day cooldown. Sol and Zadie can contribute topography on first entry to new systems.
- Signature is a visible fixed skill, separate from both normal advancements and their two nonduplicate random traits. Existing configurable crew capacity and department restrictions are preserved; this implementation does not reset the current six-slot default back to the older three-slot document baseline.
- Malach's injury-prevention clause is conditional on an injury system. The current mod has none, so no injury-prevention implementation or compatibility is claimed. His casualty reduction works.

## Implementation and validation

Core entry points: DossierCrew, DossierSkills, DossierEffects, DossierActivity, DossierDiscoveryIntel and DossierNotice. HeroPlugin loads definitions/textures and installs transient activity callbacks. Link and Plugin refresh fixed effects. OfficerRow and CrewBonusSummary display signatures and their local/fleet contributions. Original NamedCrew save arrays remain unchanged; new records use a separate versioned map.

No per-frame random reward rolls or world scans. Survey, salvage and jump rewards use one-time activity claims. The paused-capable context check only maintains Lyssara's discount; discovery scans occur on a successful activity roll.

Production compiles against available 0.98a-RC7 API and LunaLib targeting Java 8. Declared game compatibility stays 0.98.5a-RC4. No in-game playtest is claimed. Verify the combat simulation and full mission/narrative flows in later parts; they are not included here.

In-game core checks: recruit via debug, verify all portraits/signature tooltips, assign/unassign/mothball, inspect Patch on an automated fleet ship, survey at 149%/150% hazard, inspect Iona's ruin/discovery notices, and verify Wexler, Zadie, emergency repairs and mixed drone/human wings in combat. Test save/reload on a copy of a campaign.

Proposed release remains 0.21.0 based on checked main 0.20.1; metadata is unchanged pending release approval. Keep issue #11 open through the remaining parts and owner in-game acceptance. GitHub Project status is unavailable and has not been changed.

Verified results: **333 core assertions**, **55 original named-crew assertions**, **45 captain-transfer assertions**, and **279 auto-assignment assertions** pass (712 total). Core checks cover unique records and fixed skills, portrait assets, unchanged roster/progression, signature application/cleanup, Patch automated CR and drone-only effects, Lyssara threshold/resources, Iona actual ruins and distant-site revelation plus duplicate suppression, experiment weights, emergency-repair limits and overlapping disruption cleanup. Future event dialogue is checked as data only, not claimed executed.

Combat follow-up: emergency-repair usage and the chosen Wexler experiment are keyed to fleet-member identity in the combat engine, so retreat/redeployment does not reset them. A lightweight combat cleanup removes disruption after a source leaves play, even if its own listener stops advancing. Five added assertions cover redeployment, the next battle and overlapping retreat cleanup. Auto-assignment retains its existing ordinary-role scoring; these new fixed signatures are not given a separate utility weight in that algorithm.
