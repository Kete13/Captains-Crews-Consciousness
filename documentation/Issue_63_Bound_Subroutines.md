# Issue #63 - Subroutines bound to ship + personality

Refs #55 (design, section 6), builds on #62 (personalities) and #48 (AI Subroutines).

## Rules
- A Subroutine set is keyed by **ship + core type + personality id**. `AiSub.Record.personality` is null for the legacy set of an unbound core (exactly #48); old saves load as legacy sets and are unchanged until the player acts.
- Whoever is on the core owns the set: with a personality on the ship, `AiSub.find` returns that personality's set (created empty on first service); without one it returns the legacy set. Combat, upkeep and every display read the same lookup, so only the owner's set is active.
- **Moving a personality** leaves its set on the original ship, inactive and preserved. The new ship gets an independent (empty) set for that personality. Putting the personality back reunites it with the old set. Another personality on a ship has its own set.
- **Core removal or replacement** never deletes a personality-bound set (inactive, preserved, same as #48). **Ship loss** destroys all of that ship's sets (as #48); the personality survives (#62).
- **Adoption (one time, player confirmed).** When a personality is on a ship that still has a legacy set of that core type with content, and that personality has no set of its own on the ship yet and was not asked before, the AI Ships panel asks: *Give them to <name>* or *Keep them for the unbound core*. Yes converts the legacy set into the personality's set (it is no longer a legacy set, so it can be adopted only once). No keeps it with the unbound core and never asks that personality again. Nothing is automatic, and a message points to the panel when a personality is invoked or develops on a ship with such a set.
- **Exception, stated deliberately:** a captain carried over from the standalone variety mod (the #62 migration) keeps its subroutines automatically. The player already had that captain and its set; making them re-confirm, or silently losing the set, would both be wrong.

## Tests
`AiPersonalityTests.boundSubroutines` (new, in the 6000+ checks): legacy unchanged until acted on; own empty set per personality; legacy set preserved inactive; offer, decline recorded and not repeated; reunion on re-invoke; a different personality is offered the set; adoption gives the whole set, leaves exactly one set per personality, is refused the second time; detaching returns an empty unbound set; moving (independent set, original stays, return reunites, other ship's set preserved); core removal keeps the set; ship loss destroys that ship's sets and keeps the personality; records without the new fields load as legacy; carried-over captain keeps its set; the panel offers Adopt/Keep.
Mutation-checked (each fails the suite): lookup ignoring the personality, active flag ignoring the personality, new records not tagged with the personality, declined offers repeated, adoption not converting the set, declining not recorded, adoption of non-legacy sets, old records without `asked`, migration not carrying the set, adoption leaving a duplicate empty set.

## Not verified in game
How the Adopt/Keep buttons lay out in the AI Ships panel; that combat stats follow the personality's set after invoke/detach (the lookup is shared, but only the unit harness ran); a real save from before this change loading as legacy sets.
