# Sprite alignment correction — 0.14.3

Renamed the shared Crows hullmod to **Murder tactics**. Its effects and internal ID remain unchanged.

Rebuilt The Gallows, Carrion, Raven, Jackdaw, Magpie, Black Ledger, Redacted and Final Notice from the supplied vanilla Eagle, Wolf, Fury, Scarab and Brawler textures. Earlier releases fitted generated ship artwork to the original outer bounds; matching alpha alone did not preserve internal geometry. This release instead uses the original texture at its original pixel coordinates for all hull structure. Generated imagery supplies paint-region and colour references only. No generated mounting rings, plating geometry or engines are exported.

Checks confirm original native dimensions and byte-exact original alpha for all eight sprites. Visible pixels outside the armour-paint mask are also byte-exact, retaining exposed mechanical fittings and lights. Paint changes derive from each original pixel's luminance without any geometric remapping. Hull definitions, weapon slots and ship centres remain unchanged.

The 0.14.2 mission-briefing fix is included. All 33 standalone missions pass resource checks. No in-game test was available.

Art prompt set, built-in image generation: repaint only existing armour to charcoal, with ivory Crows markings and crimson accents; retain the supplied pixel-art canvas, all sockets, mechanical structure, engines, bare metal, lights, gaps and silhouette. Production export transfers paint onto the original texture rather than using the generated structure.
