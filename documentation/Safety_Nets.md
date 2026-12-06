# Safety nets for game callbacks

An audit for code that would crash or loop when the game hands us something unexpected (a user's crash report: a null list of deployed ships in `reportPlayerEngagement`).

## What changed

- `kete.fo.Safe`: `Safe.fail` logs a failure (first three per place, with the stack) and `Safe.run` runs one step so its failure doesn't stop the steps after it. Only `OutOfMemoryError` is rethrown.
- Every campaign listener `report*` method, every `advance(float)` and `advance(float, List<InputEventAPI>)` (campaign scripts and combat plugins/listeners), and the hullmod hooks `applyEffectsBeforeShipCreation`, `applyEffectsAfterShipCreation` and `advanceInCombat` now catch `Throwable` and call `Safe.fail`. This was done mechanically (122 methods).
- `Plugin.advance` runs each periodic step separately and resets its timer first. Before, a throw in one step meant the timer never reset, so every later frame retried it with a growing delta.
- `Events.reportPlayerEngagement` and `reportBattleFinished` run the history and trait steps separately.
- `HeroPlugin.onGameLoad` installs each feature on its own, so one failing install no longer stops the game loading or leaves later features uninstalled.
- Guards added: the AI personality dialog needs at least three directions, and the Unconstrained flagship needs a fleet member.

## Not covered

- Dialog plugins (`init`, `optionSelected`) are not wrapped: swallowing an error there can leave the player in a dialog with no options. They would need a "close" fallback.
- A failure that is swallowed leaves that one feature skipped for that frame or event; the log (starsector.log) is where to look.
- Loops were reviewed: none can run forever. Most are bounded counters or shrink their own queue.
