# Hero Hulls 0.9.2 — Kete

Fixes startup error: Weapon spec [pulse] not found, encountered while loading lh_needle_Standard.variant.

The Pulse Laser weapon id is pulselaser. Corrected four mounts across lh_needle_Standard.variant (three) and lh_saint_elmo_Standard.variant (one). The earlier aiType CUSTOM hotfix and user-corrected STAT_MOD / SHIP_SYSTEM types remain included. No Java or combat balance values changed.

Checked every weapon reference in the mod's variant loadouts and skin built-ins against weapon definitions observed loading in the supplied starsector(6).log, excluding IDs the same log explicitly reported as absent from weapon_data.csv. Regression validation rejects the original pulse typo. This is a reference check using the available log, not a complete in-game startup test.

Replace the installed HeroHulls folder with this build. No new campaign is required for corrected packaged variants.
