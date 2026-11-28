# Needle II mounting artwork repair (#138)

Silas Wren's refit screenshot showed isolated forward hardpoint pads and apparent empty weapon sockets away from the fitted weapons. The skin inherits the Aurora's weapon coordinates and engines, but the custom master added misleading mount shapes and omitted hull shoulders around some real hardware.

Replace the custom master with a cohesive violet Aurora-derived hull. Remove extra decorative weapon sockets and connect the forward mounting areas to the main hull. Run only this sprite through the existing native asset preparation and lighting pipeline. The final canvas remains 128 × 280. The original weapon hardware and exhaust regions are restored pixel-for-pixel from the uploaded vanilla Aurora sprite. Update the custom asset's source/output hashes and source inventory, plus its height and normal maps.

The existing validation passes for all 36 upgrade registrations, hardware masks, lighting pairs and paintjobs. Hull IDs, slot definitions, engine positions, installed weapons and paintjob unlocks are unchanged. No jar update or save migration is required. The standard paintjob is unchanged.

Playtest: fully exit Starsector, install the updated assets, reopen Needle II in refit with its existing weapons, and confirm each pad is visually supported by the hull and that stern exhausts remain clear. No in-game renderer test was performed here. Leave #138 open for acceptance. Version unchanged under the pending combined release plan; Projects tools unavailable.

Image edit prompt: repair Needle II using the current custom sprite as edit target and the vanilla Aurora as the mechanical reference; keep actual weapon and engine positions, connect forward mounting shoulders, replace false circular gun sockets with violet plating, and retain a transparent top-down ship sprite. Built-in image editing was used, followed by the repository's existing asset preparation.
