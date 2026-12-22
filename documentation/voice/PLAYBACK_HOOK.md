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
| `event` | `deploy`, `kill`, `bigkill`, `hurt`, `low`, `overload`, `allylost`, `victory`, `death`; `radio` for a reply |
| `variant` | Position of the line within its event (-1 for radio lines) |
| `text` | The line as shown on screen |
| `ship`, `owner()` | The speaking ship and its side (0 is the player's) |
| `primary` | False when another captain is already voiced for the same wreck, or this line has no recording; a voice mod should stay quiet |

## Line IDs

`<NN>_<name>.<event>.<variant>`, the same IDs as `manifest/lines.csv` in the voice pack, so the audio file for a line is `sounds/ccc_voices/<NN>_<name>/<event>_<variant>.ogg`. `VoiceApi.lineId(captain, event, variant)` builds one and `VoiceApi.slug(name)` is the name part. The ID of a line depends on its position, so reordering variants or changing how many a captain has means regenerating audio; rewording a line in place does not change its ID.

## Group radio

The short exchanges between teammates (Kade and Holt, the Terms and Conditions trio and so on) are not in `CaptainChatter.LINES`, so they have no ID. The first line arrives as `radio_call` and the answer 1.5 seconds later as `radio_reply`. Several of them depend on the story stage, so a voice mod should match these by exact `text`.

## Playing the recordings

CCC plays the pack's recordings itself (`VoicePlayback`), so the pack needs no Java.

- When the `ccc_voice_pack` mod is enabled, CCC reads the pack's `data/config/sounds.json` at startup and remembers which sound ids exist.
- A `chatter` line plays the sound `ccc_voice_<Line ID with dots as underscores>`, for example `14_seraphine_marr.kill.1` plays `ccc_voice_14_seraphine_marr_kill_1`, when that sound exists.
- Lines are played without a position, so they are heard wherever the camera is. Only captains on the player's side are voiced; enemy captains stay text only. Radio exchanges have no recordings yet.
- LunaLib settings (Voices tab): `kete_voice_enabled` (default on) and `kete_voice_volume` (0-100, default 100).
- Captains do not talk over each other (`VoiceChannel`). One clip may start while the last has a second or less left; otherwise the new line is dropped (its text still shows). A low-hull line ignores these rules: it always plays at once, over anything else without cutting it off, and a little louder than other lines (ordinary lines play at 85% of the volume setting, low-hull at the full setting). Deployment and victory lines are held for 0.3 seconds so every captain's line arrives, then spoken in random order (up to 5), each starting when the last has 1 second or less left. A line that could not finish within 20 seconds of being called is dropped.
- `death` is said once when a captain's ship is destroyed (not when it retreats): two cut-off lines per captain. It plays at once over anything else, at the normal volume. A wreck's own ship listener may stop advancing, so any captain still flying also checks for fresh wrecks and speaks for them.
- When several captains react to the same wreck, only one is voiced: the first whose line has a recording (`Line.primary` is false for the others). Captains with no recording never take the wreck, so an unvoiced captain can't silence a voiced one. Their text still shows.
- Clip lengths come from the pack's `data/config/ccc_voice_lengths.json`. Without it a clip counts as busy until it stops playing, with no overlap.
- A line with no recording is silent and its text still appears as before. If the pack is absent nothing changes.

## Not covered yet

Dialog scenes (recruitment, group stories, missions) and AI-core chatter do not call the hook yet. `VoiceApi.VERSION` is bumped when a signature or the event list changes (3 added `death`).

## AI personality chatter

AI core personalities (`kete.fo.AiChatter`) send their lines through the same hook, as `CHATTER` lines with `captain` -1:

- `id` is `ai_<look>.<set>.<trigger>.<n>`, or `ai_<look>.quirk_<trait>.<trigger>.<n>` for a trait quirk; the sound is `ccc_voice_` plus the id with dots as underscores. `<look>` comes from the portrait (`data/config/kete_ai_looks.json`: female, male, robotic, animalistic, other; robotic if the portrait has none). `<set>` is the temperament (reckless, aggressive, steady, cautious). `<n>` counts from 0 in the order of `data/config/kete_ai_voices.json`.
- `event` is the channel event for the trigger: engage is `deploy`, damage `hurt`, overload `overload`, ally_lost `allylost`, big_kill `bigkill`, retreat `retreat`, victory `victory`.
- `pitch` sets playback pitch and speed by core tier (`tierPitch` in `kete_ai_voices.json`, kept between 0.85 and 1.08). Captains' lines are always 1.
