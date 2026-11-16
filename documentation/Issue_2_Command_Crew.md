# Command Crew terminology — issue 2

UI, dialogs, recruitment, Intel, notifications, hullmod and skill descriptions, settings labels and current help now use Command Crew. Existing saved recruitment source/story prose is normalized on load, including reserve, pending and market-pool records. This is display text only.

The `kete.fo` package, `Plugin.Officer`, `Plugin.State`, all serialized field names, `kete_first_officer`, `kete_fo_state`, `kete_fo_link`, `KeteBridgeCrew`, rule IDs, resource paths, skill IDs and Luna setting IDs are retained. Renaming these could break saves or integrations without improving the UI. Historical release notes, filenames and internal test names remain historical references. No gameplay settings are changed.

Load an existing save and inspect Intel, refit, market recruitment, notification text and LunaLib settings. Confirm assignments, traits, advancement and familiarity remain; also check a new game. Save and reload once more.
