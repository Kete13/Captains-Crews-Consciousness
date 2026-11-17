# Fixed officer origins — issue 35

## Revised owner criteria, 17 November 2026

When the previous logic would produce a Player background (including spontaneous promotion backgrounds), replace it using:

- 25% Independent, uniform selection among its eligible markets.
- 75% a non-Independent faction with player relationship **strictly above -20** (API value > -0.20), uniform by eligible faction and then uniform among its eligible markets. The player's own faction is eligible if it owns an eligible market; ownership of a market establishes it as an available origin. Independent is excluded from this branch, preserving the 25/75 split when both pools exist.

The earlier Friendly/Cooperative restriction and exclusion of player-owned markets are superseded. This broader threshold avoids excessive Independent fallbacks when few factions reach Friendly.

## Selection timing and display

Roll and store origins **when a candidate is generated, before the candidate list is displayed**. The final origin is visible while reviewing candidates. Existing unresolved saved candidates are resolved on load; the common background-display path also resolves any remaining legacy pending candidate before showing it. Reopening a list, hiring, ownership changes and diplomacy changes do not reroll the result. Existing frozen origins retain their historical identities; this revision does not redistribute previously frozen Independent officers.

Store faction ID, full faction name, market ID and market name as scalar fields. Prefer FactionAPI.getDisplayNameLong, with display-name/ID fallback if unavailable. All market-backed backgrounds use **Market name (Full faction name)**, including ordinary non-player candidates where their origin faction has an eligible market. Display is assembled from stored names, never current ownership or diplomacy. Existing authored biographies remain authored; replacement-origin generated biographies use the same snapshot.

Ordinary non-player backgrounds retain their original faction rather than being redistributed through the replacement lottery. Their faction name and a matching market, when available, are frozen at their first resolution. Player-origin replacement aligns the officer's Person faction with the selected origin, preserving portrait, role, training, traits and assignments.

## Eligibility and fallbacks

Normal market eligibility uses the existing rules: size 3+, visible, and not planet-condition-only. Use its actual owner at selection time, including modded factions and established player factions.

If just one preferred pool exists, use it. If neither has a normal eligible market, retry with actual populated markets regardless of size/visibility, retaining the same relationship threshold and Independent/player inclusion rules. If no qualifying market exists even then, store explicit **Unrecorded port (Independent)** without a market ID. Do not invent an extant market or silently bypass the relationship threshold using a hostile faction.

The 25/75 distribution applies to replacement origins when both pools are available, not all authored officers or pre-existing Independent station candidates.

## Save compatibility and changes

Officer fields are additive, and no live market/faction references are stored. Existing unresolved roster officers and pending pools migrate once per officer; the persistent originResolved flag prevents subsequent rerolls. Old origins already frozen by earlier PR builds are preserved. Read-only display can resolve a legacy pending background once, but cannot change a resolved one.

Changed areas: OfficerOrigin selection/snapshot/display, Plugin generation/load migration, Affinity shared display, CrewHistory biography/recruitment integration, focused tests, rebuilt jars/HeroHulls.jar. Version metadata is unchanged. Game compatibility remains 0.98.5a-RC4; author Kete.

## Verification and playtest

812 automated checks pass against the shipped JAR: 23 origin checks plus 789 existing hub/recruitment/serialization/crew checks. Checks include exact -20 exclusion and above--20 inclusion, full-name/market-first formatting, established player-faction markets, preview-time resolution and repeat stability, a seeded 10,000-candidate distribution, uniform faction selection despite unequal market counts, empty-pool fallbacks, recruitment callbacks, scalar snapshot round trips and one-time migration. Serializer tests isolate origin fields from mocked PersonAPI instances. Java 8 target using available 0.98a-RC7 API dependencies; no local game launch or playtest claimed.

Please test:
1. Open a new candidate pool at a player market or receive a promotion: final origin is visible before recruitment, with no deferred-origin notice.
2. Review factions at -20 and slightly above -20; only the latter belongs in the 75% replacement pool. Sample player-owned and modded markets.
3. Confirm Market name (Full faction name) across profiles, personnel previews and promotion details.
4. Reopen, hire, save/reload, change relations and capture/rename the origin market: stored origin remains fixed.
5. Existing saved officers, traits, portraits and assignments remain intact. Previously frozen Independent origins intentionally do not reroll.

Proposed standalone patch version 0.22.2 from main 0.22.1; coordinate with upcoming #26 minor release. Refs #35; leave open pending owner acceptance.
