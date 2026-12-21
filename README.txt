CAPTAINS, CREWS & CONSCIOUSNESS 0.83.0
Mod id: legendary_hero_hulls · Author: Kete · Target: Starsector 0.98.5a-RC8

Notable captains with unique ships and missions; junior captains and command crews
with specialisations, familiarity, conversations and histories; autonomous fleets
under your command. AI personalities and subroutines are in development.

Version history: documentation/CHANGELOG.txt
Build and test notes: documentation/BUILDING.txt


REQUIREMENTS
- Starsector 0.98.5a-RC8
- LunaLib (settings menu)


INSTALL
1. Download the latest release zip (Captains-Crews-Consciousness-<version>.zip) from
   the GitHub releases page, or install with TriOS, which reads
   Captains-Crews-Consciousness.version and keeps the mod up to date.
2. Extract it into Starsector/mods so that mod_info.json sits directly inside the
   mod's folder. Replace any older copy (including an old HeroHulls folder); keep
   only one copy enabled.
3. Enable Captains, Crews & Consciousness and LunaLib in the launcher.

The mod registers itself when a campaign loads, so it works with existing saves.
Removing it from a save in progress is not supported.


FEATURES

Notable captains and hero ships
- Hero captains, each with a unique ship. Meet them in bars and earn them through a
  recruitment mission that rewards both the captain and the ship. Every mission has
  its own "Recruitment - <captain>" Intel entry with progress, next steps, the
  opposing fleet and a Show on map button.
- Hero ships upgrade in stages through the hero refit, keeping a built-in hull mod
  through every stage.
- Linked storylines such as The Ninth Throne (Valeria, Aurelian, Jill and Jack).
- Hero ships no longer appear at random in faction fleets, and are not sold in markets
  or Custom Production.

Command Crew
- Recruit junior officers into departments (Command, Tactics, Personnel, Medical and
  more), each with roles, specialisations and traits.
- Familiarity grows as crew serve together. Crew have conversations, histories and an
  Intel dossier.
- Portrait packs, with support for packs from other mods
  (data/config/ccc_crew_portraits.json).
- Recruitment leans towards the departments your crew is short of.

Fleet Command
- Send out autonomous fleets (Explorers, Traders, Privateers, ship shoppers) that act
  on their own, keep logs and report back.
- Explorers salvage by clear rules: a derelict is recovered to base storage if it is a
  cruiser or capital, worth at least the recovery threshold, or worth more than a set
  share of your credits; otherwise it is salvaged. Every decision is logged.
- Sale Docks: leave ships at a market's Sale Dock and a Trader fleet sells them.
- Fleets avoid dangerous systems and remember fallen fleets.

AI personalities (in development)
- Defeated AI captains can drop a Neural Network Matrix holding their personality,
  one per portrait.
- Each personality has two favourite hulls, one small and one large. You are told in
  three places: the choice screen lists them ("Favourites: ..."), the AI personalities
  tab and the crew board show each one with its days of service (out of 90) and bonus,
  and a message appears when one is earned.
- To earn a favourite: serve on that hull with all three subroutines developed (90 days).
  The ship then gets the hull's bonus, a gold marker on the fleet screen and a matching
  paintjob (unless you picked a finish yourself; the bonus is kept either way).
- The full list of favourites is in documentation/CCC-Hull-Affinity.csv.

Intel and settings
- Command Crew Intel tabs: Fleet & crew, Officer roster, Missions and AI personalities.
- The LunaLib settings menu has ten tabs (Hero missions, Recruitment, Command Crew,
  AI cores, Fleet Command, Explorers, Traders, Privateers, Fleet ships, Debug).


COMPATIBILITY
- Works with Nexerelin and large mod lists. Callbacks from the game are guarded so an
  error is logged instead of crashing the game.
- Service Liveries can sell this mod's hero liveries once their captains are recruited.
- If something goes wrong, check starsector-core/starsector.log and report the error
  on GitHub with your mod list.


LICENCE
Code: MIT. Original art and writing: CC BY-NC 4.0. Starsector's own assets remain the
property of Fractal Softworks; third-party assets keep their authors' terms. See
LICENSE for details.
