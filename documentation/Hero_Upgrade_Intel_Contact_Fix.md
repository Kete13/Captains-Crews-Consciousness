# Deferred upgrade contact fix

Refs #126. Reproduced user sequence: postpone the initial request without the
donor hull, acquire it, open Recruitment & Missions and press the contact button.

The former handler relied on `IntelUIAPI.showDialog` launching a separate modal.
Earlier tests only asserted that call was made; they did not establish that a
conversation became actionable. The engine failure has not been reproduced in
a renderer here. This fix removes that dependency from the Intel workflow.

The existing upgrade card now renders an inline portrait conversation, current
donors, explicit confirmation and return/collection action. Native buttons use
the same saved-request/ship/captain validation as the automatic dialog. The
automatic first contact and completed-refit campaign dialogs are unchanged.

No persistent mission fields, keys or stage rules change. Existing pending
requests and acquired ships remain valid; no new game, mission restart or timer
reset is required. UI conversation/selection fields are transient, so a save
reload simply returns to the contact overview for a fresh selection.

Verification: 43 checks drive the real CrewIntelView/CrewButtons dispatch through
SDK UI doubles with a deliberately nonfunctional modal launcher. They exercise
postponement, acquiring the missing donor, reopening, selection without payment,
confirmation, the 30-day flow, physical rendezvous and duplicate-return guards.
The existing mission, save, crew-hub and POI-routing checks are also run. Changed
classes are compiled as Java 8 against the real SDK and bundled without fixtures.

In-game acceptance still needed: update the mod, load the affected save, reopen
the same Intel request and select/confirm the acquired hull. No renderer
playtest was performed. Keep #126 open for user verification. Version remains
unchanged, suitable for the pending 0.26.0 release. Project status was not edited;
Projects tooling is unavailable.
