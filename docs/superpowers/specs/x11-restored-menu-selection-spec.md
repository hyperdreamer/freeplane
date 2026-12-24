# X11 restored-menu selection technical specification

## Authority and delivery target

This specification is derived from the approved design at
`docs/superpowers/specs/2026-12-23-x11-restored-menu-selection-design.md`.
The approved design SHA-256 is
`0e212f0086e62a8369a4a86447d6bb1d5b9bd5ad0b3e8a5607bff30bfc8b2b82`.

The implementation baseline is Freeplane `1.13.x` at
`25f7e70756c7d93b11ee9061a4134f61324be873`. The target `FrameResynchronizer`
predates the `getAwtClientOrigin` seam present in
`a5bbd1b226fa77dc0df10422c46b4071951254e9`. The implementation must adapt the
synchronization correction to the selected baseline. The wrapper-free
Metal/FlatLaf popup behavior is the design baseline.

The approved goal, scope, and success criteria are binding. This document turns
them into implementation contracts and falsifiable verification requirements.

## 1. Goal and scope

After Freeplane maximizes and restores, the menu item visibly beneath the
pointer must be selected. Its submenu must follow that selection. A mouse click
must activate the selected command. Correct popup placement, map contents, map
identity, modification state, and serialized map data must remain unchanged.

The implementation scope contains the following surfaces.

- `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java`
- Menu-host installation wiring in
  `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java`
- Menu transfer wiring in
  `freeplane/src/main/java/org/freeplane/main/application/FrameComponentMover.java`
- Focused regressions in
  `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java`
- Native UI acceptance evidence

The existing popup creation path, pointer-coordinate path, menu ownership, and
transfer behavior remain in place. No second popup creation path or mouse-event
translation path may be introduced. The existing outer-bounds repair remains
available for its current callers and conditions.

The selected baseline has a native Xorg/KWin, Java 11.0.32.1, Metal
reproduction. The native client geometry changes from `(0,34,2240,1366)` while
maximized to `(227,214,1902,978)` after restore. These coordinates describe the
native client rectangle and remain distinct from decorated outer frame bounds.
Popup placement can appear correct while AWT retains a stale root-pane screen
origin. The observed failure selects `Style for new nodes` while the pointer is
over `Node core`, with the wrong submenu open. A fresh observation on a
separate Freeplane process measured AWT outer bounds `(0,0,2240,1400)`, root
origin `(228,174)`, and native client origin `(0,34)` during maximization. The
map remained saved. A causal claim requires that stale-origin condition and the
wrong-row interaction be correlated in one trace.

The earlier Openbox/Xvfb run that selected `Node core` and opened Preferences is
exploratory evidence. It did not reproduce the KWin failure and its native OSGi
helper was unavailable. It cannot establish causality.

## 2. Compatibility and implementation boundaries

### 2.1 Preserved baseline behavior

The following behavior remains unchanged unless a contract in this document
explicitly extends it.

- The existing native outer-bounds query and its failure behavior remain
  available independently of strict client-origin data.
- The existing four-logical-pixel size and outer-position tolerance remains in
  force for outer-bounds repair.
- Iconified and partially maximized frames retain their existing behavior.
- Non-X11 toolkits retain the existing path.
- `normalBounds` timing and ownership remain with the existing outer-bounds
  processing.
- Current menu ownership and component transfer behavior remain unchanged.
- The wrapper-free Metal/FlatLaf popup behavior remains unchanged.
- A compatibility run that never exhibits the stale-origin precondition does
  not establish causal success.

The new client-origin path is an additional bounded restore observation path.
Component events and the legacy deferred timer continue their existing
outer-geometry work. They never start, restart, or extend a client-origin
episode.

### 2.2 Production entry point and focused test seam

Production continues to enter through `FrameResynchronizer.install(JFrame)`.
The narrowest injectable geometry boundary needed to supply the following data
must be introduced for focused tests.

- Native decorated outer bounds
- Native client origin and client dimensions
- Native frame extents and shell identity
- AWT frame bounds and root-pane screen origin
- Toolkit identity
- Monotonic time and deferred callback scheduling
- Bounds requests and the effective size-only peer resize

The test boundary must drive the real `windowStateChanged`, component-event,
visibility, and deferred-timer entry points. Production continues to use the
real `install(JFrame)` registration path and native query implementation.

A test seam must not change the production listener ownership model or bypass
the event ordering that the acceptance protocol exercises.

## 3. Menu-host installation and frame-local ownership

### 3.1 Required installation points

The correction is installed before every nonnull menu-bar assignment to a
`JFrame`.

- Preserve the existing main-frame installation in
  `ApplicationViewController.initFrame`. It remains before application of the
  saved startup extended state.
- In `ApplicationViewController.setFreeplaneMenuBar`, resolve the host through
  `getMenuComponent()` and call `FrameResynchronizer.install(menuComponent)`
  immediately before each `setJMenuBar(menuBar)` assignment, including every
  platform-specific branch.
- In `FrameComponentMover.moveMenuBar`, call
  `FrameResynchronizer.install(toFrame)` immediately before assigning a nonnull
  menu bar to the destination frame.

These points cover mode changes routed through
`FrameController.setFreeplaneMenuBar` and floating frames selected by
`ApplicationViewController.getMenuComponent()` when
`ui_elements_follow_selected_map` is enabled.

### 3.2 Idempotent registration

Installation is idempotent per frame. Repeated transfers to one frame retain
exactly one resynchronizer and exactly one registration of every listener type.
Repeated installation preserves listener identity, notification history,
episode generation, observation budget, and timer ownership.

Each frame owns its own native shell, geometry, notification history, lifecycle
generation, origin episode, and timers. A menu transfer does not move any
synchronization state between frames. A frame whose menu is transferred away
keeps its listener for later reuse. A disposed floating frame closes its own
origin episode, stops its own origin timer, fences queued callbacks, and has no
effect on another frame.

Do not use a global registry that retains disposed floating frames.

### 3.3 Late installation

A floating frame can receive the menu bar while visible or maximized. Its
installation uses provisional, unanchored notification history. Installation
performs zero geometry reads, origin samples, and repair requests.

If installation occurs after a host has completed restore, the completed restore
is not replayed. The host's current state or stale root origin cannot start an
episode. The next recovery opportunity is a subsequent accepted
fully-maximized-to-normal transition. Outer-bounds handling continues under the
baseline rules until that opportunity.

Focused tests and UI acceptance must exercise late installation after restore,
then a subsequent genuine restore. They must observe zero installation-time
origin reads and requests, followed by one bounded episode for the subsequent
restore.

## 4. Native and AWT geometry contract

### 4.1 Combined native observation

Extend the existing X11 geometry query so one native acquisition returns both
of the following.

- The legacy decorated outer bounds
- A strict native client-origin observation

Both values come from the same shell identity, display, coordinate translation,
`XGetGeometry`, `_NET_FRAME_EXTENTS`, and graphics transform acquisition. AWT
frame insets do not participate in native client measurement.

The legacy result preserves the current native-query failure and
implausible-size handling. Strict client-origin availability is evaluated
independently. A strict failure does not erase a usable legacy outer result.

The strict observation must retain enough immutable data for diagnostics and
comparison.

- Shell identity
- Root used by the combined native query
- Native client x and y
- Native client width and height
- Native frame extents in left, right, top, bottom order
- Extents validity
- Graphics transform components and the derived axis scales
- Converted logical client origin
- Converted logical client dimensions and extents
- Derived logical outer rectangle
- Legacy outer rectangle
- A reason when strict origin data is unavailable

The translation, geometry, extents, and transform reads must form one coherent
observation of the same shell. The legacy result follows its own existing
behavior.

### 4.2 Strict `_NET_FRAME_EXTENTS` acceptance

For the strict client-origin path, accept the frame-extents property only when
all of the following hold.

- The property query succeeds.
- `actualType` is `CARDINAL`.
- The format is 32.
- Exactly four items are reported.
- No bytes remain.
- The data pointer is nonnull.
- Four complete native-long slots are available to decode.
- Every returned unsigned protocol value is in
  `0..Integer.MAX_VALUE`.

Interpret each returned format-32 item as an unsigned protocol value from its
native-long storage. Valid `(0,0,0,0)` extents are an available undecorated
case.

The following conditions make strict origin geometry unavailable.

- Missing or unreadable property
- Query failure
- Wrong property type
- Wrong format
- Fewer than four items
- More than four items
- Nonzero remaining bytes
- Null data pointer
- Truncated native-long payload
- Any extent outside `0..Integer.MAX_VALUE`
- Unrepresentable derived coordinates or dimensions
- Arithmetic overflow

A nonnull property pointer is released exactly once on every path. An opened
X11 display is closed exactly once on every path. These ownership rules are
verified independently for success and every injected failure class.

The legacy extents behavior remains independent. Its existing lenient status,
format, pointer, and count handling continues to produce the baseline outer
result where that result was previously available.

### 4.3 Logical coordinate conversion

Express native and AWT origins in Java logical screen coordinates using the
runtime's X11 conversion semantics. Java 11 uses the following per-field
rounding rule.

```text
logical(value, scale) = saturated ceil(value / scale - 0.5)
```

Convert each value independently.

- Client x, client width, left extent, and right extent use the x scale.
- Client y, client height, top extent, and bottom extent use the y scale.

The strict result requires finite positive axis scales, no shear or rotation,
representable converted fields and sums, and an exact outer-rectangle match
with current AWT bounds. Nonfinite transforms, nonpositive scales, unsupported
shear or rotation, out-of-range conversion, and arithmetic overflow make the
strict observation unavailable. The legacy outer path retains its existing
fallback behavior for its own scale handling.

Use wider intermediate arithmetic for the derived outer rectangle.

```text
outerX      = clientXLogical - leftLogical
outerY      = clientYLogical - topLogical
outerWidth  = clientWidthLogical + leftLogical + rightLogical
outerHeight = clientHeightLogical + topLogical + bottomLogical
```

Reject a value that would require saturation, a nonpositive derived dimension,
a dimension above `Integer.MAX_VALUE`, an unrepresentable endpoint, or an
overflow. Construct Java integer geometry only after these checks. No inverse
physical-pixel round trip is used for the strict comparison.

The approved 2x control has native client origin `(229,235)`, client size
`1200x774`, and extents `(1,1,22,5)`. Its AWT root is `(114,117)` and its AWT
outer bounds are `(114,106,600,400)`. The strict conversion must produce those
values. A stale root of `(115,117)` remains available and differs by exactly
one logical pixel. Physical values that share a logical rounded representation
compare equal for the origin comparison. Half-pixel ties are covered by the
conversion fixtures and by a real scaled-X11 runtime when available.

### 4.4 Complete observation triple

One client-origin observation is one complete ordered triple on the EDT.

```text
native sample N1 -> one AWT snapshot -> native sample N2
```

The AWT snapshot contains the frame outer bounds and
`frame.getRootPane().getLocationOnScreen()`. The snapshot is unavailable when
the root cannot be read. The second native sample is still completed when the
first native sample or AWT snapshot is unavailable, or when the first native
sample exposes a move.

Each triple contains exactly two native origin reads and one AWT snapshot. Every
triple consumes the episode budget, including an unavailable or changing
triple, the final-pre-request triple, and the post-refresh triple.

The triple is internally stable only when both native samples agree exactly on
shell, client position, client size, extents, extents validity, and transform. The derived native outer rectangle must exactly equal the AWT outer
rectangle. AWT root and native client origins may differ during qualification.

An unavailable observation defers repair. A changed native position supplies
movement evidence under the movement rules below. A transient native size
mismatch before the first request defers repair as placement in progress.

### 4.5 Candidate qualification

The first internally stable triple with exact native/AWT outer-rectangle
agreement establishes a candidate. A second internally stable triple for the
same native target at least 200 ms later makes that target eligible.

The AWT root must be available on both qualification ticks. Root-origin
mismatch keeps the target eligible and requires repair. Root-origin equality is
required for convergence.

Immediately before the first position-bearing request, perform another full
triple. Evaluate movement under §7.3 before convergence or any request. A
distinct comparable native position retires the episode with zero requests.

Other instability in the final-pre-request triple defers repair within the
remaining episode budget. This includes unavailable native data or AWT root,
internal disagreement without movement evidence, changed shell, transform,
size or extents, and failure of exact native/AWT outer agreement. Issue zero
requests for that check, consume its triple, and keep observation pending at
the existing 200 ms interval until a valid check or exhaustion. Deferral does
not reset the generation, replenish the eleven-triple budget, or authorize an
additional repair attempt. A later request still requires two-tick
qualification for its target, a fresh final-pre-request triple matching that
eligible target, and the two unused triples required by §6.2. A changed target
must qualify before it can be requested. Exhaustion closes the episode without
a convergence claim.

When the final-pre-request triple is available, internally stable, matches the
eligible target, and has exact native/AWT outer agreement, matching origins
close the episode as converged with zero requests. If its origins differ,
apply the reservation gate before the first request. Origin equality in an
otherwise unstable final-pre-request triple does not establish convergence.

After the ordinary pair, perform another full triple. The post-pair triple
establishes convergence or retires the target. An aborted pair uses the second
size-only request for cleanup and closes without a post-pair origin triple,
retry timer, or repair attempt.

Remembered normal bounds do not qualify a strict client-origin target and do
not substitute for current native and AWT outer geometry. For an accepted
restore, current stable native geometry takes precedence. Remembered bounds
remain the existing fallback only when the current native outer result is
unavailable.

## 5. Restore admission and notification history

### 5.1 Full restore admission

For the X11 toolkit, every accepted transition from fully maximized to normal
starts the bounded client-origin observation sequence, even when outer bounds
already agree. The toolkit decision uses the actual toolkit class, so an
XWayland session that uses `sun.awt.X11.XToolkit` exercises this path.

A full restore for this path has all of the following properties.

- The old state includes `Frame.MAXIMIZED_BOTH`.
- The old state does not include `Frame.ICONIFIED`.
- The new state is exactly `Frame.NORMAL`.
- The actual frame state is exactly `Frame.NORMAL`.

Iconified and partially maximized transitions retain the baseline path.

### 5.2 Provisional notification history

Notification history is independent from the current actual frame state and
from normal-bounds bookkeeping.

At installation, initialize a provisional notification state and leave the
history unanchored. Installation can precede saved startup state application on
the main frame. A floating frame may already be visible or maximized when it is
installed. Installation-time state does not anchor the notification chain.

Process a state notification as follows.

1. Ignore an event whose old and new states are equal. It does not anchor
   history or perform geometry work.
2. For the first changing event, anchor history to its old state and accept its
   old-to-new edge exactly once.
3. After anchoring, accept an edge only when its old state equals the last
   accepted notification state and its new state differs.
4. Advance accepted history even when the actual frame state has already moved
   beyond the event's new state.
5. Require the accepted new state to equal the current actual frame state before
   performing state-triggered geometry work.
6. Start a client-origin episode only for an accepted full restore whose actual
   state is normal.

This admits a first `(MAXIMIZED_BOTH,NORMAL)` restore after silent
pre-show maximization or installation on an already-maximized floating host.
It also admits an ordered queued `(NORMAL,MAXIMIZED_BOTH)` followed by
`(MAXIMIZED_BOTH,NORMAL)` pair when the actual frame state is already normal.
The first edge advances history and does zero geometry work. The restore edge
starts the episode.

After the history is anchored at normal, an isolated duplicate restore edge is
rejected. An incompatible old state is rejected as stale and cannot reseed
history. A genuine accepted maximize edge followed by an accepted restore edge
creates a new generation.

Rejected or actual-state-superseded notifications make zero origin observations,
zero state-triggered geometry requests, and zero normal-bounds updates. An
accepted edge that is superseded still advances notification history.

The accepted edge and current-state checks also fence the retained legacy
restore branch. If a distinct native position has already been observed, the
earlier origin target is retired and a delayed state handler cannot request its
remembered position. Component and legacy deferred processing retain their
existing current-native-geometry behavior.

### 5.3 Visibility and peer lifecycle fencing

On `componentHidden` or `windowClosed`, close any active origin episode, stop
its timer, increment the notification lifecycle generation, clear the accepted
state anchor, and disarm state-edge admission. State notifications delivered
while hidden or after peer closure are discarded without changing history or
performing geometry work.

On a later `componentShown` or `windowOpened` for a recreated peer, keep
admission disarmed and enqueue one EDT queue barrier. Notifications already
queued at the lifecycle boundary are discarded while admission is disarmed.
When the barrier runs, start a fresh unanchored notification epoch only if the
frame is visible and displayable. The barrier and lifecycle generation fence
callbacks from the prior frame lifetime.

An initial `windowOpened` with no preceding hide or close does not reset an
anchored chain. `windowOpened`, ordinary component geometry events, menu
transfers, and deferred geometry callbacks never reseed history. Event ordering
follows AWT notification order within each lifecycle epoch.

The following lifecycle cases are required regressions.

- Installation while normal, silent pre-show maximization, then show and first
  restore
- The same flow for a newly created peer
- The same flow for an existing hidden peer
- An unchanged first notification followed by the startup restore
- A superseded first changing notification followed by the queued restore
- The queued maximize/restore pair
- An isolated duplicate restore after an anchored normal state
- An incompatible out-of-order edge
- Hide, silent maximize, show, barrier re-arming, and first genuine restore for
  an existing hidden peer
- The same hide/show flow after disposing and recreating the peer

Each hide/show regression must assert one bounded restore episode, zero work
from notifications discarded before the barrier, no callback crossing the
lifecycle generation, and no rejection caused by the pre-hide normal history.

## 6. Origin episode state machine and bounded activity

### 6.1 Episode ownership

The client-origin episode has its own generation, observation counter, timer,
closed state, candidate, eligible target, and refresh state. It is independent
of the legacy deferred timer and its bookkeeping.

A generation token is captured by every origin timer callback. The callback
checks the token and active episode before any frame read, native read, or
request. Closing or superseding the episode increments the generation and
stops the origin timer. A stale callback returns with no observation, request,
or normal-bounds update.

A new full restore starts a fresh episode. The episode closes permanently for
that generation on convergence, exhaustion, iconification, a new maximize
transition, a state change away from normal, or distinct movement. Delayed
component/configure events after closure perform zero client-origin work.

### 6.2 Observation limit and reserved checks

One explicit restore allows at most eleven complete origin triples and at most
one origin repair attempt. It has one immediate observation and at most ten
200 ms deferred observations. Every observation, including unavailable or
changing geometry, consumes the budget.

After the final-pre-request triple and before the first bounds request, at least
two unused triples must remain. One is reserved for the inter-request check and
one for the post-pair check when the inter-request check permits the ordinary
pair. No other observation can consume either reserved triple.

If fewer than two triples remain, close the episode as exhausted without
issuing either request. A final-pre-request triple numbered 9 leaves triples 10
and 11 available and permits the pair. A final-pre-request triple numbered 10
leaves only one and skips the pair.

After a pair is issued, the original target and the one-pixel intermediate
geometry remain recorded for the rest of the episode. Events reporting either
width cannot become a new target. Convergence, exhaustion, iconification, a new
maximize transition, or distinct movement closes the episode. The next explicit
full restore is the only way to start another one.

The origin timer callback never invokes legacy outer processing. The legacy
deferred timer and component-event paths never invoke origin observation.

## 7. Effective refresh and cleanup contract

### 7.1 Ordinary pair

When an eligible target has exact native/AWT outer agreement and a stale AWT
root origin, the implementation must reach the live native peer through a real
geometry change.

Use the AWT outer rectangle from the final-pre-request triple as the original
logical rectangle. That rectangle is also the position-bearing target for the
first request, which must use the most recently validated native geometry. Let
its dimensions be `(width,height)`.

1. Issue one ordinary bounds request with the original x and y, original height,
   and width increased by one logical pixel.
2. Perform the inter-request full native/AWT/native triple.
3. When the inter-request triple identifies the same shell and transform, a
   stable native position equal to the eligible target, and an allowed native
   width, issue one synchronous size-only live-peer resize to the original
   width and height.
4. Perform the reserved post-pair full triple.
5. Close on convergence, movement, exhaustion, or the remaining episode rules.

The inter-request check permits native width equal to the original width or the
one-pixel intermediate width. AWT's cached width may equal either value. This
allows a delayed configure event to restore AWT's cached width while the native
window remains intermediate. Such size disagreement does not defer or omit the
second restoration request.

The second request must bypass `Component.reshape`'s same-bounds early return.
Use one EDT-confined live-peer resize boundary that accepts dimensions only and
reaches the current peer directly, or an equivalent operation with the same
observable contract. It sends no x/y or native move request. It restores the
original height as well as width and preserves the latest native position.

A same-size Swing call followed by a fallback peer call is not allowed. The
pair has exactly one second-request allowance, so the second operation itself
must be effective.

If the original width is `Integer.MAX_VALUE`, use a one-pixel width decrease for
the first request and restore the original width in the second request.

### 7.2 Inter-request abort and cleanup

The inter-request check aborts the ordinary pair when it observes any of the
following.

- A distinct native position
- A changed shell
- A changed transform
- An unavailable native position
- Other instability that prevents the eligible target from being trusted

The same second size-only request is then used for cleanup at the frame's
current position. It restores the saved original logical width and height,
reaches the live peer even when AWT already reports the original dimensions,
and sends no x/y request. It cannot reuse the retired position and cannot
recreate a disposed peer.

After cleanup, validate the result and close the episode without another origin
triple, retry timer, or repair attempt. A failed effective resize is a
compatibility failure and supplies no convergence claim. A disposed frame has
no live geometry to restore.

The existing outer-bounds path supplies no width-rollback guarantee. Its
four-pixel tolerance and position-only repair remain independent of the strict
pair's exact width restoration.

Every started pair therefore has exactly one effective second geometry request.
An ordinary pair has two effective requests and a post-pair triple. An aborted
pair has one first bounds request, one size-only cleanup request, and no
post-pair origin triple. A pair that detects movement before its first request
has zero requests.

### 7.3 Movement and placement safety

A same-size move has unchanged shell, client dimensions, extents, and
transform, with a different native client x or y. Evaluate movement after
every complete triple and before candidate qualification, convergence, or any
request. Compare available native client positions for the same shell and
transform within the triple and against every retained candidate, eligible
target, or refreshed target.

The following movement rules are binding.

- A move from A to B between the two native samples of the first triple retires
  the episode immediately, even when no candidate exists.
- A move between two stable qualification ticks retires the episode without
  qualification.
- A move between the final-pre-request samples retires the episode before any
  request.
- A move that completed before the first native sample supplies the current
  target B. It does not by itself retire the new episode.
- A move observed after the first request and in the inter-request triple uses
  the one allowed size-only request to restore dimensions at B, then closes.
- A move observed in the post-pair triple retires the episode without a
  compensating request.
- A move after the final-pre-request check and before the first position-bearing
  request can race that request. This interval is outside atomic coordination.

Movement retirement stops the origin timer, prevents further origin sampling,
and prevents position-bearing requests in that generation. The implementation
must never issue a compensating request back to A. The second request and any
cleanup carry dimensions only and preserve the current native position.

The placement guarantee for the first position-bearing request is conditional
on native position remaining unchanged between the final-pre-request check and
that request. The first validation window must be included in movement
evidence. A trace with a move in that unchecked interval is unverified for
movement safety when final placement is displaced. UI acceptance fails when the
repair leaves the frame displaced from the latest legitimate user position or
leaves the temporary width behind.

## 8. Focused regression and falsification contract

### 8.1 Principal regression

The principal regression starts maximized, restores to a normal frame whose AWT
and native decorated outer rectangles agree, and supplies a stale AWT root
origin. Two coherent native triples at least 200 ms apart must qualify the
native target despite the root mismatch. Root-origin convergence remains false
until the effective pair and final validation complete.

The test observes all of the following.

- The first width-changing bounds request
- The second effective size-only peer resize
- Exact final native geometry
- Native and AWT origin values for every triple
- Timer termination only after stable geometry and matching origins converge

The test must compile against a pre-correction version of the same test seam
and fail a behavioral assertion because equal outer bounds incorrectly suppress
repair or claim convergence. A missing method or compile failure is
insufficient evidence.

Use disposable copies for the pre-correction run and mutation probes. Keep the
active worktree intact. Apply two independent mutations after a clean candidate
run.

- Remove only the stale-origin condition. The principal stale-root test must
  fail its expected one-pair and two-request assertion.
- Remove only the effective refresh operation. The principal test must fail its
  request and root-convergence assertions while retaining the observed stale
  condition.

Record the clean run, mutated source hash, exact command, first failing
assertion, and restored clean result for each control.

### 8.2 Geometry and property controls

Focused tests must cover all of the following.

- Matching logical origins with zero new repair requests
- A one-logical-pixel stale root that remains available
- Origin availability appearing after an unavailable first check
- Permanent origin unavailability
- Native size disagreement while AWT has already returned to the original
  width
- Nonzero decorations with stale AWT insets
- Per-axis transformed coordinates
- Half-pixel ties
- Positive and negative coordinates
- Physical values that round to the same logical coordinate
- Nonfinite, nonpositive, sheared, and rotated transforms
- Unrepresentable converted fields
- Outer-coordinate subtraction overflow
- Outer-dimension addition overflow
- Valid four-zero extents
- Missing, unreadable, wrong-type, wrong-format, short, extra, trailing,
  null-pointer, truncated, and out-of-range extents
- Exactly-once property-pointer and display cleanup
- Independent preservation of legacy outer-query behavior

The approved 2x control must assert strict client origin `(114,117)`, strict
outer bounds `(114,106,600,400)`, and the separately preserved legacy outer
calculation. The stale-root variant must assert strict availability and a
one-pixel mismatch.

### 8.3 Notification and episode controls

Focused tests must use normal event entry points and cover the following.

- Iconification
- Partial maximization
- Non-X11 toolkit
- A restore with no later component event
- Repeated self-generated intermediate and final-width events both before and
  after convergence and exhaustion
- One origin repair attempt per restore
- Exact final normal geometry
- Stale timer callbacks after convergence, exhaustion, movement, and
  supersession
- Independent legacy and origin timer ownership
- Installation while normal followed by silent pre-show maximization
- Installation on an existing hidden peer followed by silent maximization
- `windowOpened` before queued restore delivery
- An unchanged first notification
- A superseded first changing notification
- The queued maximize/restore pair
- Post-anchor isolated duplicates
- Incompatible out-of-order edges
- Hide/show lifecycle re-arming with an existing hidden peer
- Hide, disposal, recreation, show, and barrier re-arming
- Stale callbacks across the lifecycle generation
- A stale restore delivered before a component callback while current native
  position is B and remembered normal bounds are A

Inject a same-size move between the native reads of the final-pre-request
triple, between the first and second requests, and after the inter-request
check but before the second size-only request. Assert the corresponding abort,
cleanup, and unchecked-interval behavior. The second request must preserve the
latest position after a move observed by the inter-request check. A move in the
first-request validation window is classified as unverified when it displaces
the final frame.

A successful ordinary repair requires five complete triples before any leading
unavailable observations are counted. They are the two qualification triples,
the final-pre-request triple, the inter-request triple, and the post-pair
triple, totaling ten native reads and five AWT snapshots. The following
adjacent cases verify reservation of the inter-request and post-pair triples.

| Case | Required sequence | Expected result |
| --- | --- | --- |
| Eligibility at triple 8 | Six unavailable triples, stable stale-root qualification triples 7 and 8 at least 200 ms apart, final-pre-request triple 9, first request, inter-request triple 10, second size-only request, post-pair triple 11 | Exactly 11 triples, 22 native reads, 11 AWT snapshots, one pair, two requests, exact final geometry, one validation call, convergence, and no pending callback |
| Eligibility at triple 9 | Seven unavailable triples, stable stale-root qualification triples 8 and 9 at least 200 ms apart, final-pre-request triple 10 | Exactly 10 triples, 20 native reads, 10 AWT snapshots, zero requests, zero validation calls, exhausted closure because only one triple remains, and no pending callback |
| Permanent unavailable | Eleven unavailable triples | Exactly 11 triples, 22 native reads, 11 AWT snapshots, zero requests, and no convergence claim |

Manually deliver stopped callbacks and delayed component events in every case.
Origin counts and requests must remain unchanged.

### 8.4 Final-pre-request deferral controls

After two stable stale-root qualification triples, inject each nonmovement
failure from §4.5 independently into the third, final-pre-request triple.
Include unavailable native data, unavailable AWT root, internal native size
disagreement at the same position, changed shell, changed transform, changed
size or extents, and native/AWT outer disagreement. Each case must complete
both native reads and the AWT snapshot, record three consumed triples, six
native reads and three AWT snapshots, issue zero requests, and leave the same
episode pending with its next 200 ms observation and eight triples remaining.

Restore coherent geometry while keeping the root stale and require resumed
observation to produce one ordinary repair pair within the original
eleven-triple budget. Any changed target must satisfy the two-tick
qualification before its fresh final-pre-request triple. Assert that the
resumed pair reserves and performs both the inter-request and post-pair checks.
A variant with matching origins but unstable geometry must remain pending
without claiming convergence.

Keep geometry or origins unavailable for every remaining observation through
triple 11 in a separate variant. Require exactly 11 triples, 22 native reads,
11 AWT snapshots, zero requests, exhausted closure, no convergence claim, and
no pending callback. Deliver stopped callbacks and delayed component events
and assert unchanged counts. The distinct-position controls in §8.5 must retire
immediately with no deferred origin observation.

### 8.5 Movement fixture matrix

The movement fixtures use one shell, unchanged extents and transform, unchanged
client dimensions except for the temporary repair width, native target A, and
native target B. AWT outer bounds match the current native target whenever a
coherent target exists. Legacy processing contributes zero requests in these
fixtures. Each row contains two native reads and one AWT snapshot per triple.

| Fixture | Triples | Native reads | AWT snapshots | Origin requests including cleanup | Required closure |
| --- | ---: | ---: | ---: | ---: | --- |
| First triple reads A then B before a candidate exists | 1 | 2 | 1 | 0 | Retired for movement immediately |
| Candidate A, then second triple reads A then B | 2 | 4 | 2 | 0 | Retired before qualification |
| Two stable ticks at A, final-pre-request reads A then B | 3 | 6 | 3 | 0 | Retired before either request |
| Two stable ticks at A, final-pre-request reads B then B after a completed move | 3 | 6 | 3 | 0 | Retired relative to eligible A |
| First request at A, inter-request reads A then B | 4 | 8 | 4 | 2 | Cleanup restores dimensions at B |
| First request at A, inter-request sees native width W+1 and AWT width W | 5 | 10 | 5 | 2 | Ordinary pair completes at A with native width W |
| Move completes before first native sample, target B qualifies and converges | 5 | 10 | 5 | 2 | Converged at B with one pair |

For every movement-retired fixture, assert no pending origin timer and unchanged
origin counts after delayed component events and manual delivery of the stopped
callback. The final placement remains B whenever movement has established B.
There are zero requests back to A.

Add separate inter-request abort fixtures for a move to B, changed shell,
changed transform, and unavailable native position after the first width change.
Each fixture must observe original final width and height, current legitimate
position, zero requests to the retired absolute position, one first bounds
request, exactly one effective size-only cleanup request, and a closed timer.
Include stale AWT x/y at A while native position is B. Include AWT width already
reset to the original while native width remains intermediate. Verify both the
ordinary width increase and maximum-width decrease.

A move after the inter-request check but before the second size-only request is
classified using the same unchecked-interval rule. Removing only the forced
peer resize must leave an incorrect native width and fail the named cleanup
assertions. Inspect final native geometry independently without invoking another
production origin triple or restarting the episode.

### 8.6 Menu-host and transfer controls

Focused tests must enter through both
`ApplicationViewController.setFreeplaneMenuBar` and the actual
`FrameComponentMover` transfer path.

- A transferred floating destination has exactly one resynchronizer before the
  menu assignment.
- Repeated main-to-floating-to-main transfers preserve listener identity and
  history.
- Late installation after restore performs zero origin reads and requests.
- A subsequent genuine restore on the floating host performs one bounded
  episode and the same one-pixel repair as the main host.
- Requests are attributed to the destination frame and remain zero on the other
  frame.
- Two frames can have independent active episodes.
- Transferring the menu does not start a new episode.
- Disposing a floating frame retires only its generation.
- A queued callback for the disposed floating frame performs zero reads and
  requests.

## 9. Acceptance evidence on native Freeplane

### 9.1 Runtime and process isolation

Run actual Freeplane with Java 11 on native Xorg/KWin for every cell in this
acceptance matrix. Each cell requires its own separate process, profile, map
copy, trace, and acceptance disposition.

| Menu host | Look and feel | Baseline | Enabled candidate | Refresh-suppressed control |
| --- | --- | --- | --- | --- |
| Main frame | Metal | Required | Required | Required |
| Floating frame | Metal | Required | Required | Required |
| Main frame | FlatLaf | Required | Required | Required |
| Floating frame | FlatLaf | Required | Required | Required |

Every cell requires the continuous-open restore/hover protocol in §9.2, popup
placement and factory-identity checks, mouse activation, and map-preservation
checks. For each host and look and feel, apply the causal comparison in §9.3 to
its own baseline, enabled candidate, and refresh-suppressed traces. Evidence
from another cell cannot supply a missing result. A run without the stale
precondition supplies compatibility evidence and leaves its causal result
`UNVERIFIED`. Record every unavailable cell explicitly as `UNVERIFIED`.

Record the following for each run.

- Runtime and Java version
- Toolkit class
- Desktop session and display identity
- Active look and feel
- Shared `PopupFactory` class and identity
- Built and loaded class hashes
- Main frame identity
- Actual menu-host frame identity
- Menu-bar identity
- Native shell identities
- Native client and decorated outer geometry
- AWT root origin
- Native popup and submenu bounds
- Event source and window identity
- Mouse screen coordinates
- Delivered pointer events
- Swing selected menu path
- Origin generation, episode state, observation count, timer activity, and
  closure reason
- Every request rectangle and effective peer-resize result
- Map identity, `isSaved()` before and after, and serialized map bytes before
  and after

Exercise the main menu host and a floating menu host separately in all three
variants for both look-and-feel configurations. For each floating-host cell,
enable `ui_elements_follow_selected_map`, detach a map into a floating `JFrame`,
transfer the existing menu bar through the application path, and confirm that
the application menu component and menu hierarchy identify the floating
destination before maximizing it. Record its resynchronizer identity,
listener identities and registration counts, notification history, episode
generation and count, observations, timer state, and geometry requests. Record
any absent correction state in the baseline explicitly.

After the floating-host protocol and any restore episode have ended, transfer
the same menu bar back to the main frame through the application path. Confirm
that `ApplicationViewController.getMenuComponent()` and the menu hierarchy
identify the main host again. Compare both frames' registration and episode
records before and after transfer back. For the enabled candidate and
refresh-suppressed control, each frame must retain its original resynchronizer
and listener identities with exactly one registration of each listener type.
Record the baseline's actual registrations and transfer effects for comparison.
The transfer itself must add zero origin episodes, origin reads, and origin
repair requests. It must preserve each frame's notification history, episode
generation, and remaining budget, and leave synchronization state with its
owning frame. Record these transfer-back results in every floating-host cell,
including the refresh-suppressed control.

Record causal and compatibility evidence separately for each host, look and
feel, and variant. Main-frame evidence does not establish floating-frame
coverage.

### 9.2 Continuous-open causal protocol

Open the chosen top-level menu while its host is normal. Hover
`Style for new nodes` so its submenu opens. Keep the top-level popup and that
submenu continuously showing while maximizing the host, capturing the
maximized hover, and restoring it.

After restore, hover the actually drawn `Node core` row without dismissing or
reopening the top-level popup. The top-level popup remains continuously showing
through the hover evaluation. The old submenu may close and the `Node core`
submenu may open when the deliberate row change begins.

At initial opening, retain object references and stable per-process identities
for the menu bar, top-level `JMenu`, top-level `JPopupMenu`, the
`Style for new nodes` component and submenu popup, and the `Node core` component.
When the `Node core` submenu first opens, record its popup identity and hosting
window. Record popup identities, showing state, hosting windows, visibility and
cancellation events, hierarchy or hosting-window changes, selected path, and
pointer events before maximize, while maximized, immediately before and
after restore, and at each hover event.

Until the deliberate row change begins, the original top-level popup and
original `Style for new nodes` submenu must retain their identities and hosting
windows with no hide, cancellation, path clearing, or reopening. Reusing the
same popup object after a hide/show cycle does not satisfy this continuity
requirement. Through row-change evaluation, retain the original top-level popup,
its host window, and `Node core` menu-component identity.

Apply the protocol independently to every host, look and feel, and variant in
§9.1. For each host and look and feel, correlate its baseline stale-origin
mismatch with its wrong selection in the same trace. Repeat the same
drawn-row-relative pointer coordinates and post-restore timing against its
candidate.

Check row centers and points just inside both sides of an adjacent-row boundary.
A trace that dismisses, replaces, or reopens the original popup before the
causal hover sequence ends is invalid for causal evidence and must be retained
as unverified. Closure of the original submenu in response to the deliberate
`Node core` row change is allowed. Any later harmless-dialog interaction is a
separate interaction.

For every popup and submenu, record its Swing component screen rectangle and
hosting window. A lightweight popup's drawn rectangle comes from its showing
Swing component and an independent screenshot, with the owner native client
rectangle as the screen reference. A heavyweight popup additionally records
its own native window rectangle. The owner's native frame bounds are not used
as a lightweight popup's dimensions.

### 9.3 Candidate and suppressed-refresh comparison

The candidate trace requires all of the following.

- A stale root origin before refresh
- The actual two-step request pair and target geometry
- Subsequent origin convergence
- Final native frame geometry
- Delivered pointer events
- Corrected selected path with visible `Node core` selection
- Matching `Node core` submenu
- Successful mouse activation of a harmless dialog-opening command

Run a disposable control with only the effective refresh suppressed under a
comparable observed stale condition. Its event, state, observation, and timer
logic remain unchanged. The suppressed-refresh control must retain the defect
that the enabled refresh corrects.

Exercise a same-size move during and immediately after restore. Capture each
native target and any abandoned refresh. Confirm that the final frame follows
the latest legitimate user position. A candidate run that fails this condition
is a compatibility failure.

After the causal hover sequence, select a harmless dialog-opening command by
mouse. Record the delivered press and release, selected command, dialog, and
dismissal without applying changes. Compare map identity, `isSaved()`, and
serialized map or fixture bytes before and after.

### 9.4 Look-and-feel and scaled-runtime coverage

Complete all three variants for both main and floating menu hosts with Metal
and FlatLaf on Java 11, as specified by the matrix in §9.1. Repeat restore,
continuous-open hover, popup placement, popup-factory identity, and activation
checks in every cell. FlatLaf retains its own factory. Position evidence
includes menubar-item anchoring, selected-row submenu anchoring, and native
bounds before and after restore. Restored frame
geometry must equal the pre-maximize reference. Repeated activity must not loop
on the EDT.

On a real scaled X11 runtime, capture the actual graphics transform and verify
the conversion controls. A matching-origin case produces zero new requests. The
approved 2x values produce strict logical outer bounds `(114,106,600,400)`.
The injected stale-root variant remains distinct from a naturally stale
application trace.

Repeat the restore interaction in a Wayland session when available. Record the
actual toolkit and XWayland process/display identity. A Wayland session using
`sun.awt.X11.XToolkit` exercises the synchronization path. An unavailable
runtime or backend combination is explicitly recorded as unverified.

## 10. Verification and delivery decision

The implementation delivery gate requires all of the following.

- The reviewed specification is complete.
- The implementation stays within the approved scope.
- Focused regression assertions pass.
- The pre-correction behavioral control fails for the intended reason.
- Both independent candidate mutations are killed by the named assertions.
- The full project test suite passes.
- An independent audit finds no load-bearing contract gap.
- Available native GUI acceptance is recorded with explicit dispositions.

Report the cause as verified only when the original wrong-row interaction and
stale-origin mismatch are correlated in one baseline trace and the candidate
repairs that interaction under the same protocol. If the baseline failure, the
candidate intervention, or the discriminating refresh-suppressed control cannot
be observed, report the correction as `UNVERIFIED`.

List every unavailable acceptance runtime or evidence item explicitly. Present
the final delivery decision separately after the independent audit, with
`PASS`, `FAIL`, or `UNVERIFIED` for each acceptance dimension.
