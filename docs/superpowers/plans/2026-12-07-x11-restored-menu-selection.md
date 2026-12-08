# X11 Restored Menu Selection Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use the deterministic
> subagent-driven-development controller to implement this plan task-by-task.
> Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** After a maximized Freeplane frame is restored, select the menu item under the pointer, open its corresponding submenu, and let a click activate the selected command while preserving popup placement and map contents and saved state.

**Architecture:** Make the correction inside `FrameResynchronizer` and its focused JUnit test. Keep `install(JFrame)` as the production entry point, inject package-private frame/native-geometry/timer ports for deterministic entry-point tests, and preserve the independent legacy outer-bounds behavior. Convert strict client-origin geometry using Java 11 X11 rounding, gate restore work through ordered state-notification history, and use bounded N/A/N samples before one position-preserving size change. Verify the behavior with falsifiable pre-correction and mutation controls, the full suite, an independent audit, and separately classified native acceptance records.

**Tech Stack:** Java 8 source and bytecode, Swing/AWT, JNA Platform 5.19.1, JUnit 4.13.2, AssertJ, Gradle 9.8.2. Use `gradle`, not a Gradle wrapper.

## Global Constraints

- The implementation baseline is commit `25f7e70756c7d93b11ee9061a4134f61324be873` on the `1.13.x` delivery line.
- The approved design is `docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-design.md`, raw SHA-256 `6ef32f40fdd449a058df37152efb9d7608fe20f66b37cdaf96af84d183c77902`, committed as `8ca3c7b835aac3910206e43d1acc25c982fbf8b5`.
- The approved specification is `docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-spec.md`, raw SHA-256 `b004c41e443cc2a7bedb19c90071734e5fa49dda89250637a8eb33b86cf874e3`, committed as `49bca26619399fd98fb0d464bfc07a88f3756803`.
- Design review D1 is resolved in `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/design-review-2.md`. Preserve provisional state-notification history that accepts the first changing restore after silent startup maximization.
- Specification review SR-1 is resolved in `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/spec-review-2.md`. Preserve the exact count-nine success and count-ten exhaustion cases.
- Product implementation and regression tests may modify only `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java` and `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java`.
- Acceptance records belong under `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/`. Disposable source probes belong under `/tmp` and probe records under the same PM run's `reports/probes/`.
- Keep `FrameResynchronizer.install(JFrame)` as the production registration path and recognize X11 only when the toolkit class name is exactly `sun.awt.X11.XToolkit`. XWayland follows this path when it uses that toolkit.
- Preserve the legacy outer-bounds calculation, `Math.round` behavior, scale-one fallback, native-query failure behavior, four-logical-pixel tolerance, maximized-screen selection, and `normalBounds` ownership and update timing.
- Strict origin conversion uses `ceil(value / scale - 0.5)` for each coordinate, dimension, and individual decoration extent. Require finite transform components, finite positive `scaleX` and `scaleY`, zero shear/rotation, and representable converted fields, sums, dimensions, and endpoints.
- Strict `_NET_FRAME_EXTENTS` availability requires successful query status, `actualType == XA_CARDINAL`, format 32, exactly four items, zero bytes remaining, a nonnull pointer, and four complete native-long slots. Read `_NET_FRAME_EXTENTS` using `XInternAtom(display, "_NET_FRAME_EXTENTS", false)` and `XGetWindowProperty` at offset zero, length four, `delete=false`, and `req_type=AnyPropertyType`. Interpret format-32 slots as unsigned low-32-bit values and reject extents above `Integer.MAX_VALUE`. EWMH order is left, right, top, bottom. A valid four-zero property is available. Keep the legacy lenient extents result independent.
- The native origin and outer result come from one shell and display. Require the translation root and `XGetGeometry` root to match for strict availability. AWT frame insets do not participate in native client/outer geometry.
- Each explicit full-maximized-to-exactly-normal X11 restore permits at most eleven client-origin N/A/N triples, ten deferred callbacks at 200 ms, and one refresh pair. Every triple consumes budget, including unavailable, final-pre-request, and post-refresh triples.
- Keep the `LEGACY` and `CLIENT_ORIGIN` timer lanes independent. Component events never create, restart, or extend an origin episode. A stale generation callback returns before sampling or mutation.
- The origin repair changes only width by one logical pixel, restores the exact captured rectangle, and never requests a different absolute frame position or compensates toward a retired target.
- Keep every existing helper assertion in `FrameResynchronizerTest.java`. Write each behavior regression before its corresponding implementation. Retain the behavioral pre-correction control and both independent candidate mutations.
- The repository `AGENTS.md` prescribes SDKMAN Java `21.0.8-zulu`. The approved specification gives focused and full-suite commands using `/usr/lib/jvm/java-21-openjdk` and records that the SDKMAN path is absent in the drafting environment. Use the approved specification commands below and record the actual Java vendor/version with each test result.
- The current Gradle project targets Java 8 source and bytecode, uses JUnit 4.13.2 and JNA platform 5.19.1, and has no Gradle wrapper. Build and test commands use `gradle`, as required by this checkout's repository instructions.
- All AWT listener and Swing timer callbacks execute on the EDT. Native reads remain synchronous at those existing callback points. The new state history, origin episode, bounds requests, normal-bounds bookkeeping, and timer ownership are EDT-confined.
- The accepted source and test surface is `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java` and `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java`. The public `FrameResynchronizer.install(JFrame)` entry point remains the production registration path.
- PM Step 6 leaves this source plan uncommitted only through planner review. After `validate-plan` passes, the PM commits the exact reviewed plan bytes before Step 6C derives and commits the execution-graph YAML and DOT artifacts. The plan is tracked after that handoff. Stage only the two named Java files for implementation commits, and record controller-owned artifacts separately from product changes.
- The approved specification commit `49bca26619399fd98fb0d464bfc07a88f3756803` is the post-review source authority. After the PM has committed the plan and execution-graph artifacts, execution gates scope Java checks with explicit pathspecs for `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java` and `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java`. Separately inventory the allowed controller artifacts `docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.md`, `docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.yaml`, and `docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.dot`. The complete `49bca26619399fd98fb0d464bfc07a88f3756803..HEAD` path inventory after handoff must contain exactly those three controller paths and the two Java paths.
- Check the design and specification independently against their approved raw SHA-256 values. Their hashes are not inferred from the post-handoff implementation inventory.
- Every UI acceptance record for Tasks 14, 15, 16, 17, and an available Task 19 run applies the complete interaction and preservation policy. It records harmless dialog activation by mouse with delivered press/release, selected command, opened dialog, and dismissal without applying changes, plus initial/final map identity, initial/final `isSaved()`, and initial/final byte-for-byte map hashes. When a runtime, observer, movement probe, or field is unavailable, the record contains an explicit unavailable entry for each affected item and classifies that run or evidence surface `UNVERIFIED`.
- All new value types, enums, ports, and production adapters are package-private nested members of `FrameResynchronizer`. The focused test imports the required nested types from `org.freeplane.core.ui.components.FrameResynchronizer`. Mutable constructor arguments and geometry returned by accessors are copied.
- The Java 11 causal launches in Tasks 14, 15, and 17 set `JAVA_OPTS='-Dlookandfeel=javax.swing.plaf.metal.MetalLookAndFeel'` and clear `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS`, and `JDK_JAVA_OPTIONS`. Each verifies the active Metal class and the complete effective common JVM arguments before interaction. Task 16 uses `com.formdev.flatlaf.FlatLightLaf` for its separate compatibility run.
- Each evidence task starts in the integration worktree, enters only its named disposable worktrees for probe operations, and returns to the integration worktree before creating a task receipt. Receipt-only commits preserve the audited product bytes. Compare candidate product hashes with the audit receipt when later receipt commits advance `HEAD`.
- Each task's declared disposable worktree directory includes its copied checkout and generated build outputs. Native UI `Files` blocks list their process-local map and isolated profile paths. External JSON records retain the runtime and launch settings.
- Delivery is sequential through Tasks 1-19. Task 5 installs state admission and restore classification. Task 7 connects that classification to observation and capacity accounting. Task 8 adds the effective pair and the count-nine completion regression. Each task's focused gate covers the behavior implemented through that task.
- `Files` line ranges refer to the pinned baseline. The existing test class ends at line 263. Every task that appends test methods edits `FrameResynchronizerTest.java:262-263`, inserting before the existing closing brace. After earlier appends, use the current class-closing brace as that same anchor.

## Task 1: Add injectable synchronization ports and deterministic fakes

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-15`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:30-44`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:105-281`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:3-8`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: baseline `install(JFrame)`, `windowOpened(WindowEvent)`, `windowStateChanged(WindowEvent)`, `componentMoved(ComponentEvent)`, and `componentResized(ComponentEvent)` entry points.
- Produces: package-private constructor `FrameResynchronizer(JFrame eventSource, FramePort framePort, NativeGeometrySource geometrySource, OneShotScheduler scheduler)`.
- Produces: `FramePort.extendedState(): int`, `FramePort.bounds(): Rectangle`, `FramePort.awtSnapshot(): AwtSnapshot`, `FramePort.setBounds(Rectangle): void`, and `FramePort.validate(): void`.
- Produces: immutable `AwtSnapshot(Rectangle frameBounds, Point rootPaneOrigin)` with copied frame bounds and nullable copied root origin, exposed through `frameBounds(): Rectangle` and `rootPaneOrigin(): Point`.
- Produces: `NativeGeometrySource.isX11Toolkit(): boolean`, `NativeGeometrySource.legacyOuterBounds(Component): Rectangle`, and `NativeGeometrySource.observe(Component): NativeGeometryObservation`.
- Produces: immutable `NativeGeometryObservation(long shellWindowId, long rootWindowId, long geometryRootWindowId, boolean translationSucceeded, int clientXPhysical, int clientYPhysical, boolean geometrySucceeded, int clientWidthPhysical, int clientHeightPhysical, int borderWidthPhysical, int depth, boolean frameExtentsAvailable, int leftPhysical, int rightPhysical, int topPhysical, int bottomPhysical, AffineTransform transform, Point clientOriginLogical, Rectangle outerBoundsLogical, Rectangle legacyOuterBounds, boolean originAvailable, OriginUnavailableReason originUnavailableReason)`. The transform, point, and rectangles are nullable on unavailable observations and are copied on input and access. Primitive fields have same-named accessors, and geometry accessors are `transform(): AffineTransform`, `clientOriginLogical(): Point`, `outerBoundsLogical(): Rectangle`, and `legacyOuterBounds(): Rectangle`. The reason accessor is `originUnavailableReason(): OriginUnavailableReason`. An available observation has all strict geometry fields and a null failure reason. An unavailable observation carries its first failure reason and any independently available legacy rectangle.
- Produces: `OriginUnavailableReason` members `TOOLKIT_NOT_X11`, `COMPONENT_NULL`, `SHELL_UNAVAILABLE`, `DISPLAY_OPEN_FAILED`, `TRANSLATE_FAILED`, `GET_GEOMETRY_FAILED`, `ROOT_MISMATCH`, `EXTENTS_UNAVAILABLE`, `EXTENTS_INVALID`, `TRANSFORM_UNAVAILABLE`, `TRANSFORM_UNSUPPORTED`, `FIELD_UNREPRESENTABLE`, `OUTER_SUM_OVERFLOW`, `AWT_ROOT_UNAVAILABLE`, `NATIVE_OBSERVATION_CHANGED`, `LEGACY_OUTER_UNAVAILABLE`, and `AWT_OUTER_MISMATCH`. Tasks 2-4 and 6 specify the propagation order.
- Produces: `X11GeometrySource(X11Access access)` implementing `NativeGeometrySource`. `install(JFrame)` uses `new X11GeometrySource(new JnaX11Access())`. The injectable reader executes the production acquisition and cleanup control flow. Listener fakes continue to queue complete observations for state-machine tests.
- Produces: `NativeResourceReleaser.freeProperty(Pointer): void` and `NativeResourceReleaser.closeDisplay(Display): void`. `X11Access` extends this interface and exposes the exact low-level signatures below.
- Produces: `RecordingX11Access` implementing `X11Access`, with `List<String> calls`, a stable fake `Display display`, shell ID 41, root ID 7, captured display/shell/root/property-query arguments, integer `freeCount` and `closeCount`, primitive property metadata/slot fields, and nullable `String throwAt`. Named failure points are `shell`, `openDisplay`, `defaultRoot`, `translate`, `geometry`, `internAtom`, `getWindowProperty`, `copyNativeLongSlots`, `transform`, `freeProperty`, and `closeDisplay`. Its property call can populate the caller-owned pointer reference before throwing. `calls` records the acquisition/release operations. Toolkit checks use a separately scripted boolean. Task 3 adds `PropertyReply propertyReply` when introducing that type.
- Produces: `OneShotScheduler.nanoTime(): long`, `OneShotScheduler.schedule(TimerLane, int delayMillis, Runnable): TimerHandle`, `TimerHandle.stop(): void`, and `TimerHandle.isRunning(): boolean`. `TimerLane` values are `LEGACY` and `CLIENT_ORIGIN`.
- Produces: test fixture `FrameFixture.create(int actualState, boolean x11): FrameFixture throws Exception`. It creates its `JFrame` on the EDT and returns fields `JFrame eventSource`, `FrameResynchronizer listener`, `RecordingFramePort frame`, `ScriptedNativeGeometry geometry`, and `ManualOneShotScheduler scheduler`. It provides `changeState(int oldState, int newState, int actualState): void`, `fireNext(TimerLane): void`, `fireStoppedLast(TimerLane): void`, `moveEvent(): ComponentEvent`, `resizeEvent(): ComponentEvent`, `assertNotificationHistory(boolean anchored, int acceptedState): void`, `queueUnavailableTriples(int count): void`, `queueStableTriples(int count, Point clientOrigin, Point awtRootOrigin, Rectangle outerBounds): void`, `fireOriginCallbacks(int count): void`, and `dispose(): void throws Exception`. `fireOriginCallbacks` fires up to the supplied count while an origin callback remains pending. `dispose` stops fake timers and disposes the event source on the EDT after assertions. Task 5 adds the history-reflection helper when introducing its fields.
- Produces: `FrameFixture.availableObservation(Point clientOrigin, Rectangle outerBounds): NativeGeometryObservation`. It calls the complete constructor with shell 41, roots 7/7, successful translation/geometry, unit transform, zero extents, physical client coordinates/sizes equal to the supplied logical point/rectangle, border zero, depth 24, available strict geometry, and the supplied legacy rectangle. Its valid zero-extent fixtures require the outer rectangle's x/y to equal the client origin. `queueStableTriples` enqueues two copies per triple and one matching `AwtSnapshot`. `queueUnavailableTriples` enqueues two unavailable observations per triple with reason `EXTENTS_UNAVAILABLE`, a usable legacy rectangle equal to current frame bounds, and one AWT snapshot. Raw scaled/decorated tests use the complete constructor directly.
- Produces: `FrameFixture.calls: List<String>` shared by its frame/native fakes. Each `observe` appends `N`, and each `awtSnapshot` appends `A`. Task 6 asserts the exact list `[N, A, N]`. The default fake bounds are `(114,117,600,400)` and root `(114,117)` before listener construction.
- Produces: `RecordingFramePort` fields `Rectangle currentBounds`, `int actualState`, `Point rootPaneOrigin`, `List<Rectangle> boundsRequests`, `int validateCount`, `int awtSnapshotCount`, and nullable `Consumer<Rectangle> afterSetBounds`. It implements `enqueueSnapshots(AwtSnapshot... snapshots): void`. Each snapshot reads the next queued value when present and otherwise copies current bounds/root. Requests are defensively copied and the callback runs after each recorded request.
- Produces: `ScriptedNativeGeometry.enqueueStrict(NativeGeometryObservation... observations): void`, `enqueueLegacy(Rectangle... bounds): void`, `strictReadCount(): int`, and `legacyReadCount(): int`.
- Produces: `ManualOneShotScheduler.advanceNanos(long): void`, `fireNext(TimerLane): void`, `fireNextEarly(TimerLane): void`, `fireStoppedLast(TimerLane): void`, `scheduledCount(TimerLane): int`, `hasPending(TimerLane): boolean`, `dueNanos(TimerLane): long`, and `nanoTime(): long`. `fireNext` advances time to the pending callback's due time. `fireNextEarly` removes and invokes the live callback at the current time, preserving the recorded due time and leaving time unchanged. `fireStoppedLast` invokes the actual captured callback of a cancelled handle. Callback execution permits a newly scheduled successor in the same lane.
- Produces: test helper `ThrowingRunnable.run(): void throws Exception` and `runOnEdt(ThrowingRunnable): void`, synchronously running on the EDT and rethrowing assertion/error failures to JUnit.
- Produces: production adapters backed by the supplied frame, `JnaX11Access`, and non-repeating Swing timers. `install(JFrame)` constructs them and registers one listener in the frame's window, window-state, and component listener lists.

Use JNA 5.19.1 types `Display`, `Window`, `Drawable`, `Atom`, `WindowByReference`, `AtomByReference`, `NativeLong`, `IntByReference`, `NativeLongByReference`, `Pointer`, and `PointerByReference` in this reader boundary.

```java
interface X11Access extends NativeResourceReleaser {
    boolean isX11Toolkit();
    long shellWindowId(Component component) throws Exception;
    Display openDisplay();
    Window defaultRootWindow(Display display);
    boolean translateCoordinates(Display display, Window source, Window destination,
            int sourceX, int sourceY, IntByReference destinationX,
            IntByReference destinationY, WindowByReference child);
    int getGeometry(Display display, Drawable drawable, WindowByReference root,
            IntByReference x, IntByReference y, IntByReference width,
            IntByReference height, IntByReference border, IntByReference depth);
    Atom internAtom(Display display, String name, boolean onlyIfExists);
    int getWindowProperty(Display display, Window window, Atom property,
            NativeLong offset, NativeLong length, boolean delete, Atom requestedType,
            AtomByReference actualType, IntByReference actualFormat,
            NativeLongByReference itemCount, NativeLongByReference bytesRemaining,
            PointerByReference propertyPointer);
    long[] copyNativeLongSlots(Pointer pointer, int count);
    AffineTransform transform(Component component);
}
```

`JnaX11Access` delegates the calls to the existing reflection/JNA operations. `copyNativeLongSlots` reads signed native-long slots using `NativeLong.SIZE`, and the strict decoder later extracts each unsigned low 32 bits. `RecordingX11Access` uses `new Display()` with a stable nonzero test pointer, records object identity as well as native IDs, and never sends its fake handles to Xlib.

- [ ] **Step 1: Add the failing adapter tests**

Insert this test and `install_publicEntryPoint_registersProductionAdapters` before the existing class brace:

```java
@Test
public void frameResynchronizer_injectedPorts_componentEventUsesLegacyGeometryOnly() throws Exception {
    final FrameFixture fixture = FrameFixture.create(Frame.NORMAL, true);
    try {
        runOnEdt(new ThrowingRunnable() {
            @Override
            public void run() {
                fixture.geometry.enqueueLegacy(fixture.frame.currentBounds);
                fixture.listener.componentMoved(fixture.moveEvent());
                assertThat(fixture.geometry.legacyReadCount()).isEqualTo(1);
                assertThat(fixture.geometry.strictReadCount()).isZero();
                assertThat(fixture.frame.boundsRequests).isEmpty();
            }
        });
    }
    finally {
        fixture.dispose();
    }
}
```

Add `nativeGeometryReader_injectedAccess_preservesLegacyCallArguments` against `new X11GeometrySource(recordingAccess).legacyOuterBounds(component)`. Assert one shell lookup, one opened display, the same display object in translation/geometry/property/close calls, shell 41 for both drawable and property window, and unchanged legacy rectangle calculation. This tests the reader's call path.

For `install_publicEntryPoint_registersProductionAdapters`, construct one `JFrame`, call `FrameResynchronizer.install(frame)` on the EDT, and identify the newly registered `FrameResynchronizer` instance. Assert that same instance occurs once in each of the window, window-state, and component listener lists. Dispose the frame in `finally`. Keep all 31 original tests unchanged. Every `FrameFixture` test disposes its frame on the EDT in `finally` and stops its manual timers after the asserted callbacks.

- [ ] **Step 2: Run the focused suite and record the expected missing-constructor failure**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the new adapter test does not compile because the injected constructor and port types are not defined. The existing 31 helper tests remain present and unmodified.

- [ ] **Step 3: Implement the port interfaces and compatibility adapters**

Add the exact interfaces, constructor, observation value, and fakes in this task's `Interfaces` block. Route existing frame state/bounds reads, legacy outer queries, bounds requests, and validation through their production adapters. Extract the existing native calls into `JnaX11Access` and run the legacy reader through `X11GeometrySource(X11Access)` while retaining its decisions and arithmetic. The initial `observe(Component)` returns the acquired raw fields and legacy rectangle with `originAvailable=false`, null strict logical fields, and `EXTENTS_UNAVAILABLE` after otherwise successful acquisition. Task 3 adds strict property decoding and Task 4 supplies strict logical geometry. Wrap the existing deferred Swing timer behind `TimerLane.LEGACY`. All listener entry points in this task use the legacy geometry operation.

- [ ] **Step 4: Run the focused class under Xvfb**

Run the command from Step 2.

Expected: all 34 tests pass. The scripted source records zero strict-origin reads for the component event, and the reader test records the production path's display/shell arguments.

- [ ] **Step 5: Commit the ports and fakes**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 1: Add injectable frame synchronization ports"
```

## Task 2: Implement Java 11 logical geometry conversion

**Implementer tier:** Standard

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-15`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:105-150`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 1's observation constructor `NativeGeometryObservation(long shellWindowId, long rootWindowId, long geometryRootWindowId, boolean translationSucceeded, int clientXPhysical, int clientYPhysical, boolean geometrySucceeded, int clientWidthPhysical, int clientHeightPhysical, int borderWidthPhysical, int depth, boolean frameExtentsAvailable, int leftPhysical, int rightPhysical, int topPhysical, int bottomPhysical, AffineTransform transform, Point clientOriginLogical, Rectangle outerBoundsLogical, Rectangle legacyOuterBounds, boolean originAvailable, OriginUnavailableReason originUnavailableReason)` and `AwtSnapshot(Rectangle frameBounds, Point rootPaneOrigin)`.
- Produces: package-private `static LogicalGeometryResult toLogicalGeometry(long clientXPhysical, long clientYPhysical, long clientWidthPhysical, long clientHeightPhysical, long leftPhysical, long rightPhysical, long topPhysical, long bottomPhysical, AffineTransform transform)`.
- Produces: `LogicalGeometryResult.available(): boolean`, `clientOriginLogical(): Point`, `outerBoundsLogical(): Rectangle`, and `unavailableReason(): GeometryFailureReason`. Returned AWT values are defensive copies. Unavailable results return null geometry, and successful results return a null reason.
- Produces: `GeometryFailureReason` members `TRANSFORM_UNAVAILABLE`, `TRANSFORM_UNSUPPORTED`, `FIELD_UNREPRESENTABLE`, and `OUTER_SUM_OVERFLOW`. A null transform maps to `TRANSFORM_UNAVAILABLE`. Nonfinite components, nonpositive axis scales, shear, or rotation map to `TRANSFORM_UNSUPPORTED`. Nonpositive physical client sizes, negative physical extents, or a rounded field outside the signed integer range map to `FIELD_UNREPRESENTABLE`. Invalid derived dimensions, outer coordinates, or right/bottom endpoints map to `OUTER_SUM_OVERFLOW`. Evaluate these checks in that order. Task 4 maps each member to the identically named `OriginUnavailableReason`.
- Produces: package-private `static boolean clientOriginDiffers(Point nativeClientOrigin, Point awtRootOrigin)` comparing the available logical points with `!nativeClientOrigin.equals(awtRootOrigin)`. Its callers establish both points' availability before calling.

- [ ] **Step 1: Add conversion tests before conversion logic**

Add `originObservation_scaledTwoXControl_usesPerFieldJava11Rounding`, `originObservation_nonUniformScales_applyPerAxis`, `originObservation_scaledTwoXControlOnePixelStaleRoot_remainsAvailable`, `originObservation_positiveAndNegativeHalfPixelTies_matchOpenJdk11`, `originObservation_sameLogicalRoundedPoint_matchesAcrossPhysicalRepresentations`, `originObservation_invalidTransformAndUnrepresentableFields_areUnavailable`, and `originObservation_extentCompositionOverflow_isUnavailable`.

Use this exact control call in the first test:

```java
final LogicalGeometryResult result = FrameResynchronizer.toLogicalGeometry(
        229, 235, 1200, 774, 1, 1, 22, 5,
        new java.awt.geom.AffineTransform(2, 0, 0, 2, 0, 0));
assertThat(result.available()).isTrue();
assertThat(result.clientOriginLogical()).isEqualTo(new java.awt.Point(114, 117));
assertThat(result.outerBoundsLogical()).isEqualTo(new Rectangle(114, 106, 600, 400));
```

In the 2x fixture, assert the odd top-plus-bottom decoration sum is converted from separately rounded extents and still yields height 400. Cover axis-specific nonuniform scales, positive and negative half ties, equal logical points from distinct physical values, nonfinite matrix components, nonpositive scales, shear, rotation, field saturation, negative coordinates that are representable, unrepresentable coordinates, nonpositive client sizes, dimension overflow, outer composition overflow, and right/bottom endpoint overflow.

- [ ] **Step 2: Run the focused class and record the missing conversion API**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: compilation identifies the missing `LogicalGeometryResult` and `toLogicalGeometry` declarations. The new assertions remain in the test source.

- [ ] **Step 3: Implement per-field conversion and checked geometry**

Use this representability check before converting a logical field to `int`:

```java
private static boolean isRepresentableLogicalValue(final long physical, final double scale) {
    if (!Double.isFinite(scale) || scale <= 0.0) {
        return false;
    }
    final double rounded = Math.ceil((double) physical / scale - 0.5d);
    return Double.isFinite(rounded)
            && rounded >= Integer.MIN_VALUE
            && rounded <= Integer.MAX_VALUE;
}

private static int logicalValue(final long physical, final double scale) {
    return (int) Math.ceil((double) physical / scale - 0.5d);
}
```

Apply `scaleX` to client x, client width, left, and right. Apply `scaleY` to client y, client height, top, and bottom. Reject nonfinite transform matrix components and nonzero shear/rotation before conversion. Call `isRepresentableLogicalValue` for each field before `logicalValue`. Calculate outer x/y/width/height and right/bottom endpoints using checked `long` intermediates. Reject unrepresentable coordinates, nonpositive derived sizes, overflowing dimensions, or endpoints before constructing `Point` or `Rectangle`. Use per-field conversion. Add `clientOriginDiffers(Point, Point)` with `return !nativeClientOrigin.equals(awtRootOrigin)`. In the one-pixel test assert matching `(114,117)` is false and stale `(115,117)` is true after the same successful conversion. Add the legacy `(114,107,601,401)` projection assertion to this control when Task 4 connects the reader.

- [ ] **Step 4: Run the focused conversion and legacy tests**

Run the command from Step 2.

Expected: all tests pass, including the original helper tests that pin legacy geometry behavior.

- [ ] **Step 5: Commit the converter and tests**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 2: Add Java 11 logical geometry conversion"
```

## Task 3: Decode strict frame extents and prove resource cleanup

**Implementer tier:** Standard

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-15`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:151-281`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 1's `X11GeometrySource(X11Access access)`, `NativeGeometrySource.observe(Component): NativeGeometryObservation`, `X11Access.getWindowProperty(Display, Window, Atom, NativeLong, NativeLong, boolean, Atom, AtomByReference, IntByReference, NativeLongByReference, NativeLongByReference, PointerByReference): int`, `X11Access.copyNativeLongSlots(Pointer, int): long[]`, `NativeResourceReleaser.freeProperty(Pointer): void`, and `NativeResourceReleaser.closeDisplay(Display): void`.
- Produces: package-private immutable `PropertyReply(int queryStatus, long actualType, int actualFormat, long itemCount, long bytesRemaining, boolean pointerAvailable, Pointer propertyPointer, long[] nativeLongSlots, long payloadByteLength)` with a copied slot array. A null array is accepted as malformed decoder input and maps to `TRUNCATED_DATA` after the earlier metadata checks. It is a borrowed decoder snapshot of reader-owned data. Add `RecordingX11Access.propertyReply: PropertyReply`. The fake transfers this reply's metadata/pointer through the caller-owned references and returns its copied slots from `copyNativeLongSlots`. The reader computes copied byte length as slot count times `NativeLong.SIZE`.
- Produces: `static FrameExtentsResult decodeFrameExtents(PropertyReply reply)` with `available(): boolean`, `left(): int`, `right(): int`, `top(): int`, `bottom(): int`, and `failureReason(): ExtentsFailureReason`.
- Produces: `ExtentsFailureReason` members `QUERY_FAILED`, `PROPERTY_MISSING`, `WRONG_TYPE`, `WRONG_FORMAT`, `SHORT_DATA`, `TRAILING_DATA`, `TRUNCATED_DATA`, and `OUT_OF_RANGE`. Test in this exact order. Non-success status maps to `QUERY_FAILED`, actual type zero maps to `PROPERTY_MISSING`, another type maps to `WRONG_TYPE`, non-32 format maps to `WRONG_FORMAT`, fewer than four items maps to `SHORT_DATA`, more than four items or nonzero remaining bytes maps to `TRAILING_DATA`, unavailable/null pointer or fewer than four complete copied native-long slots maps to `TRUNCATED_DATA`, and any unsigned low-32-bit extent above `Integer.MAX_VALUE` maps to `OUT_OF_RANGE`. Success has a null reason. `QUERY_FAILED` and `PROPERTY_MISSING` map to top-level `EXTENTS_UNAVAILABLE`. All other decoder failures map to `EXTENTS_INVALID`.
- Produces: `static void closeNativeResources(Pointer property, Display display, NativeResourceReleaser releaser)`. It releases each owned resource once, catches each cleanup exception independently, and closes the display even if pointer release throws. The production reader calls it from its `finally` block using the caller-owned pointer reference populated by `getWindowProperty`.

- [ ] **Step 1: Add property decoder and production cleanup tests**

Use this success fixture in `frameExtentsDecoder_zeroCardinalArray_isValid`:

```java
final PropertyReply reply = new PropertyReply(
        0, 6L, 32, 4, 0, true, new com.sun.jna.Pointer(1L),
        new long[] { 0L, 0L, 0L, 0L },
        4L * com.sun.jna.NativeLong.SIZE);
final FrameExtentsResult result = FrameResynchronizer.decodeFrameExtents(reply);
assertThat(result.available()).isTrue();
assertThat(result.left()).isZero();
assertThat(result.right()).isZero();
assertThat(result.top()).isZero();
assertThat(result.bottom()).isZero();
```

Add `frameExtentsDecoder_zeroCardinalArray_isValid`, `frameExtentsDecoder_invalidPropertyClasses_areUnavailable`, `frameExtentsDecoder_everyReturnedPointerAndDisplay_isReleasedExactlyOnce`, and `originObservation_invalidExtents_keepsLegacyOuterResultIndependent`.

The invalid-property matrix covers missing property, failed status, wrong actual type, formats 8 and 16, fewer than four items, more than four items, nonzero bytes remaining, null data, fewer than four native-long slots, and unsigned low-32-bit value greater than `Integer.MAX_VALUE`. Construct every malformed input with the same `PropertyReply` signature and change one field per case. Assert each exact reason from the mapping above.

For `frameExtentsDecoder_everyReturnedPointerAndDisplay_isReleasedExactlyOnce`, set `RecordingX11Access.propertyReply`, invoke `new X11GeometrySource(recordingAccess).observe(component)` on the EDT, and assert the recorded reader calls and cleanup counts. Run success and every malformed reply, property query throwing after assigning its pointer, slot-copy/decoder failures, and native acquisition failures before and after display opening. An opened display closes once. A returned nonnull pointer frees once. A resource never acquired has zero releases. Include a `freeProperty` exception and assert `closeDisplay` still occurs once. The production reader path supplies the assertions' evidence. Assert missing/query-failed/wrong-format/short replies keep legacy zero extents, while wrong type and trailing property data still use the first four values whenever the baseline status, format, pointer, and item-count conditions pass.

- [ ] **Step 2: Run the focused class and record the missing decoder API**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: compilation reports the missing reply/result/decoder seam. Do not weaken the cleanup or malformed-property assertions.

- [ ] **Step 3: Implement strict decoding and exact resource ownership**

Implement `decodeFrameExtents(PropertyReply)` as a pure decoder with the exact reason order above. It accepts only status `Success`, `XA_CARDINAL`, format 32, exactly four items, zero bytes remaining, a nonnull pointer, complete native-long slots, and four unsigned low-32-bit values in `0..Integer.MAX_VALUE`. Valid all-zero extents are available. Derive the strict and baseline lenient extents independently from the same copied property reply. In `X11GeometrySource`, allocate `PointerByReference` before the property call, retain it through copying/decoding, and release its value plus the opened display in the reader's `finally` block. Ownership stays in the reader even when a native call populates the pointer and then throws. Remove the extracted inline pointer release when installing the single `finally` owner. Preserve swallowed cleanup exceptions. Populate strict extent fields and failure reasons in `observe(Component)` now. For valid extents, strict logical fields stay unavailable with `TRANSFORM_UNAVAILABLE` until Task 4 connects the converter. Preserve a usable legacy rectangle on strict property rejection whenever the baseline query would return one.

- [ ] **Step 4: Run the focused property, cleanup, conversion, and helper tests**

Run the command from Step 2.

Expected: all tests pass and cleanup counters equal one for each owned resource on every tested path.

- [ ] **Step 5: Commit the decoder and tests**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 3: Validate X11 frame extent properties"
```

## Task 4: Acquire combined native geometry and preserve the legacy result

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:105-281`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: `X11GeometrySource(X11Access access)` and `NativeGeometrySource.observe(Component): NativeGeometryObservation` from Task 1. `X11Access` provides shell lookup, display open/close, default root, translation, geometry, property query/copy/release, and transform capture with the exact signatures in Task 1. `RecordingX11Access.calls` and its captured arguments expose reader call order and display object identity.
- Consumes: `static LogicalGeometryResult toLogicalGeometry(long clientXPhysical, long clientYPhysical, long clientWidthPhysical, long clientHeightPhysical, long leftPhysical, long rightPhysical, long topPhysical, long bottomPhysical, AffineTransform transform)` from Task 2 and `static FrameExtentsResult decodeFrameExtents(PropertyReply reply)` from Task 3.
- Produces: one strict `NativeGeometryObservation` constructed with Task 1's complete field constructor. Shell/root identity, translation, `XGetGeometry`, property data, and transform come from one display and shell acquisition. Its `legacyOuterBounds(): Rectangle` remains independent.
- Produces: `static Rectangle getNativeWindowBounds(Component component)` as the legacy-result compatibility projection of the production reader.
- Produces: first-failure propagation in acquisition order. Toolkit, null component, shell lookup/zero shell, display open, translation, and geometry failures map respectively to `TOOLKIT_NOT_X11`, `COMPONENT_NULL`, `SHELL_UNAVAILABLE`, `DISPLAY_OPEN_FAILED`, `TRANSLATE_FAILED`, and `GET_GEOMETRY_FAILED`. Each operation's thrown failure maps to the same reason as its failed result. A default-root failure maps to `TRANSLATE_FAILED`. Then test `ROOT_MISMATCH`, Task 3's property reasons, and Task 2's conversion reasons. A thrown property/copy operation maps to `EXTENTS_UNAVAILABLE`, and a thrown transform acquisition maps to `TRANSFORM_UNAVAILABLE`. Native acquisition failure preserves the corresponding baseline null result. Strict property, root, and transform/conversion failures preserve any independently computed legacy result.

- [ ] **Step 1: Add combined-query tests against the port from Task 1**

Add `nativeGeometryObservation_usesOneShellAndDisplayForAllFields`, `nativeGeometryObservation_rootMismatch_preservesLegacyResult`, `nativeGeometryObservation_translationAndGeometryFailures_followLegacyNullBehavior`, and `originObservation_nonzeroNativeDecorations_ignoreAwtInsets`. Instantiate the real `X11GeometrySource` with `RecordingX11Access`. Script shell ID 41, translation root ID 7, geometry root ID 7, physical client origin `(229,235)`, dimensions `1200x774`, extents `(left=1,right=1,top=22,bottom=5)`, and scale 2x. Invoke `observe(component)` and assert strict client origin `(114,117)`, strict outer `(114,106,600,400)`, and legacy outer `(114,107,601,401)` separately. Assert call order `shell`, `openDisplay`, `defaultRoot`, `translate`, `geometry`, `internAtom`, `getWindowProperty`, `copyNativeLongSlots`, `transform`, `freeProperty`, `closeDisplay`, the identical opened `Display` object at every native call, shell 41 at translation/geometry/property calls, translation destination root 7, property offset zero/length four/false/AnyPropertyType, and exactly-once cleanup. The `ScriptedNativeGeometry` observation queue remains the listener-test seam. For root mismatch, invalid extents, unsupported transforms, and unrepresentable strict data, assert the legacy result remains available whenever the original query would produce one. For translation/geometry failures assert the legacy result is null. Give the fixture unrelated AWT insets and assert the strict result uses only EWMH extents.

- [ ] **Step 2: Run the focused class and confirm a behavioral mismatch**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the tests compile against Task 1's `X11GeometrySource(X11Access)` reader and fail the strict availability/converted-field assertions. Already passing display/shell and cleanup assertions continue to guard the reader. A compile failure invalidates this behavioral red result.

- [ ] **Step 3: Implement same-shell acquisition**

Use one shell and one display for `XTranslateCoordinates`, `XGetGeometry`, `_NET_FRAME_EXTENTS`, and transform capture. Query the property with offset zero, length four, `delete=false`, and `AnyPropertyType`. Require translation destination root and returned geometry root to agree for strict availability. Populate strict geometry only after strict property and conversion checks pass. Preserve baseline behavior independently. A non-X11 toolkit, null component, missing shell, failed display open, failed translation, failed `XGetGeometry`, implausible physical outer size below 100, or an exception outside the baseline extents-reader catch yields legacy `null`. Missing/query-failed/wrong-format/short property data retains baseline zero extents. Wrong-type or trailing-data replies retain the baseline first-four-values calculation when its status/format/pointer/count checks pass. A property query/copy exception retains the extents reader's zero fallback. Missing/nonpositive scale retains scale-one fallback. Legacy integer sums, `Math.round`, and implausible-size checks keep their baseline semantics. A strict root/property/transform failure preserves the legacy rectangle whenever that independent calculation succeeds.

- [ ] **Step 4: Run focused combined-observation and helper tests**

Run the command from Step 2.

Expected: every original helper assertion and all four combined-query tests pass.

- [ ] **Step 5: Commit combined geometry acquisition**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 4: Observe native client and outer geometry together"
```

## Task 5: Enforce ordered notification history and actual-state fences

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: `FrameResynchronizer(JFrame eventSource, FramePort framePort, NativeGeometrySource geometrySource, OneShotScheduler scheduler)`, `FramePort.extendedState(): int`, `bounds(): Rectangle`, `setBounds(Rectangle): void`, `validate(): void`, `NativeGeometrySource.legacyOuterBounds(Component): Rectangle`, and the real `windowStateChanged(WindowEvent): void` entry point. The startup fixture supplies `changeState(int oldState, int newState, int actualState): void` and `assertNotificationHistory(boolean anchored, int acceptedState): void`.
- Produces: `NotificationHistory` with `boolean anchored` and `int acceptedState`, separate from `lastKnownWindowState` and `normalBounds`; initialize `acceptedState` from the actual state for diagnostics but leave `anchored=false`.
- Produces: accepted-event ordering that advances history before checking `framePort.extendedState()`. An actual-state mismatch permits zero geometry work but does not undo the admitted history edge.
- Produces: `static boolean isFullRestore(int oldState, int newState, int actualState, boolean isX11Toolkit)` requiring X11, both maximized bits in `oldState`, no iconified bit in `oldState`, `newState == Frame.NORMAL`, and actual state exactly `Frame.NORMAL`. Task 5 exposes this classification for Task 7's episode entry.

- [ ] **Step 1: Add real listener-entry tests for startup and rejected edges**

Add `windowOpened_normalBeforeQueuedRestore_preservesProvisionalHistory`, `windowStateChanged_silentStartupMaximizeBeforePeerCreation_acceptsFirstRestore`, `windowStateChanged_silentStartupMaximizeWithExistingHiddenPeer_acceptsFirstRestore`, `windowStateChanged_unchangedFirstNotification_doesNotAnchor`, `windowStateChanged_supersededFirstEdge_advancesHistoryWithoutGeometryWork`, `windowStateChanged_queuedMaximizeRestorePair_usesNotificationOrder`, `windowStateChanged_duplicateRestoreAfterAnchor_isRejected`, `windowStateChanged_incompatibleOldState_isRejectedWithoutReseeding`, `windowStateChanged_staleRestoreBeforeComponentCallback_usesCurrentNativePosition`, and `windowStateChanged_iconifiedPartialAndNonX11_doNotStartOriginEpisode`.

The startup restore test uses a real listener entry:

```java
fixture.changeState(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL);
fixture.assertNotificationHistory(true, Frame.NORMAL);
assertThat(fixture.geometry.strictReadCount()).isZero();
```

For the new-peer case, install while normal, silently set full-maximized state before creating the peer, create/show the peer, and deliver the first changing restore event. For the existing-hidden-peer case, create its peer while hidden before silently changing state and showing. Also deliver `windowOpened` while actual state is normal before the queued restore. Verify unchanged edges stay unanchored, superseded edges advance accepted state with zero geometry/request/normal-bounds work, and later compatible edges are accepted. Duplicate and incompatible edges leave history and reflected `normalBounds` unchanged. At this task's gate every added startup test expects zero strict-origin reads. Task 7 updates those added tests to the approved one-immediate-triple expectations when it connects episode entry. For stale restore, AWT/current native position is B while remembered `normalBounds` is A, and no request targets A. Iconified, partial-maximized, and non-X11 cases retain zero state-triggered origin work.

- [ ] **Step 2: Run the focused class and verify failures are behavioral**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the new entry-point tests compile and fail on listener state-history/read/request assertions. Keep the existing helper assertions intact.

- [ ] **Step 3: Implement provisional history and current-state gating**

Implement the event-admission sequence directly in `windowStateChanged`:

```java
if (oldState == newState) return;
if (!notificationHistory.anchored) {
    notificationHistory.acceptedState = oldState;
    notificationHistory.anchored = true;
}
else if (oldState != notificationHistory.acceptedState) {
    return;
}
notificationHistory.acceptedState = newState;
if (framePort.extendedState() != newState) return;
```

After this fence, evaluate and expose `isFullRestore(oldState, newState, framePort.extendedState(), geometrySource.isX11Toolkit())`. Origin-episode invocation belongs to Task 7. This task implements admission, actual-state gating, classification, and the current-native legacy restore branch. When current native bounds are available, evaluate `needsNormalWindowResynchronization` against those bounds, issue a request only when its predicate requires one, and preserve the existing normal-bounds update timing. Use the remembered-normal-bounds fallback only when the current native result is unavailable.

- [ ] **Step 4: Run the focused state-history and helper tests**

Run the command from Step 2.

Expected: all named startup, queued-order, rejection, iconified/partial/non-X11, current-position, and original helper assertions pass. D1's first changing restore is accepted.

- [ ] **Step 5: Commit notification history**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 5: Fence frame geometry by accepted state history"
```

## Task 6: Implement bracketed native/AWT/native observations

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 1's `NativeGeometrySource.observe(Component): NativeGeometryObservation`, `FramePort.awtSnapshot(): AwtSnapshot`, `OneShotScheduler.nanoTime(): long`, `FrameFixture.availableObservation(Point clientOrigin, Rectangle outerBounds): NativeGeometryObservation`, and `RecordingFramePort.enqueueSnapshots(AwtSnapshot... snapshots): void`. `AwtSnapshot(Rectangle frameBounds, Point rootPaneOrigin)` and the complete immutable `NativeGeometryObservation` constructor from Task 1 supply scripted values. Observations expose `originAvailable(): boolean`, `originUnavailableReason(): OriginUnavailableReason`, `clientOriginLogical(): Point`, `outerBoundsLogical(): Rectangle`, `legacyOuterBounds(): Rectangle`, and same-named primitive/transform accessors.
- Produces: package-private `OriginTriple observeOrigin()` that performs N1, one AWT snapshot, then N2 on the EDT. A call returns one complete observation result even when a source is unavailable. Task 7's episode charges its count before invoking this method.
- Produces: immutable `OriginTriple` with `nativeBefore(): NativeGeometryObservation`, `awtSnapshot(): AwtSnapshot`, `nativeAfter(): NativeGeometryObservation`, `sampleNanos(): long`, `qualified(): boolean`, and `failureReason(): OriginUnavailableReason`. `sampleNanos` is captured after N2 through `OneShotScheduler.nanoTime()`. `qualified()` requires an available root, stable native target, usable legacy outer geometry, and exact strict-native/AWT outer agreement. Successful qualification has a null reason.
- Produces: first-failure selection for a triple. Propagate N1's native failure, then N2's native failure. Otherwise report `NATIVE_OBSERVATION_CHANGED` for unequal native target fields, `AWT_ROOT_UNAVAILABLE` for failed/missing root lookup, `LEGACY_OUTER_UNAVAILABLE` for a null N2 legacy rectangle, and `AWT_OUTER_MISMATCH` for unequal strict/AWT outer rectangles or an unmet legacy size/position predicate. Evaluate in that order while still performing all three reads.
- Produces: `static boolean sameNativeTarget(NativeGeometryObservation first, NativeGeometryObservation second)` comparing shell, translation root, geometry root, client position/size, extent validity/values, and all transform components. The AWT root is evaluated by `clientOriginDiffers(Point nativeClientOrigin, Point awtRootOrigin): boolean` from Task 2 after qualification.

- [ ] **Step 1: Add bracket-order and geometry qualification tests**

Add direct deterministic tests for this exact call sequence:

```java
final NativeGeometryObservation nativeObservationA = fixture.availableObservation(
        new java.awt.Point(114, 117), new Rectangle(114, 117, 600, 400));
final NativeGeometryObservation nativeObservationB = fixture.availableObservation(
        new java.awt.Point(115, 117), new Rectangle(115, 117, 600, 400));
fixture.geometry.enqueueStrict(nativeObservationA, nativeObservationB);
fixture.frame.enqueueSnapshots(new AwtSnapshot(
        new Rectangle(114, 117, 600, 400), new java.awt.Point(114, 117)));
final OriginTriple triple = fixture.listener.observeOrigin();
assertThat(triple.failureReason()).isEqualTo(OriginUnavailableReason.NATIVE_OBSERVATION_CHANGED);
assertThat(fixture.geometry.strictReadCount()).isEqualTo(2);
assertThat(fixture.frame.awtSnapshotCount).isEqualTo(1);
```

Build variants for N1/A/N2 call order, one AWT snapshot, same shell/target stability, mismatch behavior, native position/size/extent/transform changing between N1 and N2, unavailable strict native geometry, unavailable root-pane origin, exact AWT/native outer mismatch, nonzero decorations with unrelated AWT insets, and root-pane lookup failure. Assert N2 still occurs after an unavailable AWT origin. A same-size move test changes only native x/y between N1 and N2, holds client/frame dimensions fixed, and asserts `NATIVE_OBSERVATION_CHANGED`. Assert strict outer geometry must exactly equal AWT frame bounds, while the existing four-pixel legacy comparison remains separate.

- [ ] **Step 2: Run the new triple tests and record the missing method/assertion**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the first run reports the missing `observeOrigin()`/`OriginTriple` API. After adding those declarations, retain the exact call-order and failure-reason assertions through implementation and the green run.

- [ ] **Step 3: Implement one ordered triple and strict comparisons**

Read native N1, call `awtSnapshot()` once, then read native N2. Catch root-pane lookup failures in the production frame adapter and return an unavailable root in the snapshot. Always perform N2. Compare all target identity/geometry/extent/transform values exactly. Require strict native outer rectangle equal to the snapshot frame rectangle and preserve the independent legacy tolerance check. Keep the root comparison separate. `observeOrigin()` returns the triple and leaves generation accounting to Task 7, which charges before N1.

- [ ] **Step 4: Run focused triple, query, conversion, and helper tests**

Run the command from Step 2.

Expected: exact call order, counts, and all existing compatibility assertions pass.

- [ ] **Step 5: Commit N/A/N observation support**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 6: Bracket native geometry with AWT origin samples"
```

## Task 7: Connect bounded restore observation and refresh capacity

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 5's `static boolean isFullRestore(int oldState, int newState, int actualState, boolean isX11Toolkit)` and accepted notification history, Task 6's `OriginTriple observeOrigin()`, `OriginTriple.qualified(): boolean`, `sampleNanos(): long`, and `static boolean sameNativeTarget(NativeGeometryObservation first, NativeGeometryObservation second)`.
- Consumes: Task 2's `static boolean clientOriginDiffers(Point nativeClientOrigin, Point awtRootOrigin)`, Task 1's `OneShotScheduler.schedule(TimerLane lane, int delayMillis, Runnable callback): TimerHandle`, `nanoTime(): long`, `TimerHandle.stop(): void`, and `ManualOneShotScheduler.fireNextEarly(TimerLane): void`.
- Produces: per-restore object-identity `Generation`, episode states `CLOSED`, `OBSERVING`, and `REFRESH_ISSUED`, candidate target, triple count, callback count, and one-pair flag. The `REFRESH_ISSUED` state becomes reachable when Task 8 adds the pair.
- Produces: package-private `FrameResynchronizer.currentGeneration(): Generation`, returning the latest generation, including its closed result, and `Generation.isActive(): boolean`, `observationCount(): int`, `callbackCount(): int`, `candidateTarget(): NativeGeometryObservation`, `refreshIssued(): boolean`, and `closeReason(): CloseReason` for same-package assertions.
- Produces: `CloseReason` values `CONVERGED`, `EXHAUSTED`, `ICONIFIED`, `MAXIMIZED`, `STATE_LEFT_NORMAL`, and `MOVED`, plus `void closeOriginEpisode(CloseReason reason)`. Each closed generation records one reason, invalidates its active token, and stops its origin handle.
- Produces: `static boolean hasRefreshCapacity(int observationCount)` equal to `observationCount >= 0 && observationCount <= 9`. It reserves two remaining triples under the eleven-triple cap. Task 8 calls it before the final and post-refresh checks.
- Produces: episode entry before the retained restore branch and reuse of immediate triple N2's `legacyOuterBounds(): Rectangle` in that branch. Deferred origin callbacks perform origin work. The legacy lane keeps its separate ownership.

- [ ] **Step 1: Add timer and exact budget boundary tests**

Add `windowStateChanged_matchingOrigins_convergeWithoutBoundsRequests`, `windowStateChanged_permanentUnavailability_exhaustsAtEleven`, `windowStateChanged_staleTargetEligibleAtTen_exhaustsWithoutRefresh`, `windowStateChanged_transientSizeMismatch_defersAndConsumesBudget`, `originTimer_earlyCallback_consumesTripleWithoutQualifyingSecondTick`, `originRefreshCapacity_reservesTwoTriplesAtNineAndRejectsTen`, and `originTimer_andLegacyTimer_haveIndependentOwnership`. Add the successful delayed-availability and count-nine pair/convergence tests in Task 8.

Update Task 5's added admissible startup/queued-restore tests to assert one immediate triple, two native reads, one AWT snapshot, one pending origin timer, and zero requests when frame/native geometry agree. Keep unchanged, superseded, duplicate, incompatible, partial, iconified, and non-X11 edge counts at zero. Supply complete native observations using Task 1's constructor or `availableObservation(Point, Rectangle)` helper.

Use the real restore entry point and manual scheduler. Matching origins produce exactly 2 triples, 4 native reads, 2 AWT snapshots, and zero origin requests. Permanent unavailability produces exactly 11 triples, 22 native reads, 11 snapshots, zero requests, and exhausted closure.

For count ten, call `queueUnavailableTriples(8)` and `queueStableTriples(2, clientPoint, staleRoot, outerBounds)`, where each triple supplies both bracketed native reads. Advance the manual clock at least 200 ms between available qualification triples. Assert exactly 10 triples, 20 native reads, 10 snapshots, zero requests, zero pairs, zero origin validations, exhausted closure, and no pending callback. Manually invoke the stopped callback and deliver component events, then assert unchanged origin counts. The pure capacity test asserts `hasRefreshCapacity(9)` true and `hasRefreshCapacity(10)` false.

For the early callback, queue three qualified matching-origin triples. Deliver a restore at time zero, invoke `fireNextEarly(TimerLane.CLIENT_ORIGIN)` while time is still zero, and assert two charged triples, four native reads, two snapshots, zero requests, and an active generation. Assert one successor is pending with `dueNanos(CLIENT_ORIGIN) - nanoTime() == 200_000_000L`. Fire that successor normally at 200 ms and assert convergence on triple three. Transient size mismatch consumes a triple and requires two subsequent stable matching-origin observations. Firing/stopping one timer lane leaves the other lane's handle and callback intact.

- [ ] **Step 2: Run the focused class and record exact boundary failures**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the episode-entry tests initially fail on the missing immediate triple, the early-fire test fails until interval enforcement exists, and the capacity test fails until its predicate reserves both checks. This task's gate covers observation, exhaustion, qualification timing, and capacity.

- [ ] **Step 3: Implement episode generation and budget reservation**

Connect `isFullRestore` to episode entry before the retained restore branch. Charge one immediate triple and reuse N2's legacy rectangle in that branch, preserving current-native selection and normal-bounds ownership. Schedule at most one 200 ms origin callback at a time and at most ten callbacks per episode. Check generation identity and active state before any frame/native read. Charge every triple before N1. Two qualified equal targets need at least 200 ms separation. A live early callback still charges one triple and schedules its successor for 200 ms after its actual invocation time.

Matching origins close as converged after temporal qualification. Unavailable or changing geometry consumes budget and stays pending. Retire distinct positions and non-normal state transitions. For a qualified stale root, evaluate `hasRefreshCapacity(observationCount)`. Insufficient capacity closes exhausted immediately, making count ten terminal. At this task's stage, a stale target with capacity stays in `OBSERVING` and schedules its next bounded observation. Task 8 replaces that eligible branch with the final check and effective pair. The completed Task 7 gate exercises matching-origin, unavailable, early-fire, count-ten, and pure capacity behavior. It requires zero pairs. The count-nine successful-pair gate belongs to Task 8.

- [ ] **Step 4: Run all episode, timer, startup, and helper tests**

Run the command from Step 2.

Expected: the focused suite passes through this task's observation/capacity stage, including one immediate triple for each admitted startup restore, the early-fire timing case, exact count-ten exhaustion, and zero work from stale callbacks. The pure count-nine capacity assertion passes.

- [ ] **Step 5: Commit bounded restore episodes**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 7: Bound restored-frame origin observations"
```

## Task 8: Apply one effective position-safe refresh and handle movement

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 7's `Generation.isActive(): boolean`, `observationCount(): int`, `candidateTarget(): NativeGeometryObservation`, `refreshIssued(): boolean`, `closeReason(): CloseReason`, `FrameResynchronizer.currentGeneration(): Generation`, `static boolean hasRefreshCapacity(int observationCount)`, and `void closeOriginEpisode(CloseReason reason)`.
- Consumes: Task 6's `OriginTriple observeOrigin()`, `qualified(): boolean`, `nativeAfter(): NativeGeometryObservation`, `awtSnapshot(): AwtSnapshot`, and `static boolean sameNativeTarget(NativeGeometryObservation first, NativeGeometryObservation second)`.
- Consumes: Task 1's `FramePort.bounds(): Rectangle`, `FramePort.setBounds(Rectangle): void`, and `FramePort.validate(): void`, and Task 2's `static boolean clientOriginDiffers(Point nativeClientOrigin, Point awtRootOrigin)`.
- Produces: package-private `void refreshClientOrigin(Rectangle exactTarget, Generation generation)` that issues at most one pair and preserves exact original x/y/width/height unless a distinct move retires the target.
- Produces: zero requests if movement is seen before the pair, one request and no restoration if a move is exposed between pair requests, and no compensation if a distinct target is seen after the pair. A still-stale post-pair root stays pending through the remaining bounded observations, with `refreshIssued()` preventing a second pair.

- [ ] **Step 1: Add principal refresh and movement tests**

Add `windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent`, `windowStateChanged_delayedAvailability_requiresTwoAvailableTicks`, `windowStateChanged_originAvailableAfterFirstCheck_qualifiesOnlyAfterTwoStableTicks`, `windowStateChanged_staleTargetEligibleAtNine_completesWithinEleven`, `windowStateChanged_finalCheckMatchedRoot_closesWithoutRefresh`, `windowStateChanged_sameSizeMoveBetweenNativeSamples_retiresEpisode`, `windowStateChanged_moveAtFinalCheck_retiresBeforeAnyRequest`, `windowStateChanged_moveBetweenPairRequests_skipsRetiredTargetRequest`, `windowStateChanged_moveAfterPair_retiresWithoutCompensatingRequest`, and `windowStateChanged_maximumWidth_usesOnePixelDecrease`.

For delayed availability, queue one unavailable immediate triple, then three identical stale-root triples for qualification one, qualification two, and final check. Supply the post-pair triple with two copies of `availableObservation(clientOrigin, outerBounds)` through `enqueueStrict`, and let its AWT snapshot read the current fake root. Keep that root stale until `afterSetBounds` observes both exact pair requests in order. Assert zero pairs after the first available callback. After the second available callback, which is at least 200 ms later, require 5 triples, 10 native reads, 5 snapshots, the exact two requests, one validation, and convergence.

For count nine, queue seven unavailable triples and three identical stale-root triples for the two qualification observations and final check. Supply only the post-check native observations in advance. The post-check AWT snapshot reads the fake root, which changes to matching only after the exact pair completes. The available qualification ticks are at least 200 ms apart. Require eligibility at count nine, a still-stale final check at count ten, the exact width pair, and convergence at count eleven with 22 native reads, 11 snapshots, one pair, one validation, exact final bounds, and no pending origin callback. Manually invoke the stopped callback and deliver delayed component events, then assert unchanged origin counts. Run this together with Task 7's count-ten exhausted case.

For the same-size N1/N2 move case, establish a candidate on the immediate triple, then change only client x/y between the next bracketed native observations. Keep client size and AWT frame size fixed, and assert retirement with zero pair requests. The principal test enters through `windowStateChanged`, starts maximized, restores with equal exact AWT/native outer rectangles and one-pixel stale root, and delivers no component event. After two qualifying observations and the final check, assert four triples, eight native reads, four AWT snapshots, the ordered exact width pair, one `validate()`, exact original final bounds, post-refresh convergence, and stopped origin timer. Run `windowStateChanged_matchingOrigins_convergeWithoutBoundsRequests` with this same principal geometry and a matching initial root. It requires exactly two triples, four native reads, two snapshots, zero requests, and convergence without a component event. In the matched-final-root test assert the third triple observes convergence with zero requests. At final-check movement assert zero requests. During pair movement use `afterSetBounds` to change x/y after request one and assert one request, no request to the old target, no validation, and a retired generation. After-pair movement asserts no compensating request. Maximum width asserts width decreases once then returns to exactly `Integer.MAX_VALUE` with the original x/y/height.

The principal regression uses the Task 1 seam and primitive fake counters throughout. Keep this method compilable with that seam on the pre-correction baseline, including its first behavioral immediate-read assertion. Its AWT root changes only after the real recorded request pair, and its diagnostic request assertion exposes exhausted counts during the suppressed-refresh mutation.

```java
@Test
public void windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent()
        throws Exception {
    final FrameFixture fixture = FrameFixture.create(Frame.MAXIMIZED_BOTH, true);
    try {
        runOnEdt(new ThrowingRunnable() {
            @Override
            public void run() {
                final Rectangle target = new Rectangle(114, 117, 600, 400);
                final Rectangle intermediate = new Rectangle(114, 117, 601, 400);
                final java.awt.Point client = new java.awt.Point(114, 117);
                fixture.frame.currentBounds = new Rectangle(target);
                fixture.frame.rootPaneOrigin = new java.awt.Point(115, 117);
                final NativeGeometryObservation observation = fixture.availableObservation(client, target);
                for (int read = 0; read < 22; read++) {
                    fixture.geometry.enqueueStrict(observation);
                }
                fixture.frame.afterSetBounds = requested -> {
                    if (fixture.frame.boundsRequests.size() == 2
                            && intermediate.equals(fixture.frame.boundsRequests.get(0))
                            && target.equals(fixture.frame.boundsRequests.get(1))) {
                        fixture.frame.rootPaneOrigin = new java.awt.Point(client);
                    }
                };
                fixture.changeState(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL);
                assertThat(fixture.geometry.strictReadCount()).isEqualTo(2);
                assertThat(fixture.frame.boundsRequests).isEmpty();
                fixture.fireOriginCallbacks(10);
                assertThat(fixture.frame.boundsRequests)
                        .as("requests after native=%s, snapshots=%s, root=%s, pending=%s",
                                fixture.geometry.strictReadCount(), fixture.frame.awtSnapshotCount,
                                fixture.frame.rootPaneOrigin,
                                fixture.scheduler.hasPending(TimerLane.CLIENT_ORIGIN))
                        .containsExactly(intermediate, target);
                assertThat(fixture.frame.validateCount).isEqualTo(1);
                assertThat(fixture.frame.currentBounds).isEqualTo(target);
                assertThat(fixture.frame.rootPaneOrigin).isEqualTo(client);
                assertThat(fixture.geometry.strictReadCount()).isEqualTo(8);
                assertThat(fixture.frame.awtSnapshotCount).isEqualTo(4);
                assertThat(fixture.scheduler.hasPending(TimerLane.CLIENT_ORIGIN)).isFalse();
            }
        });
    }
    finally {
        fixture.dispose();
    }
}
```

- [ ] **Step 2: Run the focused class and observe red behavioral assertions**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: tests compile and the principal pair/request/convergence assertion fails before the effective refresh exists. Movement assertions fail on their expected request counts.

- [ ] **Step 3: Implement final check, exact pair, and movement fences**

Replace Task 7's eligible-stale-target scheduling branch with the capacity-guarded final check and refresh. Before a pair, run a full final N/A/N triple and recheck active generation, actual normal state, shell, position, size, extents, transform, exact AWT/native outer rectangle, and still-stale root. Capture the exact current bounds, require equality with `exactTarget`, mark the one refresh issued, and retain both target and intermediate geometry. Issue this width-only pair with its movement fence:

```java
final Rectangle original = framePort.bounds();
final int intermediateWidth = original.width == Integer.MAX_VALUE
        ? original.width - 1
        : original.width + 1;
framePort.setBounds(new Rectangle(original.x, original.y, intermediateWidth, original.height));
final Rectangle afterIntermediate = framePort.bounds();
if (afterIntermediate.x != original.x || afterIntermediate.y != original.y) {
    closeOriginEpisode(CloseReason.MOVED);
    return;
}
framePort.setBounds(new Rectangle(original));
framePort.validate();
```

After the completed pair, perform the required post-refresh N/A/N triple. If movement is seen before pair issue, close with zero requests. If a move is exposed after request one, do not issue request two. Never issue a second pair or a request to a retired target.

- [ ] **Step 4: Run principal, movement, count-edge, and helper tests**

Run the command from Step 2.

Expected: the principal test converges with exact requested bounds, movement tests never request a retired position, count nine succeeds through triple eleven, and count ten exhausts without a pair.

- [ ] **Step 5: Commit the refresh and movement behavior**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 8: Refresh X11 origin with a position-safe bounds pair"
```

## Task 9: Close generations and preserve the complete legacy event path

**Implementer tier:** Advanced

**Files:**

- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:301-463`
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:262-263`

**Interfaces:**

- Consumes: Task 5's `isFullRestore(int oldState, int newState, int actualState, boolean isX11Toolkit): boolean` and admitted notification history, Task 6's `OriginTriple observeOrigin()`, Task 7's `currentGeneration(): Generation` and `closeOriginEpisode(CloseReason reason): void`, and Task 8's `refreshClientOrigin(Rectangle exactTarget, Generation generation): void`. The timer seams are `schedule(TimerLane lane, int delayMillis, Runnable callback): TimerHandle`, `TimerHandle.stop(): void`, and `ManualOneShotScheduler.fireStoppedLast(TimerLane lane): void`. The real listener callbacks are `componentMoved(ComponentEvent): void` and `componentResized(ComponentEvent): void`.
- Produces: permanently closed generations on convergence, exhaustion, iconification, accepted maximize transition, actual state leaving normal, or distinct observed position.
- Produces: zero origin reads/requests for stale callbacks and delayed component/configure events after closure.
- Produces: legacy component and deferred timer callbacks that continue baseline outer-only work and never call origin observation.

- [ ] **Step 1: Add closure and legacy compatibility assertions**

Add `windowStateChanged_componentEventsDuringRefresh_doNotRestartOriginEpisode`, `windowStateChanged_delayedIntermediateAndFinalEventsAfterClosure_addNoOriginWork`, `originTimer_staleCallbackAfterAnyClosure_returnsBeforeSampling`, and `componentMoved_legacyOuterMismatch_retainsFourPixelAndCurrentNativeBehavior`.

Deliver intermediate- and final-width component events while the pair is pending, after convergence, and after exhaustion. Assert pending self-generated events do not become a target or issue a second pair. After closure assert delayed events add zero origin triples, zero origin requests, and zero callbacks. Manually invoke stopped callbacks after convergence, exhaustion, move, and supersession and assert they return before frame/native reads. For the legacy component mismatch test, assert the established four-pixel helper and current-native rectangle behavior exactly. Keep the original 31 helper tests unchanged.

- [ ] **Step 2: Run the focused class and record any closure failure by counter**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: any missing generation fence is exposed as an increase in recorded origin read, timer, request, or normal-bounds counts. Do not replace callback invocation with a no-op fake.

- [ ] **Step 3: Implement closure and keep origin sampling out of legacy callbacks**

On each close reason increment/invalidate the generation, stop only the origin timer, and retain closed state until a new accepted full restore. Validate callback ownership before all sampling. Keep component events and the legacy timer on the old outer path only. Reuse the immediate restore triple's N2 legacy outer rectangle for the state-triggered branch. Use remembered normal bounds only when current native geometry is unavailable. Preserve `normalBounds` update timing and do not let a stale restore request a retired position.

- [ ] **Step 4: Run the complete focused class**

Run:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: all focused tests pass, including the 31 original helper assertions, every specified listener test, exact budget boundaries, movement races, and stale-event/callback tests.

- [ ] **Step 5: Commit legacy and closure integration**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git commit -m "Task 9: Preserve legacy geometry while closing origin episodes"
```

## Task 10: Prove the principal regression against pre-correction behavior

**Implementer tier:** Advanced

**Files:**

- Create: `/tmp/freeplane-x11-pre-correction/` (detached baseline worktree and generated build outputs)
- Modify: `/tmp/freeplane-x11-pre-correction/freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-463` (disposable seam scaffold)
- Modify: `/tmp/freeplane-x11-pre-correction/freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263` (disposable principal regression and fakes)
- Create directory: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/probes/`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/probes/pre-correction-control.md`

**Interfaces:**

- Consumes: `windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent`, the Task 1 port constructor/fakes, and the final regression method from Task 8.
- Produces: a report of baseline OID, disposable source/test diff, exact command, exit code, first behavioral assertion, actual/expected values, and worktree removal.
- Produces: no changes in product source/test files and no files in the active integration worktree.

- [ ] **Step 1: Create the baseline control copy and add only the seam plus principal test**

From the integration worktree, create the external probe directory before writing its first receipt, then create `/tmp/freeplane-x11-pre-correction`:

```sh
mkdir -p /data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/probes
git worktree add --detach /tmp/freeplane-x11-pre-correction 25f7e70756c7d93b11ee9061a4134f61324be873
```

Apply only Task 1's port/adapters and the exact principal regression plus its required fake helpers from Task 8. Preserve the baseline state and geometry decisions. The principal method uses the Task 1 constructor, observation constructor/helper, fake counters, and manual scheduler. It can therefore compile before episode/result accessors are added. Run:

```sh
cd /tmp/freeplane-x11-pre-correction
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: compilation succeeds and the test fails on a behavioral assertion because baseline equal outer bounds produce zero client-origin observations and zero refresh requests. A missing method or compilation failure invalidates the control.

- [ ] **Step 2: Verify the active candidate checkout and the disposable delta**

Run in the integration worktree:

```sh
git status --short
git diff --check
git rev-parse HEAD
```

Run in `/tmp/freeplane-x11-pre-correction`:

```sh
git status --short
git diff --stat 25f7e70756c7d93b11ee9061a4134f61324be873
```

Expected: the active candidate has no mutation from this probe. The source plan and execution-graph artifacts were committed by the PM after `validate-plan` and are tracked during execution. The detached baseline copy contains only the port scaffold and principal test/fake changes. Save its source/test diff hash and failure transcript under the PM report.

- [ ] **Step 3: Remove the detached baseline copy and verify removal**

Run from the integration worktree:

```sh
git worktree remove --force /tmp/freeplane-x11-pre-correction
git worktree list
```

Expected: `/tmp/freeplane-x11-pre-correction` no longer appears, and no probe patch remains in the active checkout.

- [ ] **Step 4: Commit the external control receipt**

Write the exact baseline OID, command, test compilation result, first failed assertion, and cleanup evidence to the named report. The report is outside the repository. Record its SHA-256 and create the task receipt commit:

```sh
git commit --allow-empty -m "Task 10: Record pre-correction behavioral control"
```

## Task 11: Kill the independent origin-condition and effective-refresh mutations

**Implementer tier:** Standard

**Files:**

- Create: `/tmp/freeplane-x11-origin-condition/` (detached candidate worktree and generated build outputs)
- Create: `/tmp/freeplane-x11-refresh-suppressed/` (detached candidate worktree and generated build outputs)
- Modify: `/tmp/freeplane-x11-origin-condition/freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-463` (disposable mutation only)
- Read: `/tmp/freeplane-x11-origin-condition/freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java` (copied regression suite)
- Modify: `/tmp/freeplane-x11-refresh-suppressed/freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-463` (disposable mutation only)
- Read: `/tmp/freeplane-x11-refresh-suppressed/freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java` (copied regression suite)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/probes/origin-condition-mutation.md`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/probes/effective-refresh-mutation.md`

**Interfaces:**

- Consumes: the clean candidate and `windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent` from Task 8.
- Produces: two separate reports with each mutation's source hash, exact focused command, killed test/failing assertion, counts, restored candidate source/test hashes, and the same principal test passing after restoration.
- Produces: no active source/test mutations. Each disposable worktree remains available until its mutation is killed, restored to the clean candidate source, hash-verified, and green on the same principal test; remove it only after recording both kill and restored-clean evidence.

- [ ] **Step 1: Run the origin-condition mutation in a disposable candidate worktree**

From the active candidate worktree, capture the full OID and create the detached copy:

```sh
candidate_head=$(git rev-parse HEAD)
git worktree add --detach /tmp/freeplane-x11-origin-condition "$candidate_head"
```

Change only `clientOriginDiffers(Point, Point)` so the one-pixel stale root is treated as matched. Keep state, sampling, generations, timers, pair code, and fake root behavior intact. Run only the named principal regression:

```sh
cd /tmp/freeplane-x11-origin-condition
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests 'org.freeplane.core.ui.components.FrameResynchronizerTest.windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent'
```

Expected: the principal test fails its exact one-pair/two-request assertion. Record the mutant source SHA and the first failing assertion. Before removing this worktree, restore both accepted Java files from `candidate_head` and verify each restored hash with:

```sh
for path in \
  freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java \
  freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
do
  git restore --source="$candidate_head" -- "$path"
  expected=$(git show "$candidate_head:$path" | sha256sum | cut -d ' ' -f 1)
  actual=$(sha256sum "$path" | cut -d ' ' -f 1)
  test "$actual" = "$expected"
done
```

Rerun the identical focused command above. Record the passing restored-clean result, both candidate and restored file hashes, and the killed assertion in `origin-condition-mutation.md`. Remove the worktree only after the restored test passes and its evidence is saved.

- [ ] **Step 2: Run the effective-refresh mutation in a different disposable candidate worktree**

From the active candidate worktree, capture the same full OID and create the second detached copy:

```sh
candidate_head=$(git rev-parse HEAD)
git worktree add --detach /tmp/freeplane-x11-refresh-suppressed "$candidate_head"
```

Keep mismatch detection and episode logic intact and suppress only the two `FramePort.setBounds` calls in `refreshClientOrigin(Rectangle, Generation)`. Run only the named principal regression:

```sh
cd /tmp/freeplane-x11-refresh-suppressed
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests 'org.freeplane.core.ui.components.FrameResynchronizerTest.windowStateChanged_restoreWithEqualOuterAndStaleRoot_refreshesOnceWithoutComponentEvent'
```

Expected: the principal test fails the exact request assertion and does not observe root convergence. The still-stale generation reaches exactly eleven triples and closes without a convergence claim. Record mutant source SHA, request count, first assertion, and terminal count. Before removing this worktree, restore both accepted Java files from `candidate_head` and verify each restored hash with:

```sh
for path in \
  freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java \
  freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
do
  git restore --source="$candidate_head" -- "$path"
  expected=$(git show "$candidate_head:$path" | sha256sum | cut -d ' ' -f 1)
  actual=$(sha256sum "$path" | cut -d ' ' -f 1)
  test "$actual" = "$expected"
done
```

Rerun the identical focused command above. Record the passing restored-clean result, both candidate and restored file hashes, and the killed assertion in `effective-refresh-mutation.md`. Remove the worktree only after the restored test passes and its evidence is saved.

- [ ] **Step 3: Rerun the clean principal control and verify separation**

Run the focused class in the active candidate worktree:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest
```

Expected: the principal test passes with the clean implementation. Check `git status --short -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java` for zero product-file entries, and verify both disposable paths are absent from `git worktree list`. The source plan and execution-graph artifacts are tracked from the PM handoff and remain part of the allowed controller-artifact inventory.

- [ ] **Step 4: Commit the two external mutation receipts**

Record each mutation's source diff hash, exact command, killed assertion, restored candidate source/test hashes, and passing result from the same principal test command after restoration. Compute and record both report SHA-256 values. Confirm both worktrees were removed only after their restored-clean runs passed. Create the task receipt commit:

```sh
git commit --allow-empty -m "Task 11: Record independent causal mutations"
```

## Task 12: Run the full Gradle test suite

**Implementer tier:** Standard

**Files:**

- Create directory: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/full-test-suite.md`

**Interfaces:**

- Consumes: final focused test result, the exact two-file implementation diff through Task 11, and the PM-committed plan/manifest/DOT handoff artifacts.
- Produces: full Gradle suite command, runtime/build identity, exit status, task result, test totals, and skipped-test list.
- Produces: the external full-suite receipt. Source/test corrections run in a separately assigned owning-task fix scope.

- [ ] **Step 1: Create the acceptance directory and run the full project suite**

Run from the integration worktree:

```sh
mkdir -p /data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle test
```

Expected: exit code zero with a guaranteed virtual display for the JFrame-based tests. Record Java vendor/version, Gradle version, Xvfb invocation, exact output summary, counts, and skipped tests. On failure, report each failing task/test to the controller for a separate owning-task fix and review. Re-run the same Xvfb-wrapped full-suite command after every correction.

- [ ] **Step 2: Verify scope and suite evidence**

Run:

```sh
git diff --check 25f7e70756c7d93b11ee9061a4134f61324be873..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD
sha256sum docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-design.md docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-spec.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.yaml docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.dot
git status --short -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git status --short --untracked-files=all
```

Expected: the Java pathspec passes whitespace checking. The Java-only inventory from `49bca26619399fd98fb0d464bfc07a88f3756803..HEAD -- <the two Java paths>` contains exactly `FrameResynchronizer.java` and `FrameResynchronizerTest.java`. The complete post-handoff inventory from `49bca26619399fd98fb0d464bfc07a88f3756803..HEAD` contains exactly those Java files plus the PM-committed source plan, `2026-12-07-x11-restored-menu-selection.execution-graph.yaml`, and `2026-12-07-x11-restored-menu-selection.execution-graph.dot`. The design hash is `6ef32f40fdd449a058df37152efb9d7608fe20f66b37cdaf96af84d183c77902` and the specification hash is `b004c41e443cc2a7bedb19c90071734e5fa49dda89250637a8eb33b86cf874e3`. Record each controller artifact path, Git blob/OID, and raw SHA-256. Product-file status is empty, and the full status contains no uncommitted source plan. Record final `HEAD` and report SHA-256.

- [ ] **Step 3: Commit the external suite receipt**

Write the verified full suite results to the external report and create the task receipt commit:

```sh
git commit --allow-empty -m "Task 12: Record full Gradle test suite"
```

## Task 13: Complete the independent implementation audit

**Implementer tier:** Capable

**Files:**

- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/independent-implementation-audit.md`

**Interfaces:**

- Consumes: both approved artifact hashes, D1/SR-1 review histories, full implementation diff, focused and full test evidence, pre-correction evidence, and the two independent mutation results. Begin after Tasks 1-12 have completed their gates.
- Produces: requirement-by-requirement findings with source/test location, observed evidence, impact, required correction, and disposition. This task's writable surface is its external audit report.
- Produces: an independent pass against an exact audited product commit only when no load-bearing finding remains open and the product scope is the two approved Java files. Tasks 14-19 consume that passing audit and its commit identity.

- [ ] **Step 1: Independently check artifact identities and implementation scope**

Run:

```sh
sha256sum docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-design.md docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-spec.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.yaml docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.dot
git diff --check 25f7e70756c7d93b11ee9061a4134f61324be873..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD
git status --short -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
```

Compare the design hash with `6ef32f40fdd449a058df37152efb9d7608fe20f66b37cdaf96af84d183c77902` and the specification hash with `b004c41e443cc2a7bedb19c90071734e5fa49dda89250637a8eb33b86cf874e3` independently from implementation scope. Confirm the Java-only inventory from the approved specification commit is exactly the two accepted Java paths, while the complete post-handoff inventory is exactly those two paths plus the PM-committed source plan, execution-graph YAML, and DOT paths named in Global Constraints. Record each controller artifact path, Git blob/OID, and raw SHA-256. Confirm all 31 original helper tests remain, the Java pathspec passes whitespace checking, and product-file status is empty. The plan is tracked because PM Step 6 commits it after successful validation. Record exact OIDs and evidence in the report.

- [ ] **Step 2: Audit every approved behavioral contract**

Check strict geometry fields, native reader call identity/order and cleanup, Java 11 conversion and overflow, independent legacy results, N/A/N ordering, exact outer agreement, provisional notification history, actual-state fences, normal-bounds behavior, independent timer lanes, early callback interval enforcement, generations, eleven-triple cap, count-nine success, count-ten exhaustion, exact refresh pair, movement ordering, intermediate/delayed events, pre-correction behavioral assertion, and both independent mutations. Check test results against Task 12's exact `xvfb-run -a env JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH gradle test` output. Record each finding and evidence in the named report.

- [ ] **Step 3: Return findings to the controller for separate correction and re-audit**

For each load-bearing finding, write its exact evidence and owning implementation task in the report and return the findings to the controller. The controller dispatches a separate fixer under that owning task's two-Java-file scope, followed by a distinct task reviewer for the correction commit range. The fixer supplies the failing regression, correction, focused green run, and Task Identifier commit. After that review passes, the controller refreshes Task 12's Xvfb full-suite receipt and affected Tasks 10-11 controls, then dispatches a fresh read-only auditor, distinct from the fixer, against the corrected product commit and evidence. This audit task completes on that fresh passing assessment. Its executor performs read-only inspection and writes the audit report throughout.

- [ ] **Step 4: Publish the external audit result**

Record the audited product commit, exact artifact hashes, findings/dispositions, test evidence, and final two-file scope check. Compute the report SHA-256 and return the report path, digest, audited commit, and verdict to the controller. The controller records the task result in its execution evidence. The auditor's retained deliverable is the external report.

## Task 14: Capture the Java 11 Xorg/KWin baseline interaction

**Implementer tier:** Capable

**Files:**

- Create: `/tmp/freeplane-x11-baseline-worktree/` (detached baseline worktree and generated build outputs)
- Create: `/tmp/freeplane-x11-baseline.mm` (isolated reproduction-map copy)
- Create: `/tmp/freeplane-x11-baseline-userdir/` (isolated profile)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-baseline.json`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-baseline-events.log`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-baseline-maximized.png`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-baseline-restored.png`

**Interfaces:**

- Consumes: baseline commit `25f7e70756c7d93b11ee9061a4134f61324be873`, Java `11.0.32.1`, native Xorg/KWin, Metal, and isolated profile/map copies.
- Produces: causal baseline evidence only if the wrong `Node core` selection and stale root/native origin are correlated in the same restore trace. A run without the stale precondition is compatibility evidence only.
- Produces: an event record containing Java vendor/version, toolkit, session/display, look and feel, popup-factory class/identity, source/build/load class hashes, JVM options, state-event old/new/source/window and actual state, generation/timer/observation counts, timestamps and fields for every N/A/N sample, shell/translation-root/geometry-root IDs, physical client position/size, border/depth, property status/type/format/count/bytes-remaining/extents, all six transform components, logical origin/outer geometry, AWT frame/root origin, every bounds request/validation/move/retired target/timer stop/close reason, popup/menu/submenu rectangles and owner windows, heavyweight popup native rectangle, menu/submenu anchors, pointer coordinates, delivered press/release, selected path, and map identity/`isSaved()`/byte hashes before and after.
- Produces: lightweight-popup screen bounds from the showing Swing component rectangle, referenced to the owner's native client rectangle. Heavyweight popups include their own native rectangle. Screenshots are stored as separate named acceptance artifacts.

- [ ] **Step 1: Check whether the specified runtime is already available**

Run each command separately and record its result:

```sh
env | rg '^(DISPLAY|WAYLAND_DISPLAY|XDG_SESSION_TYPE)=' || true
command -v kwin_x11
command -v java
java -version
test -x /home/henry/.sdkman/candidates/java/11.0.32.1-zulu/bin/java
test -r "$FREEPLANE_X11_REPRO_MAP"
```

`FREEPLANE_X11_REPRO_MAP` names the exact saved map used for the established restored-menu reproduction. Record its canonical path and source SHA-256. The approved specification does not name this user-specific path, so no replacement map may be presented as the reproduction. Do not reboot, log out, switch sessions, start/stop a host session, or perform any other host/session power action. If Java, native Xorg/KWin, the display, or the reproduction map is unavailable, mark the corresponding baseline acceptance `UNVERIFIED` and record the missing condition.

- [ ] **Step 2: Build the exact baseline in a disposable worktree when the runtime is available**

Create `/tmp/freeplane-x11-baseline-worktree` from the exact baseline and build its distribution with the specification's build JDK:

```sh
git worktree add --detach /tmp/freeplane-x11-baseline-worktree 25f7e70756c7d93b11ee9061a4134f61324be873
cd /tmp/freeplane-x11-baseline-worktree
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
gradle dist
```

Copy the designated reproduction map and launch the isolated process/profile with Java 11:

```sh
cp "$FREEPLANE_X11_REPRO_MAP" /tmp/freeplane-x11-baseline.mm
export JAVA11_HOME=/home/henry/.sdkman/candidates/java/11.0.32.1-zulu
export FREEPLANE_JAVA_HOME="$JAVA11_HOME"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS JDK_JAVA_OPTIONS
export JAVA_OPTS='-Dlookandfeel=javax.swing.plaf.metal.MetalLookAndFeel'
export PATH="$JAVA11_HOME/bin:$PATH"
BIN/freeplane.sh -U/tmp/freeplane-x11-baseline-userdir /tmp/freeplane-x11-baseline.mm
```

Record baseline source commit, map source path/hash and copy identity, built/loaded class hashes, Java vendor/version, toolkit, desktop/session/display geometry, userdir, complete effective JVM argument vector, and popup-factory class/object identity. Before interaction, assert `UIManager.getLookAndFeel().getClass().getName()` equals `javax.swing.plaf.metal.MetalLookAndFeel`. Tasks 14, 15, and 17 use the same explicit `JAVA_OPTS` and cleared JVM-option environment variables. Verify the launcher and sourced rc files preserve that configuration. Persist the effective common JVM options and profile settings for comparison in Tasks 15 and 17. Record a configuration mismatch as `FAIL` and correct the isolated launch before collecting comparable evidence. If Java was absent at Step 1, record this run `UNVERIFIED`.

- [ ] **Step 3: Capture the baseline restored-row failure and preservation controls**

Hover `Style for new nodes` while maximized, restore, then hover the actually drawn `Node core` row at its center and just inside both sides of an adjacent-row boundary. Record delivered event source/window identity and press/release, pointer screen coordinates, selected path/submenu, native frame/client geometry, root-origin mismatch, and menu/submenu component rectangles and host-window identities. For lightweight popups use the showing component rectangle and owner native client rectangle as screen reference. For heavyweight popups also record the popup's native rectangle. Select a harmless dialog-opening command by mouse, record its delivered press/release and selected command, confirm the expected dialog opens, dismiss it without applying changes, and record the dismissal. Capture map identity and `isSaved()` before the interaction and after dismissal, then compare the serialized map or fixture bytes byte-for-byte and record both hashes. The approved specification requires detailed in-process event, timer, native-sample, request, selection-path, and popup-host traces, but does not name an observer or logging mechanism. Use an already available external acceptance observer if the execution environment provides one. When it cannot expose any required field, write an explicit unavailable entry for that field and classify the affected causal evidence `UNVERIFIED`. Do not infer internal request/timer events from screenshots or compatibility-only runs.

- [ ] **Step 4: Commit the external baseline receipt**

Write all available evidence or the explicit `UNVERIFIED` condition to the named JSON record and compute its SHA-256. If the baseline worktree was created, return to the integration worktree and remove it with:

```sh
git worktree remove --force /tmp/freeplane-x11-baseline-worktree
git worktree list
```

Confirm the baseline worktree is absent, then create the task receipt commit:

```sh
git commit --allow-empty -m "Task 14: Record Java 11 Xorg KWin baseline"
```

## Task 15: Verify the enabled candidate correction on Java 11 Xorg/KWin

**Implementer tier:** Capable

**Files:**

- Create: `/tmp/freeplane-x11-candidate.mm` (isolated reproduction-map copy)
- Create: `/tmp/freeplane-x11-candidate-userdir/` (isolated profile)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-candidate.json`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-candidate-events.log`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-candidate-restored.png`

**Interfaces:**

- Consumes: audited candidate `HEAD`, baseline runtime identity and reproduction-map path/hash from Task 14, Java `11.0.32.1`, native Xorg/KWin, and Metal.
- Produces: candidate hover, refresh, convergence, placement, popup, menu-path, activation, and map-preservation evidence using the same record schema as Task 14.
- Produces: three independently keyed candidate episode records and event-trace blocks, `candidate-causal-no-move`, `candidate-pre-request-move`, and `candidate-post-restore-move`. Each episode has its own `PASS`, `FAIL`, or `UNVERIFIED` disposition.
- Produces: candidate causal acceptance only when `candidate-causal-no-move` records an observed stale precondition before the exact request pair, followed by origin convergence and corrected selection. The movement evidence is assessed separately for the other two episode IDs.

- [ ] **Step 1: Confirm the candidate run is comparable to the baseline**

Build the audited candidate distribution from the integration worktree:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
gradle dist
```

Prepare a distinct map copy from the exact Task 14 source and a new user directory, then launch the candidate:

```sh
cp "$FREEPLANE_X11_REPRO_MAP" /tmp/freeplane-x11-candidate.mm
export JAVA11_HOME=/home/henry/.sdkman/candidates/java/11.0.32.1-zulu
export FREEPLANE_JAVA_HOME="$JAVA11_HOME"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS JDK_JAVA_OPTIONS
export JAVA_OPTS='-Dlookandfeel=javax.swing.plaf.metal.MetalLookAndFeel'
export PATH="$JAVA11_HOME/bin:$PATH"
BIN/freeplane.sh -U/tmp/freeplane-x11-candidate-userdir /tmp/freeplane-x11-candidate.mm
```

If Java `11.0.32.1`, native Xorg/KWin, or the same reproduction map is unavailable, record this surface `UNVERIFIED` with the exact missing condition. Otherwise assert the active class is `javax.swing.plaf.metal.MetalLookAndFeel` before interaction and compare the complete effective JVM options with Task 14. Only the isolated map/profile paths and distribution class locations vary. Match display geometry, Freeplane profile settings, pointer positions relative to drawn rows, and post-restore timing. Record actual toolkit class and all runtime/class hashes. Correct a launch mismatch before collecting the comparable interaction.

- [ ] **Step 2: Capture the stale precondition, refresh pair, menu result, and same-size movement races**

Repeat the maximized `Style for new nodes` hover and restore interaction in three separate restore episodes in this candidate process. Before each episode, create a fresh explicit full-maximized-to-normal transition so that it owns a new origin generation. Store each episode in its own JSON record and delimited event-log trace using the IDs below. Each record keeps its own restore, sample, move, pair, convergence, and closure timestamps; native target positions; client and frame dimensions before and after any move; ordered origin and legacy request rectangles; final native frame bounds; and `PASS`, `FAIL`, or `UNVERIFIED` disposition. Record physical and logical client positions and the exact trace range for each episode.

1. **`candidate-causal-no-move`**: Keep the native position and client/frame dimensions unchanged from restore through episode closure. Record the stale-origin precondition, the exact one-pixel refresh pair and target, post-pair origin convergence, final native frame bounds, and corrected `Node core` selection with its submenu. Mark this episode `PASS` only when the full causal sequence is observed. Record that no same-size move occurred during this trace.
2. **`candidate-pre-request-move`**: In a fresh restore generation, establish the eligible stale target at position A with two matching qualification observations at least 200 ms apart. After qualification and before the final-pre-request triple begins, intentionally move the frame to position B without changing client or frame dimensions. Record the move timestamp, both target positions, and the matching native samples that expose B. Require the episode to retire on the moved target with zero origin refresh-pair requests, zero origin `setBounds` requests to A after the move, and no old-target refresh pair. Mark this episode `PASS` only when the move is observed before the final-pre-request triple, the episode retires, and the dimensions remain unchanged. Record the final native frame bounds and the episode disposition separately.
3. **`candidate-post-restore-move`**: In another fresh restore generation, complete the normal stale-origin refresh episode through its exact request pair, post-pair convergence, and closure without moving the frame. Record its target and completed request pair. Immediately after closure, move the frame to position C without changing client or frame dimensions. Record the closure and move timestamps, their elapsed interval, both target positions, and final native frame bounds. Mark this episode `PASS` only when the restore converges before the move, no compensating origin request targets the completed episode's position, and the final native position equals C. Repeat the hover at C and record the row under the pointer and selected path.

Use Task 14's complete trace schema for each episode independently. Record every N/A/N timestamp, shell/translation-root/geometry-root IDs, physical client position/size, border/depth, property status/type/format/item-count/bytes-remaining/extents, all six transform components, logical geometry, AWT outer/root origins, generation, timer/callback/observation counts, every `setBounds` request and order, validation, movement targets, abandoned or retired targets, convergence, final native frame bounds, popup component rectangles and host windows, delivered pointer events, and selected path/submenu. The no-move episode requires the exact one-pixel pair to preserve x/y and restore the original rectangle. Verify row centers and both just-inside boundary points select the row under the pointer. If any episode trace, target position, timing, dimensions, or required outcome cannot be captured, record the missing field within that episode and classify that episode `UNVERIFIED`.

- [ ] **Step 3: Verify command activation and map preservation**

Select a harmless dialog-opening command by mouse. Record press/release, selected command, opened dialog, and dismissal without applying changes. Compare initial/final map identity, `isSaved()`, and byte-for-byte file SHA-256. Record menu and submenu anchors, actual component rectangles, hosting windows, and screenshots. A compatibility run with no stale precondition cannot count as causal proof.

- [ ] **Step 4: Commit the external candidate receipt**

Save the complete record and raw logs/screenshots, compute report SHA-256, and create the receipt commit:

```sh
git commit --allow-empty -m "Task 15: Record enabled Java 11 candidate"
```

## Task 16: Verify FlatLaf and popup placement compatibility

**Implementer tier:** Capable

**Files:**

- Create: `/tmp/freeplane-x11-flatlaf.mm` (isolated reproduction-map copy)
- Create: `/tmp/freeplane-x11-flatlaf-userdir/` (isolated profile)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/java11-flatlaf-popup-compatibility.json`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/java11-flatlaf-popup-compatibility-events.log`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/java11-flatlaf-popup-compatibility-restored.png`

**Interfaces:**

- Consumes: audited candidate, Java `11.0.32.1` Xorg/KWin runtime, and isolated user profile configured to use FlatLaf through Freeplane's existing look-and-feel preference.
- Produces: FlatLaf factory identity, popup/menu/submenu placement, hover/activation, final frame bounds, and saved-map evidence while retaining FlatLaf's own `PopupFactory`.
- Produces: explicit `PASS`, `FAIL`, or `UNVERIFIED`; a FlatLaf result does not substitute for the Metal/KWin causal result.

- [ ] **Step 1: Run FlatLaf restore and pointer probes**

Copy the Task 14 reproduction map and launch a separate process/userdir with Java `11.0.32.1` and the existing Freeplane `lookandfeel` system-property override:

```sh
cp "$FREEPLANE_X11_REPRO_MAP" /tmp/freeplane-x11-flatlaf.mm
export JAVA11_HOME=/home/henry/.sdkman/candidates/java/11.0.32.1-zulu
export FREEPLANE_JAVA_HOME="$JAVA11_HOME"
export PATH="$JAVA11_HOME/bin:$PATH"
export JAVA_OPTS='-Dlookandfeel=com.formdev.flatlaf.FlatLightLaf'
BIN/freeplane.sh -U/tmp/freeplane-x11-flatlaf-userdir /tmp/freeplane-x11-flatlaf.mm
```

Record the selected LAF property and actual loaded class. Record the shared `PopupFactory` class and identity before/after restore and verify FlatLaf's factory remains installed. Repeat row-center and adjacent-row-boundary hover probes, submenu alignment, native frame bounds, menu anchor below its menubar item, submenu anchor to its selected row, delivered click activation of the harmless dialog command, and dialog dismissal without applying changes. Record initial/final map identity, initial/final `isSaved()`, and initial/final byte-for-byte map hashes. For every runtime, observer, activation, dismissal, identity, saved-state, hash, popup, or placement field that cannot be captured, write an explicit unavailable entry and classify the affected FlatLaf evidence `UNVERIFIED`. If the LAF override, Java 11, or Xorg/KWin runtime is unavailable, mark this compatibility result `UNVERIFIED`.

- [ ] **Step 2: Verify map and EDT behavior**

Record map identity, `isSaved()`, and byte-identical map SHA-256 before/after. Confirm restored frame geometry equals the pre-maximize reference and repeated menu activity does not cause an EDT refresh loop. Record toolkit, Java vendor/version, FlatLaf version, display/session identity, and built/loaded class hashes.

- [ ] **Step 3: Commit the external compatibility receipt**

Write the evidence or specific unavailable-runtime condition to the named JSON, compute SHA-256, and create the receipt commit:

```sh
git commit --allow-empty -m "Task 16: Record FlatLaf popup compatibility"
```

## Task 17: Run the independent refresh-suppressed causal control

**Implementer tier:** Capable

**Files:**

- Create: `/tmp/freeplane-x11-refresh-suppressed/` (detached candidate worktree and generated build outputs)
- Modify: `/tmp/freeplane-x11-refresh-suppressed/freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-463` (disposable effective-refresh mutation)
- Create: `/tmp/freeplane-x11-refresh-suppressed.mm` (isolated reproduction-map copy)
- Create: `/tmp/freeplane-x11-refresh-suppressed-userdir/` (isolated profile)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-refresh-suppressed.json`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-refresh-suppressed-events.log`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-xorg-kwin-java11-refresh-suppressed-restored.png`

**Interfaces:**

- Consumes: enabled candidate from Task 15, comparable Java 11/Xorg/KWin/Metal setup, and a disposable candidate copy.
- Produces: a control where observation, event history, state, generation, and timers are unchanged and only the effective width-pair operation is suppressed.
- Produces: a causal discriminator only when a comparable stale-origin precondition occurs and the suppressed control retains the wrong menu selection corrected by the enabled candidate.

- [ ] **Step 1: Create a separate disposable candidate copy**

From the integration worktree, capture candidate `HEAD`, create `/tmp/freeplane-x11-refresh-suppressed`, and work there:

```sh
candidate_head=$(git rev-parse HEAD)
git worktree add --detach /tmp/freeplane-x11-refresh-suppressed "$candidate_head"
cd /tmp/freeplane-x11-refresh-suppressed
```

Change only `FrameResynchronizer.java`, suppressing both effective width-pair requests inside `refreshClientOrigin(Rectangle, Generation)`. Build the disposable candidate with:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
gradle dist
```

Record the one-file diff hash and built/loaded class hashes. Launch the disposable distribution with Java `11.0.32.1`, the Task 14 reproduction map, a fresh map copy/user directory, and native Xorg/KWin:

```sh
cp "$FREEPLANE_X11_REPRO_MAP" /tmp/freeplane-x11-refresh-suppressed.mm
export JAVA11_HOME=/home/henry/.sdkman/candidates/java/11.0.32.1-zulu
export FREEPLANE_JAVA_HOME="$JAVA11_HOME"
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS JDK_JAVA_OPTIONS
export JAVA_OPTS='-Dlookandfeel=javax.swing.plaf.metal.MetalLookAndFeel'
export PATH="$JAVA11_HOME/bin:$PATH"
BIN/freeplane.sh -U/tmp/freeplane-x11-refresh-suppressed-userdir /tmp/freeplane-x11-refresh-suppressed.mm
```

If the required runtime or reproduction map is unavailable, keep the causal control `UNVERIFIED` and record the exact missing condition. Before interaction, assert active LAF class `javax.swing.plaf.metal.MetalLookAndFeel` and compare the effective common JVM argument vector and profile settings with Tasks 14 and 15. The isolated map/profile and class-location paths identify each run. Correct any launch mismatch before collecting the comparable control.

- [ ] **Step 2: Compare stale-condition and menu, activation, and map-preservation evidence with the enabled run**

Repeat the same maximized hover, restore timing, pointer coordinates, row-boundary probes, and menu path measurement from Task 15. Record the stale root/native mismatch, all observation and timer samples, zero refresh requests, selected row/submenu, delivered mouse events, and final native frame bounds. Select the same harmless dialog-opening command by mouse, record delivered press/release and selected command, confirm the dialog opens, and dismiss it without applying changes. Compare initial/final map identity, initial/final `isSaved()`, and byte-for-byte map file hashes. Record menu/submenu anchors, actual component rectangles, hosting windows, screenshots, and an explicit unavailable entry for every field the observer cannot provide. The control supports causality only if it exhibits a stale precondition comparable to the enabled candidate and retains the wrong selection. Otherwise mark the causal control `UNVERIFIED`.

- [ ] **Step 3: Remove the mutation worktree and commit the report receipt**

Remove `/tmp/freeplane-x11-refresh-suppressed` with `git worktree remove --force /tmp/freeplane-x11-refresh-suppressed`, verify it is absent from `git worktree list`, and verify the active candidate source is clean. Save the source hash, exact command, evidence, and disposition in the external report, compute report SHA-256, and create:

```sh
git commit --allow-empty -m "Task 17: Record refresh-suppressed control"
```

## Task 18: Verify the production conversion on a real scaled X11 runtime

**Implementer tier:** Capable

**Files:**

- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/scaled-x11-control.json`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/scaled-x11-control-events.log`
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/scaled-x11-control-live.png`
- Create: `/tmp/freeplane-x11-scaled-probe/` (disposable runner and compiled classes)
- Create: `/tmp/freeplane-x11-scaled-probe/ScaledX11ConversionProbe.java` (disposable package-local Java 11 harness)

**Interfaces:**

- Consumes: audited `static LogicalGeometryResult toLogicalGeometry(long clientXPhysical, long clientYPhysical, long clientWidthPhysical, long clientHeightPhysical, long leftPhysical, long rightPhysical, long topPhysical, long bottomPhysical, AffineTransform transform)`, `static boolean clientOriginDiffers(Point nativeClientOrigin, Point awtRootOrigin)`, nested result accessors `available(): boolean`, `clientOriginLogical(): Point`, and `outerBoundsLogical(): Rectangle`, plus the actual scaled-X11 transform and live native/AWT geometry.
- Produces: a live matching-origin control with zero origin requests plus injected-root conversion evidence using the measured transform and approved native fixture.
- Produces: a JSON `graphicsTransform` array in Java `AffineTransform` constructor order `[scaleX, shearY, shearX, scaleY, translateX, translateY]`, copied from the runtime `GraphicsConfiguration` and identified with the exact acceptance run.

- [ ] **Step 1: Record the live display and transform**

On a real scaled X11 runtime, record Java vendor/version, toolkit, display identity, `GraphicsConfiguration` six transform components, shell/root, physical client geometry, native extents, AWT frame/root geometry, and matching client/root result. Verify that a live matching-origin frame produces zero origin requests. Do not substitute Xvfb scale configuration for the required real scaled-runtime evidence. If this runtime is unavailable, write the specific condition to `scaled-x11-control.json` and mark this surface `UNVERIFIED`.

- [ ] **Step 2: Run the approved 2x controls through production conversion**

Create the disposable source directory before writing its runner:

```sh
mkdir -p /tmp/freeplane-x11-scaled-probe
```

Write `/tmp/freeplane-x11-scaled-probe/ScaledX11ConversionProbe.java` with this package-local runner:

```java
package org.freeplane.core.ui.components;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;

import org.freeplane.core.ui.components.FrameResynchronizer.LogicalGeometryResult;

public final class ScaledX11ConversionProbe {
    public static void main(String[] args) {
        final AffineTransform transform = new AffineTransform(
                Double.parseDouble(args[0]), Double.parseDouble(args[1]),
                Double.parseDouble(args[2]), Double.parseDouble(args[3]),
                Double.parseDouble(args[4]), Double.parseDouble(args[5]));
        final LogicalGeometryResult result = FrameResynchronizer.toLogicalGeometry(
                229, 235, 1200, 774, 1, 1, 22, 5, transform);
        if (!result.available()
                || !new Point(114, 117).equals(result.clientOriginLogical())
                || !new Rectangle(114, 106, 600, 400).equals(result.outerBoundsLogical())
                || FrameResynchronizer.clientOriginDiffers(
                        new Point(114, 117), new Point(114, 117))
                || !FrameResynchronizer.clientOriginDiffers(
                        new Point(114, 117), new Point(115, 117))) {
            throw new AssertionError("Java 11 scaled-X11 conversion did not match the approved fixtures");
        }
    }
}
```

Read the six matrix values from the `graphicsTransform` array in the newly written `scaled-x11-control.json`, in Java `AffineTransform` constructor order:

```sh
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
gradle :freeplane:compileJava
mkdir -p /tmp/freeplane-x11-scaled-probe/classes
jna_jar=$(find /home/henry/.gradle/caches/modules-2/files-2.1/net.java.dev.jna/jna/5.19.1 -type f -name 'jna-5.19.1.jar' -print -quit)
jna_platform_jar=$(find /home/henry/.gradle/caches/modules-2/files-2.1/net.java.dev.jna/jna-platform/5.19.1 -type f -name 'jna-platform-5.19.1.jar' -print -quit)
probe_classpath="freeplane/build/classes/java/main:$jna_jar:$jna_platform_jar"
/home/henry/.sdkman/candidates/java/11.0.32.1-zulu/bin/javac -cp "$probe_classpath" -d /tmp/freeplane-x11-scaled-probe/classes /tmp/freeplane-x11-scaled-probe/ScaledX11ConversionProbe.java
read -r scale_x shear_y shear_x scale_y translate_x translate_y < <(python3 -c 'import json,sys; print(*json.load(open(sys.argv[1]))["graphicsTransform"])' /data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/scaled-x11-control.json)
/home/henry/.sdkman/candidates/java/11.0.32.1-zulu/bin/java -cp "/tmp/freeplane-x11-scaled-probe/classes:$probe_classpath" org.freeplane.core.ui.components.ScaledX11ConversionProbe "$scale_x" "$shear_y" "$shear_x" "$scale_y" "$translate_x" "$translate_y"
```

Run the block from the integration worktree while the measured scaled X11 display environment is available. The measured transform must be `(2,0,0,2,0,0)` for these approved fixture expectations. The harness asserts strict client origin `(114,117)`, outer `(114,106,600,400)`, matching-origin comparison false, and injected root `(115,117)` comparison true. Keep the live matching-origin run and injected-root conversion as distinct evidence. If the real scaled runtime or Java 11 process is unavailable, leave this step `UNVERIFIED`.

- [ ] **Step 3: Commit the scaled-runtime evidence receipt**

Record results or exact missing-runtime reason, include command and report SHA-256, then create:

```sh
git commit --allow-empty -m "Task 18: Record scaled X11 conversion control"
```

## Task 19: Record Wayland/XWayland availability and final delivery disposition

**Implementer tier:** Capable

**Files:**

- Create: `/tmp/freeplane-x11-wayland.mm` (isolated reproduction-map copy when runtime is available)
- Create: `/tmp/freeplane-x11-wayland-userdir/` (isolated profile when runtime is available)
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/wayland-xwayland.json` when a Wayland session is available
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/wayland-xwayland-events.log` when a Wayland session is available
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/wayland-xwayland-restored.png` when a Wayland session is available
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/wayland-xwayland-status.json` when the session/backend is unavailable
- Create: `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261207-153056-decb244c/reports/acceptance/native-acceptance-summary.md`

**Interfaces:**

- Consumes: Java 11 Xorg baseline/candidate/suppressed-control reports, FlatLaf report, scaled-X11 report, full suite result, and independent audit.
- Produces: Wayland/XWayland interaction evidence or an explicit unavailable-session record.
- Produces: a final acceptance matrix and separate delivery decision after the independent audit, with each surface marked `PASS`, `FAIL`, or `UNVERIFIED`. A compatibility run without a stale precondition is not a causal pass.
- Produces: three separate Task 15 summary entries keyed `candidate-causal-no-move`, `candidate-pre-request-move`, and `candidate-post-restore-move`, each retaining its trace reference and individual disposition.

- [ ] **Step 1: Probe for an already available Wayland/XWayland session**

Run and record:

```sh
env | rg '^(DISPLAY|WAYLAND_DISPLAY|XDG_SESSION_TYPE)=' || true
command -v java
java -version
```

Do not reboot, log out, switch sessions, start/stop a host session, or perform any other host/session power action. If no Wayland session is already available, write the session/backend condition and mark this surface `UNVERIFIED`.

- [ ] **Step 2: Capture restore behavior when Wayland is available**

Use the candidate distribution and the same reproduction map from Task 14. Launch a separate process/userdir with Java `11.0.32.1`:

```sh
cp "$FREEPLANE_X11_REPRO_MAP" /tmp/freeplane-x11-wayland.mm
export JAVA11_HOME=/home/henry/.sdkman/candidates/java/11.0.32.1-zulu
export FREEPLANE_JAVA_HOME="$JAVA11_HOME"
export PATH="$JAVA11_HOME/bin:$PATH"
BIN/freeplane.sh -U/tmp/freeplane-x11-wayland-userdir /tmp/freeplane-x11-wayland.mm
```

Record session type, `WAYLAND_DISPLAY`, X11 `DISPLAY`, actual toolkit class, XWayland process/display identity, Java vendor/version, hover, menu selection, submenu alignment, click activation, native/AWT geometry, and map saved-state/hash. Apply the complete UI policy in this run as well. Select a harmless dialog-opening command by mouse, record delivered press/release and selected command, confirm the dialog opens, and dismiss it without applying changes. Record initial/final map identity, initial/final `isSaved()`, and initial/final byte-for-byte map hashes. Include an explicit unavailable entry for each runtime, observer, movement, activation, dismissal, identity, saved-state, or hash field that cannot be captured, and classify the affected Wayland/XWayland evidence `UNVERIFIED`. An actual `sun.awt.X11.XToolkit` exercises the synchronization path; another toolkit exercises the retained legacy path. Record any unavailable runtime/backend combination explicitly as `UNVERIFIED`.

- [ ] **Step 3: Reconcile all delivery gates after the audit**

In `native-acceptance-summary.md`, list exact hashes and outcomes for design/spec, full focused suite, full `gradle test`, pre-correction behavioral control, origin-condition mutation including its restored-clean rerun, effective-refresh mutation including its restored-clean rerun, independent audit, native baseline, enabled candidate, refresh-suppressed control, FlatLaf, scaled X11, and Wayland/XWayland. For every UI run, summarize the dialog activation/dismissal, initial/final map identity, `isSaved()`, byte hashes, popup placement, and unavailable entries. Include three separate Task 15 rows keyed `candidate-causal-no-move`, `candidate-pre-request-move`, and `candidate-post-restore-move`. For each row, carry the exact trace reference, target positions, event and sample timing, client/frame dimensions, request or abandoned-target result, final native frame position, and its own `PASS`, `FAIL`, or `UNVERIFIED` disposition. Preserve an explicit unavailable entry and `UNVERIFIED` disposition for any episode evidence that could not be captured. Report the cause as verified only if the baseline wrong-row interaction correlates with stale origin and the enabled candidate repairs it while the comparable suppressed control retains the defect. Mark missing evidence `UNVERIFIED`. Mark final placement `FAIL` if a refresh displaced the latest legitimate user move. Present the delivery decision after the audit and native acceptance matrix.

- [ ] **Step 4: Verify final source scope and commit the acceptance receipt**

Run:

```sh
sha256sum docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-design.md docs/superpowers/specs/2026-12-07-x11-restored-menu-selection-spec.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.md docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.yaml docs/superpowers/plans/2026-12-07-x11-restored-menu-selection.execution-graph.dot
git diff --check 25f7e70756c7d93b11ee9061a4134f61324be873..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git diff --name-only 49bca26619399fd98fb0d464bfc07a88f3756803..HEAD
git status --short -- freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git status --short --untracked-files=all
git worktree list
```

Expected: the Java pathspec passes whitespace checking. The Java-only inventory from `49bca26619399fd98fb0d464bfc07a88f3756803..HEAD -- <the two Java paths>` contains exactly the two approved Java files. The complete post-handoff inventory from `49bca26619399fd98fb0d464bfc07a88f3756803..HEAD` contains exactly those Java files plus the PM-committed source plan and the two execution-graph artifacts named in Global Constraints. The design digest is `6ef32f40fdd449a058df37152efb9d7608fe20f66b37cdaf96af84d183c77902` and specification digest is `b004c41e443cc2a7bedb19c90071734e5fa49dda89250637a8eb33b86cf874e3`. Record every allowed controller artifact path, Git blob/OID, and raw SHA-256. Product-file status is empty, all disposable probe worktrees are removed, and the full status contains no uncommitted source plan. Compute the summary and session-record SHA-256 values and create:

```sh
git commit --allow-empty -m "Task 19: Record final X11 acceptance disposition"
```
