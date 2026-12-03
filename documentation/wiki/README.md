# CCC wiki source and publishing

[Preview the player guide](Home.md). These pages are staged for the native GitHub Wiki; this directory alone does not publish a Wiki tab.

## Source and scope

Prepared 3 December 2026 against default-branch metadata 0.81.0. Sources: `mod_info.json`, current `src/kete/fo` and `src/legendaryhulls` implementations, `documentation/CHANGELOG.txt`, `Mod_Settings_Menu.md`, `Hero_Upgrade_Missions.md`, and current AI/Fleet Command notes. Historical proposals were not treated as current player instructions. The captain and role references were derived from runtime declarations.

No runtime files, save data, dependencies or version metadata are changed. This is documentation only and requires no mod version bump.

## Enable the native wiki

1. In the repository's **Settings → General → Features**, enable **Wikis**.
2. Open the **Wiki** tab and create its initial **Home** page. This initializes the separate wiki Git repository.
3. From an authenticated terminal, run the publishing commands below. They add/update these named pages and leave unrelated wiki pages alone.

```sh
git clone https://github.com/Kete13/Captains-Crews-Consciousness.wiki.git /tmp/ccc-wiki
python3 - <<'PUBLISH'
from pathlib import Path
import re
source = Path('documentation/wiki')
target = Path('/tmp/ccc-wiki')
assert (target / '.git').is_dir(), 'Clone the initialized wiki first'
for path in source.glob('*.md'):
    if path.name == 'README.md':
        continue
    # Repository previews use .md; native wiki links use page titles.
    text = re.sub(r'\]\(([A-Za-z0-9_-]+)\.md\)', r'](\1)', path.read_text())
    (target / path.name).write_text(text)
PUBLISH
git -C /tmp/ccc-wiki add -- '*.md'
git -C /tmp/ccc-wiki commit -m "Add CCC player wiki"
git -C /tmp/ccc-wiki push origin HEAD
```

Run from the CCC repository root. If `/tmp/ccc-wiki` exists, choose a fresh directory consistently rather than deleting another checkout. Review the diff before pushing if the wiki already has content. GitHub's main-repository Contents API cannot write to the separate wiki repository.

## Maintenance

Keep player-facing pages based on shipped behaviour. Recheck UI names, settings and source when they change; update the checked date/version on Home. Keep spoilers in the reference page. Never infer full runtime validation from unit checks or a design document.
