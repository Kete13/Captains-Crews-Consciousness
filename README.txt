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
- Each personality prefers one class of ship: frigate, destroyer, cruiser, capital ship,
  carrier or phase ship. Any ship of that class counts, modded ships included. The first
  four come from the hull size; carrier and phase ship come from the game's own flags,
  so a phase cruiser is both. You are told in three places: the choice screen ("Favourite
  ship class: ..."), the AI personalities tab and the crew board (the class, then the
  bonus once it is earned), and a message appears when the attachment is complete.
- To earn it: develop all three subroutines, then serve in a ship of that class. After
  30 to 60 days of service (each personality has its own fixed length; both limits are
  LunaLib settings) the personality is attuned for good, like an officer skill. It
  keeps the bonus on any ship of its class it later commands: frigate +10% maximum speed,
  destroyer +15% weapon turn rate, cruiser +8% flux dissipation, capital ship -20% EMP
  damage taken, carrier -15% fighter replacement time, phase ship -15% phase cloak
  cooldown. The ship also gets a gold marker on the fleet screen, and a matching paintjob
  when it is one of the eight painted hulls (unless you picked a finish yourself; the
  bonus is kept either way).
- You can fit a core and choose its personality without opening Intel. On the Refit screen,
  click the core chip beside the Command Crew box next to the captain portrait of an automated ship (the same chip as on the Fleet screen); on the Fleet
  screen, click the small core chip in the top-right corner of its ship tile (the ship sprite, not the captain slot). The window
  shows each core and each personality as a card: its picture with its own stats and button
  beside it (cargo count and personality totals for cores; temperament, favourite ship class and
  quirks for personalities). Picking a core shows a second column of cards with a blank core at
  the top, then each personality. A different core type is swapped in from cargo and the old one goes back to cargo.
- The full list of favourite classes is in documentation/CCC-Hull-Affinity.csv.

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
