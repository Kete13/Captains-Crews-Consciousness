# Settings

Open LunaLib's mod settings and select CCC. Existing saved values take precedence over newly changed defaults.

| Area | Useful defaults |
|---|---|
| Hero missions | One mission per 8 bars; notable captain limit 0 means unlimited |
| Recruitment | Base battle 30%; salvage 12.5%; survey 12.5%; discovery 10%; station 5% |
| Recruitment balancing | Balance recruits toward thin departments: 100%; 0 disables; applies with at least 6 hired crew |
| Recruitment timing | Shared cooldown 1.5 days; same-market revisit 30 days |
| Command Crew | 6 officers per ship, configurable 1–6; familiarity step 50 days |
| Combat display | Crew pip opacity 55% |
| AI cores | Personality service 30 days; subroutine eligibility 60 days |
| Class attunement | 30–60 days on the favourite class after all three subroutines; fixed period per personality |
| AI personality chatter | 2 Normal; 1 Sparse; 0 Off |
| Voices | Play captain voices enabled; volume 100%; optional CCC Voice Pack required for audio |
| Enemy personality recovery | Gamma 15%, Beta 25%, Alpha and above 40% |
| Fleet Command | Enabled; link 18 LY; delay 0.25 days/LY, minimum 0.25 days |
| Fleet earnings | New fleet retains 50%; change per fleet |
| Trader base stock | 150 supplies, 200 fuel and 15 heavy machinery per based fleet; restock below 50% of target |
| Trader Sale Docks | 10% commission; up to 8 ships per run |
| Debug | Off |

**Base recruitment chances are not always final effective chances.** Activity adjustments apply: current defaults produce a 60% effective battle chance, 6.25% salvage/survey, 5% discovery and 2.5% station chance before other eligibility/cooldown restrictions. Do not interpret the table as guaranteed independent rolls for every callback.

The menu also exposes role-specific fleet limits, resupply thresholds, ship shopping, log retention, AI portrait tint and other controls. Read each setting's description before changing a campaign-wide value.

[Full settings reference](https://github.com/Kete13/Captains-Crews-Consciousness/blob/main/documentation/Mod_Settings_Menu.md). Some historical implementation notes describe earlier defaults; use the current menu for your installed build.

## Special recruitment rules

Valeria and Aurelian use their own offers in pirate-owned markets or markets at stability 4 or below: each has a one-in-five chance per eligible market per month. They are outside the normal one-in-eight bar pool. The other three new groups use ordinary individual offers; recruiting a member gives unrecruited associates a ×3 offer-weight boost, not a guaranteed appearance. Reloading or revisiting the same bar does not reroll that month's offer.

## AI progression and voice controls

Personality service comes before subroutine service for a new blank core. The first personality offer must be shown (or a personality invoked) before subroutine service advances. Class attunement is a later milestone after all three slots are filled; changing its minimum/maximum days does not create another slot.

AI chatter and recorded voices are separate controls. **AI cores → AI personality chatter** determines whether personalities speak; **Voices → Play captain voices / Voice volume (percent)** controls optional recording playback. Saved settings can retain earlier values such as AI chatter Off.
