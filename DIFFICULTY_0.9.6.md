# Hero Hulls 0.9.6 — Kete

Adds a coloured estimated difficulty line to the opening mission description, after the introduction and before the reward and acceptance options. Applies to ordinary bar offers, the debug terminal, intel contacts and hero fleet conversations through their shared dialogue. Mateo Rook's special accept/betray introduction also shows it.

Labels use the existing mission difficulty ratings: Easy (up to 3, green), Moderate (up to 4, amber), Hard (below 6, red), Very hard (below 7, stronger red), Extreme (7 and above, stronger red). The hunting duo shares the same estimate. These are fixed mission estimates, not scaling predictions based on the player's current fleet.

No mission difficulty values, fleets, rewards, probabilities, approval flags or saved quest progress were changed. The LunaLib frequency setting still defaults to 1 out of 8 eligible bars. Guaranteed post-mission return contacts and earlier fixes remain included. Target gameVersion remains 0.98.5a-RC4.

Validation: full production source compiles against the available public API/LunaLib. Both acceptance branches were checked to display the label before the accept option, with previous gameplay data and assets preserved byte-for-byte. In-game visual verification remains outstanding.

Replace your existing HeroHulls folder and reload the save.
