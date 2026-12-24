# Combat chatter and voices

**Jump to:** [Enable voices](#enable-voices) · [Captain chatter](#captain-chatter) · [AI personality chatter](#ai-personality-chatter) · [Voice priority](#voice-priority) · [Silent lines](#silent-lines)

CCC displays combat chatter and can play recordings from the separate optional [CCC Voice Pack](https://github.com/Kete13/CCC-Voice-Pack). Text and spoken coverage are separate: a displayed line is only voiced if the enabled pack contains its recording.

## Enable voices

1. Install a compatible CCC build and the **CCC: Voice Pack** alongside it in the mods folder.
2. Enable both in the Starsector launcher, together with required LunaLib.
3. In CCC's LunaLib **Voices** tab, enable **Play captain voices** and set **Voice volume (percent)**.

Voice playback defaults to **on**, with volume **100%**. Without the pack there is no recorded playback. Only the player's side is voiced; enemy notable captains remain text-only. Recorded lines are heard regardless of camera position.

For AI personalities, also check **AI cores → AI personality chatter**: **0 Off**, **1 Sparse**, **2 Normal**. The current menu default is **Normal**; settings already saved in a campaign take precedence.

## Captain chatter

The 63 registered captain identities have 27 takes across deployment, kills, major kills, damage, critical hull, overload, allied losses and victory, plus **two last-word lines each** for ship destruction. Retreat does not trigger a death line.

Immediate repeated takes are avoided, critical-hull warnings take priority in text chatter, and linked companions can still exchange group radio lines. Voice coverage depends on the pack: recruitment dialogs, mission scenes and group radio exchanges are not automatically voiced by the current playback system.

When several speakers react to a destroyed enemy, captains and AI personalities share a wreck claim. The first qualifying reaction with a recording gets that voiced reaction. A speaker without a recording does not silence another speaker's recorded line; text reactions can still appear.

## AI personality chatter

AI personalities select their line set by **temperament**: cautious, steady, aggressive or reckless. Their flavour traits can supply quirk lines for the same events. They react to engagement, damage, overload, allied losses, major kills, retreat, victory and their own ship's destruction.

Each portrait has a **voice look**: female, male, robotic, animalistic or other. This selects the recording voice; it does not change combat temperament. Unknown portrait looks fall back to robotic. The [base-game personality gallery](AI-Personality-Gallery) shows the current look and [favourite class](AI-Attunement) alongside each personality.

| Core | Playback pitch and speed |
|---|---:|
| Gamma | 0.92× |
| Beta | 0.96× |
| Alpha | 1.00× |
| Omega | 1.06× |
| Other core types | 1.03× default |

These values adjust the selected voice recording during playback. Sparse and Normal modes limit ordinary chatter differently; urgent status and death lines have priority.

## Voice priority

Ordinary deployment, kill, allied-loss and victory recordings share a channel. Deployment and victory lines can queue briefly (up to five, in random order); lines that cannot finish within the 20-second window are dropped. Other ordinary lines can remain text-only while the channel is occupied.

Status recordings have their own layer and may overlap a different speaker's ordinary line. For the **same speaker**, priority is:

**Death → critical hull → damage → overload.**

A higher-priority status interrupts that speaker's ordinary or lower-priority clip. A lower-priority line is dropped while that speaker's higher-priority status is playing; its text may still appear. Critical-hull audio plays slightly louder than ordinary audio at the same volume setting. Multiple speakers can therefore report urgent status at once.

## Silent lines

A silent text line can be expected: it may lack a recording, lose a shared wreck claim, encounter a busy ordinary channel or expire in the deployment/victory queue. Verify the pack is enabled, voice volume is above zero, and AI chatter is enabled when testing personalities.

CCC's debug mode can log why a line was not played, including a missing recording, a full/expired queue, a higher-priority line from the same speaker or a sound playback failure. Keep the relevant log excerpt for a report; leave debug mode off for ordinary play.

[Settings](Settings) · [Troubleshooting](Troubleshooting) · [Notable captains](Notable-Captains)

*Checked 24 December 2026 against CCC 0.84.0 at 5e04a7b. Pack recordings are maintained separately and may cover only part of the text roster.*
