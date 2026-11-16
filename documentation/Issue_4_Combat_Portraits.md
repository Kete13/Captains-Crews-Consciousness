# Combat portraits — issue 4

The legacy `Portraits` combat plugin still observes damaged hulls and overload/flameout events used by progression and Escape Artist. Its UI render callback is intentionally empty. Captain portraits, hullmod bonuses and named crew effects are unchanged.

Test in a battle and simulator with player, allied and enemy crewed ships; inspect selected and unselected ships with the HUD visible. No command crew portrait overlay should appear; vanilla captain UI and crew bonuses should remain. Verify post-battle progression still works.
