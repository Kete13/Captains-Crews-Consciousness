# Issue 11 — part 2: recruitment commissions

Part 1 was owner-approved and merged in PR #27 as 0.21.0. This part enables ordinary recruitment and persistent mission Intel for the 16 records / 17 characters. Personal quests and cross-character conversations remain part 3; their stored definitions are not scheduled here.

## Player flow

- Eligible size-3+ visible markets have a stable one-in-sixteen market/month offer. Reopening the same bar does not reroll it; accepting that offer does not expose another that month. This is a separate specialist commission pool from notable-captain missions.
- Accepting records a dedicated important Intel card with the current step, required task and map button. There is no deadline. Station pickup contacts are handled at the accepting bar. Other objectives use inert rendezvous markers; no vanilla communications relays are overwritten.
- Each objective validates the active marker and requirements before charging supplies or advancing. Combat/trial stages require a matching victory or an explicitly available payment alternative. Missing/expired markers can be restored without resetting progress.
- On completing all objectives, Speak with the specialist in the mission Intel opens the full recruitment dialogue. Continue later preserves the current line. The final welcome adds the specialist to reserve through the normal crew system, including the inseparable Calders. No return-bar lottery is required.
- Accepted, completed and declined commissions remain in the Command Crew commissions index. Debug recruitment is labelled Recruited separately, not a completed commission. Debug-only Offer buttons permit each commission to be tested; undiscovered officers are not listed normally.

## Character checklist

| Specialist | Commission | Ordered objectives | Headless flow | In-game |
| --- | --- | --- | --- | --- |
| Dr. Iona Vey | The Forgotten Signal | Reach the Domain installation (rescue, 10 supplies) | Pass | Pending |
| Garrick "Sparks" Holt | The Unstable Genius | Leave the shipyard (scan); Reach a safe workshop (deliver) | Pass | Pending |
| Nyra "Ghost" Sable | The Woman Who Wasn't There | Take the anonymous passenger aboard (scan); Resolve the corporate demand (battle) | Pass | Pending |
| Brother Malach | Mercy Without Permission | Collect the medical shipment (scan); Supply the excluded patients (deliver, 20 supplies) | Pass | Pending |
| Kira "Deadeye" Voss | One Shot Too Many | Complete Kira's simulator trial (trial) | Pass | Pending |
| Unit K-47 "Patch" | A Machine Called Patch | Recover the damaged drone (rescue, 10 supplies) | Pass | Pending |
| Captain Emeritus Sol Renn | The Long Way Home | Follow the old route (scan); Chart the far end (scan) | Pass | Pending |
| Tamsin "Rivet" Cole | Holding It Together | Recover the freighter crew (rescue, 10 supplies) | Pass | Pending |
| Dr. Selka Marr | The Ghost in the Machine | Decrypt the station message (scan); Silence the rogue intelligence (battle) | Pass | Pending |
| "Lucky" Jax Moreno | Fortune Favours the Fool | Inspect the worthless wreck (scan); Make one more pass (operation, 10 supplies) | Pass | Pending |
| Professor Barnaby "Fizz" Wexler | An Unexpected Detonation | Meet the station administrator (scan) | Pass | Pending |
| Marigold "Magpie" Finch | The Auction of Absolutely Nothing | Inspect the auction container (scan); Escape the claimants (battle) | Pass | Pending |
| Zadie "Static" Kwon | Dead Air | Collect Zadie from the bar (scan); Reach a safe port (battle) | Pass | Pending |
| Lyssara "Lys" Venn | The Garden That Grew Teeth | Evacuate the researchers (rescue, 10 supplies); Secure the central specimen (operation, 10 supplies) | Pass | Pending |
| Mei-Lin "Cipher" Tan | A Voice in the Static | Locate the anomalous relay (scan); Heed the warning (scan) | Pass | Pending |
| Darius and Rhea Calder | The Ship That Wouldn't Die | Inspect the battered freighter (scan) | Pass | Pending |

## Branches and limits

- Human rescues recover ten crew once. Patch is recovered without a human-crew reward. Supply costs are shown before accepting.
- Nyra, Marigold and Zadie interceptions allow 5,000-credit safe passage instead of fighting. Selka’s automated defenders do not. These optional fees are shown only where applicable.
- Zadie may agree to a 2,000-credit fee paid once on joining. Surrendering her requires a second confirmation and permanently closes her recruitment.
- Kira uses newly created, separately captained Hammerhead and Enforcer combatants with cloned installed loadouts. The player fleet is not replaced, and its ships, captains and cargo are not borrowed. Copies are cleaned on return, leaving, and loading after an interrupted trial. Actual engine battle handoff still needs in-game verification.
- Opposition uses fitted installed vanilla variants, not hardcoded weapon IDs. Missing required variants leave the objective open.
- All final recruitment paragraphs are retained from the configured dossier data, including the eighteen-paragraph Calder recruitment. Personal event effects and post-recruitment quest scheduling remain inactive.

## Implementation

New: DossierMissions, DossierDialog, DossierBar, DossierMissionIntel, DossierRecruitmentBoard and DossierTrial. DossierCrew stores additive mission status/Intel/origin fields and installs recruitment callbacks on campaign load. LegendCampaignPlugin routes only the new tagged rendezvous. Existing named-officer arrays and normal captain missions remain unchanged. No per-frame mission scans are added.

Version proposal: **0.22.0** for the new recruitment feature, based on main 0.21.0. Metadata remains at the already-approved 0.21.0 until the owner approves the next release. Author Kete; declared game version 0.98.5a-RC4.

## Validation

Production compiles for Java 8 against the available 0.98a-RC7 API and LunaLib. This is not a 0.98.5a-RC4 runtime playtest. Automated results: 298 recruitment assertions, 333 core assertions, 55 original named-crew assertions, 45 captain-transfer assertions and 279 auto-assignment assertions (1,010 total). All pass. The recruitment fixture covers all 16 ordered flows, exact supply/reward charging, combat gates, stale callbacks, permanent surrender, optional fees, marker restoration, final Intel dialog routing, stable market offers and disposable-trial preparation/cleanup. It does not emulate the combat engine or renderer.

In-game acceptance checklist:

1. On a copy of an existing campaign, save/reload before accepting, between objectives, after combat and during the final recruitment conversation. Verify roster/assignments remain intact.
2. Enable debug, open Command Crew commissions in Intel and use Offer for each record. Verify portraits, readable dialogue, Escape/back, difficulty colour and costs. Disable debug and verify offer buttons disappear.
3. Accept a normal bar offer; reopen the bar and confirm it does not expose another officer that month. Verify the contact stage advances at the same bar for the station-start commissions.
4. Travel using each map button, interact with the marked rendezvous and finish every step. Try insufficient supplies, a battle loss, a stale dialog and repeated completion; verify no duplicate costs or rewards.
5. Test Selka’s forced battle, the three payment alternatives, and both Zadie outcomes. Verify her fee cannot pay twice.
6. Run Kira’s trial, win/lose/retry/leave and reload after interruption. Check the real fleet’s ships, captains, cargo, credits and CR before and after; check no training fleets remain.
7. Finish through Intel without visiting a bar. Verify normal reserve assignment and advancement, completed Intel retained and no duplicate recruits.
8. Verify no personal quests/conversations from part 3 start. Keep issue #11 open until all parts and owner testing are accepted. GitHub Project status is unavailable and has not been changed.
