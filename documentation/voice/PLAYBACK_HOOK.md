# Voice playback hook

CCC announces every line a notable captain speaks in combat so a separate mod (the [CCC Voice Pack](https://github.com/Kete13/CCC-Voice-Pack)) can play audio for it. CCC itself plays no sound and works exactly as before when nothing is listening.

```java
legendaryhulls.VoiceApi.register(new VoiceApi.Listener() {
    public void onLine(VoiceApi.Line line) { /* play line.id */ }
});
```

Register once, for example in `onApplicationLoad`. Listener errors are caught and logged, and cannot interrupt a battle.

## What a listener receives

| Field | Meaning |
| --- | --- |
| `kind` | `chatter`, `radio_call` or `radio_reply` |
| `id` | Line ID such as `00_irena_voss.deploy.0`. Set for `chatter`, `null` for radio lines |
| `captain` | Roster index (0-62) |
| `event` | `deploy`, `kill`, `bigkill`, `hurt`, `low`, `overload`, `allylost`, `victory`; `radio` for a reply |
| `variant` | Position of the line within its event (-1 for radio lines) |
| `text` | The line as shown on screen |
| `ship`, `owner()` | The speaking ship and its side (0 is the player's) |

## Line IDs

`<NN>_<name>.<event>.<variant>`, the same IDs as `manifest/lines.csv` in the voice pack, so the audio file for a line is `sounds/ccc_voices/<NN>_<name>/<event>_<variant>.ogg`. `VoiceApi.lineId(captain, event, variant)` builds one and `VoiceApi.slug(name)` is the name part. The ID of a line depends on its position, so reordering variants or changing how many a captain has means regenerating audio; rewording a line in place does not change its ID.

## Group radio

The short exchanges between teammates (Kade and Holt, the Terms and Conditions trio and so on) are not in `CaptainChatter.LINES`, so they have no ID. The first line arrives as `radio_call` and the answer 1.5 seconds later as `radio_reply`. Several of them depend on the story stage, so a voice mod should match these by exact `text`.

## Not covered yet

Dialog scenes (recruitment, group stories, missions) and AI-core chatter do not call the hook yet. `VoiceApi.VERSION` is bumped when a signature changes.
