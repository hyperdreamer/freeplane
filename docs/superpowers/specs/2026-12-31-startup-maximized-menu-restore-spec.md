# Startup-Maximized Restore Menu Technical Specification

## 1. Authority and scope

This specification belongs to PM run `pm-run-20261231-030734-6499ea94`. It defines implementation and verification contracts for the approved startup-maximized restore design. All implementation and acceptance requirements below describe future work. Drafting this document does not constitute execution of those checks.

| Authority | Pinned value |
| --- | --- |
| Approved design | `docs/superpowers/specs/2026-12-31-startup-maximized-menu-restore-design.md` |
| Design commit and inspected source revision | `e85c84ec30c4be5e5f13ce40b6bd23b862fcd993` |
| Design Git blob | `6cbb217136e8efe4e2dc9992dba545423b986bf2` |
| Design raw-byte SHA-256 | `ec5f483d3ba2325cfe65678cd42eabede799843ba95d79c85402443a59e2bfb7` |
| Integration worktree | `/data/home/henry-arch/.local/state/pi/project-manager/worktrees/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261231-030734-6499ea94/integration` |

The acceptance outcome is the first visible full restore after an effectively maximized launch. Native frame placement, visible popup placement, and the actual `Format → Node core` selected component path must agree under external X11 pointer input on Java 11 with Metal.

Production changes are confined to `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java` and `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java`. Extend focused coverage in the existing `FrameResynchronizerTest`, `FrameResynchronizerPopupFactoryTest`, and `FrameMenuBarInstallerTest`. Add the explicitly invoked runner `.github/scripts/accept-startup-maximized-menu-restore.py` and its JDK-only bridge `freeplane/src/test/java/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent.java`.

Preserve menu actions, popup-factory identity and selection, persisted property names and formats, ordinary no-seed restore behavior, normal startup, subsequent ordinary movement, partial maximization, iconification, secondary-screen selection, non-X11 behavior, and the existing two-request peer-resize mechanism. The runner remains outside default Gradle tests and CI registration. Build files, translations, production permissions, launchers, and OSGi exports need no changes.

### 1.1 Inspected implementation anchors

Paths in this table are relative to the worktree. Line ranges refer to the pinned revision.

| Source | Relevant responsibilities |
| --- | --- |
| `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java`, lines 84–111 and 333–370 | Stored logical bounds normalization, first resynchronizer install, orientation, saved-state normalization and application |
| `freeplane/src/main/java/org/freeplane/main/application/FrameMenuBarInstaller.java` | Package-private `void install(JFrame, JMenuBar)` and later no-argument resynchronizer installation |
| `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java`, lines 50–74 and 105–437 | Installation, injectable collaborators, property payload, native/AWT snapshots, episode and candidate data |
| The same file, lines 569–734 and 791–894 | Peer-size preflight, one live size-only resize, reflection, X11 locking and cleanup |
| The same file, lines 1170–1581 | Strict rounding, native capture, independent legacy conversion, property decoding and unavailable reasons |
| The same file, lines 1636–2229 | Observation budget, triple ordering, movement protection, target qualification, pair execution, timers and diagnostics |
| The same file, lines 2234–2513 | Notification history, lifecycle fencing, component/deferred callbacks and normal-bounds publication |
| `freeplane/src/main/java/org/freeplane/core/ui/components/UITools.java`, lines 285–344 | Graphics-configuration selection and `getValidFrameBounds` work-area clamp |
| `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java` | `PrincipalHarness`, `NativeGeometryFixture`, `PropertyFixture`, `PeerResizeFixture`, movement and lifecycle regressions |
| `freeplane/src/main/java/org/freeplane/main/application/FreeplaneGUIStarter.java`, lines 180–215 | System-property LAF precedence and `mainFreeplaneFrame` component name |
| `freeplane/src/main/java/org/freeplane/main/application/ApplicationResourceController.java`, lines 49–56 and constructor | Versioned `auto.properties` and system-locale selection |
| `freeplane/src/main/java/org/freeplane/core/util/Compat.java` | `CURRENT_VERSION_DIR == "/1.12.x"` and user directory resolution |
| `freeplane_framework/script/freeplane.sh` | Java-home precedence, XDG profile root, Java 11 desktop-module options and shell-word expansion of `JAVA_OPTS` |
| `freeplane_framework/src/main/java/org/freeplane/launcher/Launcher.java`, lines 300–332, and `freeplane_framework/script/freeplane.policy` | Installed SecurityManager, default policy selection and complete application grants |
| `bin.dist.gradle`, `build.gradle`, `freeplane/build.gradle`, `freeplane/format_translation.gradle`, and `freeplane/src/viewer/resources/version.properties` | Exact archive name, package dependencies, Java 8 compilation target and translation-check dependency |
| `.github/scripts/run-x11-gradle.py` | Existing private Xvfb/Openbox focused-test wrapper and desktop-module access flags |

## 2. Coordinate and numerical contracts

### 2.1 Separate coordinate representations

| Value | Representation and permitted use |
| --- | --- |
| Listener `startupRestoreBounds` | Defensive copy of AWT logical desktop outer bounds after stored bounds were applied and before extended-state application |
| Episode `startupRestoreBounds` | Separate defensive copy transferred at first admitted full restore, retained even if learned bounds win |
| Listener `normalBounds` | Existing learned `NativeSample.legacyOuter` representation, used by existing screen-selection and normal-frame consumers |
| Episode `expectedNormalBounds` | Defensive admission-time copy of learned `normalBounds` in legacy-native representation |
| `NativeSample.strictOuter` | Logical outer bounds obtained by converting client fields and strict extents separately |
| `AwtSnapshot.outer` | Current AWT logical desktop outer bounds |
| Repair `original` | Actual aligned strict/AWT outer bounds captured at final authorization |

The startup target never comes from `legacyOuterBounds()`. Neither `normalBounds` nor `expectedNormalBounds` stores the startup AWT copy. Every constructor, installation boundary, diagnostic copy, candidate, and request owns its mutable geometry values through defensive copies.

A copied-startup target requires exact equality with measured `strictOuter` for strict qualification. A learned target keeps the source-backed admission-state wait in section 7. After that wait has returned false, seeded learned-target candidate, repair, and confirmation guards compare current strict and AWT geometry with one another and with captured actual geometry. They introduce no equality against the historical learned legacy rectangle.

### 2.2 Strict native conversion

Retain `logicalField(long value, double scale)` with

```text
f(value, scale) = ceil(value / scale - 0.5)
```

The scale and result must be finite. The scale must be positive and the rounded result must fit an `int`. Half ties follow this formula, including negative values. A transform is supported when all six matrix values are finite, both axis scales are positive, and both shear terms are exactly zero. Preserve all six values in transform identity comparisons. Conversion retains the current division by the corresponding scale.

Convert native client x, y, width, and height independently. Convert left/right extents with the x scale and top/bottom extents with the y scale. Derive strict outer x/y by subtracting logical left/top and width/height by adding the converted extents to logical client dimensions. Use widened arithmetic to reject overflow of coordinates, positive dimensions, and right/bottom endpoints before creating a strict rectangle. Positive native and logical client dimensions are required.

Preserve legacy conversion exactly. Its extents are the four narrowed decoder ints. Its native outer width/height use the existing integer arithmetic and the existing less-than-100 native outer dimension rejection. It rounds the combined native outer coordinates and dimensions with `Math.round` using the existing positive-scale handling. Retaining this representation preserves existing consumers. Startup authorization adds validation around its use.

### 2.3 Constants and comparisons

| Quantity | Required value or predicate |
| --- | --- |
| Logical tolerance | `RESYNCHRONIZATION_TOLERANCE == 4`, inclusive per checked coordinate or dimension |
| Episode observation limit | `MAX_ORIGIN_OBSERVATIONS == 11` triples |
| Scheduled origin delay | `ORIGIN_OBSERVATION_DELAY_MILLIS == 200` |
| Existing origin-candidate minimum age | `ORIGIN_QUALIFICATION_NANOS == 200_000_000L` |
| Native startup-target qualification | Two consecutive matching eligible captures in distinct callbacks |
| Unrelated off-target classification | Baseline plus two later consecutive matching captures, at least 400 ms from baseline |
| Strict copied-target request reservation | At least six unspent triples after its authorizing capture |
| Seeded peer-pair reservation | At least three unspent triples after the final pre-request capture |
| Seeded converged-without-pair reservation | At least one unspent triple for scheduled confirmation |
| Legacy fallback request reservation | At least one unspent triple for scheduled confirmation |
| Trace bound | Existing `MAX_ORIGIN_TRACE_ENTRIES == 64` |
| Root-repair attempts | At most one existing pair per episode |
| Shared copied-target request | At most one attempt per startup-target-selected episode across strict and legacy handling |

For tolerance checks, widen before subtraction and absolute value. Four pixels passes and five pixels fails. Exact comparisons compare every stated field, including array contents and nullable presence.

Retain `isLikelyMaximizedGeometry`. A rectangle is likely maximized when at least one valid screen/work-area rectangle has all three properties

- Frame width is at least `0.9 * screen.width`.
- Frame height is at least `0.9 * screen.height`.
- Intersection area is at least `0.9 * screen.width * screen.height`.

Unavailable screen information retains the source result of false. Test target equality before this heuristic so a large normal startup target can qualify.

## 3. Installation and startup wiring

### 3.1 Public and injected entry points

Retain `public static void install(JFrame frame)`. Add `public static void install(JFrame frame, Rectangle startupRestoreBounds, boolean effectivelyInitialMaximized)`. Both public methods return `void` and consult the root-pane property keyed by `FrameResynchronizer.class` before creating collaborators or adding listeners. An existing installation is preserved unchanged. A later call cannot add a seed, replace a target, read native geometry, or add another listener.

Keep the package-private injectable installation using `GeometryAccess`, `DeferredActions`, and `TimeSource`. Provide the same startup inputs through a package-private overload for deterministic tests. The old injected signature delegates with no seed. The new injected signature returns the installed `FrameResynchronizer` as the existing test seam does. Each fresh installation registers exactly one window listener, one window-state listener, and one component listener and stores that same object in the root-pane property.

Seed construction requires the supplied target to be non-null, the supplied effective-maximized flag to be true, and `geometry.isX11Toolkit()` to be true. The live gate retains the exact `sun.awt.X11.XToolkit` class-name comparison. A false flag or null target creates a listener with a retired seed. Duplicate installation returns before checking eligibility or copying new inputs.

`FrameMenuBarInstaller.install(frame, menuBar)` remains a package-private `void` method. A non-null menu bar uses the existing no-argument install. No listener-returning API is introduced there.

### 3.2 Ordered startup operations

`ApplicationViewController.initFrame` resolves the saved state before the first installation. Preserve `Integer.parseInt` and its existing error behavior. Let `savedState` be that parsed value and compute

```text
effectiveState = (savedState & Frame.ICONIFIED) != 0 ? Frame.NORMAL : savedState
applySavedState = !macOsX || (effectiveState & Frame.MAXIMIZED_BOTH) == 0
effectivelyInitialMaximized = applySavedState
    && (effectiveState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
    && (effectiveState & Frame.ICONIFIED) == 0
```

The installation also applies its X11 gate. Preserve this exact operation order

1. Complete the existing icon, close-listener, close-operation, and focus-traversal setup.
2. Parse and normalize the stored state and determine whether the existing platform branch will apply it.
3. Call `frame.setBounds(getStoredFrameBounds(frame))`.
4. Immediately copy `new Rectangle(frame.getBounds())` as the startup target.
5. Call the new public installation overload with that copy and the effective eligibility flag.
6. Apply the existing component orientation.
7. Call `frame.setExtendedState(effectiveState)` only if `applySavedState` is true.
8. Retain the existing macOS full-screen listener registration.

The first install precedes later menu-bar installation. A saved iconified bit normalizes the entire state to normal, including a saved combination of iconification and both maximize bits. A macOS branch that skips a maximize state receives no active seed. A normal or partially maximized launch receives no active seed.

For a directly exercisable startup-order test, isolate normalization and steps 3–7 in a package-private static routine in `ApplicationViewController`, accepting the frame, already resolved stored rectangle, parsed saved state, platform boolean, and orientation. A suitable signature is `restoreFrameGeometry(JFrame, Rectangle, int, boolean, ComponentOrientation)`. The routine owns only startup geometry/state application. `initFrame` resolves resources and calls it. This is a local testability seam within the two permitted production files. It requires no controller instance, global-service mock, or new public API.

## 4. State and snapshot data

### 4.1 Listener and episode ownership

Represent startup-seed ownership with `UNUSED`, `IN_EPISODE`, and `RETIRED`. A normal installation starts retired. Only an eligible first installation starts unused.

| Owner | Required state and responsibility |
| --- | --- |
| Listener | Defensive `startupRestoreBounds`, seed state, and identity of the episode that consumed the seed |
| `OriginEpisode` | Existing generation, timer generation, counters, movement history, candidate, eligible peer target, request/abort/closure information |
| `OriginEpisode` | Separate seed copy and an admission-time selection flag for startup target versus learned target |
| `OriginEpisode` | Defensive admission-time `expectedNormalBounds` that never changes with later learned-bound updates |
| `OriginEpisode` | Immutable admission geometry for the original-maximized request test, kept separate from the actual `original` rectangle used by the pair |
| `OriginEpisode` | Strict target candidate and count, strict off-target baseline and count, legacy target candidate and count, and legacy off-target baseline and count |
| `OriginEpisode` | Qualified native tuple plus property evidence, independent AWT alignment state, and a shared copied-target-request-started flag |
| `OriginEpisode` | Seeded origin-pair identity, captured final actual geometry/context, pair-started/second-attempted state, and pending-confirmation state |
| `OriginEpisode` | Publication authorization and completion state sufficient to prevent every ordinary publication call site from bypassing the startup-selected barrier |

Use an explicit phase or equivalent mutually exclusive state for observation, native-target-qualified waiting, existing origin-candidate qualification, `STARTUP_PENDING_CONFIRMATION`, and closed. Legacy fallback has pending confirmation after its single request. The phase does not replenish the observation budget.

The source `originalGeometry` is initially an admission rectangle and is replaced by actual geometry when the existing pair starts. Keep an additional defensive admission snapshot so the startup request cannot accidentally test the pair's later rectangle as the original maximized geometry. The source learned-target wait retains its admission-state meaning before the pair starts.

### 4.2 Native and property snapshots

Extend `NativeSample` without replacing its existing fields. Every snapshot contains defensive copies of rectangles, points, dimensions, arrays, and the transform.

| Field | Type and contract |
| --- | --- |
| `shell`, `root` | Positive `long` identities when available |
| `clientX`, `clientY`, `clientWidth`, `clientHeight` | Native client fields from translated shell origin and geometry query |
| `extents` | Nullable `long[4]` from `decodeStrictExtents`, retaining strict raw CARDINAL values |
| `extentsValid` | True exactly when strict extent decoding succeeded |
| `legacyExtents` | Defensive `int[4]` equal to `decodeLegacyExtents(property)`, including zero-return paths |
| `legacyRawExtents` | Nullable defensive `long[4]` containing the first four native slots actually read by the legacy decoder before narrowing |
| `legacyPropertyMetadata` | Nullable immutable `LegacyPropertyMetadata` captured for every non-null payload |
| Legacy validation result | Immutable row-specific eligibility/read-path result captured from the same property read |
| `transform` | Complete copied graphics transform |
| `logicalClient`, `logicalClientSize`, `logicalExtents` | Strict independently converted client fields and `int[4]` extents when available |
| `strictOuter`, `legacyOuter` | Separate rectangle snapshots |
| `unavailableReason` | Captured strict-unavailability diagnosis |

`LegacyPropertyMetadata` is a final immutable value object. Its final fields are `int status`, `long actualType`, `int format`, `long itemCount`, `long bytesAfter`, `boolean pointerPresent`, `int nativeLongSize`, and `int payloadLength`. It contains no byte array, pointer, or other mutable reference. `payloadLength` is the copied byte-array length. Equality compares all eight fields. Null metadata means that no `PropertyPayload` was created. A failed response that created a payload has non-null metadata.

The row-specific validation result records whether fallback is eligible, the supported unavailable reason, and whether the legacy decoder read raw slots or returned four zeros at a proven check. Its equality cannot erase a raw-snapshot presence difference. A boolean derived solely from decoded ints is insufficient. Later authorization revalidates the stored metadata, raw slots, decoded ints, and read-path result.

Capture metadata and raw/read-path facts before the copied bytes leave scope, including early returns after a property response such as unavailable transform or unusable rectangle. Update `copyNativeSample`, `OriginTraceEntry`, and diagnostic copy paths to retain these facts. Native pointers remain local to the native query.

`AwtSnapshot` retains its defensive outer, root origin, and availability fields. Its current availability rule requires both the outer rectangle and root point. A snapshot may retain outer geometry while unavailable. Such a snapshot cannot advance an AWT-dependent candidate.

### 4.3 Exact candidate identities

The strict native geometry tuple `N` contains

```text
(shell, root, all six transform values,
 strictOuter, legacyOuter,
 clientX, clientY, clientWidth, clientHeight,
 extentsValid, rawLeft, rawRight, rawTop, rawBottom,
 logicalClientX, logicalClientY, logicalClientWidth, logicalClientHeight,
 logicalLeft, logicalRight, logicalTop, logicalBottom)
```

All required fields must exist and both samples in the capture must agree. Strict target-candidate geometry identity is `N` alone. AWT availability, outer rectangle, and root point are separate alignment state and cannot change this geometry key. Exact property-presence, metadata, legacy extent/raw snapshots, and validation evidence are additional mandatory continuity checks across native reads and qualifying captures. A change in that evidence resets qualification even when converted rectangles remain equal.

A strict off-target baseline holds `N`, the available equal AWT outer rectangle, and its exact root point. A changed dimension or context replaces the baseline. AWT unavailability or outer mismatch clears the off-target count.

A legacy tuple `L` holds positive shell/root IDs, supported copied transform, client x/y and positive width/height, `extentsValid == false`, strict extent snapshot presence/content, the four legacy ints, nullable four raw slots, metadata/payload presence, row-specific validation, unavailable reason, and the derived non-null `legacyOuter`. It uses no inferred strict fields. Both native reads and consecutive qualifying captures must preserve `L`. A legacy off-target key adds available AWT outer and root point.

For a seed-bearing `OriginCandidate`, extend the existing outer/peer-size/timestamp identity with the full strict context, exact property evidence, and the two points `nativeLogicalClientOrigin` and `awtRootOrigin`. Keep ordinary no-seed `sameTarget` behavior unchanged. Separate seeded equality predicates make each stage's permitted differences explicit.

### 4.4 Method responsibilities and branch boundaries

The following boundaries preserve the existing ordinary path while making the new decisions directly testable. New private helper names may follow the implementation's naming conventions. Their inputs, effects, ordering and equality contracts remain mandatory.

| Method or decision boundary | Responsibility |
| --- | --- |
| Startup geometry routine and `initFrame` | Resolve explicit inputs, normalize/apply saved state, capture the AWT seed and establish first-install ordering from section 3 |
| Public/injected `install` overloads | Existing-instance lookup first, defensive seed construction and one listener registration set |
| `readNativeGeometryWithCopier` | Capture native facts once, take metadata/raw/read-path snapshots before bytes leave scope, preserve cleanup and unavailable evidence |
| `strictUnavailabilityReason` | Recognize exact successful absence before wrong type, preserve the remaining strict reason precedence |
| Pure legacy validation helper | Accept reason, metadata/presence, raw slots and decoded ints, return the immutable row-specific validation result without native I/O |
| `sameNativeGeometry` and seeded comparison helpers | Preserve the source ordinary stability predicate. Seeded strict/legacy helpers add the complete tuple and property-evidence checks. The source `internallyStable` flag alone cannot authorize a seeded action |
| `beginOriginEpisode` | Close superseded work, copy admission geometry and learned destination, transfer an unused seed once, select its fixed target and run the initial counted observation |
| `observeOriginEpisode` | Check identity/lifecycle/state/budget, capture and count one triple, dispatch an unqualified startup selection to section 8 before retained-position handling, then apply the selected stage's guards |
| `isWaitingForRestoreGeometry` | Retain section 7's source learned/no-seed wait behavior. Startup-copy qualification has its own classifier |
| Seeded candidate comparison | Compare measured outer alignment, full context and origin pair. Retain ordinary `isCandidateTriple`/`sameTarget` behavior for no-seed episodes |
| `performFinalPreRequestObservation` | Count a fresh triple, enforce stage-specific movement/context/pair equality, select pending confirmation or a reserved pair |
| `refreshEligibleTarget`, `consumeReservedInterRequestTriple`, `restorePeerSize` | Retain the existing pair, apply seeded reservations and permitted inter-request differences, and fulfill the one size-only cleanup obligation |
| Scheduled confirmation decision | Recheck the appropriate strict or legacy confirmation contract, authorize one startup publication or continue/close within the same budget |
| `resynchronizeOnStableState`, full-restore notification and `rememberNormalBounds` | Keep source learned/ordinary effects and enforce the startup-selected publication/request barrier at every entry |
| `closeOriginEpisode` and lifecycle invalidation | Idempotent closure, timer/generation invalidation and irreversible retirement of the owning seed |
| `originDiagnostics`, `originTrace` and copy helpers | Return defensive, side-effect-free evidence including new native/property and startup state |

Snapshot comparison, classification, validation and publication-gate helpers consume captured inputs. They cannot secretly acquire another triple or introduce an uncounted native/AWT observation.

## 5. Seed lifetime and restore admission

### 5.1 Ownership transitions

| Current state | Event | Result |
| --- | --- | --- |
| `UNUSED` | Intended pre-show normal-to-full-maximized notification from saved-state application | Anchor notification history, retain unused seed, admit no restore episode |
| `UNUSED` | First current full restore passes all admission gates | Copy seed into that episode, select its destination, change to `IN_EPISODE` |
| `UNUSED` | Pre-show iconification, partial maximization, departure from intended full-maximized state, failed current full-restore admission, hide/disposal, or another lifecycle interruption | Retire permanently |
| `IN_EPISODE` | Any terminal result of its owning episode | Retire permanently |
| `RETIRED` | Any later install, notification, timer, barrier, ordinary maximize/restore, or lifecycle rearm | Remain retired |

The seed transfers once even when learned `normalBounds` wins destination selection. Retain the separate startup copy in that episode until it terminates. No callback may transfer or revive it after retirement.

The first maximized notification before show is initialization and creates no origin episode. Visibility checks apply to restore admission. The absence of a `windowOpened` notification by itself does not invalidate an otherwise visible, displayable first restore.

### 5.2 Notification and lifecycle gates

Preserve `acceptNotification` history semantics. Admission must be armed, old/new states must differ, and an already anchored history requires `oldState == lastAcceptedWindowState`. The first changing edge anchors from its old state. Accepted history advances before checking whether new state equals actual state, preserving queued-edge behavior. Duplicate and incompatible-old-state notifications perform no origin work and cannot mutate a current episode through a stale edge.

A seed-bearing full restore requires all of the following at the current accepted edge

- The toolkit is X11.
- The frame is displayable and visible.
- `(oldState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH`.
- `(oldState & Frame.ICONIFIED) == 0`.
- `newState == Frame.NORMAL`.
- `geometry.state() == Frame.NORMAL`.
- The seed is still unused and belongs to this listener's uninterrupted startup lifecycle.

A current departure before visibility or a current attempted full restore failing these lifecycle/state gates retires the unused seed. A stale notification rejected by history cannot consume a newer episode's state. Retain existing iconified and partial-transition handling for ordinary behavior.

Hiding or closing retires the seed and closes its active episode, invalidates notification history, cancels relevant deferred work, and increments the existing lifecycle generation. Re-showing uses the current barrier to rearm ordinary admission only when visible and displayable. A canceled timer or stale barrier must return before geometry/native reads, requests, publication, or rearming.

### 5.3 Admission-time destination selection

At admission, close an active older episode as `SUPERSEDED`, increment the origin generation, and take defensive copies of admission geometry and the learned value.

- If `normalBounds` is present, copy it into `expectedNormalBounds` and select the learned target.
- If it is absent and the seed transferred, select the separate episode startup target.
- If no seed transferred, execute the existing ordinary path.

Selection and `expectedNormalBounds` are fixed for the episode. Later source-backed updates of listener `normalBounds` cannot change either. The learned selection never issues a copied-startup request or uses startup-target legacy fallback.

## 6. Capture, scheduling, and budget accounting

Every observation is one `captureTriple()` in the existing order `native first → AWT → native second`. Retain the independent monotonic timestamp for each read. Failure of an earlier read cannot suppress the later reads. Capture failures produce unavailable snapshots with reasons through existing seams.

The admitted restore's synchronous triple is observation one. Each counted triple increments `episode.observations` once and consumes one of eleven slots. The two native reads within it establish internal stability and never increment a startup or off-target count twice. Final authorization, inter-request, immediate post-pair, and delayed-confirmation triples consume slots as well.

Startup target/off-target and legacy counts advance at most once per distinct observation callback. After a baseline, each next qualifying count requires a newly scheduled callback with a requested delay of exactly 200 ms. A callback may execute later because of EDT scheduling. Early manual clock execution cannot satisfy the 200 ms qualification interval. Synchronous final/pair verification triples cannot provide another startup-candidate tick.

Each scheduled callback retains the episode object, origin generation, notification lifecycle generation, and its own timer generation. All four identities and `active` are checked before reads. Replace a pending origin timer by canceling it and incrementing its token. Closing cancels the timer, invalidates its token and origin generation, records one closure reason, and retires an owned seed. Closing is idempotent.

Preserve the separate existing component/deferred timer ownership and ten-attempt limits. Component events cannot create extra origin observations, restart an origin budget, or authorize seeded repair. Reentrant events generated by requests are suppressed through `isResynchronizing` and cannot create another pair or seed transfer.

Reservation checks use `remaining = 11 - observations` after counting the current capture. No operation may borrow a future episode's budget or run a twelfth triple.

| Boundary | Required remaining triples | Behavior if insufficient |
| --- | ---: | --- |
| Strict copied-target request | 6 | Close before the request |
| Seeded pair after final pre-request capture | 3 | Close before preflight and either pair leg |
| Seeded final convergence without repair | 1 | Close before scheduling confirmation |
| Legacy fallback request | 1 | Close before requesting |

Each insufficient-reservation result is `OBSERVATION_BUDGET_EXHAUSTED`. Startup-selected episodes publish nothing. Learned-selected episodes retain source updates already made.

A minimum strict aligned stale-root sequence can consume target count one, target count two/origin-candidate one, later origin qualification, final pre-request, inter-request, immediate post-pair, and later confirmation as seven triples. Additional waits consume the same eleven slots. A strict copied-target request reserves the six future captures for aligned candidate creation, later candidate qualification, final authorization, inter-request, post-pair, and confirmation.

## 7. Learned-target and ordinary compatibility

For a seed-bearing learned selection, retain the existing movement/wait handling and existing learned-target bounds request, using a fresh copy of `expectedNormalBounds`. Its source-backed `isWaitingForRestoreGeometry` result is exact

| Observation | Wait result |
| --- | --- |
| AWT unavailable, AWT outer absent, or strict outer absent | `expectedNormalBounds != null` |
| Both measured rectangles present and admission geometry is already nonmaximized | False |
| Both measured rectangles present and admission geometry is likely maximized | Wait until both equal `expectedNormalBounds` |

The existing learned-target request remains conditional on stable native geometry, available AWT, strict outer equal to `expectedNormalBounds`, admission geometry likely maximized, AWT outer equal to that original geometry, and its existing one-request guard. It remains separate from the startup-copy guard and uses the learned legacy-native rectangle. No new learned-target request is introduced.

Once this wait returns false, set `restoredGeometryObserved` and apply seeded candidate/origin-pair checks from section 9. Current strict/AWT agreement can qualify while `legacyOuter` differs because independent rounding remains observable. Candidate, final, post-pair, and delayed-confirmation predicates add no equality of strict, AWT, or current legacy geometry with the historical learned rectangle.

Keep the full-restore notification's existing `resynchronizeNormalFrame` and `rememberNormalBounds` calls for learned selections. They may update `normalBounds` immediately when restored geometry was observed, recorded and actual state are normal, and current AWT width and height each differ from the legacy dimensions by at most four. Stable-state source publication retains the same gates. A later failure leaves these updates intact. The seed adds delayed repair confirmation to this branch without imposing a publication barrier.

All no-seed paths retain existing candidate equality, waits, requests, movement handling, publication, pair reservation and closure timing. In particular, the existing no-seed pair's two remaining-triple reservation and immediate post-pair closure remain unchanged. The new three-triple reservation and delayed confirmation belong to seed-bearing episodes.

## 8. Startup-target observation classifier

This classifier owns observations only when the startup copy was selected and native target qualification has not occurred. Run it before `hasComparableMovement`. Native movement from maximized through intermediate geometry with stale AWT is expected here. Do not retain those transition positions as a later movement veto.

### 8.1 Eligibility and ordering

Strict eligibility requires both samples to be internally stable and complete, positive shell/root IDs, positive native client dimensions, a supported transform, valid strict raw extents, complete logical client fields and extents, strict outer and legacy outer snapshots, and continuous exact property evidence. AWT alignment is independent.

Fallback has its separate legacy eligibility gate in section 10 and runs before generic strict-incomplete rejection. Lack of strict fields alone cannot prevent an otherwise permitted property fallback. Unsupported native failures cannot enter fallback.

Evaluate these rows in order. Scheduling always respects the eleven-triple budget.

| Order | Condition | Required action |
| --- | --- | --- |
| 1 | Stale callback identity | Return without reads or changes |
| 1 | Current frame hidden, undisplayable, or actual state outside normal | Close with lifecycle/state reason and retire seed |
| 2 | Budget exhausted before another capture | Close as `OBSERVATION_BUDGET_EXHAUSTED` |
| 3 | Valid internally stable property-fallback tuple within copied-target tolerance | Clear strict target/off-target candidates and evaluate legacy target qualification |
| 4 | Internal native instability, missing core fact, failed raw/zero validation, or unsupported failure | Clear all startup candidates, schedule 200 ms, authorize no repair |
| 5 | Complete valid fallback tuple outside target tolerance | Clear target candidates, apply only the legacy off-target rule, otherwise wait |
| 6 | Complete strict `N` has `strictOuter` equal to the startup target, and its target candidate is absent or has a different tuple/evidence | Clear off-target/legacy candidates, store strict target count one and schedule |
| 7 | Complete strict `N` has `strictOuter` equal to the startup target and exactly repeats the preceding target candidate and property evidence | Clear competing candidates, qualify native target after count two, clear transition movement history and process AWT alignment |
| 8 | Complete strict non-target is likely maximized | Clear startup candidates and wait |
| 9 | Strict non-target with unavailable AWT or unequal AWT outer | Clear startup candidates and wait |
| 10 | Strict non-target is nonmaximized, available AWT outer equals strict outer, and its full off-target key is absent or changed | Clear target/legacy candidates, store off-target baseline count one and schedule |
| 11 | Exact consecutive off-target key repeats | Increment once, close at count three as `DISTINCT_MOVEMENT`, otherwise schedule |
| 12 | Remaining transition observation | Clear candidate state it left or crossed, retain episode ownership and schedule |

A target observation clears the off-target baseline. A qualifying off-target class clears the target candidate. Native invalidity clears both and any legacy candidate. A non-target observation with unavailable/mismatching AWT cannot establish or preserve an off-target sequence. Entering a different eligible class begins a new count at one.

`T,O,T` ends with target count one and no native qualification. `O,T,O` ends with off-target count one and no movement closure. The first stable off-target capture plus two exact later captures closes at 400 ms with zero copied-target, origin-bounds, or peer-size requests.

A legacy off-target sequence uses the same three-capture timing with an exact `L` plus available AWT outer/root key. Its AWT outer must equal the legacy rectangle. A non-target legacy rectangle still satisfying the maximized predicate waits. No off-target legacy sequence issues a repair.

### 8.2 Qualified native target and AWT convergence

Retain the exact qualified tuple and property evidence, then clear transition-era positions. Track AWT separately as unavailable, original-maximized, other-stale, or target-outer-aligned. AWT availability, outer, or root changes preserve an unchanged native qualification.

On an ordinary subsequent observation before a copied-target request starts, a changed native tuple discards qualification and its request authorization. Process a stable current tuple as the first observation of its current class. An unstable/incomplete current tuple clears candidates. After the copied-target request has started, a definite native/context change closes the episode, preserves movement rejection where applicable, and permits no second copied request, root pair, or publication.

For an unchanged qualified tuple, movement and context checks precede AWT waiting or root repair. The only strict copied-target action requires all of these facts immediately before it starts

- Startup target was selected at admission.
- The current episode/lifecycle/timer identities are current and the frame is visible, displayable, and actually normal.
- Both native samples still equal the qualified context and property evidence.
- Admission geometry is likely maximized.
- Available AWT outer equals the exact admission-time original maximized rectangle.
- The shared copied-target request has never started.
- At least six triples remain.

Consume the shared guard before invoking `geometry.requestBounds(new Rectangle(startupRestoreBounds))`, then `geometry.validateFrame()`, through the existing reentrancy guard. Count and trace the attempt even if it throws. Either failure closes as `STARTUP_BOUNDS_REQUEST_FAILED` and publishes nothing.

Unavailable AWT or a stale non-original AWT rectangle waits with no copied-target request. Already target-aligned AWT skips that request and can enter origin qualification. After the request starts, AWT may become unavailable or pass through other stale bounds while the qualified native tuple stays exact. Continue bounded waiting and never reissue the copied target.

A stable actual strict/AWT outer match to the startup copy is required before origin-candidate qualification. Equality of two stale or maximized rectangles cannot satisfy it.

## 9. Seeded origin qualification and existing pair

These contracts apply to every episode that received the seed, including learned-target selections. Ordinary no-seed behavior retains its source predicates.

### 9.1 Candidate and final authorization

Candidate capture requires internally stable strict samples, an available AWT snapshot, exact strict/AWT outer agreement, both native logical client origins present and equal, and an AWT root origin present. Startup-selected capture also requires both measured outers equal the startup copy. Learned selection has already passed its section 7 wait and uses current measured alignment without a historical learned equality.

Store a candidate with actual strict outer, peer-size target, full native/property context, the exact native/AWT origin pair, and monotonic timestamp. A changed pair or other candidate identity creates a fresh count-one candidate. A missing/changing native point clears candidate eligibility. Qualification requires the next exact stable observation at least 200 ms later.

Final pre-request authorization consumes a fresh triple. Require the same candidate, peer-size target, full context, measured alignment, and exact origin pair. An origin-pair change resets candidate qualification and schedules another 200 ms observation before any first request. An unrelated comparable movement reaches `DISTINCT_MOVEMENT` under the stage's movement protection. A geometry/context change cannot reuse the earlier authorization.

If origins already match, reserve one later triple, retain actual aligned geometry and native context, and enter `STARTUP_PENDING_CONFIRMATION`. No pair is needed. Closure and startup-selected publication wait for section 11 confirmation.

If the exact qualified pair is mismatched, it may authorize the existing pair. The mismatch must still exist immediately before `requestOriginBounds(intermediate)`. The mismatch requirement ends when that first leg starts. It is not a prerequisite for the second size-only leg.

### 9.2 Pair construction and preflight

After counting final authorization, require at least three remaining triples before seeded preflight. Capture `original` as a fresh copy of actual aligned strict/AWT outer bounds. The selected learned target remains independently stored in `expectedNormalBounds`.

Use the existing intermediate rectangle with unchanged x/y/height and width `original.width + 1`, or `original.width - 1` when original width is `Integer.MAX_VALUE`. Preserve one pair attempt. Do not substitute the startup or learned target for this captured actual `original`.

Preflight uses `PeerSizeTarget` with actual logical outer size, native client dimensions, shell, strict raw extents, and transform. It performs no resize. It must return ready with the exact shell and native dimensions. Null/malformed readiness or changed context closes before either pair leg using the existing `PEER_PREFLIGHT_*` reason. A thrown preflight closes as `PEER_PREFLIGHT_REFLECTION_UNAVAILABLE`.

Preserve the current live-peer safety behavior

- Resolve reflective methods and acquire/release the existing AWT lock.
- Require a displayable, non-disposed live peer, positive shell, nonzero display, strict extents and supported transform.
- Validate logical-to-native sizes and their strict round trip.
- Prepare one target and consume it in `resizePeer`.
- Execute one native `XResizeWindow`, `XSync`, and cached component-size update against the current live peer.
- If current size context fails after a pair started, retain the existing single cleanup attempt using prepared raw dimensions and report failure.

### 9.3 Inter-request observation

After the first origin-bounds leg, consume the reserved inter-request triple. It is the only stage allowing an intermediate width. Apply movement protection, active/lifecycle/normal/visible/displayable checks, then exact context checks with the following exceptions only

| Field | Permitted value |
| --- | --- |
| Strict native outer width | Original width or intermediate width |
| AWT outer width | Independently original width or intermediate width |
| Native client width and logical client width | Values whose strict conversion exactly produces that sample's permitted strict-width state under unchanged extents and transform |
| `legacyOuter.width` | Exactly the source legacy conversion from that same sample's native client width, unchanged legacy raw/decoded extents and transform |
| `awt.rootOrigin` | Exactly the qualified stale AWT point or the unchanged native logical client origin |

The native sample's strict original/intermediate label and derived legacy width belong to the same sample. Legacy, strict, and AWT width numbers can differ because their rounding differs. An arbitrary choice from two legacy width values fails. Recompute/check both native samples and their internally stable context. Native and AWT widths are accepted independently as the existing `consumeReservedInterRequestTriple` permits.

Everything else remains exact, including shell/root, all transform values, strict extent validity/raw values, legacy extent/raw snapshots, metadata and presence, native client x/y and height, logical client x/y and height, strict/AWT x/y and height, and legacy x/y/height. Both native origins remain the qualified origin. Missing AWT root or a third mismatched point fails as `INTER_REQUEST_CONTEXT_CHANGED` unless a stronger lifecycle or movement reason applies.

A first leg that already aligns AWT root with the native origin permits the second leg. Inter-request acceptance cannot qualify another target or authorize a copied-target request.

### 9.4 Owed size-only cleanup and post-pair behavior

Once the first bounds leg starts, every return, rejection, exception, state change, or disposal still owes the original-width size-only cleanup against the current live peer unless the second leg was already attempted. Track `secondAttempted` before invoking that leg. Never issue a second full bounds request to the old position. Cleanup must preserve current x/y and cannot recreate a disposed peer.

The pair order remains preflight, first bounds leg, inter-request triple, one original-size peer request, validation, and post-pair triple if the second request was effective and the episode remains eligible. Failure of the first bounds call still enters the size-only cleanup path. A failure in resize or validation cannot leave `isResynchronizing` set or permit another pair.

Retain the source failure families `PAIR_FAILED`, `PAIR_ABORTED`, `PEER_DISPOSED`, `PEER_RESIZE_FAILED`, `INTER_REQUEST_CONTEXT_CHANGED`, and `DISTINCT_MOVEMENT`. Trace attempted and effective requests separately. A failed effective resize has no passing post-pair observation.

Post-pair verification restores exact actual `original` strict and AWT geometry and the full qualified native/property context, including original native client width and original converted legacy width. Require the unchanged native logical origin and an AWT root exactly equal to it. The old stale AWT root is intentionally excluded from exact-context equality here. Learned selections retain their separate target identity without comparing actual geometry to the historical learned rectangle.

A passing post-pair check enters pending confirmation and schedules one triple exactly 200 ms later. It cannot itself publish startup-selected bounds or close seeded success. A definite changed context or movement rejects the episode. No new pair is started to recover a failed pair or confirmation.

## 10. Native property decoding and legacy fallback

### 10.1 Property capture and strict reason selection

Retain the single shell/root/native capture for a sample. Native origin comes from `XTranslateCoordinates(shell, root, 0, 0)`, dimensions from `XGetGeometry`, and extents from `_NET_FRAME_EXTENTS`. Verify that the geometry query returned the same root. Never derive a native origin by adding AWT insets to a legacy outer rectangle.

Keep bounded property copying from the original pointer. `PropertyPayload.bytes` owns a defensive byte-array copy. Interpret native slots with `ByteOrder.nativeOrder()` and the captured native-long slot size. Free the original property pointer exactly once whenever one was returned, including query/copy/validation failures. Close every opened display in `finally`. No candidate or diagnostic retains a native pointer.

`decodeStrictExtents` continues to require status zero, CARDINAL type, format 32, exactly four items, no remaining bytes, present pointer, native slot size 4 or 8, enough copied bytes, and four representable unsigned protocol values. For every slot, mask with `0xffffffffL` and reject values above `Integer.MAX_VALUE`.

Recognize the exact successful-absence tuple before generic wrong-type classification

```text
payload present
status == 0
actualType == 0
format == 0
itemCount == 0
bytesAfter == 0
pointerPresent == false
```

Only that response yields the eligible `PROPERTY_UNAVAILABLE` absence row. A null payload never satisfies it. Atom lookup failure occurs before `XGetWindowProperty`, has null payload/metadata, and retains `FRAME_EXTENTS_ATOM_UNAVAILABLE`. A different null-payload failure remains query/capture failure and is ineligible.

After successful-absence recognition, retain strict structural reason precedence for status, type, format, count, remaining bytes, pointer, slot size, length, and raw range. Row-specific fallback validation checks every prerequisite even when the earlier strict reason stopped at type or format. A returned reason is diagnostic evidence and cannot alone authorize fallback.

### 10.2 Legacy decoding facts

Preserve `decodeLegacyExtents` semantics. It returns four zeros for null payload, nonzero status, format other than 32, absent pointer, fewer than four items, invalid native-long size, or insufficient bytes. Otherwise it reads four slots and casts each to `int`, preserving the existing behavior for wrong type and extra items.

When the decoder reads four slots, capture those exact four slots as `legacyRawExtents` from the same copied bytes before narrowing. This includes decodable four-zero input. A null raw snapshot is valid only when a proven early return prevented reading four slots. The strict raw extents, legacy raw slots, and decoded legacy ints remain separate.

For every present raw snapshot and index `i`, validate

```text
cardinal = legacyRawExtents[i] & 0xffffffffL
cardinal <= Integer.MAX_VALUE
(long) legacyExtents[i] == cardinal
```

The comparison widens the decoded int and never narrows the masked raw value. A negative wrapped int fails. Decoded zeros cannot conceal readable high values or missing raw evidence.

### 10.3 Exhaustive fallback reason table

Fallback is confined to a startup-target-selected episode with unavailable strict geometry. Every row requires usable and matching shell/root, display/translation/geometry-query evidence, positive matching client dimensions, matching client x/y, supported exact transform, `extentsValid == false`, non-null derived legacy outer, exact decoded/raw snapshots and exact metadata/read-path continuity. Every payload-bearing row requires `status == 0`. Except exact successful absence, it also requires exactly four items.

| Allowed strict reason | Additional required evidence |
| --- | --- |
| `FRAME_EXTENTS_ATOM_UNAVAILABLE` | Atom lookup failed before query, payload and metadata absent, legacy decoder returned four zeros, raw snapshot null |
| `PROPERTY_UNAVAILABLE` | Exact successful-absence payload above, metadata present, four-zero decoder result, raw snapshot null |
| `PROPERTY_TYPE_NOT_CARDINAL` | Actual type is nonzero and differs from CARDINAL, format 32, exactly four items, pointer present, slot size 4 or 8, four complete slots, raw snapshot present and all raw/int checks pass |
| `PROPERTY_BYTES_REMAIN` | Exactly four complete readable slots, present raw snapshot, all legacy read prerequisites and raw/int checks pass |
| `PROPERTY_EXTENTS_UNAVAILABLE` | All legacy read prerequisites, exactly four complete slots, present raw snapshot, and raw/int checks pass |
| `PROPERTY_FORMAT_UNSUPPORTED` | CARDINAL type, format other than 32, exactly four items, decoder proved a four-zero return at its format check, raw snapshot null |
| `PROPERTY_POINTER_UNAVAILABLE` | CARDINAL, format 32, four items, zero remaining bytes, no pointer, decoder four-zero return at pointer check, raw snapshot null |
| `PROPERTY_NATIVE_LONG_SIZE_INVALID` | CARDINAL, format 32, four items, zero remaining bytes, pointer present, slot size neither 4 nor 8, decoder four-zero return at size check, raw snapshot null |
| `PROPERTY_PAYLOAD_TRUNCATED` | CARDINAL, format 32, four items, zero remaining bytes, pointer present, slot size 4 or 8, copied length shorter than four slots, decoder four-zero return at length check, raw snapshot null |

A zero-return row claims only the existing decoder result. It supplies no knowledge of actual decoration extents. Metadata must prove the actual return path. An inconsistent snapshot/result or readable payload with a null raw snapshot fails.

`PROPERTY_EXTENT_OUT_OF_RANGE` and `PROPERTY_ITEM_COUNT_INVALID` are ineligible. Fewer or extra items remain ineligible under an earlier wrong-type or format diagnosis. Also reject `PROPERTY_QUERY_FAILED`, `PROPERTY_COPY_FAILED`, `GEOMETRY_ROOT_MISMATCH`, missing/failed shell, root, display, translation or geometry query, unsupported/unavailable transform, invalid client data, and every unlisted failure. A nearby or target-shaped rectangle cannot override a failed fact.

### 10.4 Legacy qualification and single request

Within target tolerance means absolute differences of x, y, width, and height from the copied startup target are each at most four logical pixels. Available AWT may still be stale and does not establish the native destination.

The first complete stable target-matching `L` stores count one. Only the same complete tuple in a later callback scheduled 200 ms later confirms it. Changing reason, metadata, presence, raw slot, decoded extent, native context, or target match clears/replaces the candidate. The row-specific checks apply on both native reads and each callback.

On the second qualifying callback, set target-qualified and restored-geometry flags. Before requesting, require at least one later triple, an unused shared copied-target guard, current episode/lifecycle, visible/displayable normal frame, and the same complete tuple with all row checks and target tolerance. The current second capture supplies final fallback authorization. It creates no additional uncounted native read or extra qualification tick.

Consume the shared guard before `geometry.requestBounds(new Rectangle(startupRestoreBounds))` and `geometry.validateFrame()` under the reentrancy guard. Either exception closes as `STARTUP_BOUNDS_REQUEST_FAILED`. This is exactly one target-validated request. Strict geometry is unavailable, so neither origin-bounds nor peer-size repair is permitted. A guard consumed earlier by strict handling cannot authorize legacy repair.

Immediately enter legacy pending confirmation and schedule 200 ms. Request issuance cannot call `rememberNormalBounds`. Outside-target, unstable, incomplete, and unsupported observations authorize no request and remain bounded. Their only off-target closure path is section 8's stable three-capture movement rule.

## 11. Confirmation and publication

### 11.1 Central publication protection

Apply a startup-selected publication guard to every `rememberNormalBounds` call path, including the full-restore notification, candidate processing, component stable-state work, and legacy deferred work. Only the single authorized confirmation callback may publish for this episode. The synchronous notification tail must still honor this barrier if initial observation already closed the episode. Canceled or retired callbacks cannot release it or publish from their old observations.

While the startup-selected episode owns restore recovery, ordinary normal-frame correction callbacks must also respect its target/request authorization. They cannot use transitional or rejected legacy geometry to bypass the classifier, issue another copied-target request, or move to an unrelated rectangle. Keep existing timer ownership and ordinary/learned source behavior outside this selected startup recovery.

The source normal-state and size gates remain mandatory for publication. Both recorded state and actual state must satisfy the existing normal predicate, the legacy rectangle must exist, restored geometry must be observed, and current AWT width and height must each be within four of its legacy dimensions. The published value is a fresh legacy rectangle copy. A successful startup-selected episode publishes exactly once.

Learned-target selections retain the existing source calls and immediate publication. Their confirmation imposes no freeze or rollback. A subsequent ordinary episode has no seed and follows the original source rules.

### 11.2 Strict delayed confirmation

Both final convergence without repair and passing post-pair verification enter `STARTUP_PENDING_CONFIRMATION` and schedule exactly 200 ms. The immediate post-pair triple has verification responsibility only.

The later confirmation requires

- Current episode/lifecycle/timer identities and an actually normal, visible, displayable frame.
- Two internally stable strict samples and exact captured native/property context.
- Available AWT outer exactly equal to strict outer and the captured actual `original` rectangle.
- For startup selection, both measured outers exactly equal the copied startup target.
- Unchanged native logical client origin and AWT root exactly equal to it.
- No distinct movement and no context change.
- Non-null legacy outer and all existing publication size/state gates when startup publication is attempted.

Ignore the candidate's old mismatched AWT root when checking post-repair convergence. Every native field, original converted legacy width, and property evidence remains exact. A learned selection verifies captured actual geometry while retaining its independent historical target.

On the first passing callback for a startup selection, call `rememberNormalBounds(new Rectangle(legacyOuter))` through the single authorized path, mark publication complete, then close as `ORIGIN_CONVERGED` and retire the seed. For learned selection, close successful repair confirmation without changing its source-backed publication policy.

A transient unavailable or internally unstable confirmation produces no publication. Clear that confirmation attempt and schedule another 200 ms callback within the same budget, retaining the captured geometry that a successful confirmation must prove. An AWT alignment/root gate that has not converged also publishes nothing. It cannot start another pair or request. A definite change to captured native/property context or unrelated movement closes under its rejection rule. Exhaustion closes as `OBSERVATION_BUDGET_EXHAUSTED`. Every terminal startup-selected failure leaves its previously absent `normalBounds` absent.

### 11.3 Legacy delayed confirmation

At least 200 ms after the fallback request, require two internally stable complete native legacy samples. Preserve the authorized shell/root identities and transform, supported reason, and exact payload-presence, metadata, raw-snapshot and decoded-extent evidence from fallback authorization. Reapply the raw-range/equality or proven-zero-return validation at every callback. Both native reads must agree on every current legacy core fact. The confirmation's current client fields and derived rectangle are checked through the target, size and origin gates below.

Also require actual and recorded normal state, current visible/displayable lifecycle, available AWT, legacy outer within four of the copied target on x/y/width/height, AWT width/height within four of legacy dimensions, and AWT root within four per axis of the sample's `legacyClientOrigin()`. Retain that method's source rounding of translated native client coordinates. No native root or extents are fabricated.

On the first passing callback, publish a defensive legacy outer copy through the authorized publication path and close as `ORIGIN_CONVERGED`. A failed confirmation gate publishes nothing and schedules another 200 ms callback within budget, subject to lifecycle and movement closure. It cannot replace the request's property evidence or issue a second request.

### 11.4 Terminal outcomes and concurrency

All listener state transitions and Swing operations execute on the EDT. Deferred origin timers and barriers return there. Native geometry capture remains synchronous within those bounded state-machine steps. No worker thread writes episode state or makes a publication decision.

| Condition | Outcome and required effects |
| --- | --- |
| Stale episode, lifecycle, or timer token | No reads, requests, publication, or seed reuse |
| Hidden/closed/disposed frame | Existing lifecycle closure and epoch invalidation, seed retired |
| Actual non-normal state or iconification | `STATE_NOT_NORMAL` or existing `ICONIFIED` reason, seed retired |
| Supersession | Old episode closes as `SUPERSEDED`, seed cannot transfer again |
| Exhaustion or failed reservation | `OBSERVATION_BUDGET_EXHAUSTED`, no new request sequence |
| Copied-target request/validation exception | `STARTUP_BOUNDS_REQUEST_FAILED`, no publication or retry |
| Comparable unrelated movement at protected stage | `DISTINCT_MOVEMENT`, no new recovery sequence |
| Definite qualified native/context change after strict copied-target request | Terminal context rejection with captured changed fields, no root repair or publication |
| Preflight failure | Existing `PEER_PREFLIGHT_*` closure before pair |
| Pair/inter-request/resize failure | Existing reason family, owed size-only cleanup retained |
| Post-pair context or convergence rejection | Existing post-pair failure behavior, no second pair or startup publication |
| Passing seeded immediate convergence or post-pair check | Pending confirmation, active timer, seed remains in episode |
| Passing scheduled confirmation | Authorized publication for startup selection, `ORIGIN_CONVERGED`, timer canceled, seed retired |

New diagnostic names for a context rejection may refine the existing reason family. The decision, changed field, stage, and request/publication counts must be observable in the existing bounded diagnostics/trace. Keep `OriginDiagnostics` and `originTrace()` reads side-effect free. Extend package-private snapshots with copied seed/selection/phase/candidate/publication state as needed for direct assertions. Diagnostics cannot perform geometry queries or expose mutable internal state.

## 12. Focused deterministic tests

Use JUnit 4 and AssertJ with the existing injected `PrincipalHarness`, clock and deferred queue. Run Swing fixtures on the EDT. Advance callbacks explicitly and finish queued work before restoring shared state. Tests must exercise production capture/decision paths and observe collaborator effects. Private-field reflection, partially initialized controllers, global resource mocks, sleeps, retry loops, OS focus, test order, and fresh-JVM assumptions are excluded from these fixtures.

Keep the source native rounding fixtures. Extend fixture factories so all new extent/raw/metadata/read-path facts are supplied explicitly and copied. Avoid constructors that synthesize trustworthy property facts from decoded ints. Native decoding tests use `NativeGeometryFixture`, `PropertyFixture`, and `PropertyCopier` to exercise actual capture and cleanup. Stage tests may consume those captured immutable samples through the injected geometry seam.

Tests assert exact request kinds, rectangles/sizes, observation count, remaining budget, timer delay/pending state, closure, seed ownership, target selection, remembered value, and publication count. A rejection after the first leg must assert the owed size-only request. Replaying canceled callbacks must leave all recorded effects unchanged.

### 12.1 Installation, startup, and lifetime inventory

| Fixture decision | Required observations |
| --- | --- |
| Ordered startup application | Recording `JFrame` receives stored bounds, copy/install, orientation, then effective state. Listener exists during state application. Inputs come from the package-private startup routine |
| Caller mutation | Mutating stored/input rectangles after installation cannot change listener or episode targets |
| Duplicate install | Public overload, no-argument install, and later `FrameMenuBarInstaller` retain root-property identity and original target/seed. Listener counts remain one per category and no native read occurs |
| Menu installer contract | Null menu does nothing. Non-null menu preserves its `void` API and installs before assignment |
| Initial-state matrix | Full maximize, partial states, normal, iconified combinations, non-X11, and simulated macOS skip branch produce the required eligibility |
| Pre-show initialization | Normal-to-full-maximized notification preserves `UNUSED` without an episode. First visible restore works with and without `windowOpened` |
| Seed retirement | Pre-show partial/iconified/departure, failed current restore admission, hide/close/disposal, and later terminal outcomes retire the seed |
| No reuse | Normal launch followed by movement/maximize/restore receives no seed. A consumed first-startup seed cannot return on later ordinary restores, supersession, barriers, or canceled timers |
| Secondary screen | Copied target retains its logical desktop x/y, including non-primary origins |

### 12.2 Required scale-2 learned-target fixture

Base this regression on `readNativeGeometry_convertsStrictGeometryWithJavaRounding` at pinned test lines 4097–4132. Use raw client origin `(229,235)`, height `774`, extents `(1,1,22,5)`, and transform `(2,0,0,2,0,0)`. Parameterize native client width as `1200` and `1201`.

| Value | Width 1200 | Width 1201 |
| --- | --- | --- |
| Strict outer and aligned AWT outer | `(114,106,600,400)` | `(114,106,600,400)` |
| Current legacy outer | `(114,107,601,401)` | `(114,107,602,401)` |
| Admission learned value and fixed `expectedNormalBounds` | `(114,107,601,401)` | `(114,107,601,401)` |
| Immediate remembered value for already-normal admission | `(114,107,601,401)` | `(114,107,602,401)` |

For already-normal admission, prove the existing wait bypass, current strict/AWT alignment, immediate source publication with the four-pixel size gate, and unchanged admission target. A later failure preserves the width-602 update. With a stable mismatched origin pair, qualify, perform repair and confirm against captured actual `(114,106,600,400)` geometry without a historical learned equality.

For maximized admission geometry, retain source waits comparing strict and AWT outer with `expectedNormalBounds`, the existing learned-target request when its source conditions become true, and the corresponding publication gates. These cases never issue a startup-copy request or compare geometry with the unused startup copy.

Run equivalent ordinary no-seed cases to prove parity of waits, request values and immediate remembered values. Keep the seed copy deliberately different so an accidental startup-target dependency is observable.

### 12.3 Strict classification and request inventory

| Fixture decision | Required observations |
| --- | --- |
| No learned target with non-unit transform/extents | Startup copy equals strict outer while legacy differs. AWT alignment precedes root repair and first restore avoids premature movement closure |
| Initial straddling triple | Native maximized/intermediate disagreement with stale AWT clears candidates and waits before retained-position rejection |
| Repeated maximized tuple | Waits without request or publication |
| Two target captures | First stores one. Second identical native tuple qualifies despite changed AWT availability, outer, or root. Two native reads count once |
| Changed target tuple | Replaces candidate at one. Parameterize shell/root, all transform values, client positions/dimensions, extents/validity, logical fields, legacy/strict rectangles, and property evidence |
| Class crossing | Explicit `T,O,T` and `O,T,O` assert both competing counters reset |
| Invalid native pair | Instability, incompleteness and unavailability clear strict/off-target/legacy candidates without movement closure |
| Off-target key | Baseline plus exact captures at 200 and 400 ms closes `DISTINCT_MOVEMENT` with zero requests. Changed dimensions/context/root/AWT alignment reset or clear it |
| Independent AWT alignment | With one qualified native target, feed unavailable, stale non-original, exact admission-maximized, then target-aligned AWT. Qualification persists and one copied request occurs only on exact original-maximized AWT |
| Strict copied request gates | Stale generations, hidden/disposed/non-normal frame, changed native/property context, insufficient reserve, null/unavailable AWT and other stale AWT cannot start the request |
| Request failures | Separate request and validation exceptions retire seed, leave no publication and cannot reissue |
| Context change around request | Before start clears/reclassifies. After start rejects without root pair or another copied request |
| Budget reservations | At the six-triple boundary test five versus six. After final capture test two versus three for seeded pair. Final convergence and fallback test zero versus one |

### 12.4 Origin pair, pair cleanup, and confirmation inventory

Run the seed-bearing pair fixtures for startup and learned selections, with ordinary no-seed controls where behavior differs.

- Require both native logical origins within a capture and a present AWT root. A missing point or changing native point cannot qualify.
- Changing the native/AWT pair during qualification replaces the candidate. Changing it at final authorization prevents the first request and requires fresh qualification.
- The same mismatched pair must survive qualification and final authorization. Matching origins take the no-pair delayed-confirmation path.
- Positively test a first origin-bounds leg healing AWT root to the unchanged native point. The inter-request check must allow the second size-only request and later require aligned roots.
- Negatively test a first leg moving AWT root to a third mismatched point. Reject with exactly the owed size-only cleanup. Include thrown first-leg and validation paths.
- Use non-unit transform/extents with differing legacy and strict widths. Accept strict intermediate width while AWT retains original width. Verify same-sample derived legacy width and exact unaffected fields. Arbitrary legacy width, x/y/height, client height or context changes fail.
- Independently inject unrelated movement at final qualification, inter-request, immediate post-pair and delayed confirmation. Assert exact closure and request counts. No old-position compensating request is allowed.
- Verify post-pair exact actual original geometry, native/property context and aligned origins. The immediate post-pair capture leaves seeded success pending with no startup publication.
- Confirm at 199 ms that no delayed callback or publication has occurred. At 200 ms run the scheduled confirmation. Test transient unavailable confirmation followed by a qualifying callback within budget, permanent unavailability through exhaustion, and definite context rejection.
- Assert initially null `normalBounds` at restore notification, candidate creation, copied request, first pair leg, immediate post-pair and every rejected callback. Only passing scheduled startup confirmation publishes one copy. Learned selection preserves immediate source updates.
- Parameterize cancellation, supersession, disposal, state interruption, exhaustion, failed preflight, ineffective resize, pair failure, post-pair failure and confirmation failure. Replay stopped callbacks and prove seed retirement, no future effects, and retained cleanup obligations.

### 12.5 Property fallback and wraparound inventory

Parameterize every allowed row in section 10, both slot widths 4 and 8 where readable, and target-tolerance boundaries of four and five. Native capture must supply the exact absence tuple and eligible wrong-type control. Repeat complete stable tuples through confirmation.

- Exact successful absence has non-null metadata and maps to `PROPERTY_UNAVAILABLE` before wrong type. It can reach two captures, one request and later publication.
- Atom lookup failure has absent payload/metadata, no property query, four decoded zeros and null raw slots.
- A present nonzero wrong-type payload with zero items stays distinct from successful absence and cannot create a candidate. A wrong-type four-readable-slot control is eligible when representable.
- Every payload-bearing zero-return row proves its actual return condition and present metadata, four decoded zeros and null raw slots. Readable four-zero payloads retain non-null raw slots.
- Raw/decoded mismatch, high CARDINAL values, invalid count under an earlier reason, wrong/missing zero evidence, copy/query failure, root mismatch and non-property failures reach no request or publication.
- Change each metadata field, payload presence, raw presence, raw slot, decoded extent, reason and native core fact independently across the pair and consecutive captures. Assert reset/rejection and no borrowed candidate count.
- Repeated maximized legacy geometry waits. A stable unrelated legacy rectangle has zero repair and can close only through the three-observation aligned off-target rule.
- Request and validation exceptions publish nothing. No reservation means no fallback request. Fully unavailable observations spend exactly eleven triples and retire the seed.

The mandatory high-value negative uses startup target `(1000,100,800,600)`, unit transform, native client `(10,110,780,580)`, and reference actual decoration extents `(10,10,10,10)`. Reference actual outer geometry is `(0,100,800,600)`. Supply raw slots `(4294966306,1010,10,10)` with otherwise valid metadata. Legacy casts produce `(-990,1010,10,10)` and the false target-shaped legacy outer `(1000,100,800,600)`.

Strict decoding reports `PROPERTY_EXTENT_OUT_OF_RANGE`. Feed repeated tuples with AWT outer `(0,100,800,600)` and AWT root `(10,110)`. The old dimension/origin confirmation gates would pass. For each slot width, spend the full budget and assert zero copied-target requests, zero origin-bounds requests, zero peer-size requests, zero publication, null learned bounds, and retired seed.

Repeat those raw slots with earlier allowed diagnoses `PROPERTY_TYPE_NOT_CARDINAL` and `PROPERTY_BYTES_REMAIN`. The raw validation must reject them even though the diagnostic belongs to the allow table and converted geometry matches. For each diagnosis include a positive control with raw/decoded extents `(10,10,10,10)`, native client `(1010,110,780,580)` and target `(1000,100,800,600)`. Two stable captures then authorize exactly one request and a later qualifying confirmation may publish. Preserve native pointer/display cleanup assertions in failures and controls.

### 12.6 Focused verification command

Use a Java 21 Gradle runtime according to `AGENTS.md`. Keep the default Java installation when it is already version 21. Otherwise select an available Java 21 installation for the command.

```sh
python3 .github/scripts/run-x11-gradle.py -- gradle :freeplane:test \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest
```

The source wrapper supplies private Xvfb/Openbox and the required `sun.awt` export and X11 opens. Keep `FrameResynchronizerPopupFactoryTest` coverage for both popup-weight preferences and shared factory identity. Preserve existing ordinary restore, movement, four/five-pixel boundaries, native failures, partial maximize, multiple screens and non-X11 tests in this focused selection.

When evaluating reliability, run changed test selections independently and together with `--info`, inspect unfiltered output and JUnit XML, and report counts of failures, errors and skips. A display skip is unexecuted coverage. Do not expand to the whole module/repository automatically.

## 13. Independent Java 11/Metal X11 acceptance

### 13.1 Artifacts and invocation

Implement `.github/scripts/accept-startup-maximized-menu-restore.py` with standard Python tooling and the JDK-only `StartupMaximizedMenuAcceptanceAgent` test bridge. Invoke the runner explicitly after focused deterministic tests.

Build with Java 21 while keeping Java 8 source/target compatibility. `binZip` depends on every subproject `build`, so exclude ordinary and custom test tasks during packaging

```sh
if java -version 2>&1 | grep -Eq 'version "21([.+"])'; then
  gradle :freeplane:compileTestJava binZip \
    -x test -x docletTest -x javascriptTest -x browserTest
else
  JAVA_HOME=/absolute/path/to/jdk-21 gradle :freeplane:compileTestJava binZip \
    -x test -x docletTest -x javascriptTest -x browserTest
fi
JAVA11_HOME=/absolute/path/to/jdk-11 \
  python3 .github/scripts/accept-startup-maximized-menu-restore.py \
  --archive "$PWD/DIST/freeplane_bin-1.13.6.zip"
```

The archive is exactly `DIST/freeplane_bin-1.13.6.zip`, as established by version `1.13.6` and `bin.dist.gradle`. Require that exact artifact, reject missing/different archive input, and expand no glob. Verify the extraction has one application root with its launcher and `doc/freeplaneFunctions.mm`.

If the previously recorded Italian translation-format defect recurs, apply only its recorded packaging exclusion and retain the failed build output plus the precise excluded task in evidence. The source dependency is `:freeplane:check_translation`. Do not run the formatter, edit translations, or silently skip unrelated tasks to obtain an archive. The focused Java tests remain a separate run.

Extract to a temporary path without spaces. Package `StartupMaximizedMenuAcceptanceAgent*.class` from `freeplane/build/classes/java/test` into a temporary JAR with `Premain-Class: org.freeplane.core.ui.components.StartupMaximizedMenuAcceptanceAgent`. Include its nested classes. Verify bridge bytecode targets Java 8. Temporary policy/JAR/profile paths contain no spaces because `freeplane.sh` expands `JAVA_OPTS` as shell words.

Launch the extracted `freeplane.sh` from the extracted application root with argument `doc/freeplaneFunctions.mm`. The supplied map prevents the first-use template dialog. Never reuse the user's installed distribution or profile.

### 13.2 Bridge, permissions, and query ownership

Start a loopback TCP server before launching the JVM. Pass `-javaagent:<temp>/agent.jar=127.0.0.1:<port>` and `-Djava.security.policy=file:<temp>/effective-freeplane.policy` in `JAVA_OPTS`. `premain` connects once before Freeplane installs its SecurityManager, registers its AWT listener then, and retains that socket for the run. Dynamic attach is excluded.

The bridge compiles against JDK AWT/Swing, instrumentation, networking and utility APIs only. It runs from its own system-class-loader agent JAR. It identifies existing Swing components and uses opened JDK peer reflection for native window IDs. It has no imports or runtime linkage to Freeplane/OSGi implementation classes, does not load Freeplane classes by name, and does not mutate the framework or application policy.

Create the effective policy by copying the extracted complete `freeplane.policy` unchanged and appending a codeBase-specific grant for the temporary agent JAR. Grant exactly the additional permissions required by the approved design

- `java.awt.AWTPermission "listenToAllAWTEvents"`.
- `java.awt.AWTPermission "accessEventQueue"`.
- `java.lang.RuntimePermission "accessDeclaredMembers"`.
- `java.lang.reflect.ReflectPermission "suppressAccessChecks"`.
- `java.net.SocketPermission "127.0.0.1:<port>", "connect,resolve"`.

Retain all installation, shared-library and OSGi grants and the installed SecurityManager. `Launcher.setDefines` uses `setDefineIfNeeded` for the policy, so the pre-supplied effective policy path survives. The Java 11 launcher already opens `java.desktop/sun.awt.X11` to unnamed modules. Failure to access the required peer or EDT observation fails the runner.

Serialize bridge commands with one outstanding request and an echoed increasing request ID. Define inspection, set-popup-weight, close-popups and normal-exit commands. A simple private protocol may use UTF-8 tab-separated command lines and UTF-8 JSON responses carrying `schema == 1`, request ID, success/error and payload. Unknown commands, mismatched response IDs, malformed responses, channel EOF and query failures fail the agent stage. The runner owns stage deadlines. A timed-out EDT query cannot execute a later mutation after the runner has abandoned it. Use cancelable/generation-checked queued actions and timed waits, and close the channel on terminal abandonment.

All Swing component lookup, local conversion, selected-path observation, popup preference changes, popup close and closing-event dispatch execute on the EDT. Blocking socket I/O runs outside it. The normal-exit command dispatches the main frame's standard closing event. Pointer opening/hovering is performed externally and never synthesized by calling menu selection or popup show in the bridge.

### 13.3 Owned display and profiles

The runner creates its own 2560×1600×24 Xvfb display and Openbox instance. Use the managed-X11 isolation approach with an unused display and owned child processes. It must never send pointer/EWMH operations to the inherited user display. Verify a single-screen fixture, WM readiness, graphics bounds and screen insets before testing. Failure to establish the fixture fails the run.

Check required inputs before launch

```text
python3, xvfb-run, Xvfb, openbox, xprop, xwininfo, xrandr,
xdotool, wmctrl, unzip,
JAVA11_HOME/bin/java reporting major 11,
DIST/freeplane_bin-1.13.6.zip,
compiled StartupMaximizedMenuAcceptanceAgent classes
```

Every profile receives a distinct temporary `HOME` and `XDG_CONFIG_HOME`. Write `$XDG_CONFIG_HOME/freeplane/1.12.x/auto.properties`, matching the launcher, `Compat.CURRENT_VERSION_DIR` and preferences-file resolution. Set `useSystemLocale=true`, `lookandfeel=Metal`, and these saved window values

| Required profile | x | y | width | height | state |
| --- | ---: | ---: | ---: | ---: | ---: |
| Normal control | 224 | 140 | 1792 | 1120 | 0 |
| Startup maximized | 224 | 140 | 1792 | 1120 | 6 |

The normal target is shared so the comparison varies startup state. Optional profiles run only when `--include-edge-normalization` is explicitly supplied

| Optional profile | x | y | width | height | state |
| --- | ---: | ---: | ---: | ---: | ---: |
| Edge normal control | 2500 | 1550 | 1792 | 1120 | 0 |
| Edge startup maximized | 2500 | 1550 | 1792 | 1120 | 6 |

Set `FREEPLANE_JAVA_HOME` to the supplied Java 11 home. Set `LANG=C.UTF-8`, `LC_ALL=C.UTF-8`, and JVM properties `-Duser.language=en -Duser.country=US -Duser.variant= -Dlookandfeel=Metal`. Verify in process before any counted menu observation

- Java major version 11.
- Default locale exactly `en_US`.
- LAF class exactly `javax.swing.plaf.metal.MetalLookAndFeel`.
- Exactly one visible main `JFrame` named `mainFreeplaneFrame`.

A mismatch fails, with no skip. Record runtime executable, process identity, native shell and display. A distinct empty profile and bundled map prevent interaction with the user's persisted state.

### 13.4 Independent geometry oracle

Compute each expected normal outer rectangle from fixture values and source normalization before observing restore completion. Capture the single graphics configuration and `Toolkit.getScreenInsets` before app restore. Source configuration selection first tries full bounds containing requested x/y, then current component configuration. Both specified coordinate pairs lie inside this fixture's single full-screen configuration.

Let work area be configuration bounds minus left/right/top/bottom insets. For these positive requested dimensions

```text
width  = min(requestedWidth, workWidth)
height = min(requestedHeight, workHeight)
x = clamp(requestedX, workX, workX + workWidth - width)
y = clamp(requestedY, workY, workY + workHeight - height)
```

The primary target is `(224,140,1792,1120)`. With zero insets the explicit optional pair normalizes to `(768,480,1792,1120)`. Record actual insets and the computed target. Fail a fixture that cannot establish its specified geometry. Optional edge normalization covers the real frame-position clamp and carries no popup edge-flip/clamp claim.

Expected x/y cannot come from restored `Frame.getLocation()`, any `Component.getLocationOnScreen()`, popup screen location, or an observed post-restore X11 origin. The normal control may supply decoration extents and active scale as dimensions/insets. It cannot supply a substitute observed origin for the startup profile.

Acquire actual native client origin/dimensions independently with `xwininfo` on the bridge-reported shell and `_NET_FRAME_EXTENTS` with `xprop` against that client. Check shell/PID ownership. Decode extents and convert every native field with section 2's strict formula. Derive actual logical outer separately. Unsupported transform or unavailable/invalid native evidence fails the fixture. Compare actual x, y, width, and height independently within four logical pixels of the precomputed target.

For normal control, require normal state and stable passing native outer geometry on two observations 200 ms apart. For startup maximized, first establish `Frame.MAXIMIZED_BOTH` and native outer within four of the fixture work area, including native maximize-state evidence. Remove both maximize atoms with

```sh
wmctrl -ir <frame-id> -b remove,maximized_vert,maximized_horz
```

Within ten seconds require normal state, removal of both maximize atoms, and passing native geometry against the same independently computed normal target. Do not infer restore success from Java state alone or from work-area-sized geometry. Preserve unexpected fullscreen/native-state evidence.

### 13.5 Menu identities and popup weights

After runtime/locale checks, require exactly one visible `JMenu` displaying `Format` and exactly one enabled direct-child `JMenu` displaying `Node core` in that Format popup. The latter is the real submenu represented by `menu_coreFormat`. Record actual object identities and local component bounds. Duplicate/missing/wrong-type components fail.

Run two trials for each selected profile. Before each show, set both Format and Node core popup `lightWeightPopupEnabled` values to the requested true or false. Keep the production `PopupFactory` unchanged.

| Trial | Required observed ownership |
| --- | --- |
| Lightweight | Each popup's Window ancestor is the same Window that owns its invoker |
| Heavyweight | Each popup has a distinct popup Window separate from its invoker owner and the other popup shell |

Record actual classes, owner identities and native shell IDs through the opened JDK X11 peer API. A requested weight that materializes as a different ownership class fails the trial.

### 13.6 Local coordinates, popup placement, and pointer delivery

The bridge reports Format bounds relative to the main `JRootPane`, Node core bounds relative to the actual Format popup, popup laid-out dimensions, and local root-pane-to-client offsets. Obtain component rectangles/offsets through `SwingUtilities.convertRectangle` and `SwingUtilities.convertPoint` within the owning hierarchy. A window's local client rectangle and insets may establish the local client reference. No global AWT position cache enters the expected origin.

Let independent logical `clientOrigin` be the precomputed normal outer origin plus logical left/top native extents measured from normal control. Add the local root-pane-to-client offset to get expected root-pane origin. The Format pointer point is

```text
rootPaneOrigin + formatBounds.origin
    + (floor(formatBounds.width / 2), floor(formatBounds.height / 2))
```

Convert logical pointer coordinates to native X11 pixels separately using `Math.round(coordinate * axisScale)`. Use real `xdotool mousemove --sync`, button press and release. The Format popup must appear within three seconds.

Capture Metal values `Menu.menuPopupOffsetX` and `Menu.menuPopupOffsetY`. For left-to-right layout, expected Format popup origin relative to the root pane is

```text
(formatBounds.x + menuPopupOffsetX,
 formatBounds.y + formatBounds.height + menuPopupOffsetY)
```

Add the independent root-pane origin. The fixture must place the full expected popup inside its known work area. Fail the fixture if it would require a clamp or flip.

For actual popup placement, identify each popup's Window ancestor and native shell. Derive actual origin from that Window's native client origin plus the popup's locally converted offset within its root/client hierarchy. Lightweight popups use their invoker-owner Window. Heavyweight popups use their own native Window and retain any nonzero local popup offset. Comparing only the shell origin is insufficient. Convert native fields strictly and require both actual popup-origin coordinates within four of the independent expected anchor.

After Format is visible, compute the Node core pointer point from the independent expected Format popup origin plus Node core's local row origin and center. Move the real pointer there without clicking. Capture `Menu.submenuPopupOffsetX` and `Menu.submenuPopupOffsetY`. Derive the expected submenu anchor from the row's right edge/top plus these offsets in left-to-right layout. Require the entire expected submenu inside the work area. It must appear within three seconds and pass the same native-window-plus-local-offset placement comparison.

Within two seconds of moving the pointer, query on the EDT and require this exact identity prefix in `MenuSelectionManager.getSelectedPath()`

```text
[mainJMenuBar, formatMenu, formatPopup, nodeCoreMenu]
```

An optional suffix is permitted only if it is that same `nodeCoreMenu.getPopupMenu()` observed showing. A `Copy format` selection cannot satisfy the check. The bridge must report identity and displayed text so evidence distinguishes the visible row from another component. Do not activate Node core's child actions. Close both popups on the EDT before the next trial.

### 13.7 Deadlines and process cleanup

Use monotonic absolute deadlines. Bound each command/wait by its own allowance and the remaining whole-run time. An observation completing after its deadline cannot become a passing result. Polling used by this independent live workflow remains bounded by the named stage deadline and supplies no deterministic unit-test evidence.

| Stage | Maximum allowance |
| --- | ---: |
| Archive extraction | 30 s |
| Agent packaging | 30 s |
| Loopback agent handshake | 5 s |
| Xvfb readiness | 5 s |
| Openbox readiness | 5 s |
| Application main frame and runtime checks, per profile | 30 s |
| Every synchronous EDT command, including popup close | 1 s |
| Each native geometry acquisition | 2 s |
| Each external pointer or EWMH operation | 2 s |
| Restore | 10 s |
| Format popup appearance | 3 s |
| Node core submenu appearance | 3 s |
| Selected-path observation | 2 s |
| Whole run, including all selected profiles/trials | 180 s |
| Normal Freeplane exit wait during cleanup | 5 s |
| Owned Freeplane child termination wait | 2 s |
| Openbox cleanup | 2 s |
| Xvfb cleanup | 2 s |

Schedule cleanup within the whole-run bound and retain its fixed per-process allowances. Expiration never licenses abandoning owned processes. First request a standard Freeplane exit and wait up to five seconds. Then terminate only the verified runner-owned Freeplane child and wait up to two seconds, escalating only that child if necessary. Track the actual Java child because the shell launcher does not `exec` it. Cleanup Openbox and Xvfb by their owned identities with two-second bounds. Retain diagnostics if cleanup itself times out.

Capture ownership at process creation and verify it before signals. Never signal an inherited display/session, display manager, graphical target, PM process or its hosting process tree. No host power, reboot, shutdown or sleep operation is part of this workflow.

### 13.8 Exit codes and durable evidence

| Code | Meaning |
| --- | --- |
| 0 | Every required normal/startup profile and popup trial passed, and cleanup completed |
| 2 | Missing required executable, Java version, exact archive, compiled bridge input or display fixture |
| 10 | Extraction or bridge packaging failure |
| 11 | App startup, in-process locale, Java version or LAF verification failure |
| 12 | Restore state or native outer geometry failure |
| 13 | Required/unique menu component failure |
| 14 | Popup creation, observed weight/ownership or placement failure |
| 15 | Selected path differs from required component identities |
| 16 | Named stage deadline expired |
| 17 | Agent channel or EDT request failure |
| 18 | Owned-process cleanup exceeded its deadline |
| 19 | Unexpected runner error |

A stage deadline uses code 16, with the timed-out operation recorded. An immediate unsuccessful channel/EDT operation uses 17. Cleanup failure uses 18 and retains any preceding primary failure separately. Print the failed stage and observed facts to stderr. A missing prerequisite never becomes a skip/pass.

Persist evidence before temporary extraction/profile cleanup under a unique directory in `freeplane/build/evidence/startup-maximized-menu-restore/`. Keep a machine-readable schema-1 result recording run ID, command vector, timestamps, named stages, final code, primary/cleanup failures, selected optional profiles, and per-profile/per-weight observations.

The evidence set must contain

- Design identity, tested source HEAD, working diff identity, archive path/SHA-256, bridge JAR/classes SHA-256, Java 11 executable/version, and extracted build revision.
- Packaged and actually loaded `FrameResynchronizer` class provenance/hash. The JDK instrumentation handle may enumerate already loaded classes and read the observed class's resource/protection-domain information. It cannot trigger a Freeplane class load by name. A packaged/loaded mismatch invalidates acceptance.
- Complete build and focused-test commands, unfiltered output and matching JUnit XML summaries. Record any packaging exclusion explicitly.
- Owned process IDs, Java command, private display/WM identity, screen/work-area/insets, profile properties, independently computed target, scale and native extents.
- Timestamped raw `xwininfo`/`xprop` observations, native maximize/fullscreen state, logical conversion results and tolerances before/after restore.
- Runtime, locale, LAF and main-frame identity checks, local menu/popup bounds, Metal offsets, pointer coordinates and delivered external operations.
- Actual popup classes, owners/native shells, computed expected and native-derived actual origins, selected-path component identities and visible labels for every trial.
- Screenshots at visible menu/submenu checkpoints and on failure, with capture method recorded. Screenshots supplement geometry and identity evidence.
- Raw failure attempts, stage durations, channel/EDT errors and cleanup results. Do not overwrite earlier failed attempts with a passing rerun.

A passing managed run establishes the specified Java 11/Metal Xvfb/Openbox X11 workflow. It makes no claim about physical Xorg/KWin, other runtimes/LAFs, multiple monitors, mixed DPI, physical dragging, or exact first-map latency. Deterministic focused tests establish classifier counts, seed lifetime, fallback validation and movement safety.

## 14. Java 8 and implementation constraints

All new production and bridge code uses Java 8 source and bytecode target 52. Use ordinary final classes/enums and existing collection APIs. Records, pattern matching, module API references, `var`, `List.of`, `Map.of`, `Path.of`, `ProcessHandle`, newer process APIs and `Runtime.version()` are excluded. Parse `java.version` using Java 8 APIs. JDK-internal access is reflective, with existing Java 11 launcher options supplying access at runtime.

Keep new snapshot and decision helpers package-private or private. The public startup install overload is required for the existing application-to-core package boundary. No additional exported package or production test switch is needed. Preserve current native provider lazy initialization and failure containment so a native initialization failure cannot escape a window event or permanently disable later capture.

Make responsibilities and stage predicates visible through method names and tests. Keep seed-specific comparisons separate from ordinary `sameTarget`, learned waiting and peer-size conversion. Retain one active path per selection and remove superseded branch logic when replacing it. No compatibility fallback beyond the approved property-specific behavior is introduced.

## 15. Review and completion evidence

An implementation review must trace every changed branch to the startup wiring, ownership rules, ordered classifier, native/property eligibility, stage-specific equality, request reservation, cleanup duty, or publication rule above. Review both seeded selections and ordinary no-seed controls. Pay particular attention to the width-1201 learned publication update, allowed-root inter-request transition, raw-value structural-reason negatives, and all pre-confirmation publication call sites.

Implementation completion requires a clean focused-test result with reported XML counts, explicit Java 8 compatibility verification, the independent Java 11/Metal managed-X11 result with complete provenance/evidence, and a checked diff within authorized scope. Report tests or environments that were not executed. This specification drafting task changes only this Markdown file and makes no build, test, runtime acceptance, commit, or push claim.

No host transition is required by this specification. If later execution concludes one is required, the execution owner must stop and write worktree-root `reboot-required.json` containing `schema` equal to 1, `trigger`, `evidence` entries with `path` and `sha256`, and `provenance` with `run_id`, `lane`, `attempt`, `dispatch_key`, and `observed_boot_id`. Report that artifact and stop without initiating the transition or disturbing the PM host.
