# Issue #53 - Limit officer event history

Refs #53. No version bump is included; the maintainer decides. A patch bump (0.23.1) would suit. **This changes saved
data on load** (older entries are deleted), so please read "Save impact".

## Rule
Each officer keeps:
- **every recruitment record** (`kind = recruitment`: "Joined Command Crew" and "Existing service record"), which never
  counts toward the allowance, and
- the **three most recent other entries**, ordered by event time (newest first; ties broken by recording order).
  Entries with no stored date ("Earlier record - date not retained") rank older than any dated entry.

Everything else about that officer's history is deleted from the saved data, not hidden. If an officer has fewer than three
other entries, all are kept.

## When it runs
- **Whenever an entry is recorded**, for the officers on it (`CrewHistory.add` calls `trim`).
- **On every load**, in `CrewHistory.migrate`, after earlier records and conversations are imported (`compact`), which
  shrinks any existing long history and drops references to entries that no longer exist. Repeating it changes nothing.

## Shared entries
Some entries belong to several officers (a conversation, a survey they all took part in). Pruning an entry for one officer
only removes that officer from it; the other officers keep it. It is deleted outright only once nobody keeps it. Entries
that were never tied to an officer (old fleet-wide notes) are left alone.

## No recreation
Read conversations are rebuilt from their "read" flags on every load. A pruned conversation would otherwise come straight
back, so the keys of pruned conversation records (`named-conversation:*`, `dossier-conversation:*`) are remembered in
`State.pruned`. That set is bounded by the number of authored conversations, not by play time. No other entry type is
recreated, so nothing else is remembered. Saves from before this change have no such set and load safely.

## Untouched
Officer stats, advancement, assignment, roster, backgrounds, biographies, conversation read flags, missions and quests,
and every other saved structure. Only history entries and the references to them change.

## Display
The diary and profile read the history entries directly, so they show exactly what is kept. Two texts changed so they
cannot mislead: "Recorded battles: N" became **"Battles in recent history: N"** (it can now be at most 3), and the empty
diary message explains the rule.

## Save impact (please confirm you accept this)
Existing officers lose all but their recruitment record and three newest entries the first time the game loads with this
version, and that cannot be undone. Two related fleet-wide text lists (`advancementHistory`, `officerEvents`) are not
per-officer and were not changed.

## Verification
- Builds with `build.sh`; `--release 8` compile is clean.
- New `HistoryRetentionTests`: recruitment plus three, fewer than three, event-time ordering against insertion order,
  undated records, trimming on every record, shared entries, no loss of independent state, no recreation of pruned
  conversations across repeated loads, XStream save/load, a save with no `pruned` set, load-time compaction of a long
  history (30 and 400 entries), and the two display texts.
- Mutation-checked: no trim on record, no trim on load, no tombstones, deleting shared entries for everyone, counting
  recruitment toward the three, ordering by insertion, keeping four, and leaving dangling references each make it fail.
- Full `first_officer_tests/` sweep: the same 18 pre-existing failures as `main`; the new suite passes.

## Not verified (game not launched)
That the diary and profile screens read well with fewer entries, and real older saves.

## In-game checklist
1. Load an existing save with a long service record: each officer shows the recruitment record and three newest events.
2. Play to create new events (a survey, a battle, an assignment): the oldest non-recruitment entry drops off.
3. Open the diary with each filter; "Battles in recent history" matches what is listed.
4. Quit and reload twice: nothing returns, nothing else changes (officers, ships, missions, quests, conversations read).
5. A conversation you already read stays read; its transcript may be pruned if old.
