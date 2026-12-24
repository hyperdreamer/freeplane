# X11 Restored Menu Selection Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use the deterministic
> subagent-driven-development controller to implement this plan task-by-task.

**Goal:** Restore agreement between the visibly hovered menu row, selected path, submenu, and activated command after a full maximize/restore while preserving popup placement and map data.

**Architecture:** Extend the existing frame listener with one frame-local, generation-fenced client-origin episode and a combined native geometry observation. Preserve the independent legacy outer-bounds path and force one bounded width change followed by one effective size-only live-peer resize. Install the same idempotent listener at the existing application menu assignment and transfer points.

**Tech Stack:** Java 8 source and bytecode, Swing/AWT, the existing JNA 5.19.1 X11 binding, JUnit 4, AssertJ, Mockito, Gradle, and Python 3 for acceptance evidence.

**Authority:** `docs/superpowers/specs/x11-restored-menu-selection-spec.md` at SHA-256 `240193a7bdcec1984b3dc8f24ecb50b87bb8a38c3691703956394faa04b30c17` and `docs/superpowers/specs/2026-12-23-x11-restored-menu-selection-design.md` at SHA-256 `0e212f0086e62a8369a4a86447d6bb1d5b9bd5ad0b3e8a5607bff30bfc8b2b82`.

**Planning identity:** PM run `pm-run-20261223-145422-f1b3fe20`, epoch `1`, cycle `cycle-dfdd917d742ffd18a917`, cycle attempt `3`, planner dispatch `pm:pm-run-20261223-145422-f1b3fe20:role-planner:lane-null:task-null:epoch-1:attempt-7`. The inspected integration HEAD is `a79691e05497d180e27bf68174ac4421d1d4aeda`. The implementation commands below are planned checks. Planning validation does not establish build, regression or GUI acceptance results.

### File responsibilities and execution order

| File | Responsibility | Tasks |
| --- | --- | --- |
| `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java` | Existing listener, injected ports, native acquisition, conversion, restore history, episode, live-peer boundary | 1–9 |
| `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java` | Existing assertions plus deterministic entry-point, native-property, geometry, lifecycle, transfer and principal controls | 1–11 |
| `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java` | Installation immediately before each nonnull menu assignment | 10 |
| `freeplane/src/main/java/org/freeplane/main/application/FrameComponentMover.java` | Installation immediately before each nonnull destination assignment | 10 |
| `ai-specs/tasks/x11-restored-menu-selection/evidence/` | Frozen seam snapshot, disposable controls, observer, test-display runner, raw evidence and audit inputs | 1, 7, 11–15 |
| `ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py` | Private Xvfb, test-owned Openbox, bounded managed-window readiness and Gradle worker module access | 7–11, 15 |

Use the single lane `restored-menu`. Tasks share listener and test files, so their order is intentional. Explicit dependencies below are additional to that lane order. Modification ranges refer to inspected baseline lines and identify the corresponding method after earlier insertions. Acceptance files are verification artifacts and introduce no application runtime dependency.

### Coverage register

| Specification obligations | Owning tasks |
| --- | --- |
| §§1–2 scope, baseline preservation, real event seam | 1, 10, 15 |
| §3 idempotence, late installation, host transfer and frame-local ownership | 1, 10, 14 |
| §4.1–4.2 combined acquisition, strict properties, independent legacy result, cleanup | 2 |
| §4.3 conversion, representability and approved 2× fixture | 3, 14 |
| §4.4 complete ordered triples | 3, 6–9 |
| §4.5 qualification and every final-check deferral | 6, 9 |
| §5.1–5.2 provisional notification chain and legacy fencing | 4 |
| §5.3 visibility and native-peer lifecycle | 5, 10 |
| §6 ownership, eleven-triple cap and reserved checks | 6, 9 |
| §7.1 effective ordinary pair | 1, 7, 13–14 |
| §7.2–7.3 movement, cleanup and unchecked intervals | 8, 11, 13–14 |
| §8.1 same-seam pre-correction control and independent mutations | 7, 11 |
| §8.2 geometry and property matrix | 2–3 |
| §8.3 notification and episode controls | 4–9 |
| §8.4 deferral and exhaustion matrix | 9 |
| §8.5 movement matrix | 8 |
| §8.6 actual installation and transfer entry points | 10, 14 |
| §§9.1–9.4 twelve native cells, continuity, activation, map preservation, scaling and optional Wayland | 12–14 |
| §10 full suite, independent audit and separate delivery decision | 15 and the controller's subsequent independent final review |

### Corrections in this planning cycle

The preceding planner cycle-attempt-2 plan snapshot at SHA-256 `57c593b08ae445568335bd111e844272c484f111f4d478f62c0420186e946765` is retained under `$STATE_ROOT/reviewer-inputs/plan-57c593b08ae445568335bd111e844272c484f111f4d478f62c0420186e946765.md`. Independent review `reports/planner-review-attempt-7-independent.json` records two open load-bearing findings, `P6-F1` and `P6-F2`. This attempt adds a test-only Gradle launcher that supplies and records the two required module flags in actual test workers, asserts worker module access in the live-peer test, and runs a bounded private Xvfb/Openbox fixture. Before exercising the live adapter, the focused conformance test reads back the non-root parent, shell identity, strict `_NET_FRAME_EXTENTS` metadata and usable peer context. Missing setup fails the test rather than producing a skipped or successful readiness result. The test-owned Openbox process is the only managed process the runner stops. Native Java 11/Xorg/KWin causal acceptance remains separate. The approved design and specification stay unchanged. The current commands validate the plan only and do not establish application build, regression or GUI acceptance results.

## Global Constraints

- The implementation baseline is Freeplane `1.13.x` at `25f7e70756c7d93b11ee9061a4134f61324be873`.
- Production continues to enter through `FrameResynchronizer.install(JFrame)`.
- No second popup creation path or mouse-event translation path may be introduced.
- The existing four-logical-pixel size and outer-position tolerance remains in force for outer-bounds repair.
- `normalBounds` timing and ownership remain with the existing outer-bounds processing. Installation is the explicit exception for reads. Its initial normal bounds are seeded on the first permitted legacy geometry callback because installation performs zero geometry reads. Origin observation never writes them.
- Iconified and partially maximized frames retain their existing behavior. Non-X11 toolkits retain the existing path.
- The wrapper-free Metal/FlatLaf popup behavior remains unchanged. Do not modify, replace or wrap the shared `PopupFactory`.
- Keep production edits within the three Java classes listed in the file table. Keep focused regressions in `FrameResynchronizerTest.java`. Store verification helpers and evidence beneath `ai-specs/tasks/x11-restored-menu-selection/evidence/`.
- Headful focused and full-suite Gradle vectors that can execute the live-peer tests must run through `run_gradle_x11_tests.py`. It starts a private Xvfb and only a test-owned Openbox process, waits at most five seconds for `_NET_SUPPORTING_WM_CHECK`, and passes `--add-exports=java.desktop/sun.awt=ALL-UNNAMED` and `--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED` through `JAVA_TOOL_OPTIONS` to Gradle and its test workers. Preserve existing `JAVA_TOOL_OPTIONS`, record the exact effective value, and fail if either module access is absent. The test-owned conformance fixture must independently read back a non-root native parent, shell identity, and `_NET_FRAME_EXTENTS` with `CARDINAL`, format 32, four items, and zero bytes remaining before calling the live adapter. Missing or malformed managed context fails the focused test and cannot be reported as a skip or a pass. The runner stops only the Openbox process it started. This Xvfb fixture establishes test prerequisites and does not replace Java 11/Xorg/KWin acceptance.
- Use only Python standard-library code in the Gradle test-display runner. Xvfb, Openbox, and xprop are test-environment prerequisites, not application runtime dependencies.
- Installation performs zero geometry reads, origin samples, and repair requests. Repeated installation preserves listener identity, notification history, episode generation, observation budget, and timer ownership. Use a frame-local root-pane client property. No global frame registry is permitted.
- Every origin observation is the complete EDT-ordered sequence `native sample N1 -> one AWT snapshot -> native sample N2`, even when earlier elements fail. Origin timers never invoke legacy processing. Component events and legacy timers never invoke origin observation.
- One explicit restore allows at most eleven complete origin triples and at most one origin repair attempt. It has one immediate observation and at most ten 200 ms deferred observations. Qualification, final-pre-request, inter-request and post-pair checks all count. At least two unused triples must remain after the final-pre-request triple and before either request.
- Every started pair has exactly one effective second geometry request. The second request accepts dimensions only, uses the current live peer, restores original width and height, and sends no native move. An aborted pair validates and closes after cleanup with no post-pair origin triple. Never recreate a disposed peer.
- `PeerResizePreflight preflightPeerResize(PeerSizeTarget target)` is the single preparation operation. It returns immutable readiness and failure information after request-free live-peer/context checks. Call it after a valid final-pre-request triple and the two-triple reservation gate, before marking a repair attempt or issuing the first bounds request. Failed preflight closes with zero origin bounds requests, zero peer-size requests and zero validation calls. Installation never invokes preflight.
- Movement is evaluated after each complete triple and before qualification, convergence or a request. Compare comparable positions within the triple and with every retained target. A move retires the generation. There is no compensating request to a retired position.
- Build with the project-prescribed Java at `$HOME/.sdkman/candidates/java/21.0.8-zulu` and use `gradle`. Configure `JAVA_HOME` and the build process PATH before running the literal Gradle vectors. That SDKMAN executable was absent during planning. Locate or provision the prescribed JDK before build-dependent execution and retain its actual path/version. An absent build prerequisite does not prevent plan validation or independent evidence work. Do not claim these planned build vectors have run.
- Native causal acceptance uses actual Freeplane, Java 11 and native Xorg/KWin. Build Java and acceptance Java have separate roles. Java 8 source compatibility remains required. Use the existing launcher exports for reflective `sun.awt` and opened `sun.awt.X11` access. Do not add launcher/module changes. A denied peer operation is a recorded compatibility failure.
- All deterministic test bodies run on the EDT through `SwingUtilities.invokeAndWait`, with fake monotonic time and controllable queued callbacks. Do not use sleeps to establish qualification or lifecycle barriers. No test may call a private episode step instead of the event/timer entry points.
- Preserve existing test assertions and inspect JUnit XML for selected tests, failures and skips. An empty selection or compile failure supplies no behavioral evidence.
- Run pre-correction and mutation controls in disposable copies. Preserve active worktree bytes. Each control retains a clean run, mutated source digest, exact argv, start/end timestamps, exit code, first failing assertion and a restored clean run.
- Each native matrix cell gets its own process, profile, map copy, raw trace and disposition. An unavailable runtime or a missing stale-origin precondition is explicitly `UNVERIFIED`. A compatibility control cannot establish causal success. Never invent a baseline failure or a successful refresh.
- Use separate test-owned Freeplane processes, profiles, maps and windows. On an available authorized native display, confine synthetic input to the verified test window and retain process/window identity. The display can be shared with the PM. Never direct input to a PM window or signal a PM ancestor, process group, display manager or shared compositor. An inaccessible display or an unidentifiable test window is an unavailable acceptance prerequisite.
- Never execute `reboot`, `shutdown`, `poweroff`, `halt`, `kexec`, any `systemctl` power or sleep verb or target, `init 0|6`, or `telinit 0|6`. Never restart or stop the display manager or `graphical.target`. Never terminate your session or signal the process tree that hosts the PM. If you conclude a host transition is required, write `reboot-required.json` with `{schema: 1, trigger, evidence: [{path, sha256}], provenance: {run_id, lane, attempt, dispatch_key, observed_boot_id}}`, then report it and stop.
- A marker's substantive trigger is one of `kernel-or-driver-update`, `kernel-abi-mismatch`, `failed-unit-requires-reboot`, or `session-host-unavailable`, supported by actual retained captures. Use the current child dispatch identity and observed boot ID. The marker supplies no execution authority.
- This planning dispatch creates no commit. Implementation task commits use the task identifier and preserve any existing user changes. Commit only the paths named in that task after its verification succeeds. Publication and integration remain with the execution owner.
- Task completion establishes only that task's assertions. Independent audit and the final delivery decision remain separate controller/PM steps after Task 15. Do not edit the approved design, approved specification, pinned source plan, PM state or execution manifest during task execution.

## Task 1: Introduce deterministic geometry ports and frame-local installation

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1-466`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/seam-baseline/FrameResynchronizer.java`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/seam-baseline/provenance.json`

**Lane:** restored-menu
**Sequence:** 1
**Dependencies:** none

**Interfaces:**
- Consumes: nothing
- Produces: `FrameResynchronizer.install` with signature `static FrameResynchronizer install(JFrame frame, GeometryAccess geometry, DeferredActions deferred, TimeSource time)`
- Produces: `FrameResynchronizer.GeometryAccess` with signature `interface GeometryAccess { boolean isX11Toolkit(); int state(); boolean visible(); boolean displayable(); Rectangle bounds(); AwtSnapshot awt(); Rectangle legacyOuterBounds(); NativeSample nativeSample(); Rectangle[] screens(); void requestBounds(Rectangle bounds); void requestOriginBounds(Rectangle bounds); PeerResizePreflight preflightPeerResize(PeerSizeTarget target); boolean resizePeer(int width, int height); void validateFrame(); }`
- Produces: `FrameResynchronizer.PeerResizePreflight` with signature `final class PeerResizePreflight { final boolean ready; final String reason; final long shell; final int nativeClientWidth; final int nativeClientHeight; static PeerResizePreflight ready(long shell, int nativeClientWidth, int nativeClientHeight); static PeerResizePreflight unavailable(String reason); }`
- Produces: `FrameResynchronizer.PeerSizeTarget` with signature `final class PeerSizeTarget { final Dimension logicalOuterSize; final Dimension nativeClientSize; final long shell; final long[] extents; final AffineTransform transform; }`
- Produces: `FrameResynchronizer.Cancellation` with signature `interface Cancellation { void cancel(); }`
- Produces: `FrameResynchronizer.DeferredActions` with signature `interface DeferredActions { Cancellation later(int delayMillis, Runnable action); Cancellation originLater(int delayMillis, Runnable action); void barrier(Runnable action); }`
- Produces: `FrameResynchronizer.TimeSource` with signature `interface TimeSource { long nanoTime(); }`
- Produces: `FrameResynchronizer.NativeSample` with signature `final class NativeSample { final Rectangle legacyOuter; final long shell; final long root; final int clientX; final int clientY; final int clientWidth; final int clientHeight; final long[] extents; final boolean extentsValid; final AffineTransform transform; final Point logicalClient; final Dimension logicalClientSize; final int[] logicalExtents; final Rectangle strictOuter; final String unavailableReason; }`
- Produces: `FrameResynchronizer.AwtSnapshot` with signature `final class AwtSnapshot { final Rectangle outer; final Point rootOrigin; final boolean available; }`
- Produces: `PrincipalHarness` with signature `final class PrincipalHarness implements GeometryAccess, DeferredActions, TimeSource`

**Validation:**
- `gradle :freeplane:compileJava :freeplane:compileTestJava --console=plain`
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Pin baseline assertions and add the fixture**

Retain every existing assertion. Add nested package-private ports and immutable value objects using the exact interfaces above. All geometry objects and arrays are defensively copied on construction and on externally returned snapshots. Add `interface Cancellation { void cancel(); }`. A missing root location yields an unavailable snapshot while retaining the available outer rectangle.

Inside the test class create a self-contained `PrincipalHarness` region delimited by `// PRINCIPAL_CONTROL_BEGIN` and `// PRINCIPAL_CONTROL_END`. It owns a Mockito `JFrame`, a real `JRootPane`, registered window/state/component listener lists, fake actual state, visible/displayable flags, native bounds, stale root, scripted native and AWT queues, counters, bounds-request rectangles, size-only requests, a fake monotonic clock, timer callbacks and queue barriers. The fixture constructs the real listener through the common install overload and delivers `WindowEvent` and `ComponentEvent` objects to its registered listeners. Its default geometry is outer `(227,180,1904,1017)`, client origin `(228,214)`, client size `1902x978`, extents `(1,1,34,5)`, shell `100`, root `1`, identity transform and stale AWT root `(229,214)`. Legacy processing issues zero requests for these matching outer bounds.

Define `PrincipalHarness.create()`, `restore()`, `advanceMillis(long)`, `deliverStoppedCallbacks()`, `deliverComponentEvents()`, `queueNative(NativeSample)`, `queueAwt(AwtSnapshot)`, `snapshotCounts()`, `pendingOriginCallbacks()`, and `disposeHost()` in that region. Keep the `onEdt(Runnable)` helper inside the same region. Implement `pendingOriginCallbacks()` from handles scheduled through `originLater`, without depending on later diagnostic types. `later` schedules legacy handles, `originLater` schedules origin handles, and both production methods use one timer-construction helper. This keeps the frozen fixture compilable before an origin episode exists and makes cancelled-handle delivery directly observable. `restore()` sets actual state to `NORMAL` and delivers a real `MAXIMIZED_BOTH -> NORMAL` notification. `advanceMillis(200)` fires one due origin callback without recursively draining newly scheduled callbacks. Deliver legacy timers separately. `deliverStoppedCallbacks()` explicitly invokes retained cancelled callbacks. The fake peer changes native width/height and clears its stale-root flag only when its effective size-only operation really executes. A same-size fake Swing request is elided. `preflightPeerResize(PeerSizeTarget)` copies the dimensions-only target, records one `PREFLIGHT` operation and returns a configurable immutable `PeerResizePreflight`. Its default result is derived from the supplied target and is ready for shell `100` with raw client size `1902x978` in the principal fixture. Add `int preflightCalls`, nullable override `PeerResizePreflight preflightResult`, `int resizeContextReads` and `List<String> peerOperationOrder` to the frozen fixture. A nonnull override supplies the configured success or failure result, and an unset override returns `PeerResizePreflight.ready(target.shell, target.nativeClientSize.width, target.nativeClientSize.height)`. Record `BOUNDS_REQUEST`, `PEER_SIZE_REQUEST` and `VALIDATE` at their actual fake boundaries in that order. A failed result stores no usable resize context and must not change either geometry request ledger. Context inspection counts remain separate from origin reads. No position is present in the prepared target or result.

The fake increments `nativeReads` only for `nativeSample()`, `awtSnapshots` only for `awt()`, and an independent `legacyNativeReads` counter for `legacyOuterBounds()`. Keep `boundsRequests` for `requestOriginBounds(Rectangle)` and `legacyBoundsRequests` for `requestBounds(Rectangle)`. In production both bounds methods call the same `JFrame.setBounds` boundary. The separate port methods expose caller ownership for deterministic counts. They introduce no second native acquisition algorithm, popup path or event translation. `snapshotCounts()` includes only origin reads, origin snapshots, origin bounds requests and peer-size requests. Legacy work remains visible in its separate ledger.

Add these executable assertions to the focused test file, using separate newly created fixtures for each test. The readiness test also asserts that its actual test-worker module reports `java.desktop` exported for `sun.awt` and open for `sun.awt.X11`. The Gradle command may enter this test only through `run_gradle_x11_tests.py`, which starts the private Xvfb and test-owned Openbox fixture and records the module flags supplied through `JAVA_TOOL_OPTIONS`.

```java
@Test
public void repeatedInstallRetainsOneListenerWithoutGeometryReads() throws Exception {
    onEdt(() -> {
        PrincipalHarness h = PrincipalHarness.create();
        FrameResynchronizer first = h.listener;
        FrameResynchronizer again = FrameResynchronizer.install(
            h.frame, h, h, h);
        assertThat(again).isSameAs(first);
        assertThat(h.windowListeners).containsExactly(first);
        assertThat(h.stateListeners).containsExactly(first);
        assertThat(h.componentListeners).containsExactly(first);
        assertThat(h.geometryReads).isZero();
        assertThat(h.nativeReads).isZero();
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
    });
}

private static void onEdt(Runnable action) throws Exception {
    java.util.concurrent.atomic.AtomicReference<Throwable> failure =
        new java.util.concurrent.atomic.AtomicReference<>();
    javax.swing.SwingUtilities.invokeAndWait(() -> {
        try { action.run(); } catch (Throwable caught) { failure.set(caught); }
    });
    if (failure.get() != null) {
        throw new AssertionError(failure.get());
    }
}
```

- [ ] **Step 2: Establish a meaningful failing installation test**

Run the focused vector. The new installation assertion must fail against a seam-only transcription of the baseline because repeated installation registers two listeners or installation reads geometry. Preserve the failure output. A compile error during initial seam transcription is setup evidence and must be followed by the behavioral failing run.

- [ ] **Step 3: Implement the ports and common installation path**

Keep public `void install(JFrame)` and delegate to the injected overload with live adapters. Use the `JRootPane` client property keyed by `FrameResynchronizer.class` to retain the one listener. Guard before constructing adapters with observable reads or registering any listener. The constructor stores references and leaves normal bounds unseeded. Seed them only through permitted legacy processing. Route existing frame/native/toolkit/screen/request/validation/timer operations through the ports while preserving predicates, four-pixel tolerance and legacy timer behavior. The native live adapter initially wraps the existing legacy outer query and explicitly marks strict origin unavailable. Task 2 replaces that acquisition, without retaining another native query path.

Add `PeerSizeTarget` as an immutable dimensions-only description. The sole preparation method is `PeerResizePreflight preflightPeerResize(PeerSizeTarget target)`. It copies the final-pre-request logical outer size, raw native client size, shell, extents and transform, with no x/y coordinates. The immutable result contains only primitive fields and a String. Use a private constructor, `ready(shell,width,height)` for positive shell and client dimensions with reason `READY`, and `unavailable(reason)` for `ready=false`, shell `0`, dimensions `0`, and a nonempty diagnostic. No peer object or mutable geometry escapes in this result. Clear any earlier prepared context at the start of each call, and retain usable context only on success.

On the EDT, the live preflight acquires the AWT lock and resolves the current peer through `AWTAccessor`. Check that it is live, belongs to this frame, uses X11, and has a nonzero shell and display. Resolve and make accessible every method needed by the native resize and cached-dimension update. Read this peer's current extents and graphics transform without reading client/root position or AWT root origin. Require valid strict extents, a supported finite positive-axis transform, exact agreement of shell/extents/transform with the final-pre-request target, and checked representability of the saved native client dimensions and original logical outer dimensions. Reuse Tasks 2–3 decoders/conversion when available. Record context reads separately. Release the AWT lock in `finally` on success and every failure. Issue no `XResizeWindow`, Swing resize, move or validation request during preflight, and never create a peer. Preflight supplies no extra origin triple and cannot establish convergence.

The result reasons are `READY`, `NOT_X11`, `NO_LIVE_PEER`, `NO_DISPLAY`, `REFLECTION_UNAVAILABLE`, `NATIVE_CONTEXT_UNAVAILABLE`, `UNSUPPORTED_TRANSFORM`, `UNREPRESENTABLE_SIZE`, and `TARGET_CONTEXT_CHANGED`. A denied reflective access, missing method, or invalid native context returns the corresponding unavailable result. It never silently authorizes the first geometry request. At the Task 1 boundary strict context remains explicitly unavailable until Tasks 2–3 supply it. No origin pair is reachable yet. Task 7 completes live preflight using those already implemented decoders. The fake has configurable readiness from Task 1 so the same seam supports the later historical principal control.

The second operation's caller supplies only the original logical width and height. It always resolves the current live peer again while locked. A successful preflight does not pin an obsolete peer or authorize a position request.

The live adapter exposes `boolean resizePeer(int width, int height)` through the existing reflection/module-access seam. Its geometry operation is a single `sun.awt.X11.XlibWrapper.XResizeWindow(long display, long shell, int width, int height)` call. Use the current live peer's shell and the existing AWT X11 display. Acquire the AWT lock, resolve the peer again while locked, reject null/disposed peers without creating one, perform the size operation, synchronize that display with `XSync(display, 0)`, update only AWT cached dimensions through `AWTAccessor.ComponentAccessor.setSize(Component,int,int)`, and release the lock in `finally`. Resolve private methods by walking their declaring classes and record reflective-access failures. No call in this boundary may invoke `Component.setBounds`, `Component.setSize`, `ComponentPeer.setBounds`, `XDecoratedPeer.reshape`, `setShellBounds`, `XMoveWindow`, or `XMoveResizeWindow`.

The native request core has no position operands.

```java
Class<?> wrapper = Class.forName("sun.awt.X11.XlibWrapper");
java.lang.reflect.Method resize = wrapper.getDeclaredMethod(
    "XResizeWindow", long.class, long.class, int.class, int.class);
resize.setAccessible(true);
resize.invoke(null, awtDisplay, currentShell, nativeClientWidth, nativeClientHeight);
java.lang.reflect.Method sync = wrapper.getDeclaredMethod("XSync", long.class, int.class);
sync.setAccessible(true);
sync.invoke(null, awtDisplay, 0);
```

Define the reflection adapter's operation as `resizeCurrentShell(int nativeClientWidth, int nativeClientHeight)` so a fake low-level adapter can observe the exact opcode and dimensions. Reflect `SunToolkit.awtLock()` and `awtUnlock()`, `AWTAccessor.getComponentAccessor()`, its `getPeer(Component)` and `setSize(Component,int,int)` methods, `XToolkit.getDisplay()`, and the current peer's `getShell()` and `isDisposed()` methods. Keep reflection details inside the existing Java class. The result-bearing preflight resolves and checks every required method and prepares dimensions before Task 7's first width-changing request. Unavailable readiness records its reason and allows zero pair requests.

When current shell, native extents and transform equal the prepared target, use its saved raw native client width and height. This preserves exact native dimensions even when logical rounding is many-to-one. For a live replacement shell or changed scale/decorations, compute client dimensions from the requested logical outer dimensions and the current native extents, using per-field Java 11 logical conversion and the current peer's size scaling. Require the proposed native dimensions to round back to the requested logical dimensions. The resize adapter may read current extents/transform and peer state, with no `XTranslateCoordinates`, root-origin sample or AWT origin snapshot. These size-context reads are separately identified in diagnostics and never consume an origin triple. Task 2 supplies the shared bounded property decoder and Task 3 supplies checked logical conversion. Until those tasks supply strict native context, live preflight returns `PeerResizePreflight.unavailable("NATIVE_CONTEXT_UNAVAILABLE")`, and an unsupported resize returns `false` with zero requests. No origin pair is reachable at this task boundary. Task 7 completes the same result-bearing preflight and removes the temporary unsupported case. There is one active preparation path and one active native resize path.

Never infer effectiveness from a reflection return alone. Preserve the native request result and independent final-geometry checks. After a started pair, a live peer receives one size-only restoration operation. If current size context cannot be trusted, retain the one attempted dimensions-only operation using the prepared native client dimensions, report its outcome as a compatibility failure, validate, and close without a convergence claim. A disposed frame has no live operation and is never recreated. Task 7 and the Java 11 acceptance cells verify visible, hidden, unreparented and replaced-peer behavior. Generic `SET_SIZE` is excluded because OpenJDK 11 can route that operation through `XMoveResizeWindow`.

- [ ] **Step 4: Verify preservation and freeze the same-seam baseline**

Run all validation vectors. Add characterization assertions for legacy state changes, native-unavailable behavior, exact four/five-pixel tolerance boundaries, component callbacks, deferred retry ownership and `normalBounds` updates. Freeze the resulting Java source into `evidence/seam-baseline/FrameResynchronizer.java` and record its SHA-256, scoped baseline hashes, exact command receipts and the fixture-region digest in `provenance.json`. This snapshot has no client-origin episode and supplies the later compilable pre-correction control. Copying source into evidence grants it no runtime role.

- [ ] **Step 5: Commit the authorized task boundary**

Preserve the checked diff and receipts, then commit the verified task paths.

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java ai-specs/tasks/x11-restored-menu-selection/evidence/seam-baseline
git --no-pager commit -m "x11-restored-menu-selection T-001 Add deterministic frame geometry seam"
```

## Task 2: Acquire combined native geometry and validate frame-extents ownership

**Implementer tier:** Capable

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:142-305`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 2
**Dependencies:** Task 1

**Interfaces:**
- Consumes: `FrameResynchronizer.NativeSample` from Task 1 with signature `final class NativeSample { final Rectangle legacyOuter; final long shell; final long root; final int clientX; final int clientY; final int clientWidth; final int clientHeight; final long[] extents; final boolean extentsValid; final AffineTransform transform; final Point logicalClient; final Dimension logicalClientSize; final int[] logicalExtents; final Rectangle strictOuter; final String unavailableReason; }`
- Produces: `FrameResynchronizer.readNativeGeometry` with signature `static NativeSample readNativeGeometry(Component component, com.sun.jna.platform.unix.X11 x11, NativePeerAccess access)`
- Produces: `FrameResynchronizer.NativePeerAccess` with signature `interface NativePeerAccess { long shell(Component component); AffineTransform transform(Component component); boolean isX11Toolkit(); }`
- Produces: `FrameResynchronizer.PropertyPayload` with signature `final class PropertyPayload { final int status; final long actualType; final int format; final long itemCount; final long bytesAfter; final boolean pointerPresent; final int nativeLongSize; final byte[] bytes; }`
- Produces: `FrameResynchronizer.decodeStrictExtents` with signature `static long[] decodeStrictExtents(PropertyPayload property)` returning four validated unsigned values or `null`
- Produces: `FrameResynchronizer.PropertyCopier` with signature `interface PropertyCopier { byte[] copy(com.sun.jna.Pointer pointer, int nativeLongSize, int count); }`
- Produces: `FrameResynchronizer.readNativeGeometryWithCopier` with signature `static NativeSample readNativeGeometryWithCopier(Component component, com.sun.jna.platform.unix.X11 x11, NativePeerAccess access, PropertyCopier copier)`

**Validation:**
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Add deterministic Xlib acquisition controls**

Mock the existing JNA `X11` interface and inject shell/transform access. Stub `XGetWindowProperty` through its reference arguments and a retained `Memory` allocation. Keep the pointer and fake display strongly referenced for the whole assertion. Assert one shell resolution, display open, translation, geometry, property and transform acquisition per combined sample. Assert the same shell and root feed every native call. No AWT insets method may be invoked.

Define a nested `PropertyFixture` with fields `int status`, `long actualType`, `int format`, `long nitems`, `long bytesAfter`, `byte[] payload`, and `boolean throwsOnRead`. Separate raw-pointer acquisition tests from bounded-decoder tests. Raw JNA fixtures always allocate at least the native-long slots advertised by the metadata. `PointerByReference.getValue()` loses `Memory` allocation bounds, so no raw fixture may advertise four items while allocating only three. Truncation is injected as a bounded byte array at `PropertyCopier` or directly into `PropertyPayload`, before the strict decoder reads any slot.

Use `assertPropertyCase(String name, PropertyFixture fixture, boolean strictAvailable, Rectangle expectedLegacy)` for metadata/legacy comparisons and `decodeStrictExtents(PropertyPayload)` for bounded payload cases. Execute every row below.

| Property fixture | Strict result | Legacy result |
| --- | --- | --- |
| Successful CARDINAL, 32, four native-long items, no remaining bytes | Available | Existing lenient result |
| Four zero extents | Available undecorated | Existing result |
| Missing atom, unreadable property, query failure | Unavailable with reason | Existing zero-extents fallback |
| Wrong actual type | Unavailable | Preserve baseline lenient decoded result |
| Format other than 32 | Unavailable | Preserve baseline fallback |
| Three items | Unavailable | Preserve baseline fallback |
| Five items | Unavailable | Preserve baseline first-four-item behavior |
| Nonzero remaining bytes | Unavailable | Preserve baseline first-four-item behavior |
| Null pointer | Unavailable | Preserve baseline fallback |
| Four reported items and a bounded payload containing three native-long slots | Unavailable before decoding slot four | Decoder/copy-seam test only, with no undersized raw allocation |
| Unsigned extent `0x80000000` or `0xffffffff` | Unavailable | Preserve baseline signed cast semantics |

For every raw-pointer row with a nonnull returned pointer assert exactly one `XFree`, including metadata rejection, a copier exception and subsequent transform failure. A short copier-result test uses a correctly sized original allocation and returns a three-slot byte array. It must reject strict geometry and free that original pointer once. Assert exactly one `XCloseDisplay` whenever opening succeeded, including translation/geometry/property exceptions. Assert zero close for failed open and zero free for a null pointer. Independently test the bounded decoder with `nativeLongSize` 4 and 8, a payload one byte shorter than four slots, and the three-slot payload. Those decoder calls allocate no native memory.

```java
assertThat(sample.unavailableReason).isNotEmpty();
org.mockito.Mockito.verify(x11, org.mockito.Mockito.times(1)).XFree(property);
org.mockito.Mockito.verify(x11, org.mockito.Mockito.times(1)).XCloseDisplay(display);
```

- [ ] **Step 2: Record behavioral failures**

Run the focused vector with the combined-query adapter compiled. Require failing assertions for strict property metadata and pointer cleanup on injected failures. Preserve output before modifying acquisition.

- [ ] **Step 3: Extend the existing query once**

Replace the old query body with the combined acquisition. `getNativeWindowBounds(Component)` delegates to that reader's legacy rectangle. The three-argument `readNativeGeometry` delegates once to `readNativeGeometryWithCopier` with the production bounded-copy adapter. The four-argument boundary owns the only acquisition body and lets cleanup tests inject a short byte-array result or a copy exception safely. Both paths share shell, display, root translation, geometry, property and graphics transform. Preserve legacy `Math.round` calculations, positive-scale fallback, integer casts, implausible outer dimensions below `100`, and null-on-native-failure semantics. Strict rejection never clears a usable legacy result.

Decode format-32 data from `NativeLong.SIZE` storage, treating each low 32-bit protocol value as unsigned. The raw adapter relies on Xlib's allocation contract for the returned `nitems`. When metadata permits legacy decoding, copy exactly four native-long slots into a byte array through `PropertyCopier` and retain that copy for strict and legacy interpretation. For other formats/counts, preserve the metadata without reading unavailable slots. `PropertyPayload` carries the copied byte length and native-long slot width explicitly. It owns a defensive copy of its bytes and has no raw-pointer accessor.

`decodeStrictExtents` first checks successful status, CARDINAL type, format 32, itemCount exactly four, bytesAfter zero, pointerPresent and `bytes.length >= 4 * nativeLongSize`. Validate nativeLongSize as 4 or 8 and use checked length arithmetic before creating a native-order `ByteBuffer`. Decode only after these checks. Mask every decoded slot with `0xffffffffL` and reject values above `Integer.MAX_VALUE`. A three-slot or short byte payload is unavailable without any fourth-slot access. Do not attempt to discover raw native allocation length from a plain JNA `Pointer`.

The raw adapter retains the original property pointer and releases it in `finally`, independently of copy/decode results. Release the display in an outer `finally`. Raw-pointer cleanup tests inject safe copy failures using full allocations. Strict decoder tests inject truncated arrays at the bounded seam. These are distinct controls.

```java
long protocolValue = nativeSlot & 0xffffffffL;
boolean inRange = protocolValue <= Integer.MAX_VALUE;
```

Keep native root, shell, extents-valid flag, raw coordinates/dimensions, all six transform components, legacy rectangle and a specific strict-unavailability reason in immutable samples. Task 3 supplies strict logical conversion. The resize adapter reuses this property's bounded metadata/decoder for dimension preparation without performing a client-origin observation.

- [ ] **Step 4: Verify strict and legacy outcomes separately**

Run the focused vector and inspect every property row and cleanup assertion. Include translation false, geometry status zero, absent shell, failed display open, graphics-transform exception, and valid property followed by an arithmetic/strict failure. Legacy expectations come from the pre-change calculation and are literal fixtures. Do not derive expectations by calling the production decoder.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-002 Capture coherent native geometry"
```

## Task 3: Convert strict logical geometry and capture complete observation triples

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:142-305`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 3
**Dependencies:** Task 1, Task 2

**Interfaces:**
- Consumes: `FrameResynchronizer.readNativeGeometry` from Task 2 with signature `static NativeSample readNativeGeometry(Component component, com.sun.jna.platform.unix.X11 x11, NativePeerAccess access)`
- Consumes: `FrameResynchronizer.GeometryAccess` from Task 1 with signature `interface GeometryAccess { boolean isX11Toolkit(); int state(); boolean visible(); boolean displayable(); Rectangle bounds(); AwtSnapshot awt(); Rectangle legacyOuterBounds(); NativeSample nativeSample(); Rectangle[] screens(); void requestBounds(Rectangle bounds); void requestOriginBounds(Rectangle bounds); PeerResizePreflight preflightPeerResize(PeerSizeTarget target); boolean resizePeer(int width, int height); void validateFrame(); }`
- Consumes: `FrameResynchronizer.PeerResizePreflight` from Task 1 with signature `final class PeerResizePreflight { final boolean ready; final String reason; final long shell; final int nativeClientWidth; final int nativeClientHeight; static PeerResizePreflight ready(long shell, int nativeClientWidth, int nativeClientHeight); static PeerResizePreflight unavailable(String reason); }`
- Produces: `FrameResynchronizer.logicalField` with signature `static Integer logicalField(long value, double scale)`
- Produces: `FrameResynchronizer.captureTriple` with signature `OriginTriple captureTriple()`
- Produces: `FrameResynchronizer.OriginTriple` with signature `final class OriginTriple { final NativeSample first; final AwtSnapshot awt; final NativeSample second; final boolean internallyStable; final boolean outerMatches; final boolean originsMatch; }`

**Validation:**
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Add literal conversion and ordering fixtures**

Use raw client `(229,235,1200,774)`, extents `(1,1,22,5)`, scales `(2,2)`. Assert client `(114,117)`, dimensions `(600,387)`, extents `(0,0,11,2)`, strict outer `(114,106,600,400)`, and separately preserved legacy outer `(114,107,601,401)`. AWT root `(115,117)` must stay available and differ by one. Add per-axis scales `(2,1.5)`, positive/negative half ties, odd extents, physical coordinates sharing one logical value, and four-zero extents.

```java
assertThat(FrameResynchronizer.logicalField(229, 2)).isEqualTo(114);
assertThat(FrameResynchronizer.logicalField(230, 2)).isEqualTo(115);
assertThat(FrameResynchronizer.logicalField(-229, 2)).isEqualTo(-115);
assertThat(FrameResynchronizer.logicalField(-228, 2)).isEqualTo(-114);
assertThat(FrameResynchronizer.logicalField(1, 2)).isEqualTo(0);
```

Reject NaN/infinite/nonpositive scales, nonzero shear or rotation, unrepresentable converted fields, subtraction overflow, dimension-addition overflow, nonpositive outer dimensions, dimensions above `Integer.MAX_VALUE`, and unrepresentable endpoints. Preserve the legacy result in each strict-only rejection.

Drive the registered restore entry point once episode observation is enabled by Task 6. For this task's pure reader unit tests, call the installed listener's package-private `captureTriple()` boundary. That reader assembles observations without admission, timer, request or episode-state changes. Record ordered markers `N1,AWT,N2`. A missing first sample, unavailable AWT root, thrown root lookup, or first-sample movement must still record both native calls and one AWT call. Keep these assertions in a helper reused by later event-entry tests.

- [ ] **Step 2: Record conversion failures**

Run the focused vector. Require a wrong half-tie, wrong strict rectangle or missing second read assertion before implementing the strict conversion. Do not label a missing helper compile failure as the regression.

- [ ] **Step 3: Implement checked conversion and immutable triples**

Use the exact Java 11 per-field rounding rule and reject saturation. A boxed null is the explicit unavailable field result.

```java
static Integer logicalField(long value, double scale) {
    if (!Double.isFinite(scale) || scale <= 0) {
        return null;
    }
    double rounded = Math.ceil(value / scale - 0.5d);
    if (!Double.isFinite(rounded) || rounded < Integer.MIN_VALUE
            || rounded > Integer.MAX_VALUE) {
        return null;
    }
    return (int) rounded;
}
```

Apply x scale to client x/width and left/right, and y scale to client y/height and top/bottom. Derive outer geometry in `long`, then validate coordinates, dimensions and endpoints before integer construction. Preserve the complete transform as a stability key. A nonfinite transform component or unsupported shear/rotation rejects strict geometry. No AWT insets or inverse physical-pixel round trip participates.

Capture `N1`, then exactly one `AwtSnapshot`, then `N2`, isolating unavailable/exception results so the second call completes. Internal stability compares raw shell, root, client position/size, all extents, validity and transform. `outerMatches` requires strict availability and exact current AWT rectangle equality. Keep root equality separate from geometric stability. Movement evaluation follows the complete triple and will precede convergence in Tasks 6–8.

- [ ] **Step 4: Run the geometry and ownership controls**

Run all validation vectors, including Task 2 property cleanup cases. Add a defensive-copy test that mutates input arrays/rectangles after a sample is constructed and proves the retained sample remains unchanged. Confirm a strict-unavailable sample still returns its separately available legacy outer rectangle.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-003 Match X11 logical geometry semantics"
```

## Task 4: Admit provisional notification chains and fence legacy restore requests

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:332-359`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:403-465`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 4
**Dependencies:** Task 1, Task 2, Task 3

**Interfaces:**
- Consumes: `FrameResynchronizer.install` from Task 1 with signature `static FrameResynchronizer install(JFrame frame, GeometryAccess geometry, DeferredActions deferred, TimeSource time)`
- Produces: `FrameResynchronizer.acceptNotification` with signature `private boolean acceptNotification(int oldState, int newState)`
- Produces: `FrameResynchronizer.isFullRestore` with signature `static boolean isFullRestore(int oldState, int newState, int actualState)`

**Validation:**
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Add notification sequence tests at the registered listener**

Keep notification history independent of `lastKnownWindowState` and normal bounds. Add a table helper that delivers each real event and records accepted history plus state-triggered legacy work.

| Sequence | Expected history/work |
| --- | --- |
| Install normal, silent pre-show maximize, opened, first maximize-to-normal edge | Accept restore exactly once |
| Install already maximized, first restore | Accept restore exactly once |
| First unchanged event, then genuine restore | Unchanged edge does no work and does not anchor |
| First changing normal-to-maximized event while actual already normal, then restore | First advances history only, second permits restore work |
| Queued normal-to-maximized then maximized-to-normal while actual normal | Ordered acceptance, geometry work only on restore |
| Anchored normal then isolated duplicate restore | Reject without reads, requests or normal-bounds update |
| Incompatible old state after anchoring | Reject without reseeding |
| Iconified old state or partial maximize transition | Baseline behavior, zero origin admission |
| Non-X11 toolkit | Baseline path, zero origin admission |

```java
assertThat(FrameResynchronizer.isFullRestore(
    Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL)).isTrue();
assertThat(FrameResynchronizer.isFullRestore(
    Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, Frame.NORMAL, Frame.NORMAL)).isFalse();
assertThat(FrameResynchronizer.isFullRestore(
    Frame.MAXIMIZED_HORIZ, Frame.NORMAL, Frame.NORMAL)).isFalse();
```

- [ ] **Step 2: Show the stale-edge request failure**

Use remembered normal target A and current coherent native/AWT target B. Deliver a rejected or actual-state-superseded restore before a pending component callback. Require zero requests to A, zero origin samples and unchanged normal-bounds bookkeeping. Run the focused vector and retain the baseline behavioral failure.

- [ ] **Step 3: Implement independent notification acceptance**

Ignore equal old/new events. If unanchored, anchor to the first changing event's old state, then accept its edge once. If anchored, require old state equals last accepted state and new differs. Advance accepted history before testing actual-state equality. Reject stale edges with no geometry calls or bookkeeping writes. On accepted edges perform state-triggered geometry work only when accepted new state equals current actual state.

```java
static boolean isFullRestore(int oldState, int newState, int actualState) {
    return (oldState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
        && (oldState & Frame.ICONIFIED) == 0
        && newState == Frame.NORMAL && actualState == Frame.NORMAL;
}
```

For accepted restores prefer current usable native outer geometry. Use remembered normal bounds only when current native outer geometry is unavailable. Never request a remembered A after comparable movement to B has retired that target. Keep component/deferred legacy behavior and its four-pixel tolerance. Task 6 adds the origin episode at this accepted full-restore branch without changing this admission contract.

- [ ] **Step 4: Verify startup and queued ordering**

Run all vectors. Assert initial `windowOpened` does not reseed an accepted chain, including actual normal state before a queued restore. Assert installation causes zero geometry reads. Record accepted-edge decisions separately from actual-state decisions in test diagnostics.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-004 Fence restore notification admission"
```

## Task 5: Fence hide/show and native-peer lifecycle callbacks

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:318-385`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 5
**Dependencies:** Task 1, Task 4

**Interfaces:**
- Consumes: `FrameResynchronizer.acceptNotification` from Task 4 with signature `private boolean acceptNotification(int oldState, int newState)`
- Consumes: `FrameResynchronizer.DeferredActions` from Task 1 with signature `interface DeferredActions { Cancellation later(int delayMillis, Runnable action); Cancellation originLater(int delayMillis, Runnable action); void barrier(Runnable action); }`
- Produces: `FrameResynchronizer.invalidateNotificationEpoch` with signature `private void invalidateNotificationEpoch()`
- Produces: `FrameResynchronizer.rearmAfterBarrier` with signature `private void rearmAfterBarrier()`

**Validation:**
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Add lifecycle-boundary entry-point tests**

First anchor normal history using an accepted maximize/restore pair. For an existing hidden peer, deliver `componentHidden`, silently maximize, show, deliver stale notifications before the captured queue barrier, then release the barrier and deliver the genuine first restore. Repeat after `windowClosed`, peer recreation, show and `windowOpened`. Retain the same frame-local listener and recreate only its native peer identity.

Before the barrier assert zero origin work, zero state-triggered requests and no history advancement. After it assert fresh unanchored history and acceptance of exactly one genuine restore. Manually invoke a barrier from a previous lifecycle and a cancelled timer callback and require zero geometry reads before any frame/native access. Repeated shown/opened callbacks must enqueue at most one current barrier.

```java
long beforeReads = h.geometryReads;
Runnable obsoleteBarrier = h.pendingBarrier();
h.hideThenShowExistingPeer();
obsoleteBarrier.run();
assertThat(h.geometryReads).isEqualTo(beforeReads);
assertThat(h.admissionArmed()).isFalse();
```

Implement the named fixture helpers in the test file by delivering registered component/window events and controlling the barrier queue. They never call the production lifecycle methods directly.

- [ ] **Step 2: Record stale-history failures**

Run the focused vector. Require a failure showing old normal history rejects the subsequent genuine restore or an obsolete barrier reads/rearms a newer lifetime. Keep the assertion and event order in the receipt.

- [ ] **Step 3: Implement invalidation and deferred re-arming**

On hidden or closed invalidate the lifecycle generation, clear the notification anchor and disarm admission. Stop any owned deferred callback whose lifetime has ended without changing ordinary visible legacy retry semantics. Task 6 extends these same handlers to close the origin episode when that episode exists. This task introduces no call to a method supplied only by a later task. Notifications while disarmed are discarded before history/geometry access.

On a later shown/opened boundary capture the current lifecycle generation and enqueue one barrier. Before any read, its callback rejects an obsolete generation. Only a current barrier may read visible/displayable status, clear pending-barrier ownership and arm a fresh unanchored epoch. A callback for a no-longer-displayable frame leaves admission disarmed. Initial opening without preceding hide/close preserves an anchored chain.

```java
final long token = notificationLifecycleGeneration;
deferred.barrier(() -> {
    if (token != notificationLifecycleGeneration || !rearmPending) {
        return;
    }
    rearmPending = false;
    if (geometry.visible() && geometry.displayable()) {
        notificationAnchored = false;
        admissionArmed = true;
    }
});
```

- [ ] **Step 4: Verify both peer lifetimes**

Run all vectors. Repeat the existing-hidden-peer and recreated-peer tests with an unchanged first notification and with `windowOpened` preceding queued restore delivery. Once Task 6 exists, these same tests also assert one bounded episode and no origin callback crossing the generation. No installation, transfer, ordinary geometry callback or legacy timer reseeds history.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-005 Fence frame lifecycle notification epochs"
```

## Task 6: Add bounded origin episodes and two-tick qualification

**Implementer tier:** Capable

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:307-466`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 6
**Dependencies:** Task 1, Task 3, Task 4, Task 5

**Interfaces:**
- Consumes: `FrameResynchronizer.captureTriple` from Task 3 with signature `OriginTriple captureTriple()`
- Consumes: `FrameResynchronizer.isFullRestore` from Task 4 with signature `static boolean isFullRestore(int oldState, int newState, int actualState)`
- Consumes: `FrameResynchronizer.TimeSource` from Task 1 with signature `interface TimeSource { long nanoTime(); }`
- Consumes: `FrameResynchronizer.DeferredActions` from Task 1 with signature `interface DeferredActions { Cancellation later(int delayMillis, Runnable action); Cancellation originLater(int delayMillis, Runnable action); void barrier(Runnable action); }`
- Produces: `FrameResynchronizer.beginOriginEpisode` with signature `private void beginOriginEpisode()`
- Produces: `FrameResynchronizer.closeOriginEpisode` with signature `private void closeOriginEpisode(String reason)`
- Produces: `FrameResynchronizer.originDiagnostics` with signature `OriginDiagnostics originDiagnostics()`
- Produces: `FrameResynchronizer.OriginDiagnostics` with signature `final class OriginDiagnostics { final long lifecycleGeneration; final long originGeneration; final int observations; final int remaining; final int repairAttempts; final int requests; final boolean active; final boolean timerPending; final String closureReason; }`
- Produces: `FrameResynchronizer.originTrace` with signature `java.util.List<OriginTraceEntry> originTrace()`
- Produces: `FrameResynchronizer.OriginTraceEntry` with signature `final class OriginTraceEntry { final String kind; final long nanos; final NativeSample nativeSample; final AwtSnapshot awtSnapshot; final Rectangle requestedBounds; final Dimension requestedSize; final Boolean effective; final String reason; }`

**Validation:**
- `gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Assert admission and independent timer ownership**

Extend the registered-entry fixture tests from Tasks 4–5. An accepted X11 full restore must perform one immediate complete triple even if outer bounds agree and no component event follows. Advancing fake time to 199 ms must not qualify. The same stable target at 200 ms qualifies. Component moved/resized events and the legacy timer must not increment origin counts or start/reset an episode. An origin timer must not invoke legacy processing or normal-bounds bookkeeping.

```java
@Test
public void fullRestoreStartsOriginObservationWithoutComponentEvent() throws Exception {
    onEdt(() -> {
        PrincipalHarness h = PrincipalHarness.create();
        h.restore();
        assertThat(h.nativeReads).isEqualTo(2);
        assertThat(h.awtSnapshots).isEqualTo(1);
        assertThat(h.originTimerDelay()).isEqualTo(200);
        int nativeReads = h.nativeReads;
        h.deliverLegacyTimer();
        h.deliverComponentEvents();
        assertThat(h.originNativeReads()).isEqualTo(nativeReads);
    });
}
```

Keep separate fake counters for origin and legacy native acquisition so legacy events remain observable without contaminating origin limits. Legacy processing uses `legacyOuterBounds()` and `later()`. Origin processing uses `nativeSample()`, `awt()`, `requestOriginBounds(Rectangle)` and `originLater()`. Both native geometry methods share the same combined production reader. Add the inspection helper methods outside the frozen principal-control region. The origin counter and timer ownership methods already exist in the frozen fixture.

Test eleven unavailable triples, no later component event, matching logical roots, a one-pixel stale root, unavailable-first-then-available geometry, iconification, partial maximization, non-X11, a new maximize, actual state changing away from normal, and superseding full restore. Manually deliver stopped callbacks after convergence, exhaustion and supersession and compare every count.

- [ ] **Step 2: Record the missing-episode failure**

Run the focused vector. The immediate-read assertion must fail against the previous task's listener. Preserve the assertion failure and the no-component-event sequence.

- [ ] **Step 3: Implement episode state and qualification**

Add an EDT-confined origin episode containing generation, observation count, candidate and its monotonic timestamp, eligible target, retained comparable targets, repair-attempt state, owned one-shot timer, original/intermediate geometry and closure reason. The origin generation and the notification lifecycle generation are separate counters. Every callback captures both required identities and rejects obsolete ownership before any frame/toolkit/native read or clearing of current timer ownership.

```java
final long token = originGeneration;
final long lifetime = notificationLifecycleGeneration;
originTimer = deferred.originLater(200, () -> {
    if (token != originGeneration || lifetime != notificationLifecycleGeneration
            || originEpisode == null || !originEpisode.active) {
        return;
    }
    originTimer = null;
    observeOriginEpisode();
});
```

Define `private void observeOriginEpisode()` as the sole origin-timer work entry. It checks actual normal state and remaining budget, consumes one triple, evaluates available comparable movement, then qualification/convergence. The first stable native/AWT outer match with available AWT root records a candidate. A second stable equal target at least `200_000_000L` nanoseconds later creates eligibility. A stale root does not disqualify the target. Preserve retained positions for movement comparison even if a candidate is invalidated.

Immediately perform a separate final-pre-request triple for an eligible target. Movement retires the episode. Any other unavailable/unstable/mismatched result consumes its triple, issues zero requests, clears current qualification, preserves generation and remaining budget, and schedules the next 200 ms observation. Later repair must requalify with two ticks and use a fresh final check. Matching roots in an otherwise invalid final check never converge. A stable matching-origin final check closes with zero requests.

At this independently testable task boundary, a stable stale-origin target continues bounded observation without issuing requests. Task 7 replaces that eligible stale-target branch with the specified single pair. Do not add a fake resize success, a future-method call, or a second execution path.

Retain at most 64 immutable trace entries for the current or most recently closed episode. Entry kinds are `NATIVE_1`, `AWT`, `NATIVE_2`, `PEER_PREFLIGHT`, `BOUNDS_REQUEST`, `PEER_SIZE_REQUEST`, `VALIDATE`, and `CLOSE`. Record all sample values, monotonic timestamps, requested geometry, peer outcomes and closure reasons synchronously where those operations occur. Return a deeply copied unmodifiable list from `originTrace()`, without frame/native reads or budget changes. The cap covers eleven triples and their bounded request/closure records. Replace the prior episode trace only on the next explicit full restore, and never append unbounded component-event history. Tasks 7–8 append request/cleanup outcomes through this same bounded trace.

Closing increments origin generation, stops only the origin timer, retains the closed diagnostic record and performs no origin sampling. Integrate closure into the hide/close handlers from Task 5. Close on convergence, exhaustion, full maximize, iconification, state away from normal and distinct movement. New full restore is the only episode constructor. `originDiagnostics()` returns an immutable snapshot without reads or side effects.

- [ ] **Step 4: Verify bounded observation and lifecycle integration**

Run all vectors. For permanent unavailability assert exactly 11 triples, 22 native reads, 11 AWT snapshots, zero requests, no convergence and no callback. Assert origin counts remain unchanged after delayed component events and manually delivered stopped callbacks. Check the Task 5 hide/show cases now produce exactly one new episode after their barrier and preserve the other frame's state.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-006 Bound restore origin observations"
```

## Task 7: Perform the effective width-change and size-only restoration pair

**Implementer tier:** Capable

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:307-466`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py`

**Lane:** restored-menu
**Sequence:** 7
**Dependencies:** Task 1, Task 2, Task 3, Task 6

**Interfaces:**
- Consumes: `FrameResynchronizer.GeometryAccess` from Task 1 with signature `interface GeometryAccess { boolean isX11Toolkit(); int state(); boolean visible(); boolean displayable(); Rectangle bounds(); AwtSnapshot awt(); Rectangle legacyOuterBounds(); NativeSample nativeSample(); Rectangle[] screens(); void requestBounds(Rectangle bounds); void requestOriginBounds(Rectangle bounds); PeerResizePreflight preflightPeerResize(PeerSizeTarget target); boolean resizePeer(int width, int height); void validateFrame(); }`
- Consumes: `FrameResynchronizer.PeerResizePreflight` from Task 1 with signature `final class PeerResizePreflight { final boolean ready; final String reason; final long shell; final int nativeClientWidth; final int nativeClientHeight; static PeerResizePreflight ready(long shell, int nativeClientWidth, int nativeClientHeight); static PeerResizePreflight unavailable(String reason); }`
- Consumes: `FrameResynchronizer.decodeStrictExtents` from Task 2 with signature `static long[] decodeStrictExtents(PropertyPayload property)`
- Consumes: `FrameResynchronizer.logicalField` from Task 3 with signature `static Integer logicalField(long value, double scale)`
- Consumes: `FrameResynchronizer.PeerSizeTarget` from Task 1 with signature `final class PeerSizeTarget { final Dimension logicalOuterSize; final Dimension nativeClientSize; final long shell; final long[] extents; final AffineTransform transform; }`
- Consumes: `FrameResynchronizer.originDiagnostics` from Task 6 with signature `OriginDiagnostics originDiagnostics()`
- Consumes: `PrincipalHarness` from Task 1 with signature `final class PrincipalHarness implements GeometryAccess, DeferredActions, TimeSource`
- Produces: `FrameResynchronizer.refreshEligibleTarget` with signature `private void refreshEligibleTarget(OriginTriple finalCheck)`
- Produces: `FrameResynchronizer.originConverged` with signature `private boolean originConverged(OriginTriple triple)`
- Produces: `FrameResynchronizerTest.equalOuterBoundsStaleRootRequiresEffectivePair` with signature `public void equalOuterBoundsStaleRootRequiresEffectivePair() throws Exception`
- Produces: `FrameResynchronizerTest.failedPeerResizePreflightClosesBeforeEitherRequest` with signature `public void failedPeerResizePreflightClosesBeforeEitherRequest() throws Exception`
- Produces: `FrameResynchronizerTest.livePeerResizePreflightReportsReadinessWithoutRequests` with signature `public void livePeerResizePreflightReportsReadinessWithoutRequests() throws Exception`
- Produces: `run_gradle_x11_tests.py` with signature `python3 run_gradle_x11_tests.py -- <gradle-argv...>`

**Validation:**
- `gradle :freeplane:compileJava :freeplane:compileTestJava --console=plain`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest.failedPeerResizePreflightClosesBeforeEitherRequest --tests org.freeplane.core.ui.components.FrameResynchronizerTest.livePeerResizePreflightReportsReadinessWithoutRequests -PTestLoggingFull --rerun-tasks --console=plain`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

### Test-display runner

Create `run_gradle_x11_tests.py` as a Python-standard-library wrapper. It accepts one `--` followed by a nonempty Gradle argv, verifies `xvfb-run`, `openbox`, and `xprop` are present, re-enters itself once under a private 2560×1600×24 Xvfb, starts only its own `openbox --sm-disable` child, and waits at most five seconds for a nonzero `_NET_SUPPORTING_WM_CHECK` window ID. It preserves the incoming `JAVA_TOOL_OPTIONS`, appends the two required flags, prints the exact effective value and WM readiness to stderr, runs the supplied Gradle argv with that environment, and stops only its owned Openbox child in `finally`. A prerequisite or WM timeout returns nonzero before Gradle. Its inner-run core is:

```python
#!/usr/bin/env python3
import os
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path

FLAGS = (
    "--add-exports=java.desktop/sun.awt=ALL-UNNAMED",
    "--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED",
)
INNER = "FREEPLANE_X11_TEST_RUNNER_INNER"


def main():
    args = sys.argv[1:]
    if args.count("--") != 1:
        print("expected -- followed by Gradle argv", file=sys.stderr)
        return 2
    split = args.index("--")
    gradle_argv = args[split + 1:]
    if not gradle_argv:
        print("Gradle argv is empty", file=sys.stderr)
        return 2
    if os.environ.get(INNER) != "1":
        missing = [name for name in ("xvfb-run", "openbox", "xprop")
                   if shutil.which(name) is None]
        if missing:
            print("missing test prerequisites: " + ", ".join(missing), file=sys.stderr)
            return 2
        env = os.environ.copy()
        env[INNER] = "1"
        return subprocess.run([
            "xvfb-run", "-a", "--server-args=-screen 0 2560x1600x24",
            sys.executable, str(Path(__file__).resolve()), "--", *gradle_argv
        ], env=env, check=False).returncode

    manager = subprocess.Popen(
        ["openbox", "--sm-disable"], stdin=subprocess.DEVNULL,
        stdout=subprocess.DEVNULL, stderr=subprocess.PIPE
    )
    try:
        deadline = time.monotonic() + 5.0
        ready = False
        while time.monotonic() < deadline and manager.poll() is None:
            probe = subprocess.run(
                ["xprop", "-root", "_NET_SUPPORTING_WM_CHECK"],
                capture_output=True, text=True, check=False
            )
            match = re.search(r"window id # 0x([0-9a-fA-F]+)", probe.stdout)
            if probe.returncode == 0 and match and int(match.group(1), 16) != 0:
                ready = True
                break
            time.sleep(0.05)
        if not ready:
            print("Openbox readiness failed within five seconds", file=sys.stderr)
            return 2
        env = os.environ.copy()
        env.pop(INNER, None)
        env["JAVA_TOOL_OPTIONS"] = " ".join(
            value for value in (env.get("JAVA_TOOL_OPTIONS", "").strip(), *FLAGS)
            if value
        )
        print("TEST_WINDOW_MANAGER_READY=openbox", file=sys.stderr)
        print("TEST_WORKER_JAVA_TOOL_OPTIONS=" + env["JAVA_TOOL_OPTIONS"],
              file=sys.stderr)
        return subprocess.run(gradle_argv, env=env, check=False).returncode
    finally:
        if manager.poll() is None:
            manager.terminate()
            try:
                manager.wait(timeout=2)
            except subprocess.TimeoutExpired:
                manager.kill()
                manager.wait()


if __name__ == "__main__":
    raise SystemExit(main())
```

The focused Java test asserts the worker's `java.desktop` module export/open state. The live-frame test separately verifies a managed parent and valid extents before preflight. That readback, not the runner's WM-ready marker alone, admits live native peer checks.

- [ ] **Step 1: Add the principal test inside the frozen fixture region**

Place the following method next to the self-contained `PrincipalHarness` between the principal-control markers. It must use only Task 1 seam types and helper methods. Keep the fixture's separate AWT cached dimensions and native geometry, elidable same-size Swing behavior and effective peer operation.

```java
@Test
public void equalOuterBoundsStaleRootRequiresEffectivePair() throws Exception {
    onEdt(() -> {
        PrincipalHarness h = PrincipalHarness.create();
        Rectangle original = new Rectangle(227, 180, 1904, 1017);
        h.restore();
        assertThat(h.boundsRequests).isEmpty();
        h.advanceMillis(200);
        assertThat(h.boundsRequests).as("equal outer bounds still require the width-changing first request")
            .containsExactly(new Rectangle(227, 180, 1905, 1017));
        org.assertj.core.api.SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(h.peerSizes).as("effective second size-only request")
                .containsExactly(new java.awt.Dimension(1904, 1017));
            softly.assertThat(h.nativeOuter).as("exact final native geometry")
                .isEqualTo(original);
            softly.assertThat(h.awtRoot).as("root convergence after effective refresh")
                .isEqualTo(new java.awt.Point(228, 214));
        });
        assertThat(h.nativeReads).isEqualTo(10);
        assertThat(h.awtSnapshots).isEqualTo(5);
        assertThat(h.preflightCalls).isEqualTo(1);
        assertThat(h.peerOperationOrder).containsExactly(
            "PREFLIGHT", "BOUNDS_REQUEST", "PEER_SIZE_REQUEST", "VALIDATE");
        assertThat(h.validationCalls).isEqualTo(1);
        assertThat(h.pendingOriginCallbacks()).isZero();
        Object closedCounts = h.snapshotCounts();
        h.deliverStoppedCallbacks();
        h.deliverComponentEvents();
        assertThat(h.snapshotCounts()).isEqualTo(closedCounts);
    });
}
```

Make `snapshotCounts()` an immutable value with equality covering origin counts and requests, so later legacy-only callbacks cannot alter that snapshot. Keep `pendingOriginCallbacks()` and `onEdt` inside the frozen region, independent of later diagnostic types. The principal method asserts the first width-changing request before any origin-count assertion. The historical Task 1 source has no origin episode and reaches that behavioral assertion with zero requests. Keep immediate observation and two-tick qualification assertions in separate tests, including `fullRestoreStartsOriginObservationWithoutComponentEvent`, so they cannot mask the required historical failure. The complete candidate principal still asserts five triples, ten native reads, five snapshots, effective restoration, native geometry and root convergence.

Add separate tests for matching roots with zero requests, a one-pixel stale logical root, already-reset AWT width during the inter-request check, maximum-width decrease, failed peer resize and disposal before the second leg. Matching-root convergence and the exhausted reservation gate must perform zero preflight calls.

Add these failed-preflight entry-point controls outside the frozen principal-control region. The fixture fields and result type are already present in Task 1, and Task 6 supplies `originDiagnostics()`. Every unavailable reason is injected independently, with two coherent qualification triples and a coherent stale-root final check. The test uses normal restore/timer entry points and cannot invoke `refreshEligibleTarget` directly.

```java
@Test
public void failedPeerResizePreflightClosesBeforeEitherRequest() throws Exception {
    for (String reason : new String[] { "NOT_X11", "NO_LIVE_PEER", "NO_DISPLAY",
            "REFLECTION_UNAVAILABLE", "NATIVE_CONTEXT_UNAVAILABLE",
            "UNSUPPORTED_TRANSFORM", "UNREPRESENTABLE_SIZE", "TARGET_CONTEXT_CHANGED" }) {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.preflightResult = FrameResynchronizer.PeerResizePreflight.unavailable(reason);
            h.restore();
            h.advanceMillis(200);
            assertThat(h.preflightCalls).as(reason).isEqualTo(1);
            assertThat(h.peerOperationOrder).as(reason).containsExactly("PREFLIGHT");
            assertThat(h.boundsRequests).as(reason).isEmpty();
            assertThat(h.peerSizes).as(reason).isEmpty();
            assertThat(h.legacyBoundsRequests).as(reason).isEmpty();
            assertThat(h.validationCalls).as(reason).isZero();
            assertThat(h.nativeReads).as(reason).isEqualTo(6);
            assertThat(h.awtSnapshots).as(reason).isEqualTo(3);
            FrameResynchronizer.OriginDiagnostics d = h.listener.originDiagnostics();
            assertThat(d.active).as(reason).isFalse();
            assertThat(d.repairAttempts).as(reason).isZero();
            assertThat(d.closureReason).as(reason).isEqualTo("PEER_PREFLIGHT_" + reason);
            assertThat(h.pendingOriginCallbacks()).as(reason).isZero();
            Object closedCounts = h.snapshotCounts();
            h.deliverStoppedCallbacks();
            h.deliverComponentEvents();
            assertThat(h.snapshotCounts()).as(reason).isEqualTo(closedCounts);
            assertThat(h.preflightCalls).as(reason).isEqualTo(1);
        });
    }
}
```

The fake's `NOT_X11` preflight result represents a toolkit/context change after X11 restore admission. The existing non-X11 admission control still starts no episode and calls no preflight. Add a malformed-ready result with a different shell or client dimensions and require `PEER_PREFLIGHT_TARGET_CONTEXT_CHANGED` with zero requests. A readiness-success control is the complete principal test above. It asserts one preflight before one bounds request and one peer-size request, with five triples and convergence.

Add `livePeerResizePreflightReportsReadinessWithoutRequests` using the same live adapter seam. Inject each failed method lookup/access, null/disposed/replaced peer, missing display, malformed extents, unsupported transform, invalid dimensions and context mismatch independently. Count lock/unlock and context reads, and assert zero resize/move/validation native operations, zero root/client-origin reads, unavailable readiness with the matching reason, and no prepared usable state. A supported peer returns `ready=true`, reason `READY`, its actual shell and checked native dimensions. That successful call still performs zero geometry requests. Repeating it after an earlier success with a failure must erase the earlier usable context. These low-level tests check adapter behavior in addition to the entry-point controller tests.

- [ ] **Step 2: Record the principal behavioral failure**

Run the focused vector against Task 6. Require failure at the expected first bounds request or expected one-pair/two-request assertion, with compilation successful and the stale-root observation retained. Keep the output and current source hash.

- [ ] **Step 3: Implement the reserved ordinary pair**

At the eligible stale-origin final check, test remaining budget before preflight or any request. With fewer than two unused triples close exhausted and perform zero preflight calls. Otherwise reserve the inter-request and post-pair checks, build the dimensions-only `PeerSizeTarget` from that final check, and invoke `preflightPeerResize(target)` exactly once. This is the preparation operation. It returns readiness after the request-free checks declared in Task 1. No separate void preparation method remains.

If `ready` is false, close with `PEER_PREFLIGHT_` plus its reason, record the failed compatibility prerequisite, and return before marking the single repair attempt or changing either request ledger. Issue zero bounds requests, zero peer-size requests and zero validation calls, retain the three completed qualification/final-check triples, and leave no origin timer. Stopped callbacks cannot retry preflight. If `ready` is true, require its shell and native dimensions to match the prepared final-check target, then mark the one repair attempt and issue the first bounds request. A malformed ready result is an unavailable preflight outcome. Keep the successful-preflight event and failure reason in the bounded trace.

The exact order is final-pre-request triple, reservation gate, one result-bearing preflight, readiness guard, repair-attempt marking, first bounds request, reserved inter-request triple, second size-only request, validation, and an ordinary pair's reserved post-pair triple. A fresh live-peer resolution during the second operation remains mandatory because the peer or transform can change after preflight. That later change uses the abort/cleanup rules. It cannot retroactively turn a failed preflight into a started pair.

With a usable live operation, retain original and intermediate geometry for the generation. Use final-check AWT bounds, which already equal strict native outer bounds. Increase width by one, except decrease when width equals `Integer.MAX_VALUE`.

Finish the shared native-size preparation here. `PeerSizeTarget` contains the original logical outer size, original raw native client size, original shell, original extents and original transform, with no position fields. For an unchanged shell/transform/extents, restore the original raw client dimensions directly. For changed shell/transform/extents, convert current native extents independently into logical fields, subtract their sums from the saved logical outer dimensions with checked arithmetic, and apply the current peer's `scaleUp(int)` size conversion. Accept positive representable native dimensions only when strict scale-down and current logical extents yield the original logical outer width/height. Use the current peer and its current transform under the AWT lock. The size-context query reads extents and transform only, with separate diagnostics and no root/client-origin read. Before the first bounds request this query is performed by `preflightPeerResize(target)` and returns the immutable readiness result. The second operation rechecks current context under the AWT lock. Failed context after the first request still spends the one live second-operation allowance on the prepared raw client dimensions and records failure. It cannot claim a successful restoration or convergence. Remove the temporary unsupported strict-context branch from Task 1. There is one active result-bearing preparation method and one active native resize implementation.

```java
Rectangle original = new Rectangle(finalCheck.awt.outer);
int intermediateWidth = original.width == Integer.MAX_VALUE
    ? original.width - 1 : original.width + 1;
Rectangle intermediate = new Rectangle(original.x, original.y,
    intermediateWidth, original.height);
PeerResizePreflight readiness = geometry.preflightPeerResize(new PeerSizeTarget(
    original.getSize(),
    new Dimension(finalCheck.second.clientWidth, finalCheck.second.clientHeight),
    finalCheck.second.shell, finalCheck.second.extents, finalCheck.second.transform));
if (readiness == null || !readiness.ready
        || readiness.shell != finalCheck.second.shell
        || readiness.nativeClientWidth != finalCheck.second.clientWidth
        || readiness.nativeClientHeight != finalCheck.second.clientHeight) {
    String reason = readiness != null && !readiness.ready
        ? readiness.reason : "TARGET_CONTEXT_CHANGED";
    closeOriginEpisode("PEER_PREFLIGHT_" + reason);
    return;
}
// Mark the sole repair attempt only after readiness has been accepted.
originEpisode.repairAttempts = 1;
geometry.requestOriginBounds(intermediate);
OriginTriple between = consumeReservedInterRequestTriple();
boolean effective = geometry.resizePeer(original.width, original.height);
geometry.validateFrame();
```

Define `consumeReservedInterRequestTriple()` to consume one full triple from its reservation, evaluate movement/abort conditions, and return the observation. Branch on its result before deciding whether the reserved post-pair triple is permitted. The size-only second request is unconditional for a still-live started pair, including an abort. It never uses an absolute x/y from either target. A false peer result closes with a compatibility-failure reason and no convergence. Never claim that reflection's return alone establishes corrected native geometry.

Make all strict convergence decisions, after movement evaluation, use this single predicate. Its complement selects the stale-origin repair branch after the remaining eligibility checks. Do not duplicate a root-equality guard that would mask the specified convergence-condition mutation.

```java
private boolean originConverged(OriginTriple triple) {
    return triple.internallyStable && triple.outerMatches
        && triple.awt.available && triple.originsMatch;
}
```

For an ordinary pair accept inter-request native width equal to original or intermediate, with AWT width independently equal to either. Require the same shell, transform, stable native position, original height and expected extents. A native intermediate width with original AWT width must still reach the second peer operation. After an effective ordinary second leg perform the reserved full post-pair triple, apply movement rules first, and converge only on exact stable native/AWT geometry plus root equality. Otherwise close the target without a second attempt or replenished budget.

Use a guarded finally path to spend the second-request allowance once if an exception occurs after the first request. A disposed current peer is never recreated. Preserve that failure/disposal outcome. Task 8 expands the independent abort/movement controls without changing this one-second-leg contract.

- [ ] **Step 4: Verify effective requests and baseline preservation**

Run all vectors. Assert five triples, ten native reads, five AWT snapshots, one successful preflight, one repair attempt, one position-bearing request, one size-only operation, one validation and exact final geometry for the ordinary stale-root case. For each failed preflight assert three triples, six native reads, three AWT snapshots, one preflight, zero repair attempts, zero requests, zero validation, a reason-bearing closed episode, and no pending callback. Verify successful/failed low-level readiness results, request-free preparation, cleared old context and paired lock ownership independently. The low-level adapter ledger must contain one `XResizeWindow` call on the current peer shell and no `XMoveWindow`, `XMoveResizeWindow`, generic peer `setBounds`, or elidable Swing call. Record dimension preparation separately from the five origin triples.

Add a headful `nativeSizeOnlyResizePreservesPositionAcrossPeerStates` test that enters the same live resize adapter on test-owned frames. Its validation command runs through the Task 7 display runner, which starts Xvfb and test-owned Openbox and confirms the window manager is ready before Gradle starts. Before any adapter call, use test-only X11 queries to wait at most five seconds for the visible decorated frame's native shell to have a parent other than the X root and for `_NET_FRAME_EXTENTS` to read back as `CARDINAL`, format 32, exactly four items, and zero bytes remaining. Assert the checked parent, shell, extent metadata and strict live-context readiness. Missing Openbox, a root-parented shell or invalid/missing extents fails the named test with a diagnostic and cannot become a skip or readiness pass. Use these verified managed frames for the visible reparented cases. Keep hidden-displayable and replaced-peer cases test-owned and verify their current peer context independently before each operation. Under the AWT lock, establish native position B with an independent X11 move while the AWT cached position remains A, then execute the production size-only operation. Independently query native position and size before releasing queued configure delivery. Assert position B and original client dimensions, plus the original logical outer dimensions when current decorations/scale are available. An additional disposed-frame case must perform no native operation and must not call `addNotify`.

Inject a user move immediately before the native size request and independently prove that the second request preserves B. Read-only final native checks performed by this conformance test are outside production observation accounting. Use `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain` for this task's focused validation and require that the headful method executes without skip. The runner must capture and report the exact test-worker module flags and bounded Openbox readiness result. Re-run these conformance cases using Java 11 in the native acceptance harness. Xvfb and build-JDK results retain their own runtime labels and establish no Java 11/KWin causal claim.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py
git --no-pager commit -m "x11-restored-menu-selection T-007 Repair stale root with effective peer resize"
```

## Task 8: Retire moved targets and restore dimensions on every aborted pair

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:307-466`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 8
**Dependencies:** Task 3, Task 6, Task 7

**Interfaces:**
- Consumes: `FrameResynchronizer.refreshEligibleTarget` from Task 7 with signature `private void refreshEligibleTarget(OriginTriple finalCheck)`
- Consumes: `FrameResynchronizer.closeOriginEpisode` from Task 6 with signature `private void closeOriginEpisode(String reason)`
- Produces: `FrameResynchronizer.hasComparableMovement` with signature `private boolean hasComparableMovement(OriginTriple triple)`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Encode the full movement fixture matrix**

Use one shell and transform, client target A `(228,214)`, target B `(428,314)`, the same extents and dimensions, and stale roots until an effective pair. Legacy requests remain zero. Every row delivers events and scheduled callbacks through the installed listener.

| Fixture | Triples | Native reads | AWT snapshots | Origin requests | Result |
| --- | --- | --- | --- | --- | --- |
| First triple A then B, no candidate | 1 | 2 | 1 | 0 | Retired immediately |
| Candidate A, second triple A then B | 2 | 4 | 2 | 0 | Retired before eligibility |
| Two stable A ticks, final check A then B | 3 | 6 | 3 | 0 | Retired before first request |
| Two stable A ticks, final check B then B | 3 | 6 | 3 | 0 | Retired relative to eligible A |
| First request at A, inter-request A then B | 4 | 8 | 4 | 2 | Size-only cleanup at B |
| Inter-request native W+1 while AWT W | 5 | 10 | 5 | 2 | Ordinary repair at A |
| Move completed before first sample, B qualifies | 5 | 10 | 5 | 2 | Ordinary repair at B |

Use one assertion helper with the literal table counts. For every retired row assert no pending origin callback and unchanged counts after delayed intermediate/final-width component events and manually invoked stopped callbacks. Every established B remains B. No request compensates back to A.

```java
assertThat(h.originBoundsRequestsTo(retiredA)).isZero();
assertThat(h.peerSizes).containsExactly(new java.awt.Dimension(originalWidth, originalHeight));
assertThat(h.nativeOuter.width).isEqualTo(originalWidth);
assertThat(h.nativeOuter.height).isEqualTo(originalHeight);
assertThat(h.nativeClientOrigin()).isEqualTo(currentB);
assertThat(h.originDiagnostics().active).isFalse();
```

Implement these inspection helpers in the test fixture without invoking a production origin triple. They read the fake's independent native state.

- [ ] **Step 2: Record cleanup and movement failures independently**

Run the focused vector. Preserve a movement-before-request assertion and a stale-AWT-width cleanup assertion. If Task 7 already satisfies a row, retain its passing control and use a disposable mutation of only the corresponding movement/peer guard to prove the row is discriminating. Do not fabricate a red run or weaken a correct implementation to manufacture one in the active tree.

- [ ] **Step 3: Implement permanent retirement and current-peer cleanup**

After completing each triple compare available positions for the same shell and transform within the triple and against every retained candidate/eligible/refreshed target. Expected intermediate width does not hide a comparable position change. A move before the first episode sample establishes the initial current target and has no earlier target to retire. A distinct position in the first two samples retires even before any candidate exists.

Movement before the first request closes with zero requests. Movement in the inter-request check spends the sole second operation on saved dimensions at the current peer, validates once and closes without another triple. Changed shell, changed transform, unavailable native position and any other untrusted inter-request geometry use the same cleanup branch. Never substitute stale AWT x/y or remembered normal bounds. Retain original/intermediate width identities so their delayed component events cannot form a new target.

Add separate abort fixtures for each of movement, changed shell, changed transform and unavailable native position. Cross them with stale AWT x/y at A while native B, original AWT width while native intermediate width, ordinary width increase and maximum-width decrease. Every live-peer case observes one first request, exactly one effective size-only cleanup, original final dimensions, current legitimate position, no post-pair triple and closed timer.

- [ ] **Step 4: Verify both unchecked intervals without overstating the guarantee**

Inject a completed user move after the final-pre-request triple and before the first position-bearing request. Record the request race and any displaced result as movement-safety `UNVERIFIED`. The test asserts that the classifier refuses a passing placement claim. It does not assert impossible atomic coordination.

Inject another move after the inter-request triple and immediately before the second peer resize. The second request must still preserve the latest native B because it sends dimensions only. Its post-pair triple may retire for movement, with no compensating request. Independently inspect final native width and position without consuming a production observation. Assert a disposed frame gets no new peer and the other frame's active episode is unaffected. Run all vectors.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-008 Restore dimensions while retiring moved targets"
```

## Task 9: Pin observation reservation and final-check deferral boundaries

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:307-466`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 9
**Dependencies:** Task 3, Task 6, Task 7, Task 8

**Interfaces:**
- Consumes: `FrameResynchronizer.originDiagnostics` from Task 6 with signature `OriginDiagnostics originDiagnostics()`
- Consumes: `FrameResynchronizer.refreshEligibleTarget` from Task 7 with signature `private void refreshEligibleTarget(OriginTriple finalCheck)`
- Consumes: `FrameResynchronizer.hasComparableMovement` from Task 8 with signature `private boolean hasComparableMovement(OriginTriple triple)`
- Produces: `FrameResynchronizerTest.reservationAndDeferralMatrix` with signature `public void reservationAndDeferralMatrix() throws Exception`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Add the adjacent reservation cases**

Use parameterized fixture data inside one JUnit test so every row is executed and named in assertion descriptions.

| Leading unavailable triples | Qualification | Final check | Expected complete result |
| --- | --- | --- | --- |
| 6 | 7 and 8, at least 200 ms apart | 9 | Inter-request 10, post-pair 11, 22 native reads, 11 AWT snapshots, one pair, two requests, one validation, exact native geometry and convergence |
| 7 | 8 and 9, at least 200 ms apart | 10 | 20 native reads, 10 AWT snapshots, zero requests, zero validation, exhausted because only one triple remains |
| 11 | None | None | 22 native reads, 11 AWT snapshots, zero requests, no convergence |

```java
assertThat(diagnostics.observations).isEqualTo(expectedTriples);
assertThat(h.originNativeReads()).isEqualTo(2 * expectedTriples);
assertThat(h.originAwtSnapshots()).isEqualTo(expectedTriples);
assertThat(h.totalOriginRequests()).isEqualTo(expectedRequests);
assertThat(h.validationCalls).isEqualTo(expectedValidations);
assertThat(diagnostics.timerPending).isFalse();
```

- [ ] **Step 2: Add every nonmovement final-check failure**

After two stable stale-root qualification triples, independently inject the third triple with unavailable first/second native data, unavailable AWT root, same-position native size disagreement, changed shell, changed transform, changed size, changed extents, or exact native/AWT outer disagreement. Complete both native calls and the AWT call for every row.

At the third triple require 3 observations, 6 native reads, 3 AWT snapshots, zero requests, the same active generation, 8 remaining triples and one pending 200 ms callback. Add a matching-origin but unstable third triple with exactly the same pending outcome. Distinct-position fixtures belong to Task 8 and must retire immediately.

For each deferral restore coherent stale-root geometry. The policy from Task 6 clears qualification after the failed final check, so triple 4 records a new candidate, triple 5 qualifies at least 200 ms later, triple 6 is a fresh final check, and reserved triples 7/8 complete one pair. Assert 8 total triples, 16 native reads, 8 AWT snapshots, two requests, one validation and exact final geometry. Keep retained position references so requalification cannot forget a move.

- [ ] **Step 3: Verify exhaustion after deferral and late callbacks**

Keep all remaining triples unavailable in a separate variant for every failure class. Require exactly 11 triples, 22 reads, 11 snapshots, zero requests, exhausted closure, no convergence and no callback. Deliver cancelled origin callbacks and delayed original/intermediate-width events after both convergence and exhaustion and require all origin counts to remain unchanged.

Run the focused vector. Correct only the responsible counter/reservation/deferral code if an assertion fails. If the assertions are already green, keep them and prove their observer with isolated changes to the `< 2` reservation check, budget increment or second-native-read path.

- [ ] **Step 4: Run the complete focused suite**

Run all vectors. Check origin and legacy callback ledgers remain independent. Confirm no hard-coded test-total expectation, no skipped selected regression, and no path permits a twelfth triple or a second pair for one explicit restore.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-009 Pin origin budget and deferral boundaries"
```

## Task 10: Install before actual main and floating menu assignments

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java:267-283`
- Modify: `freeplane/src/main/java/org/freeplane/main/application/FrameComponentMover.java:36-38`
- Modify: `freeplane/src/main/java/org/freeplane/main/application/FrameComponentMover.java:152-163`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`

**Lane:** restored-menu
**Sequence:** 10
**Dependencies:** Task 1, Task 4, Task 5, Task 6, Task 7, Task 8, Task 9

**Interfaces:**
- Consumes: `FrameResynchronizer.install` from Task 1 with signature `static FrameResynchronizer install(JFrame frame, GeometryAccess geometry, DeferredActions deferred, TimeSource time)`
- Consumes: `FrameResynchronizer.originDiagnostics` from Task 6 with signature `OriginDiagnostics originDiagnostics()`
- Produces: `ApplicationViewController.setFreeplaneMenuBar` with signature `protected void setFreeplaneMenuBar(FreeplaneMenuBar menuBar)`
- Produces: `FrameComponentMover.moveMenuBar` with signature `private void moveMenuBar(JFrame fromFrame, JFrame toFrame)`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `gradle :freeplane:compileJava :freeplane:compileTestJava --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Exercise actual application and transfer entry points**

Keep tests in the focused class. Access package-private application classes through reflection. For the application setter, use a Mockito instance of the real `ApplicationViewController` class with a default answer that returns the destination for `getMenuComponent` and calls the real setter. Invoke the declared `setFreeplaneMenuBar(FreeplaneMenuBar)` method. For transfer, construct the real `FrameComponentMover` with a controlled `ResourceController` and invoke `afterViewChange` with a component parented to the floating destination. Use a test `DefaultKeyboardFocusManager` whose `getActiveWindow()` returns the chosen destination, install it with `KeyboardFocusManager.setCurrentKeyboardFocusManager`, and restore the original manager in `finally`. Queue the real transfer in one `onEdt` call and assert in a second `onEdt` call so the actual `EventQueue.invokeLater` callback runs between them. Do not call `invokeAndWait` recursively on the EDT. Assert the real `moveNonCenterComponents -> moveMenuBar` path ran. Do not replace the transfer body with a test-only transfer routine.

Use a real test-owned JFrame subclass under Xvfb that overrides `setJMenuBar` to assert installation already exists at assignment. Run fresh-destination tests for both platform branches by scoped mocking of `Compat.isMacOsX`, restoring the `apple.laf.useScreenMenuBar` system property in `finally`. The invisible-host return and null-menu assignments must retain baseline behavior. A null menu need not install a new listener. Count all three listener types and retain their identities.

```java
@Override
public void setJMenuBar(javax.swing.JMenuBar menuBar) {
    if (checkAssignment && menuBar != null) {
        assertThat(java.util.Arrays.stream(getWindowStateListeners())
            .filter(FrameResynchronizer.class::isInstance).count()).isEqualTo(1);
    }
    super.setJMenuBar(menuBar);
}
```

The subclass's `checkAssignment` starts false while JFrame construction runs. Enable it immediately before the tested setter call. Dispose only these test-owned frames in teardown. The Xvfb vector supplies a headful test worker and its XML must show these tests executed without skips. Xvfb results establish wiring compatibility only.

- [ ] **Step 2: Record missing-install failures**

Run the Xvfb focused vector against the existing wiring. Require assignment-time assertions to fail separately through the application setter and actual mover. Preserve both failing test names.

- [ ] **Step 3: Add the minimal installation calls**

Keep `ApplicationViewController.initFrame` installation before startup extended-state application. Immediately before each menu assignment in `setFreeplaneMenuBar`, including the Mac branch, install on the resolved `menuComponent` when the menu is nonnull. Add braces only where needed for the existing branch. Import the same listener in `FrameComponentMover` and install on `toFrame` immediately before each nonnull assignment, including its Mac branch.

```java
if (menuBar != null) {
    FrameResynchronizer.install(menuComponent);
}
menuComponent.setJMenuBar(menuBar);
```

Use `toFrame` in the transfer method. Do not change ownership, selected-frame policy, scheduling or component movement.

- [ ] **Step 4: Verify history, late installation and independent frames**

Run repeated main-to-floating-to-main transfers, preserving the same menu-bar object. Compare listener identity, all registration counts, notification history, lifecycle/origin generations, remaining budget, timers and request counts before and after transfer. A transfer adds no episode, origin read or request.

Use injected fixtures separately to assert late installation after completed restore has zero installation-time reads/requests and does not replay it. A subsequent genuine floating-host restore with equal outer bounds and stale root performs one pair and converges. Attribute every request to the destination and keep the other frame at zero. Exercise two active episodes, transfer without supersession, and floating disposal with a queued callback. Disposal retires only that frame and the queued callback reads nothing. Verify the public-install fresh-frame assignment tests remain present so preinstalling injected fixtures cannot hide missing production wiring. Run all vectors.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java freeplane/src/main/java/org/freeplane/main/application/FrameComponentMover.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java
git --no-pager commit -m "x11-restored-menu-selection T-010 Cover transferred menu hosts"
```

## Task 11: Prove the principal regression and independent production mutations

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1-263`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/run_controls.py`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/controls.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/controls/`

**Lane:** restored-menu
**Sequence:** 11
**Dependencies:** Task 1, Task 7, Task 8, Task 9, Task 10

**Interfaces:**
- Consumes: `FrameResynchronizerTest.equalOuterBoundsStaleRootRequiresEffectivePair` from Task 7 with signature `public void equalOuterBoundsStaleRootRequiresEffectivePair() throws Exception`
- Consumes: `FrameResynchronizer.originConverged` from Task 7 with signature `private boolean originConverged(OriginTriple triple)`
- Consumes: `FrameResynchronizerTest.failedPeerResizePreflightClosesBeforeEitherRequest` from Task 7 with signature `public void failedPeerResizePreflightClosesBeforeEitherRequest() throws Exception`
- Consumes: `FrameResynchronizerTest.livePeerResizePreflightReportsReadinessWithoutRequests` from Task 7 with signature `public void livePeerResizePreflightReportsReadinessWithoutRequests() throws Exception`
- Consumes: `run_gradle_x11_tests.py` from Task 7 with signature `python3 run_gradle_x11_tests.py -- <gradle-argv...>`
- Produces: `run_controls.py` with signature `python3 run_controls.py --worktree PATH --output PATH`
- Produces: `controls.json` with signature `JSON { schema: 1, source_hashes: object, clean: CommandReceipt, pre_correction: ControlResult, mutations: ControlResult[], restored: CommandReceipt, active_tree_unchanged: boolean }`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_controls.py --worktree . --output ai-specs/tasks/x11-restored-menu-selection/evidence/controls.json`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest -PTestLoggingFull --rerun-tasks --console=plain`
- `git --no-pager diff --check`

- [ ] **Step 1: Implement immutable command capture and disposable copies**

Use these artifact types throughout Tasks 11–15. `Descriptor` has `path`, lowercase `sha256`, and `kind` strings, with a regular retained file confined to the evidence directory. `CommandReceipt` has `argv` as a string array, absolute `cwd`, actual UTC `started_at` and `ended_at`, integer `exit_code`, full readable `stdout` and `stderr`, and descriptors for their raw bytes. `ControlResult` has `name`, pristine and mutated `source_sha256` values, a patch descriptor, a command receipt, boolean `compiled`, an `executed_tests` string array, `first_failing_assertion`, all `assertions`, retained observations and a restored command receipt. A timeout has its own failure classification and never satisfies a behavioral assertion requirement.

Use a fresh `TemporaryDirectory` per control. Before creating any disposable copy, require `ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py` to be tracked by `git ls-files --error-unmatch`, capture its committed candidate bytes with `git show HEAD:ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py`, and compute that committed digest. Populate the copy with `git archive HEAD`, then overlay the current scoped Java files and the exact focused test bytes, so uncommitted authorized implementation is included. For every principal, pre-correction, mutation, cleanup and restored copy, require the archived launcher to be a regular file and verify its digest equals the committed candidate digest before executing any selected control. Invoke each control only through that verified copy's launcher path. A missing or mismatched launcher is a setup failure and cannot produce behavioral evidence. Copy the frozen seam evidence by verified digest. No mutation writes to the active worktree. Use `subprocess.run` with an argv array, explicit cwd, timeout, captured byte streams and actual UTC timestamps. Preserve raw stdout/stderr files and SHA-256 descriptors. Decode text with explicit replacement only for the receipt's readable copy and retain original bytes.

```python
def capture(argv, cwd, timeout):
    started = datetime.datetime.now(datetime.timezone.utc).isoformat()
    result = subprocess.run(argv, cwd=cwd, capture_output=True, timeout=timeout)
    ended = datetime.datetime.now(datetime.timezone.utc).isoformat()
    return {
        "argv": list(argv), "cwd": str(pathlib.Path(cwd).resolve()),
        "started_at": started, "ended_at": ended,
        "exit_code": result.returncode,
        "stdout": result.stdout.decode("utf-8", errors="replace"),
        "stderr": result.stderr.decode("utf-8", errors="replace"),
    }
```

Import `datetime`, `pathlib` and `subprocess` explicitly. A timeout produces a retained failure receipt and cannot count as a killed behavioral mutant. Verify selected JUnit XML contains the named executed method and a behavioral assertion, with compilation successful. The script exits nonzero for a surviving required mutant, failed clean control, collection/compile failure, missing assertion, restored failure or active-tree drift.

- [ ] **Step 2: Run the same-seam pre-correction control**

Extract the exact principal region from the final focused test, including `onEdt`, the self-contained harness and the principal method. Build a minimal `FrameResynchronizerTest.java` with only Java/JUnit/AssertJ/Mockito imports and that region. Replace the full focused test file only inside the disposable copy so unrelated later test methods cannot introduce missing-method compilation failures against the old seam. Every selected Gradle run uses `run_gradle_x11_tests.py` with the exact argv captured in its `CommandReceipt`, ensuring the test worker receives both module flags and the managed-window fixture. Preserve the exact `JAVA_TOOL_OPTIONS` and Openbox-readiness output in each command receipt.

Run that exact minimal principal source once against the clean candidate and require PASS. In a fresh copy overlay the immutable Task 1 `FrameResynchronizer.java` snapshot, verify its digest, compile the same principal source and require failure at the named first width-changing bounds-request assertion. The failure message must contain `equal outer bounds still require the width-changing first request`. There must be no earlier origin-count assertion in that method. The seam signatures, fixture bytes and principal method are identical between these two runs. The pre-correction failure demonstrates that a stale root with equal outer geometry produces zero repair requests in the older listener. Retain a companion matching-root zero-request case so the historical fixture distinguishes the stale condition. Preserve compilation output, selected method inventory and first behavioral assertion.

- [ ] **Step 3: Apply the two independent candidate mutations**

Start each mutation from separately verified clean current source. Use unique exact source replacements and refuse zero or multiple matches.

| Mutation | Only change | Required observer |
| --- | --- | --- |
| Ignore client-origin mismatch | Remove the root-equality conjunct from the strict convergence predicate so equal outer geometry falsely converges | Principal expects one pair and two effective requests and fails |
| Suppress effective peer restoration | Replace only the ordinary/cleanup call to `geometry.resizePeer(original.width, original.height)` with a suppressed result while retaining the stale observations and state-machine flow | Principal fails effective-second-request and root/native-geometry assertions, and the named abort-cleanup tests fail final-width restoration |

Task 7 supplies the following convergence predicate, giving the first mutation one unambiguous location. Verify that exact content before mutating only its copied source.

```java
private boolean originConverged(OriginTriple triple) {
    return triple.internallyStable && triple.outerMatches
        && triple.awt.available && triple.originsMatch;
}
```

For the second mutation retain both a principal selector and the abort-cleanup selector against that same single source mutation. Use AssertJ soft assertions in the principal method for the effective second leg, final native width and root convergence so both independent observations are reported even when one fails first. Record all observed assertion messages and the first one separately. Do not make the production adapter lie about an actual operation. The suppressed result exists only in the disposable mutant and is labeled as such.

Each result records pristine and mutated source SHA-256, exact replacement, patch digest, selected command, executed test names, compile result, first failing assertion, observed stale root and native geometry, and restored clean outcome. Restore original bytes and rerun the same selection green after every mutant. A green aggregate suite cannot replace these selected controls.

- [ ] **Step 4: Verify cleanup and active-tree integrity**

Run all validation vectors. Include the named Task 7 readiness-success and failed-preflight tests in the retained clean candidate selection, with the eight failure reasons executed and zero-request assertions observed. Do not extract those later diagnostic tests into the historical minimal principal source. Compare active source/test hashes captured before and after each control and assert no change. Check temporary trees are removed in both assertion-failure and timeout paths while retained receipts survive. Keep the controls inventory at exactly the two required independent candidate mutation classes, with cleanup observers recorded under the second class. Additional exploratory probes, if any, get separate labels and do not inflate that count.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java ai-specs/tasks/x11-restored-menu-selection/evidence/run_controls.py ai-specs/tasks/x11-restored-menu-selection/evidence/controls.json ai-specs/tasks/x11-restored-menu-selection/evidence/controls
git --no-pager commit -m "x11-restored-menu-selection T-011 Prove principal and mutation controls"
```

## Task 12: Build the native menu observer and falsifiable evidence validator

**Implementer tier:** Capable

**Files:**
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/MenuSelectionObserver.java`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/run_native_acceptance.py`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/observer-selftest.json`

**Lane:** restored-menu
**Sequence:** 12
**Dependencies:** Task 6, Task 7, Task 8, Task 10, Task 11

**Interfaces:**
- Consumes: `FrameResynchronizer.originDiagnostics` from Task 6 with signature `OriginDiagnostics originDiagnostics()`
- Consumes: `FrameResynchronizer.originTrace` from Task 6 with signature `java.util.List<OriginTraceEntry> originTrace()`
- Consumes: `controls.json` from Task 11 with signature `JSON { schema: 1, source_hashes: object, clean: CommandReceipt, pre_correction: ControlResult, mutations: ControlResult[], restored: CommandReceipt, active_tree_unchanged: boolean }`
- Produces: `MenuSelectionObserver.premain` with signature `public static void premain(String args, java.lang.instrument.Instrumentation instrumentation)`
- Produces: `run_native_acceptance.py` with signature `python3 run_native_acceptance.py --host main|floating --output PATH --raw-root PATH`
- Produces: `verify_evidence.py` with signature `python3 verify_evidence.py --mode self-test|main|floating|all --root PATH`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py --mode self-test --root ai-specs/tasks/x11-restored-menu-selection/evidence`
- `git --no-pager diff --check`

- [ ] **Step 1: Write failing offline evidence controls**

Define `EvidenceGap` as `{dimension, reason, checks, disposition}`, with `checks` a descriptor array and disposition exactly `UNVERIFIED`. Define `RuntimeResult` as `{status, toolkit, transform, receipts, gaps, injected}`, where status is PASS/FAIL/UNVERIFIED, transform contains all six numeric components or null when unavailable, receipts/gaps are descriptor/gap arrays and injected is a boolean. Define `Cell` with exactly these top-level fields, `host`, `laf`, `variant`, `runtime`, `receipt`, `trace`, `geometry`, `screenshots`, `map_before`, `map_after`, `compatibility`, `causal`, `continuity`, `transfer_back`, `unavailable`, `correlated_wrong_row_and_stale_root`, `observed_stale_root_and_effective_pair`, `correct_row_submenu_and_activation`, and `comparable_stale_root_and_retained_defect`. Host is main/floating, LAF is Metal/FlatLaf, variant is baseline/enabled/suppressed, runtime is a RuntimeResult, receipt is a CommandReceipt, trace/geometry/map fields are descriptors or explicit nulls, screenshots is a descriptor array, compatibility/causal are PASS/FAIL/UNVERIFIED, continuity/transfer_back contain their measured event records, unavailable is an EvidenceGap array, and the final four fields are booleans admitted only from that cell's retained trace. A missing measurement is null plus a specific gap and cannot set a proof boolean true. For unavailable launches, the receipt captures the real prerequisite-check command and its output, without claiming an application process was started.

Implement synthetic trace fixtures for this validator before running any GUI. A valid synthetic fixture is labeled `SYNTHETIC` and can establish only validator behavior. Mutation controls must independently reject each of the following.

- Popup object reused after hide/show, cancellation, path clearing, host-window change, missing maximized hover, or premature submenu replacement before deliberate row change
- Wrong selected row despite correct popup rectangle, missing delivered press/release, missing action/dialog, missing map bytes or saved-state comparison
- Missing native origin, unknown shell/host, owner bounds substituted for lightweight popup dimensions, missing screenshot, wrong loaded class hash or absent observer native helper
- Claimed candidate convergence without stale precondition, without two effective requests, with residual intermediate width, with a displaced final position, or with a move in the unchecked first-request interval
- Baseline wrong row and stale origin recorded in different traces, or baseline/candidate/suppressed results borrowed from another host/LAF cell
- A missing native cell, `UNVERIFIED` cell changed to `PASS`, missing transfer-back records, duplicated listeners, altered frame history/budget, or an episode created by transfer

A clearly recorded unavailable cell is a valid incomplete evidence record. It stays `UNVERIFIED` and never becomes causal PASS. Separate structural validation success from the acceptance disposition.

```python
def causal_disposition(baseline, enabled, suppressed):
    if any(cell["compatibility"] == "FAIL" for cell in (baseline, enabled)):
        return "FAIL"
    required = (baseline["correlated_wrong_row_and_stale_root"],
                enabled["observed_stale_root_and_effective_pair"],
                enabled["correct_row_submenu_and_activation"],
                suppressed["comparable_stale_root_and_retained_defect"])
    if not all(required):
        return "UNVERIFIED"
    return "PASS"
```

Additional continuity, provenance, geometry and map checks are mandatory predicates before this function receives admitted cells. Self-tests supply each missing predicate independently to prove no earlier failure masks a later one.

- [ ] **Step 2: Implement the passive Java observer**

Build a Java 8-compatible test-only javaagent with the build JDK. Use `Instrumentation.getAllLoadedClasses()` to locate actual OSGi-loaded Freeplane/controller/JNA classes. Resolve the native helper through that class loader and fail observer admission when it cannot supply native geometry. Do not assume system-loader access to the core bundle. Compile/package commands and the javaagent manifest are generated and captured by the runner as argv arrays. No application source, bundle export or launcher file changes are permitted.

Install a global AWT event observer, `MenuSelectionManager` listener, per-popup visibility/cancellation listener, hierarchy listener and bounded EDT observation timer. Retain stable per-process object identities and references for menu bar, top-level JMenu and popup, Style row/submenu, Node core row/submenu and each hosting window. Record component rectangles, native shell/outer/client geometry, actual toolkit/transform/LAF/factory, event source/window, delivered screen coordinates, selected path and popup lifecycle edges.

Read the listener's immutable origin diagnostics and bounded per-episode trace produced by Task 6. That trace must include every N1/AWT/N2 value, monotonic timestamp, preflight readiness/reason, closure reason, request rectangle and peer outcome recorded synchronously by Tasks 6–8. Polling alone cannot see a synchronous pair. The observer must never call production origin sampling or consume the episode budget. Independently query final native geometry outside the production reader and capture screenshots for drawn popup/row/submenu anchoring. A heavyweight popup records its native rectangle. A lightweight popup records its own showing component rectangle and screenshot, with owner client geometry only as reference.

Read map identity and `isSaved()` on the EDT through the loaded controller. Compare the unchanged fixture file and serialized current map bytes using an existing side-effect-free writer against a byte buffer. If no nonmutating serializer can be reached in the exact baseline, retain that evidence item as unavailable. Do not save the live map or alter its modification state to obtain a comparison. Record byte digests and raw files before and after the interaction.

- [ ] **Step 3: Implement isolated baseline, enabled and suppressed runs**

For each host run Metal and FlatLaf with all three variants, giving six cells. The baseline is built from `25f7e70756c7d93b11ee9061a4134f61324be873` in a disposable tree. Enabled uses the verified candidate. The suppressed native control is a disposable candidate with only the origin pair's geometry side effects suppressed. Keep event admission, state, observations, counters, timers, legacy geometry and menu wiring byte-identical. Preserve the exact small patch and hashes. Label suppressed geometry operations as suppressed, never effective. This native differential is distinct from Task 11's single-operation test mutation.

Use a separate process, profile and map copy per cell. Record exact Java 11 executable/version, launcher command, build/loaded class hashes, native Xorg/KWin display identity, test-window ownership, process ancestry and toolkit. Probe actual LAF and shared factory in-process. Preserve FlatLaf's own factory. Discover and record prerequisites, including access to an authorized native display, a test-owned Freeplane process/window, Java 11, X11 query/input/screenshot tools and built bundles. Exclusive ownership of the desktop or display is unnecessary. Missing prerequisites yield explicit per-cell `UNVERIFIED` evidence without a host action. Do not substitute Xvfb/Openbox or a standalone Swing probe for native causal acceptance.

The runner owns only its direct test processes and their verified test descendants. Its cleanup cannot use `killall`, `pkill`, a negative PID, session termination or a shared compositor. A timeout is retained with classification. Never restart the host desktop to obtain a runtime.

- [ ] **Step 4: Verify the observer and validator themselves**

Run the self-test vector. Each synthetic defect must fail its own named checker while a complete synthetic control passes structurally. A complete synthetic trace never counts as native evidence. Inspect that omission of native geometry/observer readiness fails before GUI input is sent. Store `observer-selftest.json` with exact receipts, fixture/mutation hashes and checker names.

Runner exit `0` means its requested cell inventory has complete dispositions and evidence structure, which can include `UNVERIFIED`. Exit `1` means an observed product compatibility failure. Exit `2` means malformed/missing evidence. The JSON's causal and compatibility statuses remain authoritative and distinct from the process exit code.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add ai-specs/tasks/x11-restored-menu-selection/evidence/MenuSelectionObserver.java ai-specs/tasks/x11-restored-menu-selection/evidence/run_native_acceptance.py ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py ai-specs/tasks/x11-restored-menu-selection/evidence/observer-selftest.json
git --no-pager commit -m "x11-restored-menu-selection T-012 Validate native menu acceptance evidence"
```

## Task 13: Capture main-host native acceptance for both look and feels

**Implementer tier:** Advanced

**Files:**
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/native-main.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/main/`

**Lane:** restored-menu
**Sequence:** 13
**Dependencies:** Task 11, Task 12

**Interfaces:**
- Consumes: `run_native_acceptance.py` from Task 12 with signature `python3 run_native_acceptance.py --host main|floating --output PATH --raw-root PATH`
- Consumes: `verify_evidence.py` from Task 12 with signature `python3 verify_evidence.py --mode self-test|main|floating|all --root PATH`
- Produces: `native-main.json` with signature `JSON { schema: 1, host: main, cells: Cell[6], causal_by_laf: object, compatibility_by_laf: object, unavailable: EvidenceGap[] }`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_native_acceptance.py --host main --output ai-specs/tasks/x11-restored-menu-selection/evidence/native-main.json --raw-root ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/main`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py --mode main --root ai-specs/tasks/x11-restored-menu-selection/evidence`
- `git --no-pager diff --check`

- [ ] **Step 1: Establish the six separate main-host cells**

Inventory Metal baseline/enabled/suppressed and FlatLaf baseline/enabled/suppressed before launching anything. Each cell owns its own profile, fixture copy, process, `receipt.json`, `trace.jsonl`, `geometry.jsonl`, screenshots, before/after map bytes and `disposition.json` beneath `runtime/main/<laf>-<variant>/`. If unavailable, retain `receipt.json` describing the actual prerequisite checks and `disposition.json` listing every missing item. Record baseline's absent correction/listener/episode state explicitly.

- [ ] **Step 2: Run the continuous-open restore/hover protocol in each cell**

While normal, open the chosen top-level menu and hover Style for new nodes to open its submenu. Pin the component and hosting-window identities. Keep the original top-level popup and original Style submenu continuously showing through maximize, maximized hover capture and restore. Record every popup visibility/cancellation/path/hierarchy event.

After restore, deliberately move to the actual drawn Node core row without dismissing or reopening the top-level menu. Retain the top-level popup/window and Node core component identities through evaluation. Style submenu closure caused by this deliberate row change is allowed. Check row centers and points just inside both sides of an adjacent-row boundary. Record pointer coordinates relative to drawn rows and post-restore timing so each LAF's candidate and suppressed runs repeat their own baseline protocol.

- [ ] **Step 3: Capture causal, geometry and activation evidence**

Correlate the baseline stale root and wrong selected row in the same continuous trace. Enabled must exhibit the stale precondition, actual effective pair, subsequent origin convergence, exact restored native reference geometry, visible Node core selection and its matching submenu. Suppressed must retain the defect under a comparable observed stale condition. Missing any causal element leaves that LAF's causal result `UNVERIFIED`.

Capture same-size moves during and immediately after restore, every native target, first-request validation window, any abandoned pair, independent final width and final legitimate position. Displaced final position or retained temporary width is a compatibility failure. An unchecked-window move with displacement is never counted as passing movement-safety evidence.

After the causal sequence ends, separately open a harmless dialog command by mouse. Retain delivered press/release, selected command, action, dialog and dismissal without changes. Compare map identity, `isSaved()` and both serialized/live fixture bytes. Check menubar anchoring, selected-row submenu anchoring, shared factory identity and a settled no-loop EDT interval.

- [ ] **Step 4: Validate all main-host dispositions**

Run both native and evidence validation vectors. Keep invalid/discontinuous traces with their `UNVERIFIED` reason. Any repeat uses a new process/profile/map and a new immutable attempt directory. Preserve the first attempt and select admissible evidence by descriptor. No result from another LAF or host fills a missing cell.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add ai-specs/tasks/x11-restored-menu-selection/evidence/native-main.json ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/main
git --no-pager commit -m "x11-restored-menu-selection T-013 Record main-host native acceptance"
```

## Task 14: Capture floating-host transfer, scaled-X11 and optional backend evidence

**Implementer tier:** Advanced

**Files:**
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/native-floating.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/optional-runtime.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/floating/`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/optional/`

**Lane:** restored-menu
**Sequence:** 14
**Dependencies:** Task 10, Task 12, Task 13

**Interfaces:**
- Consumes: `run_native_acceptance.py` from Task 12 with signature `python3 run_native_acceptance.py --host main|floating --output PATH --raw-root PATH`
- Consumes: `verify_evidence.py` from Task 12 with signature `python3 verify_evidence.py --mode self-test|main|floating|all --root PATH`
- Produces: `native-floating.json` with signature `JSON { schema: 1, host: floating, cells: Cell[6], causal_by_laf: object, compatibility_by_laf: object, unavailable: EvidenceGap[] }`
- Produces: `optional-runtime.json` with signature `JSON { schema: 1, scaled_x11: RuntimeResult, wayland: RuntimeResult, unavailable: EvidenceGap[] }`

**Validation:**
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_native_acceptance.py --host floating --output ai-specs/tasks/x11-restored-menu-selection/evidence/native-floating.json --raw-root ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/floating`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py --mode floating --root ai-specs/tasks/x11-restored-menu-selection/evidence`
- `git --no-pager diff --check`

- [ ] **Step 1: Prepare every floating-host variant through the actual application**

For each Metal/FlatLaf baseline/enabled/suppressed cell start a separate process/profile/map. Enable `ui_elements_follow_selected_map`, detach the map into a floating JFrame and transfer the existing menu through the actual application path. Before maximizing, require both `ApplicationViewController.getMenuComponent()` and the actual menu hierarchy to identify that floating destination. Record main frame, host frame, menu bar and native shells separately.

Record per-frame resynchronizer/listener identities and all registration counts, notification history, lifecycle/origin generations, observation counts, remaining budget, timers and requests. Missing baseline correction state is an explicit observation. First install after a completed restore must perform zero reads/requests. Then deliver a subsequent genuine maximize/restore and observe one bounded episode on the destination in enabled and suppressed variants.

- [ ] **Step 2: Run the full six-cell continuous-open protocol**

Perform the same protocol specified in Task 13 independently for these six floating-host cells. Each has its own baseline correlation, candidate intervention and discriminating suppressed control. Preserve continuously open popup identities/windows through maximize/restore, row-relative pointer coordinates, boundary hovers, submenu identity, factory/placement measurements, actual mouse activation and map-byte comparisons. Capture ordinary and abort-cleanup final native geometry and movement. Main-host evidence supplies none of these missing observations.

After each floating restore episode has ended, transfer the same menu bar back through the application path. Confirm both the menu hierarchy and `getMenuComponent()` identify main again. For enabled and suppressed variants require each frame's original listener identities, exactly one registration of each type, unchanged notification history, generations and remaining budget. The transfer adds zero episodes, origin reads or requests and moves no synchronization state. Record actual baseline registration/transfer effects separately. Retain transfer-back evidence in every floating cell, including suppressed.

- [ ] **Step 3: Record scaled and available Wayland runtime controls**

The runner's floating-host command also inventories existing safe scaled-X11 and Wayland test runtimes and writes `optional-runtime.json`. Use a real scaled X11 runtime when available, recording actual transform and exact Java/toolkit/display. Assert matching-origin geometry yields zero new requests and the approved raw 2× fixture gives strict outer `(114,106,600,400)`. Its injected stale-root `(115,117)` variant remains separately labeled as injected. Capture real half-pixel/runtime behavior. A fixture injection never becomes a naturally stale causal trace.

For an available Wayland session, retain actual toolkit and XWayland display/process identity, then repeat restore/hover/activation/map preservation on the actual app. `sun.awt.X11.XToolkit` uses this synchronization path even in a Wayland desktop. Do not start or replace a host session to obtain coverage. Each absent runtime/backend is explicitly `UNVERIFIED` with its prerequisite checks.

- [ ] **Step 4: Validate host independence and all optional dispositions**

Run all vectors. Require six floating cell dispositions plus separate scaled-X11 and Wayland records. Assert input cell keys are unique and belong to this host/LAF/variant. Check transfer-back observer records do not alter per-frame state. A UI compatibility failure remains a failure even when causal acceptance is unverified.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add ai-specs/tasks/x11-restored-menu-selection/evidence/native-floating.json ai-specs/tasks/x11-restored-menu-selection/evidence/optional-runtime.json ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/floating ai-specs/tasks/x11-restored-menu-selection/evidence/runtime/optional
git --no-pager commit -m "x11-restored-menu-selection T-014 Record floating-host and runtime controls"
```

## Task 15: Run full verification and prepare independent audit inputs

**Implementer tier:** Advanced

**Files:**
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/verification.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/audit-inputs.json`
- Create: `ai-specs/tasks/x11-restored-menu-selection/evidence/final-logs/`

**Lane:** restored-menu
**Sequence:** 15
**Dependencies:** Task 1, Task 2, Task 3, Task 4, Task 5, Task 6, Task 7, Task 8, Task 9, Task 10, Task 11, Task 12, Task 13, Task 14

**Interfaces:**
- Consumes: `controls.json` from Task 11 with signature `JSON { schema: 1, source_hashes: object, clean: CommandReceipt, pre_correction: ControlResult, mutations: ControlResult[], restored: CommandReceipt, active_tree_unchanged: boolean }`
- Consumes: `native-main.json` from Task 13 with signature `JSON { schema: 1, host: main, cells: Cell[6], causal_by_laf: object, compatibility_by_laf: object, unavailable: EvidenceGap[] }`
- Consumes: `native-floating.json` from Task 14 with signature `JSON { schema: 1, host: floating, cells: Cell[6], causal_by_laf: object, compatibility_by_laf: object, unavailable: EvidenceGap[] }`
- Consumes: `optional-runtime.json` from Task 14 with signature `JSON { schema: 1, scaled_x11: RuntimeResult, wayland: RuntimeResult, unavailable: EvidenceGap[] }`
- Consumes: `verify_evidence.py` from Task 12 with signature `python3 verify_evidence.py --mode self-test|main|floating|all --root PATH`
- Produces: `audit-inputs.json` with signature `JSON { schema: 1, approved_inputs: Descriptor[], source_hashes: object, scope_diff: Descriptor, test_receipts: Descriptor[], controls: Descriptor, native_evidence: Descriptor[], open_items: EvidenceGap[], independent_audit: PENDING, delivery_decision: PENDING }`

**Validation:**
- `gradle :freeplane:compileJava :freeplane:compileTestJava --console=plain`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle :freeplane:test -PTestLoggingFull --rerun-tasks --console=plain`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/run_gradle_x11_tests.py -- gradle test -PTestLoggingFull --rerun-tasks --console=plain`
- `python3 ai-specs/tasks/x11-restored-menu-selection/evidence/verify_evidence.py --mode all --root ai-specs/tasks/x11-restored-menu-selection/evidence`
- `git --no-pager diff --check`

- [ ] **Step 1: Recheck source scope and approved input identities**

Verify the two approved SHA-256 pins, final source hashes, source compatibility, untouched popup factory/translation code, no new runtime dependencies and no unapproved production paths. Capture a no-external-diff/no-textconv Git scope diff against `25f7e70756c7d93b11ee9061a4134f61324be873`, plus working-tree changes if the implementation has not been committed. Include the exact source range and worktree identity in `audit-inputs.json`.

- [ ] **Step 2: Run the actual full project gate**

Execute every validation vector with actual argv, cwd, build Java identity, timestamps, exit code and stdout/stderr captured beneath `final-logs/`. Inspect all selected JUnit XML for execution, skips and failures. Use Xvfb only for automated headful compatibility tests. Native acceptance retains its actual backend.

A failed compile, missing required JDK, unavailable dependency repository or failing unrelated suite is a real blocked/failed verification item. Preserve it and do not change dependency repositories, skip suites or change product scope. Complete independent evidence consolidation still possible within scope. Never report full-suite PASS without the complete command succeeding.

- [ ] **Step 3: Consolidate dispositions and audit evidence**

`verification.json` records focused assertions, pre-correction behavioral result, both mutation classes and their restored controls, full-suite result, all twelve required cell dispositions, per-host/LAF causal and compatibility decisions, scaled-X11/Wayland availability and every missing evidence item. A successful validator means structurally valid evidence, while per-dimension PASS/FAIL/UNVERIFIED remains explicit.

```json
{
  "schema": 1,
  "independent_audit": "PENDING",
  "delivery_decision": "PENDING",
  "acceptance_values": ["PASS", "FAIL", "UNVERIFIED"],
  "causal_proof_requires": [
    "same-trace baseline wrong-row and stale-root correlation",
    "enabled candidate effective intervention under the continuous-open protocol",
    "same-cell discriminating refresh-suppressed control"
  ]
}
```

The JSON above defines fixed decision fields and their allowed dispositions. Populate the remaining evidence records from actual receipts, without inventing outcomes. `audit-inputs.json` contains immutable descriptors for every consumed evidence artifact and open item. It cannot attest to its own independent audit.

- [ ] **Step 4: Hand off for the independent final review and separate delivery gate**

After task completion the deterministic controller dispatches its independent final reviewer against the entire approved specification, scoped diff, protected-code hashes, native evidence, mutation receipts and full-suite output. The reviewer decides whether any load-bearing gap remains and uses the controller's existing fix/re-review rules. A missing causal precondition stays explicit. Broader mechanism changes return to design review.

Only after that independent audit does the PM present the separate delivery decision with PASS/FAIL/UNVERIFIED for every acceptance dimension. No implementation task approves delivery or merges/pushes its own work. Keep `independent_audit` and `delivery_decision` pending until their actual owners produce evidence.

- [ ] **Step 5: Commit the authorized task boundary**

```bash
git --no-pager add ai-specs/tasks/x11-restored-menu-selection/evidence/verification.json ai-specs/tasks/x11-restored-menu-selection/evidence/audit-inputs.json ai-specs/tasks/x11-restored-menu-selection/evidence/final-logs
git --no-pager commit -m "x11-restored-menu-selection T-015 Prepare verified independent audit inputs"
```
