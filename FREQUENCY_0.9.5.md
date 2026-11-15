# Hero Hulls 0.9.5 — Kete

LunaLib menu: Mod Settings -> Legends of the Sector - Hero Hulls -> Hero missions -> Offer 1 hero mission per X bars.

Default X: 8. This means one mission offer out of eight eligible bars on average (12.5%). Set 4 for one in four, 16 for one in sixteen, or 1 for every eligible bar. Integer range: 1–1000. The setting controls random new recruitment offers; completed-mission debrief/recruitment contacts remain guaranteed. Playtest approval flags and saved mission progress are unchanged.

The previous implementation combined an internal probability with the normal bar-event lottery, making actual appearances rarer than its configured chance. New offers now use a persistent bar event and a single explicit probability. Rolls remain stable for each market during a campaign month, so re-entering a bar or reloading does not reroll it. At most one normal random commission can be accepted from the same bar in the same month. Accepting or recruiting through the separate debug terminal is unaffected.

The menu value is read live; its change listener refreshes cached bar selections. Close and re-enter an already-open bar to see updated options. Unrelated bar events and completed-mission contacts are preserved. LunaLib is optional at runtime; without it the JSON fallback barMissionEveryBars defaults to 8. The older barMissionChance setting is superseded. Runtime integration uses direct LunaLib API calls, with no reflection and no bundled LunaLib classes or jars.

Targets gameVersion 0.98.5a-RC4, as requested. Replace the existing HeroHulls folder and reload the save. This includes all previous startup, weapon and return-to-bar fixes.

Validation: all production source compiles against the available public Starsector API and LunaLib. 118 assertions cover the default, bounds, actual offer visibility, live fallback changes, repeat-visit suppression, cache migration/expiry, preservation of follow-up contacts and approval flags. A 100000-market seeded simulation yielded 12446 offers at default 8. The optional fallback was exercised without LunaLib on the runtime classpath. LunaLib menu rendering and full campaign behaviour still require in-game verification.
