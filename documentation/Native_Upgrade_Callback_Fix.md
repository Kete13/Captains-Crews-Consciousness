# Normal-view native upgrade callback routing

Refs #130, after the user reported that the prior changes still had no effect.

CrewBoard's native `buttonPressConfirmed` supported hub navigation and selected
mission actions in map view. Normal Recruitment & Missions contact/upgrade
actions were not forwarded to the selected report. Consequently the native
callback could refresh the hub without invoking the upgrade handler. Previous
tests exercised only checked-state polling or the report's own handler.

The hub now explicitly forwards normal-view `contact` and `upgrade:*` native
callbacks to the selected report, using the Intel owner supplied by the engine.
It no longer relies exclusively on polling for those actions. Existing map-view
routing, pane registration, inline conversation, transaction validation and
skin unlock fixes are preserved.

The new regression renders the entire CrewBoard and calls its native root
callback without polling buttons. It fails against the previous main jar when
the conversation remains closed, and passes with the routing change, including
the follow-up action to close/postpone. The pending request is unchanged. The request button now reads
“Discuss refit / choose donor”, providing a visible check that the new runtime
is actually loaded. The supplied screenshot showed the normal (not map) view
and one matching Harbinger for Juno; the supplied log excerpt contained no
upgrade exception.

The bundled runtime is rebuilt against the real API; no fixtures are shipped.
Run `first_officer_tests/run_intel_report_routing_tests.sh` with the game SDK to
include the new native callback check. No renderer/campaign playtest has been
performed. Requested user screenshot/log will still be useful if the installed
build follows a different event path.

No save migration or mission reset is needed. Keep #130 open until user
verification. Version unchanged for the pending release; Project status was not
changed because Projects tooling is unavailable.
