# Captain conversations - 0.12.0

The first release contains three arcs and nine scenes. Captains need to be permanently recruited and still in the player's officer roster. Each arc progresses independently. No new game is required; existing recruited captains qualify on load.

| Arc | Captains | Scenes |
| --- | --- | --- |
| The Open Account | Mateo Rook and Octavian Rehn | Names, not numbers; A refusal is a beginning; What remains owed |
| Room for Two | Selene Arct and Unit ECHO-7 | A knock at the door; Pain across the link; The space between us |
| The Order to Stay | Roland Harker, Branka Drazic and Gideon Shaw | The missing channel; Who gave the order?; Permission to disagree |

The first scene becomes available when the full cast is aboard. After finishing it, one shared combat engagement unlocks scene two. After scene two, two further shared engagements unlock scene three. All speakers must deploy and survive without being disabled or destroyed. Victory is not required. Engagements fought before the previous conversation is finished do not bank progress.

A campaign message points to the persistent **Captain Conversations** intel entry. Use **Hear** to open portrait dialogue outside combat. Continue advances one speaker at a time. The final two response options save the chosen answer and complete the scene. Leaving early preserves the scene as unread; reopening starts it again. Later scenes acknowledge the earlier response. Completed transcripts, including your selected response, remain in intel.

Combat call-and-response uses the existing radio queue. These three casts now have event-specific deployment, overload/critical-damage and victory exchanges. Later exchanges acknowledge established consent, trust or the right to challenge an order. Replies require both speakers alive, deployed, on the same side and within 2000 units, with a 1.5-second response delay and a 25-second shared cooldown. These are dialogue changes only; there are no relationship-stat bonuses.

Debug testing: enable LunaLib debug mode, reopen any ordinary bar, open **Hero debug console > Instant recruitment > Recruit all seven conversation-test captains**. Leave the bar and open intel. After completing a scene, **Captain conversations: testing tools > Unlock next** skips the battle gate. Debug is off by default and can be disabled after recruitment without removing your captains or journal.

Validation uses the installed 0.98a-RC7 API and API proxies; target mod metadata is 0.98.5a-RC4. Full in-game UI and save compatibility still require playtesting.

## Debug credits (0.12.1)

LunaLib > Hero Hulls > Debug > Add 1,000,000 credits (toggle and save). Enable debug mode in a loaded campaign, change this toggle in either direction, then save settings. Each saved change grants exactly 1,000,000 credits. Unchanged saves do not grant again. Main-menu changes and attempts with debug disabled are discarded, never queued for the next campaign. LunaLib's settings cards expose toggle buttons rather than one-shot action buttons, so the label explains the change-and-save operation.

0.13.0: the Hear button opens through the intel UI directly; the intel overlay no longer blocks it.

## Journal presentation (0.14.0)

Unread scenes are marked NEW in the intel title, arc heading and Hear button. Selecting the intel entry does not clear the flag; finish the conversation to mark it read. Completed scenes remain as a full scrollable transcript, with each captain's portrait beside each line, and the player's portrait beside the selected response. Reading transcripts requires no dialogue clicks.
