# Issue 64 – AI personality combat chatter (with #55 flavour traits)

Roster AI personalities now speak in battle. Off by default.

## Setting
LunaLib, tab **Command Crew**, `kete_aipc_mode`: 0 off (default), 1 sparse, 2 normal.
It also requires the AI personalities master switch to be on.

| Mode | Per personality | Overall | Lines per battle |
|---|---|---|---|
| Sparse | 40 s | 10 s | 6 |
| Normal | 25 s | 6 s | 12 |

## Who speaks
Only roster personalities on player-side (owner 0) ships that are not fighters, shuttles or hulks. Unbound cores, enemy ships and fighters stay silent.
Vanilla cores use their temperament voice (reckless/aggressive: `edge`, cautious/steady: `ledger`); modded core types use `neutral`.

## Triggers
engage (2–40 s, retried until said), damage (hull below 50% and below 25%, once each), overload, retreat, ally lost / big kill (hulk within 2500 units of a speaker; cruiser or capital for kills), victory (enemies gone after 30 s, retried across speakers until a line is said).
A line is never repeated for a personality within a battle.

## Voices and traits
`data/config/kete_ai_voices.json`: voices (5 lines per trigger), 8 flavour traits (dry, superstitious, loyal, perfectionist, formal, wistful, competitive, curious). Each personality gets 2 distinct traits, deterministic per id and saved. Traits only change text and chatter quirks (35% chance a quirk line replaces a bank line); there are no stat effects. Traits show on the personality card and in its summary line. A bad config disables chatter and traits quietly.

## Verified
Throttling, caps, no repeats, quirk use, gating (off, master switch), trigger detection, hooks, config validation – `AiChatterTests` (361 checks), mutation-checked. Existing suites unchanged (same 18 baseline failures as main).

## Not verified in game – checklist
- [ ] With mode 0 nothing appears; mode 1 and 2 show lines in the combat message area.
- [ ] Lines show as "Name: line" and read clearly next to other mods' messages.
- [ ] Not spammy in a large battle; sparse is noticeably quieter.
- [ ] Reckless personality sounds clipped, cautious one measured; a modded core sounds neutral.
- [ ] Opening, damage, overload, retreat, kill/loss and victory lines each appear at sensible moments.
- [ ] Traits appear on the personality card; old saves get traits lazily.
- [ ] No lines from enemy ships, fighters or unbound cores.

## Voices (2026-12-22)

Lines now come in one set per temperament (reckless, aggressive, steady, cautious) on every core type; the old edge, ledger and neutral sets are gone, and steady is used when a temperament is unknown. Eight traits each have quirks for every trigger. With the CCC Voice Pack each line is spoken in the voice of the portrait's look, pitched by core tier: see `documentation/voice/PLAYBACK_HOOK.md`.
