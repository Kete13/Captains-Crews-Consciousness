# Additional sprite corrections — 0.14.5

Rebuilt these fourteen liveries on their supplied vanilla structural textures:

- Quietus — Shrike
- Widowmaker — Eradicator
- Saint of Ashes — Vanguard
- Second Voice — Manticore
- Last Witness — Harbinger
- Iron Oath — Mora
- Dead Drop — Buffalo
- Last Bastion — Centurion
- Needle's Eye — Kite
- False Manifest — Mule
- Ghostrunner — Falcon
- First Voice — Aurora
- Broken Spear — Condor
- Carrion King — Venture

The request's “Last Breath” is interpreted as Last Bastion, since there is no ship named Last Breath in this roster.

Approved imagery provides livery palette and paint-region references. Original textures supply every structural pixel at its original location; generated hull geometry is not used. The original dimensions and alpha are preserved exactly. Before smoothing, visible pixels outside the armour mask remain identical to the original texture. After recolouring, a Mitchell 2x upscale and Lanczos downsample are blended 60 percent with 40 percent unsmoothed texture to match the restrained 0.14.4 antialiasing. Original alpha is restored after smoothing.

Includes the eight earlier sprite corrections, Murder tactics rename and missing Crows mission briefing hotfix. Hull centres, weapon slots, mission state and gameplay code are unchanged. Resource checks cover all 33 standalone missions. No in-game test was available.
