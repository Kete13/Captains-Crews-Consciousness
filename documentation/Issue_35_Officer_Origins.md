# Fixed officer origins — issue 35

Player-origin backgrounds are replaced when an officer joins Command Crew, including spontaneous promotions which previously displayed the current player faction regardless of their stored background. A pending candidate displays “Origin confirmed on recruitment”; generating/reopening their offer does not roll the replacement. Recruitment uses the current economy and diplomacy. Existing recruited officers migrate once on load; pending offers wait until accepted.

When both branches have eligible markets:
- 25% Independent, uniform selection among its eligible markets.
- 75% another faction at Friendly or Cooperative with the player, uniform by eligible faction, then uniform among that faction's eligible markets. Independent is excluded from this branch so its total share remains 25%. Modded factions are included automatically.

Eligible markets use the existing recruitment-market rules: size 3+, visible, and not a planet-condition-only market. The owner at selection time determines the faction. Player markets are excluded, including custom player faction IDs and factions flagged as player factions. Display uses `Independent (Market name)` or `Faction name (Market name)`.

Faction ID/name and market ID/name are saved as scalar officer fields. The officer's person faction is aligned with the selected origin, while their existing portrait, role, training and traits remain unchanged. The stored names drive backgrounds and generated biographies; they do not query current ownership/diplomacy on display. Ordinary non-player backgrounds retain their existing identity and freeze their displayed faction name when recruited; authored biographies remain authored. New origin data does not add campaign object references to the save.

## Fallbacks

1. If only Independent or only friendly markets exist, use the available preferred pool.
2. If neither exists, choose uniformly among non-player factions with eligible markets, then one actual market. This may yield a neutral/hostile historical origin; no claim of current friendship is made.
3. If normal eligibility removes every candidate, allow actual non-player, non-planet-condition markets regardless of visibility/size.
4. If the campaign contains no non-player populated market at all, store `Independent (Unrecorded port)` with no market ID. An actual market cannot be supplied in such a world; the fallback is explicit and never invents a market or uses Player.

## Changes

- `OfficerOrigin`: recruitment-time selection, scalar snapshots, fallback policy and common display.
- `Plugin.Officer`: additive save-compatible fields; generation sanitises pending Player backgrounds; migration freezes existing officers once.
- `Affinity`: common frozen background display replaces dynamic player-fleet event background.
- `CrewHistory`: freezes origins before recording recruitment; biographies use the same origin display.
- Rebuilt `jars/HeroHulls.jar`.

## Validation

808 automated checks passed against the rebuilt shipped JAR: OfficerOrigin 19; CrewHub 99; bar serialization 13; dossier recruitment 298; named crew 55; captain transfer 45; auto-assignment 279. Origin checks cover exact branch boundaries, a seeded 10,000-candidate distribution, faction weighting independent of market count, recruitment callbacks, one-time migration, scalar snapshot serialization, removed/recaptured markets, renamed factions and changed diplomacy, and empty preferred/all-market pools. Serializer tests isolate the new origin data from mocked PersonAPI implementations; no game save/load is claimed.

Java 8 class target, compiled against the available 0.98a-RC7 API; declared compatibility remains 0.98.5a-RC4. No in-game launch or playtest was performed.

## In-game verification

1. Recruit several generic officers at player markets and after activities. Confirm faction-and-market origins and no Player backgrounds; pending candidates should not reroll on reopening.
2. Compare the origin in roster profiles, personnel previews and promotion/recruitment details. Verify portrait choices still work.
3. Save/reload, change relationships and transfer/capture an origin market; confirm the recorded names and generated biography remain unchanged.
4. Load an older save with Player-background officers; confirm a one-time replacement and stable subsequent reloads. Existing officers, traits and assignments must remain.
5. Sample modded factions and campaigns with missing Independent/friendly markets.

Proposed standalone patch version: 0.22.2 from current main 0.22.1. A later recruitment feature under #26 would warrant a minor version; coordinate release numbering. No version metadata is changed here. Refs #35; leave open for maintainer acceptance.
