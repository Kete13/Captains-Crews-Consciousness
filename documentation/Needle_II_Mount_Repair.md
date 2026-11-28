# Needle II blade sprite and mount registration (#138)

The first mounting repair lost too much of the approved blade-edged design. Replace that rounded master with the revised approved concept: violet razor edges, hooked side blades and a forked prow.

The native canvas remains 128 × 280 and the skin still inherits all Aurora geometry. Simply fitting the concept bounding box would compress its inner hull behind the long bow blades and leave false sockets beneath the real weapons. The existing piecewise registration stage now has a Needle-specific option: register eight drawn turret sockets and five forward hardpoint assemblies to the native mounting positions, with fixed stern/outline anchors. Restore exact original weapon and exhaust regions after registration. The bow blades are shortened to fit the inherited canvas; the side blade motif is preserved. Regenerate height and normal maps and update the custom master/sprite hashes.

Reproduction: `prepare(..., standard=False, register_needle=True)` or the existing full preparation command. The standard paintjob and all other hulls keep their previous preparation path. No slot, engine, hull ID, loadout, jar, unlock or saved-state changes are required.

Validation: all 36 upgrade asset checks pass, including exact protected hardware pixels and lighting alpha. Reproducing the single sprite yields identical pixels. The native sprite was visually inspected. Starsector was not launched: verify the existing fitted Needle II in refit after a full restart and confirm the edge silhouette, mounting shoulders and clear stern exhausts. Leave #138 open for in-game acceptance.

Version remains unchanged under the pending combined release plan. Projects tools were unavailable; no status was edited.

Master edit prompt: restore the original approved Needle II concept's forked prow, hooked side blades and sharp violet edges around a fixed Aurora mechanical layout, with no extra decorative weapon sockets and a transparent top-down sprite. Built-in image editing produced the master; the repository preparation pipeline registers the game sprite to the inherited hardware.

## Expanded geometry follow-up (#141)

The native-canvas compromise above is superseded. Needle II now uses a 160 × 336 canvas and private Aurora-stat frame, retaining its existing skin ID. See `Expanded_Needle_And_Hull_Names.md`.
