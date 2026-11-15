# Initial assignments and mod icons — 0.15.1

Nadia Serrat, Oren Tal and Bram Holt start assigned to a suitable active ship commanded by Corvin Rook, Selene Arct and Roland Harker respectively. The associated notable hull is preferred if multiple eligible ships are present. An occupied first-officer position is never replaced. If no suitable ship is available, the officer remains in reserve.

Existing 0.15.0 named officers in reserve receive one initial placement attempt on upgrade. Existing player assignments are respected. A persistent flag records that attempt, so later transfers, unassignments and newly vacant slots do not trigger unwanted automatic reassignment. Yara and Celia remain independent reserves. All officers remain freely assignable.

The generated Notable Crews emblem combines a ship and three crew silhouettes. The 128px icon is registered for the LunaLib mod menu through `data/config/LunaSettingsConfig.json`, using the existing `legendary_hero_hulls` settings ID. A 256px root `icon.png` is included for TriOS in both the main mod and compatibility entry. TriOS may retain the prior icon until restarted because its icon lookup is cached.

Icon routing was checked against the shipped LunaLib `LunaSettingsConfigLoader.kt` and TriOS's `lib/models/mod_variant.dart` at https://github.com/wispborne/TriOS/blob/main/lib/models/mod_variant.dart. The icon remains readable in a 32px export.

Art prompt: an ivory spacecraft bow above three simple crew silhouettes, joined by a brass orbital ring on near-black navy, with a restrained crimson accent; bold antialiased shapes, worn enamel texture, no lettering. Generated with the built-in image tool, then resized for the target interfaces.

Validation includes 18 new initial-placement assertions plus the existing 67 named-officer recruitment, effect, dialogue and encounter checks. No in-game or TriOS UI test was available.
