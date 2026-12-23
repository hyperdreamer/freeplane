# X11 restored-menu selection implementation specification

## Authority and target

This specification implements the approved design at `docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-design.md`, raw SHA-256 `6ef32f40fdd449a058df37152efb9d7608fe20f66b37cdaf96af84d183c77902`, committed in `8ca3c7b835aac3910206e43d1acc25c982fbf8b5`. The implementation baseline is `25f7e70756c7d93b11ee9061a4134f61324be873`. The baseline `FrameResynchronizer.java` and `FrameResynchronizerTest.java` in this checkout match those baseline Git objects byte-for-byte.

The approved outcome is visible selection of the menu row under the pointer after restoring a maximized Freeplane frame. Its submenu must track that row, and a click must activate the selected command. Popup placement, map identity, saved state, and serialized map bytes must be preserved.

The accepted source and test surface is `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java` and `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java`. Acceptance evidence belongs under the external PM run's `reports/acceptance/` directory. `FrameResynchronizer.install(JFrame)` remains the production entry point. The implementation uses the existing registration order in `ApplicationViewController.init`, where installation precedes applying saved extended state, and the later visibility sequence in `FreeplaneGUIStarter`.

## Decision register

| ID | Approved decision | Required implementation consequence |
| --- | --- | --- |
| D1 | Correct the X11 restored-menu selection through frame synchronization. | Keep popup creation, pointer coordinates, and Swing menu-path selection in their existing UI paths. |
| D2 | Preserve the baseline outer-frame query and its four-logical-pixel tolerance. | Keep the existing `Math.round` outer calculation and legacy failure behavior independently from strict client-origin availability. |
| D3 | Measure client origin and outer geometry from one native observation. | Tie shell identity, translation, geometry, extents, and graphics transform to one X11 acquisition. |
| D4 | Add work only for an admitted full-maximized-to-normal X11 transition. | Keep component and legacy deferred processing on their existing outer-geometry path. |
| D5 | Keep notification history independent of actual-state bookkeeping. | Leave history provisional until the first changing state notification, then apply the exact old-to-new chain. |
| D6 | Bound each restore episode and its timers. | Limit all client-origin observation triples to eleven and origin refresh pairs to one. Exercise stale-target eligibility at counts nine and ten to verify reservation of the final and post-refresh checks. |
| D7 | Use a one-logical-pixel size change to force a native peer operation. | Preserve the current absolute x/y and restore the exact original rectangle after the intermediate request. |
| D8 | Require runtime causal evidence before claiming the cause is verified. | Distinguish compatibility runs from baseline/candidate/suppressed-refresh causal evidence. |

## 1. Entry points and compatibility contract

The public static `install(JFrame)` method continues to add the same window, window-state, and component listeners once per supplied frame. The production path continues to use the actual toolkit class name `sun.awt.X11.XToolkit` for the X11 decision. XWayland therefore uses the new path when the active AWT toolkit has that class name.

All AWT listener and Swing timer callbacks execute on the EDT. Native reads remain synchronous at those existing callback points. The new state history, origin episode, bounds requests, normal-bounds bookkeeping, and timer ownership are EDT-confined.

The existing maximized-screen target selection, `needsFrameResynchronization`, `needsNormalWindowResynchronization`, `needsMaximizedFrameResynchronization`, `needsNormalFrameResynchronization`, four-pixel size and position tolerance, native outer-bounds fallback behavior, and `normalBounds` timing remain the legacy behavior. Existing focused tests for these helpers remain unchanged and must continue to pass. Origin-only sampling never calls `rememberNormalBounds`. The existing legacy update points retain ownership of `normalBounds`.

Legacy outer repositioning continues to use the current-native outer rectangle when its existing normal-size and position predicates require repositioning. On an accepted restore with a current native outer rectangle, evaluate `needsNormalWindowResynchronization` against the current frame and that rectangle. When the size deltas exceed four pixels, defer repositioning. When sizes are within four pixels and position differs by more than four pixels, request the current native rectangle. When the predicate is false, issue no request even if remembered `normalBounds` differs. The pre-existing remembered-bounds fallback applies when the current native outer rectangle is unavailable. A distinct native position observed during an origin episode retires that episode and fences delayed restore handling from requesting the retired position.

Rejected notifications and accepted notifications whose new state is not the actual `frame.getExtendedState()` perform zero state-triggered bounds requests, zero client-origin observations, and zero `normalBounds` updates. An accepted edge advances notification history before the actual-state check. The actual-state check gates geometry work, not event-history progression.

## 2. Injectable boundary for deterministic regressions

Keep the boundary package-private and confined to `FrameResynchronizer.java`. The public `install(JFrame)` constructs the production adapters. The focused test constructs the same listener with scripted adapters and invokes the real listener entry points.

Use these three boundaries.

| Boundary | Required operations | Production adapter |
| --- | --- | --- |
| `FramePort` | Read actual extended state, read a defensive copy of frame bounds, take one EDT AWT snapshot containing frame bounds and root-pane screen origin, issue `setBounds(Rectangle)`, and call `validate()`. | Delegates to the supplied `JFrame`; root origin is `frame.getRootPane().getLocationOnScreen()`. |
| `NativeGeometrySource` | Report whether the default toolkit class is exactly the X11 toolkit, return the legacy outer bounds for legacy processing, and perform one combined native origin observation for an origin sample. | Uses the existing shell reflection, JNA X11 calls, `_NET_FRAME_EXTENTS`, and the frame's current `GraphicsConfiguration`. |
| `OneShotScheduler` | Return monotonic nanoseconds, schedule a one-shot callback for a named lane and delay, and return a stoppable handle. | Uses non-repeating `javax.swing.Timer` instances on the EDT. |

The scheduler has two independent lanes, `LEGACY` and `CLIENT_ORIGIN`. The legacy lane preserves the existing deferred timer behavior. The origin lane owns only the restore episode timer. Stopping or replacing one lane has no effect on the other. A manual test scheduler records every callback and can invoke a stopped callback to prove stale-callback fencing.

The test-only constructor accepts the real `JFrame` event source plus the three adapters. Tests run on the EDT and call `windowOpened`, `windowStateChanged`, `componentMoved`, `componentResized`, and the scheduled callback through the listener's normal entry points. State-machine tests may keep the event source undisplayed under Xvfb. The hidden-peer cases create or show their test frames while the `FramePort` supplies deterministic geometry. The public `install(JFrame)` method remains the sole production registration path. Its listeners and adapters stay package-private implementation details.

The native property decoder has a package-private input/result value used by the geometry-source tests. It carries the Xlib query status, actual type, actual format, item count, bytes remaining, data-pointer availability, copied native-long values, and copied data length. A narrow `NativeResourceReleaser` callback in the native-reader test seam records `XFree` and `XCloseDisplay` ownership. It does not participate in the `FrameResynchronizer` listener boundary.

## 3. Geometry observation contract

### 3.1 Legacy outer result and strict origin result

A legacy outer query continues to produce the current `Rectangle` calculation and failure result. The origin observation returns both that legacy outer result and a separate strict origin result from the same shell acquisition. Legacy outer availability and arithmetic are computed independently. Strict checks contribute to strict origin availability only.

The legacy path retains these exact rules.

1. A non-X11 toolkit, null component, absent shell, failed display open, failed coordinate translation, failed `XGetGeometry`, implausible physical outer width or height below 100, or an exception in the existing native query returns `null`.
2. The existing extents reader starts with four zeros. It reads the first four values when the query succeeds, format is 32, data is nonnull, and at least four items are reported. It ignores actual type and remaining bytes when those baseline conditions hold, and it ignores values beyond the first four. Missing data, query failure, another format, a null pointer, or fewer than four items retain the legacy zero-extents result.
3. The extents order is the EWMH `left, right, top, bottom` order.
4. The existing integer outer width and height sums and `Math.round` calculations remain in the legacy branch. A missing graphics configuration or nonpositive scale retains the existing scale-one fallback.
5. Xlib allocations are released in `finally` blocks. A nonnull property pointer is freed once even when parsing fails. An opened display is closed once on every exit path. Cleanup exceptions retain the existing swallowed-cleanup behavior.

The strict origin result is available only when every item below succeeds. Any failed item produces `originAvailable=false`, preserves the legacy outer result, and records the first failure class for focused assertions.

### 3.2 Native observation fields

Each strict native observation contains immutable copies of these fields.

| Field | Source and use |
| --- | --- |
| `shellWindowId` | X11 shell returned by the existing peer reflection. It identifies the native frame for all reads in the observation. |
| `rootWindowId` | Default root used as `XTranslateCoordinates` destination and returned root from `XGetGeometry`. Both root IDs must match. |
| `translationSucceeded` | Result of `XTranslateCoordinates(display, shell, root, 0, 0, ...)`. |
| `clientXPhysical`, `clientYPhysical` | Root-relative client origin returned by `XTranslateCoordinates`. |
| `geometrySucceeded` | Nonzero-success result from `XGetGeometry` on the same shell. |
| `clientWidthPhysical`, `clientHeightPhysical` | `XGetGeometry` client dimensions. Both must be positive. |
| `borderWidthPhysical`, `depth` | Retained query outputs for diagnostics. The legacy and strict outer formulas continue to use EWMH extents as the baseline does. |
| `frameExtentsAvailable` | True only for a valid four-item `_NET_FRAME_EXTENTS` property. A valid four-zero property is available. |
| `leftPhysical`, `rightPhysical`, `topPhysical`, `bottomPhysical` | Unsigned protocol CARDINAL values after validation. |
| `transform` | The six `AffineTransform` matrix components from the component's current default graphics transform. |
| `clientOriginLogical` | Per-axis Java 11 logical conversion of the physical client origin. |
| `outerBoundsLogical` | Per-field logical outer rectangle derived from logical client dimensions and individually converted extents. |
| `legacyOuterBounds` | The independent baseline outer result from this same query. |
| `originUnavailableReason` | First failed acquisition, property, transform, or representability condition. It is absent only when `originAvailable=true`. |

The strict query reads `_NET_FRAME_EXTENTS` with `XInternAtom(display, "_NET_FRAME_EXTENTS", false)` and `XGetWindowProperty` at offset zero, length four, `delete=false`, and `req_type=AnyPropertyType`. It uses one display and one shell identity for translation, geometry, property, and transform acquisition. It rejects a different root from the one used for translation. AWT frame insets do not participate in native client or outer measurement. Missing shell or failed translation/geometry makes both native result availability paths follow the existing legacy behavior. Invalid extents or transform data leaves a usable legacy outer result where the baseline would have returned one, while strict origin data remains unavailable.

The strict result uses these failure classes. The legacy outer result column describes the separate baseline query outcome for the same failure.

| Failure class | Strict origin result | Legacy outer result |
| --- | --- | --- |
| `TOOLKIT_NOT_X11`, `COMPONENT_NULL`, `SHELL_UNAVAILABLE`, `DISPLAY_OPEN_FAILED`, `TRANSLATE_FAILED`, `GET_GEOMETRY_FAILED` | Unavailable | `null`, following baseline behavior. |
| `ROOT_MISMATCH` | Unavailable | The baseline query result remains independently available when its own operations succeed. |
| `EXTENTS_UNAVAILABLE`, `EXTENTS_INVALID` | Unavailable | Baseline zero/lenient extents parsing supplies the existing result when outer dimensions remain plausible. |
| `TRANSFORM_UNAVAILABLE`, `TRANSFORM_UNSUPPORTED` | Unavailable | Existing scale-one fallback for missing or nonpositive axes remains in effect. |
| `FIELD_UNREPRESENTABLE`, `OUTER_SUM_OVERFLOW` | Unavailable | Existing legacy calculation and implausible-size check determine its result. |
| `AWT_ROOT_UNAVAILABLE` | Native result may remain available. The triple is incomplete. | Existing legacy rectangle remains independently available. |
| `NATIVE_OBSERVATION_CHANGED` | Both native reads may be individually available. The triple is unstable. | The last legacy result remains available for the existing state branch. |
| `LEGACY_OUTER_UNAVAILABLE`, `AWT_OUTER_MISMATCH` | No stable target qualifies. | The existing fallback or deferred path applies. |

### 3.3 `_NET_FRAME_EXTENTS` decoding

The strict property is accepted only when `XGetWindowProperty` reports `Success`, `actualType == XA_CARDINAL`, `actualFormat == 32`, exactly four items, `bytesAfter == 0`, and a nonnull data pointer with four complete native-long slots. Each 32-bit protocol item is interpreted as unsigned by extracting its low 32 bits from the native-long slot. Each value must be in `0..Integer.MAX_VALUE`.

These outcomes are unavailable for strict origin comparison.

| Reply condition | Strict result |
| --- | --- |
| Property missing, `actualType == None`, or query status failure | Unavailable |
| Actual type other than `CARDINAL` | Unavailable |
| Format other than 32, including 8 or 16 | Unavailable |
| Fewer than four items | Unavailable as short data |
| More than four property items or nonzero `bytesAfter` | Unavailable as trailing data |
| Null pointer with four reported items | Unavailable as truncated data |
| Decoder input shorter than four native-long slots | Unavailable as truncated data |
| Any unsigned extent above `Integer.MAX_VALUE` | Unavailable as out of range |
| Exactly four valid zero extents | Available undecorated case |

A property pointer returned by Xlib is freed exactly once whenever it is nonnull, including status, type, format, count, value, and decoder failures. An opened display is closed exactly once on all query outcomes. Tests assert those counts with the property decoder's resource-release callback. The strict decoder never reuses the legacy zero fallback.

### 3.4 Logical conversion and overflow

For every physical coordinate, client dimension, and individual decoration extent, use Java 11 X11 rounding

```text
logical(value, scale) = saturated ceil(value / scale - 0.5)
```

The x coordinate, client width, left extent, and right extent use `scaleX`. The y coordinate, client height, top extent, and bottom extent use `scaleY`. The formula matches OpenJDK 11 `Region.clipRound` and `X11GraphicsConfig.scaleDown`.

Strict availability requires finite transform components, finite positive `scaleX` and `scaleY`, and zero shear/rotation matrix components. The implementation computes each rounded value using wider numeric intermediates. It marks the strict result unavailable if any field requires saturation or falls outside the signed integer range. Saturated output is never accepted as strict geometry.

Compute derived values with `long` intermediates.

```text
outerX = clientXLogical - leftLogical
outerY = clientYLogical - topLogical
outerWidth = clientWidthLogical + leftLogical + rightLogical
outerHeight = clientHeightLogical + topLogical + bottomLogical
```

Reject an unrepresentable x/y, nonpositive derived outer width/height, a derived dimension above `Integer.MAX_VALUE`, arithmetic overflow, or an unrepresentable right/bottom endpoint. Construct `Point` and `Rectangle` only after these checks. The conversion comparison ends in Java logical coordinates. It uses no inverse physical-pixel round trip.

For the approved 2x control, native client origin `(229,235)`, client size `1200x774`, extents `(left=1,right=1,top=22,bottom=5)`, and scales `(2,2)` produce logical client origin `(114,117)` and logical outer bounds `(114,106,600,400)`. An AWT root origin `(114,117)` matches. An AWT root origin `(115,117)` is available and differs by exactly one logical pixel. The legacy combined-field calculation remains `(114,107,601,401)`, preserving its one-pixel differences inside the existing four-pixel tolerance.

### 3.5 AWT snapshot and one origin observation

One origin observation is one ordered triple executed on the EDT.

1. Read native observation `N1`.
2. Read one `AwtSnapshot` containing `frame.getBounds()` and `frame.getRootPane().getLocationOnScreen()`.
3. Read native observation `N2`.

The AWT snapshot copies the frame rectangle and root point in Java logical screen coordinates. A root-pane lookup exception or a root pane that is not showing yields an unavailable AWT origin. The callback still performs `N2` and consumes the observation budget. No exception escapes the listener.

One triple counts as one client-origin observation. It contains exactly two native origin reads and one AWT snapshot. Every triple consumes the episode budget, including unavailable, changing, final-pre-request, and post-refresh triples. Legacy outer-only reads are counted separately and do not count as client-origin observations.

An observation is internally stable only when both native reads are available and exactly equal in shell, root, client position, client size, extents validity and values, and transform components. Its derived native outer rectangle must exactly equal the AWT outer rectangle. The two native reads bracket the AWT read. AWT root origin may differ from the native logical client origin and remains the repair signal.

For restore stability, the existing normal outer-bounds comparison must also indicate no required reposition under the four-pixel tolerance. Strict origin qualification additionally requires exact equality between the derived strict outer rectangle and the current AWT outer rectangle. The current root origin must be available. Matching root origins converge after two temporally stable observations. A mismatch remains eligible for the one repair after the final check. An unavailable legacy outer result, unavailable strict origin, outer mismatch, or transient native size disagreement consumes the episode budget and keeps the sequence pending. A distinct client position observed after a candidate has been established retires the episode.

A target is temporally stable only after two internally stable observations with the same native target at least 200 ms apart. AWT outer bounds must exactly equal the derived native outer rectangle on both observations. Root-origin values do not have to match across observations. The current root value at the final check decides whether a repair is still needed. An unavailable observation consumes budget and leaves the episode pending. A transient size, extent, or transform change consumes budget and prevents qualification until stable observations recur. A distinct client position observed after a candidate has been established retires the episode.

Immediately before any repair, perform another full `N/A/N` triple. The active generation, actual normal state, shell, target, transform, and exact AWT outer rectangle must still match the eligible target. If the root origin has converged, close as converged with zero requests. If geometry is unavailable or differs, issue no request. A same-size position change retires the episode.

After a completed refresh pair, perform one full `N/A/N` triple immediately. Converged root origin closes the episode. A distinct position retires the target without a compensating request. A still-stale root keeps the episode pending for its remaining bounded observations. The episode never issues a second pair.

## 4. Notification history and actual-state fence

### 4.1 Independent provisional history

Maintain a notification-history record with `anchored` and `acceptedState`. At installation, copy the actual extended state into provisional diagnostic state and set `anchored=false`. The provisional value does not admit or reject an event. `lastKnownWindowState` remains separate for baseline normal-bounds bookkeeping.

`windowOpened`, component events, and legacy deferred callbacks do not anchor or reseed notification history. This preserves startup behavior when Freeplane applies saved state while the frame is hidden and a newly created or existing hidden X11 peer produces no maximize notification.

Process each `windowStateChanged` event in this order.

1. If `oldState == newState`, return with no geometry work and no history change.
2. If history is unanchored, set `acceptedState=oldState`, set `anchored=true`, and continue processing the edge.
3. If history is anchored and `oldState != acceptedState`, reject the event with no history, timer, geometry, request, or normal-bounds changes.
4. For an admitted edge, set `acceptedState=newState` exactly once, even if the actual frame state has moved beyond `newState`.
5. If the admitted edge enters maximized, iconified, or another non-normal state, retire any active origin generation before geometry work.
6. If `frame.getExtendedState() != newState`, stop processing. History remains advanced and the event causes zero geometry work.
7. For an admitted full restore on X11, start the origin episode and perform its immediate triple before the retained restore branch makes a bounds request. Reuse the `legacyOuterBounds` from the triple's `N2` result for that branch. When it is available, current native geometry owns target selection. The remembered rectangle supplies the existing fallback only when the current native result is unavailable. Other admitted current-state edges continue through the legacy state branch.
8. Run the retained state-triggered legacy geometry branch under its baseline state conditions. The origin episode starts only for the X11 full-maximized-to-exactly-normal edge with actual state `Frame.NORMAL`.

An edge is a full restore for the new origin path when `(oldState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH`, `(oldState & Frame.ICONIFIED) == 0`, `newState == Frame.NORMAL`, and the actual state is exactly `Frame.NORMAL`. Iconified and partially maximized cases use the legacy path. A full maximize edge followed by an admitted restore creates a fresh origin generation.

### 4.2 Required notification sequences

| Sequence | History and geometry result | Origin counts | State-triggered request and normal-bounds result |
| --- | --- | --- | --- |
| Listener installed while normal, saved maximize applied to a hidden frame before peer creation, frame shown, first event is `(MAXIMIZED_BOTH,NORMAL)` | First changing event anchors from its old state. | One immediate triple, two native reads, one AWT snapshot, and one pending origin timer. | Zero origin requests. With frame/native geometry equal in the fixture, zero legacy bounds requests. |
| Same sequence with an existing peer created while hidden before saved maximize is applied | Same first-restore behavior. | One immediate triple, two native reads, one AWT snapshot, and one pending origin timer. | Zero origin requests. With equal frame/native geometry, zero legacy bounds requests. |
| `windowOpened` observes actual normal before the queued first restore event | History remains unanchored; the queued restore remains admissible. | `windowOpened` contributes zero origin triples. The restore contributes one immediate triple. | The opened callback contributes zero origin requests. With equal geometry, the restore contributes zero bounds requests. |
| First notification has equal old and new states, followed by first changing restore | The unchanged event leaves history unanchored. The restore anchors from its old state. | Unchanged event zero. Restore one immediate triple. | Zero requests for the unchanged event. Restore has zero origin requests and zero legacy requests with equal geometry. |
| First changing notification is already superseded by actual state | Advance history once. A later compatible current edge is admitted. | Superseded edge zero. A later current full restore one immediate triple. | Superseded edge has zero requests and zero normal-bounds updates. |
| Queued `(NORMAL,MAXIMIZED_BOTH)` then `(MAXIMIZED_BOTH,NORMAL)` arrives after actual state is already normal | Advance both edges in queue order. The first has no geometry work. The restore starts one episode. | Maximize edge zero. Restore one immediate triple. | Maximize edge zero requests and updates. With equal geometry, restore has zero bounds requests. |
| Isolated duplicate `(MAXIMIZED_BOTH,NORMAL)` after history is anchored at normal | Reject without changing history. | Zero origin triples. | Zero bounds requests and zero normal-bounds updates. |
| Incompatible old state after anchoring | Reject without changing history. A later compatible maximize/restore pair remains admissible. | Rejected edge zero. Later restore one immediate triple. | Rejected edge zero requests and updates. |
| A genuine admitted maximize edge supersedes an active episode | Retire and stop the old generation. A later admitted restore gets a fresh generation. | Maximize edge zero new-origin triples. Restore one immediate triple. | Any maximized legacy reposition remains governed by the baseline helper. The retired generation performs zero further work. |

The two hidden-peer regressions exercise `windowStateChanged` directly with real `WindowEvent` objects and scripted geometry. The newly created-peer case applies saved state before peer creation. The existing-peer case creates the peer while hidden before applying saved state. Both assert zero maximize notification work, show the frame, deliver the first restore, and require one episode. They also cover `windowOpened` before delivery of the queued restore.

## 5. Origin episode, refresh, and movement

### 5.1 Episode states and ownership

An origin episode has these states.

| State | Meaning |
| --- | --- |
| `CLOSED` | No active origin sampling or refresh. Delayed component and timer events cannot start work. |
| `OBSERVING` | A current restore generation is collecting stable observations. No pair has been issued. |
| `REFRESH_ISSUED` | The one allowed pair was issued. The target and intermediate rectangle remain recorded while convergence is checked. |

A full restore starts a new generation, clears its candidate, sets observation count and timer count to zero, clears the refresh flag, enters `OBSERVING`, and performs one immediate observation. It schedules a one-shot callback after 200 ms only while the episode remains active and under its limits.

A generation token is an object identity captured by each callback. A callback first verifies that its captured token is the active token and that the episode is not closed. A stale callback returns before any frame read, native read, bounds request, or normal-bounds update. Closing clears the active token and stops the origin timer. Starting another episode creates a distinct token.

Close the episode permanently for the generation on convergence, observation exhaustion, iconification, a newly admitted maximize transition, an actual state leaving normal, or an observed distinct position. Component events do not create, restart, or extend it. The closed state persists through delayed self-generated events until a new admitted full restore.

### 5.2 Exact bounds pair

The repair executes only after two temporally stable target observations, a still-stale root origin, and a successful final-pre-request triple. Capture the current `FramePort` outer bounds immediately before the pair. That exact rectangle must equal the final strict native outer rectangle.

Let the captured rectangle be `(x,y,w,h)`. If `w < Integer.MAX_VALUE`, issue `setBounds(x,y,w+1,h)`. If `w == Integer.MAX_VALUE`, issue `setBounds(x,y,w-1,h)`. Then issue `setBounds(x,y,w,h)` with the exact original rectangle and call `validate()` once. Both requests preserve x, y, and height. The origin path never requests a different absolute position.

The pair is one origin refresh and consists of exactly two `setBounds` calls. The test records both rectangles and their order. The one-pixel intermediate rectangle is retained for the rest of the episode. It never becomes a candidate target. Delayed events reporting either intermediate width or the restored width cause zero origin observations after episode closure and cannot create another pair while the episode remains active.

If the current position changes while preparing the pair, issue zero pair requests. Immediately after the intermediate request returns, read `FramePort.bounds()` before the second request. If its x/y differs from the captured target, skip the second request and retire the generation. Do not issue any request back to the retired position. If the move occurs after the final check and remains unobserved until after the pair, record the interval as unordered. The post-pair observation retires a newly observed target without compensation. Acceptance fails if the operation leaves final placement displaced from the latest legitimate move.

### 5.3 Bounded observation and timer rules

The total number of origin `N/A/N` triples per explicit restore is at most eleven, including immediate, timer-driven, final-pre-request, and post-refresh triples. A triple consumes the budget before its first native read, including when one or more sources fail. At most ten deferred timer callbacks are scheduled, each for 200 ms. Every callback schedules at most one successor. The episode closes as exhausted after the eleventh triple, or when the remaining budget cannot accommodate the final-pre-request and post-refresh triples required to complete an otherwise eligible pair.

A pair is issued only when there is remaining observation capacity for the required final-pre-request and post-refresh triples. When the remaining budget cannot accommodate both checks, close exhausted without issuing a partial pair. This preserves the absolute observation cap and the requirement to recheck after a completed refresh.

Two matching qualification observations must be at least 200 ms apart according to the injected monotonic clock. A callback that fires early still consumes one triple. It cannot satisfy the second-tick interval. The next callback is scheduled for 200 ms later. An unavailable triple leaves the episode pending and consumes one unit. A permanent unavailable sequence reaches exactly eleven triples, performs no origin `setBounds` requests, and closes without a convergence claim.

The legacy deferred timer remains independent. Firing, stopping, or replacing it performs no origin observation. The origin timer performs no legacy outer repositioning. Existing component callbacks retain their baseline outer handling while the episode separately suppresses origin work for intermediate and final refresh geometry.

## 6. Test contract and exact expected counts

All new entry-point tests live in `FrameResynchronizerTest.java`. They run on the EDT. Existing baseline assertions remain in the test file. Counts below distinguish one origin triple from its primitive reads. Legacy outer-only queries and legacy reposition requests are recorded separately.

| Test setup and outcome | Origin triples | Native origin reads | AWT snapshots | Origin bounds requests | Origin pairs |
| --- | ---: | ---: | ---: | ---: | ---: |
| Non-X11, partial maximize, iconified state, rejected state edge, or state edge superseded by actual state | 0 | 0 | 0 | 0 | 0 |
| Matching logical client/root origins, with two stable ticks | 2 | 4 | 2 | 0 | 0 |
| One-pixel stale root, successful pair, post-pair convergence | 4 | 8 | 4 | 2 | 1 |
| Origin unavailable on the first triple, then two stable available ticks, pair, and convergence | 5 | 10 | 5 | 2 | 1 |
| Root becomes matched on the final-pre-request triple | 3 | 6 | 3 | 0 | 0 |
| Permanent origin unavailability | 11 | 22 | 11 | 0 | 0 |
| Eight unavailable triples followed by two stable stale-root qualification triples, eligibility at count ten | 10 | 20 | 10 | 0 | 0 |
| Seven unavailable triples followed by two stable stale-root qualification triples, eligibility at count nine, then successful final check, pair, and post-check | 11 | 22 | 11 | 2 | 1 |
| Distinct position observed in final-pre-request triple | 3 | 6 | 3 | 0 | 0 |
| Position move observed after first pair request and before second | 3 | 6 | 3 | 1 | 0 |
| Distinct position observed in post-pair triple | 4 | 8 | 4 | 2 | 1 |
| Stale timer callback after convergence, exhaustion, move, or supersession | No count increase | No count increase | No count increase | No count increase | No count increase |

An origin pair normally ends with exactly two requests in order, one `validate()`, and a post-pair triple. A movement observed between the requests yields one request, no second request, no validation, and a closed moved generation. A movement detected before the pair yields no requests. No path issues a second pair in one generation.

Use these focused test methods or behavior-equivalent methods with the same assertions.

| Test method | Required assertion |
| --- | --- |
| `originObservation_scaledTwoXControl_usesPerFieldJava11Rounding` | Exact logical point `(114,117)`, strict outer `(114,106,600,400)`, legacy outer `(114,107,601,401)`. |
| `originObservation_nonUniformScales_applyPerAxis` | X coordinates, client width, and horizontal extents use `scaleX`. Y coordinates, client height, and vertical extents use `scaleY`. |
| `originObservation_scaledTwoXControlOnePixelStaleRoot_remainsAvailable` | Strict geometry remains available and root mismatch is exactly one logical pixel. |
| `originObservation_positiveAndNegativeHalfPixelTies_matchOpenJdk11` | Positive and negative ties use `ceil(value/scale - 0.5)`. |
| `originObservation_sameLogicalRoundedPoint_matchesAcrossPhysicalRepresentations` | Physical values mapping to the same logical point compare equal for the root comparison. |
| `originObservation_invalidTransformAndUnrepresentableFields_areUnavailable` | Nonfinite matrix entries, nonpositive scales, shear, rotation, saturated field conversion, and endpoint overflow are unavailable. |
| `originObservation_extentCompositionOverflow_isUnavailable` | Extent addition and client-origin subtraction use wider intermediates and reject unrepresentable outer dimensions, coordinates, and endpoints. |
| `frameExtentsDecoder_zeroCardinalArray_isValid` | Four zero CARDINAL values are valid. |
| `frameExtentsDecoder_invalidPropertyClasses_areUnavailable` | Missing, query failure, wrong type, wrong format, short, extra, nonzero remainder, null pointer, truncated payload, and unsigned out-of-range values are rejected. |
| `frameExtentsDecoder_everyReturnedPointerAndDisplay_isReleasedExactlyOnce` | `XFree` and `XCloseDisplay` counts follow the ownership rules on success and every injected failure. |
| `originObservation_invalidExtents_keepsLegacyOuterResultIndependent` | Strict origin is unavailable while the legacy result retains the baseline fallback calculation. Missing/query-failed/wrong-format/short replies use zero extents. A wrong-type or trailing-data reply retains the baseline first-four-values behavior when its old status, format, pointer, and count checks pass. |
| `windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent` | Immediate triple has no request. With no component event after restore, the second matching tick, final check, exact pair, and post-check produce the four-triple counts and terminate on convergence. |
| `windowStateChanged_matchingOrigins_convergeWithoutBoundsRequests` | Exactly two triples and zero origin requests. |
| `windowStateChanged_iconifiedPartialAndNonX11_doNotStartOriginEpisode` | Each iconified, partially maximized, and non-X11 case records zero origin triples and requests. |
| `windowStateChanged_delayedAvailability_requiresTwoAvailableTicks` | The unavailable first triple consumes budget. Two later stable ticks are required before final check and pair. |
| `windowStateChanged_permanentUnavailability_exhaustsAtEleven` | Exactly eleven triples, twenty-two native reads, eleven AWT reads, zero requests, and no convergence claim. |
| `windowStateChanged_staleTargetEligibleAtTen_exhaustsWithoutRefresh` | Eight unavailable triples followed by two internally stable stale-root triples for the same native target, at least 200 ms apart, reach eligibility at count ten. Assert exactly ten triples, twenty native reads, ten AWT snapshots, zero origin requests, zero pairs, zero origin validation calls, exhausted closure without a convergence claim, and no pending origin callback. Manually invoke the stopped callback and deliver delayed component events. All origin counts and requests remain unchanged. |
| `windowStateChanged_staleTargetEligibleAtNine_completesWithinEleven` | Seven unavailable triples followed by two internally stable stale-root triples for the same native target, at least 200 ms apart, reach eligibility at count nine. The final-pre-request check is triple ten and remains stale. The exact two-request pair repairs the scripted root. The post-refresh check is triple eleven and observes convergence. Assert twenty-two native reads, eleven AWT snapshots, one pair, the exact final requested rectangle, one origin validation call, converged closure, and no pending origin callback. Manually invoke the stopped callback and deliver delayed component events. All origin counts and requests remain unchanged. |
| `windowStateChanged_transientSizeMismatch_defersAndConsumesBudget` | Size disagreement prevents eligibility and consumes the triple. Matching observations must recur. |
| `windowStateChanged_sameSizeMoveBetweenNativeSamples_retiresEpisode` | Native x/y change between `N1` and `N2` closes the episode without a pair. |
| `windowStateChanged_moveAtFinalCheck_retiresBeforeAnyRequest` | A move between qualification and final check causes zero pair requests and no request to the old target. |
| `windowStateChanged_moveBetweenPairRequests_skipsRetiredTargetRequest` | A move exposed by the frame boundary after request one prevents request two to the old rectangle. |
| `windowStateChanged_moveAfterPair_retiresWithoutCompensatingRequest` | A post-pair distinct native position closes the generation and produces no request to the old position. |
| `windowStateChanged_maximumWidth_usesOnePixelDecrease` | `Integer.MAX_VALUE` width uses a decrement then the exact original width. |
| `windowStateChanged_componentEventsDuringRefresh_doNotRestartOriginEpisode` | Intermediate and final width events do not create a target or second origin pair. |
| `windowStateChanged_delayedIntermediateAndFinalEventsAfterClosure_addNoOriginWork` | Deliver both widths after convergence and after exhaustion. Origin counts and requests remain unchanged. |
| `originTimer_staleCallbackAfterAnyClosure_returnsBeforeSampling` | Manually invoke cancelled callbacks after convergence, exhaustion, move, and supersession. All counters remain unchanged. |
| `originTimer_andLegacyTimer_haveIndependentOwnership` | Firing or cancelling either timer leaves the other lane and its callback intact. |
| `windowOpened_normalBeforeQueuedRestore_preservesProvisionalHistory` | `windowOpened` does not anchor history. The queued restore starts one episode. |
| `windowStateChanged_silentStartupMaximizeBeforePeerCreation_acceptsFirstRestore` | Installation occurs while normal, state changes silently before peer creation and showing, and the first restore starts one episode. |
| `windowStateChanged_silentStartupMaximizeWithExistingHiddenPeer_acceptsFirstRestore` | The same contract holds after peer creation while hidden. |
| `windowStateChanged_unchangedFirstNotification_doesNotAnchor` | An unchanged first edge causes zero work and does not prevent the later startup restore. |
| `windowStateChanged_supersededFirstEdge_advancesHistoryWithoutGeometryWork` | History advances, actual-state mismatch yields zero geometry work, and a later compatible edge is admitted. |
| `windowStateChanged_queuedMaximizeRestorePair_usesNotificationOrder` | Queued pair is accepted in order while actual state is already normal. The first edge performs zero work and the restore starts one episode. |
| `windowStateChanged_duplicateRestoreAfterAnchor_isRejected` | Zero origin observations, requests, and normal-bounds changes. |
| `windowStateChanged_incompatibleOldState_isRejectedWithoutReseeding` | History remains unchanged and a later compatible pair succeeds. |
| `windowStateChanged_staleRestoreBeforeComponentCallback_usesCurrentNativePosition` | AWT is at B, remembered normal bounds are A, and native geometry is B. Zero request to A and final position B. |
| `componentMoved_legacyOuterMismatch_retainsFourPixelAndCurrentNativeBehavior` | Existing helper and component behavior remain unchanged, including one current-native reposition when the established predicate applies. |
| `install_publicEntryPoint_registersProductionAdapters` | The ordinary `install(JFrame)` path constructs production adapters and registers listeners with the existing ordering. |

The two late-budget fixtures start through the real restore listener entry point and advance the manual origin scheduler. Each unavailable triple lacks strict origin availability and therefore establishes no candidate. The two later available qualification triples use identical current native outer bounds, a stale root origin, and exact AWT outer agreement. At count ten the implementation must test capacity for both remaining checks before starting the final-pre-request triple. At count nine both checks fit. These adjacent cases detect both an insufficient reservation that permits a twelfth triple and an overly restrictive reservation that suppresses a repair fitting exactly within eleven. Legacy processing in both fixtures uses matching current outer bounds, so it contributes zero bounds requests and cannot mask the origin assertions.

For state rejection tests, capture `normalBounds` before and after through reflection in the same-package test. This verifies zero updates without adding a production accessor. For request tests, record every `FramePort.setBounds` rectangle and the associated legacy or origin purpose in the scripted test adapter.

### 6.1 Falsification controls

Run all controls in disposable copies. The active integration worktree remains unchanged.

The pre-correction control starts from `25f7e70756c7d93b11ee9061a4134f61324be873`. Add only the same package-private `FramePort`, `NativeGeometrySource`, and `OneShotScheduler` scaffolding needed by the tests. Keep the baseline decision rules and geometry behavior intact.

The pre-correction principal test asserts that the first state entry creates exactly one immediate origin triple and that the stable stale-root sequence ends with exactly one pair. The baseline control compiles the same test and fails the first behavioral count because the baseline observes zero origin triples and issues zero origin requests. The failure is the expected assertion mismatch, not a compile error.

The principal test also runs against the candidate with the matching root fixture. That run expects two triples, four native reads, two AWT snapshots, zero origin requests, and convergence without a later component event.

Run two separate candidate mutations after the clean candidate test passes.

1. Origin-condition mutation. Force the one-pixel root/native mismatch to be treated as matched while leaving observation, state, timer, and refresh mechanics unchanged. `windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent` must fail its expected one-pair/two-request assertion.
2. Effective-refresh mutation. Preserve detection and episode state but suppress the intermediate and original `setBounds` operations. The same test must fail its exact request assertion and must fail to observe root convergence. The remaining timer work must still stop at the eleven-triple limit.

Restore each disposable copy after recording its killing assertion. Record the clean control, mutated source hash, exact command, first failing assertion, and restored clean result. The pre-correction run and the two candidate mutations are three distinct controls.

## 7. Test and acceptance traceability

| Approved requirement | Focused test evidence | UI or source evidence |
| --- | --- | --- |
| Same-shell combined outer/client observation | Native observation field assertions, root identity and bracketed native sample tests | Candidate trace records shell/root IDs and all native raw fields from each `N/A/N` triple. |
| Strict property decoding and cleanup | Every property reply class and release-count test | Native run records actual type, format, item count, bytes remaining, extents, and cleanup status. |
| Java 11 per-field scale conversion and overflow | 2x, positive/negative ties, odd decoration, unsupported transform, and arithmetic-boundary tests | Real scaled-X11 run records the actual transform and independently measured geometry. |
| Legacy query and four-pixel outer behavior | Original focused tests unchanged, plus invalid-extents legacy fallback and reposition controls | Compatibility record includes legacy outer rectangle and any legacy request. |
| Native/AWT/native stability and final checks | Exact triple counts, 200 ms separation, changing sample, unavailable sample, final and post-refresh checks | Trace timestamps all three reads and records the geometry and root values. |
| Provisional startup notification anchor | New-peer, existing-hidden-peer, opened-before-restore, unchanged-first, queued, duplicate, and stale-edge tests | Java 11 event trace records old/new event states and actual extended state. |
| Actual-state fences and normal-bounds protection | Superseded and rejected edges assert zero requests and unchanged reflected `normalBounds` | Trace distinguishes accepted history changes from geometry work. |
| Generations and independent timers | Stale callback after each close reason and timer-lane independence tests | Trace records generation token, lane, scheduled delay, callback, stop, and closure reason. |
| One effective refresh and intermediate suppression | Exact pair sequence, max-width exception, delayed intermediate/final event tests | Candidate record contains exactly the two request rectangles and final native bounds. |
| Movement ordering | Move-before, within-native-sample, final-check, between-request, and after-pair tests | UI record captures same-size move timing, latest observed target, any abandoned request, and final placement. |
| Preserved public entry and existing behavior | `install(JFrame)` production adapter test and all original focused assertions | Loaded class hashes identify the candidate built from the accepted source. |
| Correct menu row, submenu, and activation | Production UI interaction record | Baseline, candidate, and refresh-suppressed control as specified below. |
| Map preservation | The UI record checks initial and final map identity, saved state, and file bytes. | Initial/final map identity, `isSaved()` value, and byte-for-byte map file comparison. |

## 8. Native UI acceptance

### 8.1 Required baseline, candidate, and suppressed-refresh runs

Run three separate Freeplane processes on native Xorg/KWin with Java `11.0.32.1`, Metal, separate profiles, and separate copies of the same saved map.

The baseline run uses the exact baseline source from commit `25f7e70756c7d93b11ee9061a4134f61324be873`. First capture the established maximized hover on `Style for new nodes`. Restore the frame and hover the drawn `Node core` row. Record the wrong selected path and open submenu together with the stale root/native origin mismatch from that restore. The wrong-row observation and mismatch must be from the same interaction trace.

The candidate run uses the completed candidate class and the same runtime, desktop, look and feel, popup factory, display geometry, profile settings, map contents, pointer coordinates relative to the drawn rows, and post-restore timing. Require visible `Node core` selection and its corresponding submenu. Record the stale precondition, the actual request pair and target, subsequent client-root convergence, final native frame rectangle, delivered pointer events, selected path, and click activation.

The refresh-suppressed run uses a disposable candidate copy with only the effective width-pair operation suppressed. Its observation, event, state, and timer logic stays identical. Run it under a comparable observed stale-origin condition. It must retain the wrong selection that the enabled candidate corrects.

A run that never exhibits a stale precondition is a compatibility control. It cannot establish causality. If the baseline wrong-row interaction, the candidate intervention, or the discriminating suppressed-refresh condition cannot be observed, report causal acceptance as `UNVERIFIED`. A final frame displaced from the latest legitimate user move is `FAIL` and returns the issue to investigation.

### 8.2 Per-run record

Store the native Xorg/KWin records as `native-xorg-kwin-java11-baseline.json`, `native-xorg-kwin-java11-candidate.json`, and `native-xorg-kwin-java11-refresh-suppressed.json`. Store the live matching-origin run and injected-root conversion as `scaled-x11-control.json`. Store Wayland/XWayland results as `wayland-xwayland.json`, or record the unavailable runtime condition in `wayland-xwayland-status.json`. Adjacent raw logs and screenshots use the same run prefix. Each record includes:

- source commit, working-tree status, built class SHA-256, loaded class SHA-256, Freeplane version, Java vendor/version, JVM options, toolkit class, desktop session, display and XWayland process identity where applicable;
- active look and feel, shared `PopupFactory` class and object identity before and after restore, and popup heavyweight/lightweight classification;
- old/new window-state event values, event source and window identity, actual extended state, origin generation, observation and timer counts, every native/AWT/native timestamp, shell/root IDs, physical client position and size, border/depth, extents status and values, transform matrix, converted logical origin/outer rectangle, and AWT frame/root origins;
- every `setBounds` rectangle and order, `validate()` call, origin/legacy classification, pair completion, observed move, retired target, timer stop, and close reason;
- menu and submenu component screen rectangles, their host window identities, heavyweight native rectangles where present, menubar item anchor, selected-row anchor, pointer screen coordinates, delivered press/release source and target, and `MenuSelectionManager` selected path;
- screenshots that independently show the drawn row and submenu positions. For lightweight popups, use the showing Swing component rectangle and its owner native client rectangle as the screen reference. For heavyweight popups, record the popup's own native rectangle;
- map identity, initial/final `isSaved()` values, and initial/final map file SHA-256 values.

Record the baseline and candidate pointer positions at each row center and just inside both sides of an adjacent-row boundary. The candidate must select the row actually under the pointer at each probe.

### 8.3 Popup, activation, and map controls

Repeat the restore and hover checks with Metal and FlatLaf on Java 11. For each look and feel, record the shared popup factory class and identity before and after the interaction. The FlatLaf run retains its own factory. Record menu anchoring below its menubar item and submenu anchoring to its selected row before and after restore.

After restore, select a harmless dialog-opening command by mouse. Capture delivered press and release, selected command, opened dialog, and dismissal without applying changes. The map starts saved. Its identity and `isSaved()` remain unchanged, and serialized map bytes compare exactly before and after. Confirm restored frame bounds equal the pre-maximize reference and repeated menu activity does not create a refresh loop on the EDT.

### 8.4 Real scaled-X11 verification

On a real scaled X11 runtime, record the actual `GraphicsConfiguration` transform and live native/AWT geometry. Verify one live matching-origin frame produces zero origin requests. Run the deterministic 2x values `(229,235)`, `1200x774`, extents `(1,1,22,5)`, and root `(114,117)` through the production conversion code on that X11 runtime. Require the exact logical rectangle `(114,106,600,400)`. Repeat the conversion with root `(115,117)` and require an available one-pixel mismatch. This second case injects only the root value in the focused harness while retaining the measured runtime transform and native fixture. It does not claim a naturally stale root in the application.

The native application run and the injected stale-root conversion record remain distinct evidence. If no real scaled X11 display or usable scale transform is available, record scaled-runtime acceptance as `UNVERIFIED`.

### 8.5 Wayland and XWayland coverage

When a Wayland session is available, repeat the restore interaction and record the session type, `WAYLAND_DISPLAY`, X11 `DISPLAY`, toolkit class, and XWayland process/display identity. A `sun.awt.X11.XToolkit` run exercises the new synchronization path. A different toolkit exercises the retained legacy path. Record unavailable session/backend combinations as `UNVERIFIED`, with the missing runtime condition in the evidence record.

## 9. Source basis and implementation constraints

The local baseline contracts are in `FrameResynchronizer.java` and `FrameResynchronizerTest.java`. Startup ordering is in `ApplicationViewController.java` and `FreeplaneGUIStarter.java`. The design reviews establish that all 31 baseline focused tests passed on OpenJDK `21.0.13.0.3+1`; that is baseline evidence for the selected helper and does not verify the correction or target runtime.

The retained OpenJDK 11 sources under the PM run's `reports/design-review-1-evidence/jdk11/` include `Region.clipRound`, X11 graphics scaling, individually scaled decorations, hidden-peer state handling, queued state notifications, and the unchanged-bounds early return. The retained Xlib manuals establish the `XGetWindowProperty` CARDINAL/format/count behavior, native-long storage for format 32, `XFree` ownership, coordinate translation, and geometry query behavior. The retained source manifest identifies the exact upstream source hashes. The source snapshot is `jdk-11.0.29+7`. It supports the rounding, scaling, hidden-peer notification, and same-bounds findings cited above. The target vendor runtime `11.0.32.1` may differ, so runtime behavior is established by the specified acceptance run. Design review 2 records the resolved XGetGeometry manual alias and complete source citation checks. Its Python model replay and the 31 passing baseline tests establish limited evidence for notification admission and legacy helpers. They do not exercise the candidate correction or prove the KWin cause.

The current Gradle project targets Java 8 source and bytecode, uses JUnit 4.13.2 and JNA platform 5.19.1, and has no Gradle wrapper. Build and test commands use `gradle`, as required by this checkout's repository instructions.

## 10. Practical verification commands and limits

Run focused and full tests with the available JDK 21 installation after implementation.

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
gradle test
```

The normal-entry tests that instantiate AWT frames can also be run with the available virtual X server.

```sh
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

For the native UI runs, build the distribution with `gradle dist`, select the required Java `11.0.32.1` runtime in the launch environment, and launch `BIN/freeplane.sh` with a separate profile and map copy for each run. Capture class hashes from the built and loaded Freeplane bundle.

At drafting time, system OpenJDK `21.0.13.0.3+1`, OpenJDK 8, and OpenJDK 27 are installed. The repository-prescribed SDKMAN Java `21.0.8-zulu` path and Java `11.0.32.1` are absent. Gradle `9.8.2` is installed. `xvfb-run` and `Xvfb` are available. The environment has no active `DISPLAY`, `WAYLAND_DISPLAY`, or `XDG_SESSION_TYPE`; `kwin_x11` is unavailable. These facts limit this drafting run to source, digest, and command verification. They leave all real Java 11/KWin, scaled-X11, and Wayland/XWayland acceptance explicitly unverified until those runtimes can be observed.

## 11. Delivery gate

The implementation is complete only when the focused test file passes, the full project test suite passes, the disposable pre-correction assertion fails behaviorally, both independent candidate mutations are killed by their named assertions, and an independent implementation audit finds no load-bearing gap.

The native Java 11/KWin baseline, candidate, and suppressed-refresh control must meet the causal criteria in Section 8 before the root-origin cause is reported as verified. Metal and FlatLaf compatibility, popup placement and activation, map preservation, scaled-X11 verification, and every available Wayland/XWayland combination receive explicit `PASS`, `FAIL`, or `UNVERIFIED` dispositions. A compatibility run without the stale precondition receives no causal pass.
