# Battle callback listener safety (#132)

The reported crash ends in `ArrayList$Itr.next` inside `CampaignEngine.reportBattleOccurred`, during battle autoresolution. Fleet Command's bounty watcher removed itself from the target's event listeners within that callback. An enclosing live-list iterator can throw only after the callback returns, outside the watcher's catch block.

The watcher now records a victory once and stays attached but inert for the remainder of that target fleet's lifetime. It no longer mutates the listener collection. The new non-transient boolean defaults to false for older saved watchers; existing class names and the commander id field remain unchanged. No save reset is required.

The focused test reproduces ConcurrentModificationException against the previous bundled jar with live ArrayList dispatch and two subsequent listeners. The updated jar passes eight checks: null/unrelated battles, loss/no winner, continued notification to other listeners, unchanged listener collection, correct target credit, and no duplicate credit after consumption. Only the changed Java 8 BountyWatch class is replaced in the release jar. Runtime safety checks pass.

The stack alone cannot prove this is the only mod capable of causing this error. Starsector itself was not launched. Verify by reloading the pre-crash save and letting the privateer resolve its bounty battle, then checking the bounty credit and return behaviour. Leave #132 open for that acceptance.

Version remains unchanged under the pending combined release plan. GitHub Projects tools were unavailable; no Project status was changed.
