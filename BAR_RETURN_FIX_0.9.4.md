# Hero Hulls 0.9.4 — Kete

Fixes missing post-battle bar encounters, including Mateo Rook's Outstanding Balance commission.

Previously, completed commissions were prioritised only after a normal LegendBarEvent was chosen. That random/managed event could be absent from the bar list or its cached selection, so the instruction to return to any bar was unreliable.

Adds a separate, persistent return-contact event at visible markets. It bypasses the ordinary offer lottery and remains present while any hero awaits debrief or recruitment. Existing cached bar lists gain the return contact without discarding unrelated events or changing their expiry. Multiple completed commissions share a menu. The hunting pair is listed once and remains available if one partner still needs recruiting. Fully recruited or forfeited contacts leave the menu.

Installation: replace the installed HeroHulls folder and load the existing save. No battle replay or new campaign is required. At any ordinary bar, select 'Meet Mateo Rook about the completed commission' if he is the only pending contact, or 'Meet your returning heroic contacts' if there are several. Speak with Mateo, hand over the recovered evidence, then ask him to join. A free officer slot is still required. The Intel contact button and player-bar debug terminal remain available.

All unapproved missions remain eligible for ordinary new bar offers; playtest sign-off flags are unchanged. This update does not mark missions complete, recruit captains automatically, consume evidence on load or reset saved quest progress. Previous aiType, description-type and weapon-ID fixes are included.

Validation: source compiles against the available public API. 30 regression assertions exercise the completed Mateo save state, named bar prompt, actual menu routing into Rook's handover/recruitment dialogue, persistent registration, cached-selection insertion/removal and expiry preservation, ordinary/non-player markets, zero new-offer probability, multiple/paired contacts and preservation of saved evidence/progress. No gameplay data or art changed. Full runtime verification in Starsector is still needed.
