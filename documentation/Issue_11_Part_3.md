# Issue 11 part three — personal stories and expeditions

Core identities and portraits were approved in part one; normal recruitment was approved in part two. This part activates the 45 preserved personal events and conversations, including nine linked-character scenes, and implements the four personal quest outlines. It does not change any existing officer definition, background, signature, recruitment stage or original dialogue paragraph.

## Campaign behaviour

Actual survey, salvage, exploration and victorious player battle callbacks can queue a relevant conversation for an actively assigned specialist. Battle scenes require that officer's ship to have deployed. Each activity is claimed once. Queue at most one conversation per activity, use a deterministic rotating start position to avoid permanently preferring the first officer, and impose a 20-day cooldown per officer. Each authored event occurs once; linked scenes require their other character to be aboard the roster. No per-frame story polling is added.

Open **Intel > Command Crew > Officer Roster > Service Diary**. New scenes and open proposals have buttons; dialogue resumes from its saved line. Completing the dialogue records the full transcript with speaker portraits, including the player, linked specialists and the shared Calder portrait. Read scenes remain in individual and fleet history. Choices and outcomes are stored, and reopening a transcript cannot repeat costs or rewards. Pending proposals continue to count toward the hub's new-conversation indicator.

Personal events grant the configured small rewards or time-limited benefits, with costs and risks shown before the decision. Insufficient resources leave a proposal open without charging. The Calder regulator offers tested, risky and decline choices. No new recruitment lottery or duplicated officer identities are introduced. Temporary event benefits use the existing modifier keys, remain assignment-dependent, and do not multiply with captain familiarity.

## Personal quests

| Specialist | Quest | Objectives | Total supplies | Final reward |
| --- | --- | --- | --- | --- |
| Marigold Finch | The Station That Wasn’t There | Auction records, towing manifest, station stores | 10 | 30 supplies and 2,500 credits |
| Lyssara Venn | The Nacre Expedition | Quarantine archive, sealed cultures, field laboratory | 15 | 30 organics; station remains quarantined |
| Mei-Lin Tan | The Transmission That Hasn’t Happened | Receiver archive, echo relay, quiet receiver | 0 | 10 topography progress and an eligible existing distant lead if available |
| Darius and Rhea Calder | Mara’s Last Project | Scrapyard logs, recovered regulator, test bench | 15 | Mara’s Safeguard increases their emergency hull repair from 2% to 3% |

The three destinations per quest use dedicated mission markers, not vanilla communications relays. The quest has its own persistent card in the existing **Recruit / promote** mission index, with current objective, supplies and map button. Missing markers can be restored without losing dialogue progress. Every objective validates its current marker, stage, completed dialogue and supplies before advancing. Old clicks cannot complete newer steps. Completion archives the card and removes the marker. Dismissing the specialist closes an active expedition without granting its final reward.

The 84 new quest lines expand the source outlines into twelve short scenes. Original Calder conversations and all original event scripts are retained verbatim. The Calders find evidence of a concealed preventable engineering failure and complete Mara’s stabiliser; this does not add a sector-spanning conspiracy. The Echo Network leaves unexplained observations explicitly uncertain. These new scenes and balancing values are ready for owner review, not claimed as in-game accepted.

## Character checklist

| Character record | Personal events including linked scenes | Quest | Portrait and transcript | Automated status |
| --- | --- | --- | --- | --- |
| Dr. Iona Vey | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Garrick "Sparks" Holt | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Nyra "Ghost" Sable | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Brother Malach | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Kira "Deadeye" Voss | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Unit K-47 "Patch" | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Captain Emeritus Sol Renn | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Tamsin "Rivet" Cole | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Dr. Selka Marr | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| "Lucky" Jax Moreno | 1 | None | Existing approved asset; speaker-aware diary | Pass |
| Professor Barnaby "Fizz" Wexler | 5 | None | Existing approved asset; speaker-aware diary | Pass |
| Marigold "Magpie" Finch | 5 | The Station That Wasn’t There | Existing approved asset; speaker-aware diary | Pass |
| Zadie "Static" Kwon | 6 | None | Existing approved asset; speaker-aware diary | Pass |
| Lyssara "Lys" Venn | 6 | The Nacre Expedition | Existing approved asset; speaker-aware diary | Pass |
| Mei-Lin "Cipher" Tan | 5 | The Transmission That Hasn’t Happened | Existing approved asset; speaker-aware diary | Pass |
| Darius and Rhea Calder | 8 | Mara’s Last Project | Existing approved asset; speaker-aware diary | Pass |

## Source and save verification

All three authoritative DOCX files were read in full and their embedded images extracted and visually reviewed. Their bytes match the source Git blob hashes recorded in the existing asset mapping. All sixteen exported portraits match the approved portrait hashes exactly; this part does not replace image assets. `validation/issue_11_personal_stories.json` records the per-character mapping and source proof.

New saved fields contain only progress, outcome text and a standard personal quest Intel card. Live story and quest dialogs, UI objects and callbacks are never stored in campaign state. The real XStream tests retain dialogue position, decisions, quest position and lasting reward flags. Existing bar serialization checks also pass. Existing crew assignments and familiarity fields retain their current identities and schema.

Production compilation targets Java 8 against the available Starsector API and LunaLib dependencies. Eleven automated suites pass, including all 45 event decisions, all quest stages, marker restoration, insufficient supplies, stale callbacks, repeat rewards, cross-character gating, dialogue resumption, save/load, roster integration, recruitment, captain transfers, auto-assignment and the approved combat-pip/refit regressions. The full outputs are in the validation JSON. This is not a running-game, combat-renderer or Starsector 0.98.5a-RC4 playtest. `first_officer_tests/run_dossier_story_tests.sh` runs the focused story and existing core/recruitment/hub/save suites after a normal build.

## In-game acceptance

1. On a backed-up existing save, recruit or use the existing debug recruiter for dossier specialists. Assign them to eligible ships. Perform a fresh survey, salvage, exploration jump or victorious battle with their ship deployed. Check a portrait notification and the hub new-conversation marker.
2. Open Service Diary, hear part of a scene, leave, save and reload. Reopen at the same next line. Finish, inspect the speaker portraits and reread the stored transcript from the individual and fleet diary.
3. Test a paid proposal with insufficient resources, then pay once. Reopen it and check money/cargo cannot change again. Test decline and both Calder regulator configurations. Check temporary benefits expire and remain inactive in reserve.
4. Keep the required linked specialist aboard for a cross-character scene; check the right portraits, and that the transcript is visible for both participants. Revisit the same activity: it must not queue another copy. A new event for an officer requires a fresh relevant activity after the 20-day cooldown.
5. Begin each of the four quests. Check costs before accepting, the existing mission index, map destination and all three objective conversations. Leave/reload midway and verify progress. Try missing supplies and repeat interaction at an old marker. Finish and check exactly one final reward and no active completed marker.
6. Test permanent dismissal during a personal expedition: it should close without its final reward. Recheck existing recruitment, captain reassignment, six-portrait refit display and 55%-opacity original-colour combat pips.

Proposed release: **0.23.0** based on main 0.22.1. Metadata is unchanged pending release-version approval; compatibility remains 0.98.5a-RC4 and author Kete. Issue 11 stays open until owner review and in-game acceptance. GitHub Project status is unavailable through the current connector and has not been changed.
