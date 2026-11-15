# Hero Hulls 0.9.1 — Kete

Fixes startup failure: `java.lang.RuntimeException: Key [aiType] is required`, first reported while loading lh_anchored_barrage.system.

Eight systems declared aiScript without the required aiType. All eight now declare aiType CUSTOM and retain their existing custom AI classes. No Java code or gameplay balance changed. The user's STAT_MOD and SHIP_SYSTEM corrections are retained.

All system definitions are checked for required id/type/aiType fields, and custom AI entries are checked for aiScript and compiled implementation. Regression tests deliberately remove aiType and aiScript to ensure both omissions fail validation. Full runtime startup still requires verification in Starsector 0.98a.

Replace the existing HeroHulls folder with this build. All 24 ships/captains and 25 missions remain included.
