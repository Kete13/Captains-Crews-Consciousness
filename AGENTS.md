# Agent instructions — Notable Crews

These instructions apply to the entire repository. Follow any more specific instructions in subdirectories.

## Project and compatibility
- This repository contains the **Notable Crews** mod for **Starsector**.
- Use `"gameVersion": "0.98.5a-RC8"` in `mod_info.json` unless the maintainer explicitly changes the target.
- Use **Kete** as the mod author where an author field is required.
- Preserve existing save compatibility where practical; flag save-breaking changes before implementing them.
- Do not reintroduce the removed Bridge Crew mod as a separate folder or project.
- Prefer the project's existing architecture, conventions, APIs, assets, and build workflow. Inspect the code before proposing new structures.

## Mod versioning
- Use semantic-style versions in `mod_info.json` as `MAJOR.MINOR.PATCH` while the mod is in the 0.x development series.
- **Patch** (for example `0.20.0 → 0.20.1`): bug fixes and compatible maintenance/optimisation changes that do not add significant functionality.
- **Minor** (for example `0.20.1 → 0.21.0`): new features or substantial compatible improvements; reset the patch component to zero.
- **Major**: reserve for substantial or breaking releases, with explicit maintainer approval. Do not automatically move from `0.x` to `1.0.0`.
- For each implementation PR, **propose** the appropriate next version based on the current default-branch `mod_info.json` and other pending version changes. Do not silently bump versions on feature branches: confirm with the maintainer or follow an explicitly approved release plan.
- Update `mod_info.json`'s `version` when a release version bump is approved; mention it in the PR summary. Coordinate concurrent PRs to avoid duplicate or conflicting increments.
- `gameVersion` is **Starsector compatibility**, not the mod release version. Keep it at `0.98.5a-RC8` unless explicitly instructed otherwise.
- Do not change the version number merely by merging a PR unless that PR includes an approved version update.

## When asked to "work on the next priority"
1. Fetch the current open GitHub issues, including **native issue Priority and Type fields**, dependencies, assignees, and linked pull requests. Do not rely on a remembered or hardcoded backlog.
2. If GitHub Projects access is available, inspect the project's current **Status** and priority ordering. The project may have its own single-select Priority field distinct from the native issue Priority field. Use the project's ordering where available; if they disagree, report the discrepancy rather than silently guessing.
3. Prefer the highest-priority actionable issue: **P0 Critical**, then **P1 High**, **P2 Medium**, **P3 Low**. Within a priority, prefer unblocked issues with clear acceptance criteria; if still tied, explain the selection.
4. Exclude issues that are closed, blocked by unfinished dependencies, already **In Progress** or **In Review**, or have active implementation PRs. If Project status cannot be read, inspect issue/PR activity and state the uncertainty before selecting; do not assume an issue is free.
5. Read the complete issue, linked discussions, relevant documents, and affected source files. Ask for missing design assets or inaccessible documents rather than inventing their contents.
6. Briefly state the selected issue, rationale, expected changes, and test plan before substantial edits. Confirm any material ambiguity or breaking design decision with the maintainer.

## Implementation workflow
- Work on one issue per branch, named descriptively (for example `fix/issue-7-familiarity`); do not commit directly to the default branch for normal feature or bug work.
- Make the smallest coherent change that satisfies the issue and its acceptance criteria. Avoid unrelated refactors.
- Follow Starsector API and mod compatibility constraints. Do not assume APIs or game hooks exist without verifying against available source, libraries, or established code.
- Add or update focused tests and diagnostics where feasible. Run the available build and checks, and distinguish verified results from untested assumptions.
- Keep debug output and debug-only controls disabled by default unless an issue explicitly requires otherwise.
- Commit changes and open a pull request referencing the issue (for example `Closes #7` only if merging should close it). Summarize changes, risks, tests performed, and exact in-game verification steps.
- Do not claim to have built, launched, or playtested Starsector unless that actually happened.

## Status and sign-off
- **Todo**: not started, including work waiting on dependencies.
- **In Progress**: implementation actively underway.
- **In Review**: code ready for review and/or awaiting in-game testing.
- **Done**: maintainer has tested or explicitly approved the change.
- When permitted, update Project status to **In Progress** when work starts and **In Review** when implementation is ready. If Project access is unavailable, say so; do not imply it was updated.
- **Never mark an issue Done or close it merely because coding is finished.** Leave final in-game acceptance and closure to the maintainer, unless explicitly instructed otherwise.
- Avoid automatic issue-closing keywords in pull requests when closure must wait for in-game testing; use `Refs #N` instead.
- Keep issue descriptions and checklists accurate; do not erase test history or other people's notes.

## Communication
- Be explicit about uncertainty, blockers, and missing access.
- When work is ready, report the issue number, branch/PR, changed files, checks performed, unverified behavior, and a short Starsector playtest checklist.
- If asked to proceed without access to GitHub Projects, use repository issue data as a fallback and identify the limitations.

## Ship sprite alignment
- Open [CCC Alignment](tools/CCC-Alignment.html) locally in a browser to review Carrion II, Jackdaw II and Afterimage. This standalone snapshot embeds the artwork from PR #249 and the reviewed slot coordinates. Check against current sprites and hull definitions before applying corrections.
- On mobile, swipe outside the rings and labels to scroll, or enable **Scroll only**. Drag cyan weapon and orange engine markers in editing mode. **Save all corrections** exports all three ships to `CCC-corrections.json` before closing.
- Match weapons by slot ID and engines by their original array order (E1 is the first engine). Verify original positions and use the exported `location` pair in hull coordinates. Preserve unrelated slot properties. Afterimage uses its own ccc_afterimage_frame in PR #249. Keep adjustments local to Afterimage.
- The [hosted tool](https://kete13.github.io/Captains-Crews-Consciousness/) saves drafts in browser local storage. Use a new draft key when replacing the baseline and mirror the tool to gh-pages/index.html. Refresh the embedded data when the artwork or geometry changes. Check equipped weapons in refit and engine plumes in combat.
