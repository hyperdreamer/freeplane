# Startup-Maximized Menu Restore Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use the deterministic
> subagent-driven-development controller to implement this plan task-by-task.
> Leave every checkbox unticked. The controller records progress outside this file.

**Goal:** Make the first visible full restore after an effectively maximized launch place the native frame, visible menus and actual `Format → Node core` selection correctly on X11.

**Architecture:** Capture a defensive AWT startup rectangle before the saved maximized state is applied and transfer it once into the first admitted visible restore. Keep the learned legacy-native target, strict native geometry, current AWT geometry and actual repair rectangle in separate representations. Extend the existing `FrameResynchronizer` episode with bounded strict/property classification, seeded origin-pair repair and delayed publication, then verify the live result with a private-display Java 11/Metal runner and JDK-only agent.

**Tech Stack:** Java 8 source and class-file target, JUnit 4, AssertJ, Mockito, Java 21 Gradle build, Java 11/Metal X11 acceptance, Python standard library, Xvfb, Openbox, `xprop`, `xwininfo`, `xdotool` and `wmctrl`.

## Global Constraints

- The approved design is `docs/superpowers/specs/2026-12-31-startup-maximized-menu-restore-design.md`, commit `e85c84ec30c4be5e5f13ce40b6bd23b862fcd993`, blob `6cbb217136e8efe4e2dc9992dba545423b986bf2`, raw-byte SHA-256 `ec5f483d3ba2325cfe65678cd42eabede799843ba95d79c85402443a59e2bfb7`.
- The approved specification is `docs/superpowers/specs/2026-12-31-startup-maximized-menu-restore-spec.md`, commit `8d864f209e6f2298bedfa4f63cae9ba79b026bae`, blob `c75e6f7e340bd13a64fa7160714def1151882730`, raw-byte SHA-256 `c2c1b77f6a935559311566949681dc8a29d1c3e415a265fee40847fa7e29be03`.
- The independent specification review is `/data/home/henry-arch/.local/state/pi/project-manager/runs/0233ff88d3cc54bbd61550c61fa917d6e2a5717f8a03be4e9aa63dcd47dd1cfa/pm-run-20261231-030734-6499ea94/reports/spec-review-1.md`, raw-byte SHA-256 `60fb9c33990b2b046823782eb80d9520d30801386951fb32b35e60c5f5e154db`, with PASS and zero findings.
- Production changes stay in `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java` and `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java`. Test changes stay in the named `FrameResynchronizerTest`, `FrameResynchronizerPopupFactoryTest` and `FrameMenuBarInstallerTest`. The only new artifacts are `.github/scripts/accept-startup-maximized-menu-restore.py` and `freeplane/src/test/java/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent.java`.
- Java production and agent sources use Java 8 APIs and bytecode target 52. Build and test with Java 21 according to `AGENTS.md`. Run the extracted application with Java 11.
- Keep the public API `FrameResynchronizer.install(JFrame)` and the `void` `FrameMenuBarInstaller.install(JFrame, JMenuBar)` contract. The only startup refactor is the specified package-private geometry/state routine in `ApplicationViewController`.
- Preserve actions, popup-factory identity and selection, persisted preference names and formats, ordinary no-seed behavior, learned-source publication, movement protections, partial maximization, iconification, secondary-screen selection, non-X11 behavior and the existing two-request peer-size repair.
- `RESYNCHRONIZATION_TOLERANCE == 4`, `MAX_ORIGIN_OBSERVATIONS == 11`, `ORIGIN_OBSERVATION_DELAY_MILLIS == 200`, `ORIGIN_QUALIFICATION_NANOS == 200_000_000L`, and `MAX_ORIGIN_TRACE_ENTRIES == 64`.
- A strict copied-target request needs at least 6 unspent triples. A seeded peer-size pair needs at least 3 unspent triples after final authorization. Converged confirmation and legacy fallback each need at least 1 later triple. Keep at most 1 origin-repair pair and at most 1 copied-target request per startup-target-selected episode.
- The X11 acceptance fixture is 2560×1600×24-bit Xvfb with Openbox. Its required normal and startup-maximized profiles both request `(224,140,1792,1120)` and use saved states `0` and `6`. The optional edge-normalization pair requests `(2500,1550,1792,1120)` and must normalize to `(768,480,1792,1120)` with zero insets.
- Acceptance requires Java major version 11, locale `en_US`, and `javax.swing.plaf.metal.MetalLookAndFeel`. Actual frame and popup coordinates use the strict conversion `ceil(value / scale - 0.5)` and each compared coordinate or dimension is within 4 logical pixels.
- Acceptance deadlines are 30 seconds for extraction, agent packaging and per-profile startup, 5 seconds for loopback handshake and each Xvfb/Openbox readiness check, 1 second for each synchronous EDT command, 2 seconds for each native geometry read and external pointer/EWMH operation, 10 seconds for restore, 3 seconds for each popup, 2 seconds for selected-path observation, and 180 seconds for the whole run. Set `CLEANUP_BUDGET_SECONDS = 11` and `PRIMARY_DEADLINE = WHOLE_DEADLINE - CLEANUP_BUDGET_SECONDS`. Every primary stage is bounded by `PRIMARY_DEADLINE`. Cleanup is a separate phase within the whole-run deadline, with sequential allowances of 5 seconds for normal app exit, 2 seconds for owned app-child termination, and 2 seconds each for Openbox and Xvfb.
- Keep the runner outside default Gradle tests and CI registration. The bridge uses only JDK APIs. Preserve the installed Freeplane `SecurityManager` and full application policy. Add only the exact agent-JAR permissions in specification section 13.2.
- Use JUnit 4 and AssertJ with Swing work on the EDT, explicit delayed callbacks and focused `--tests` selections. Do not use sleeps, test order, global service mocks or partially initialized application controllers.
- Gradle outputs, test XML, `DIST/freeplane_bin-1.13.6.zip`, temporary profile data and acceptance evidence are worktree-local. The acceptance runner owns its Xvfb/Openbox children and obtains an OS-assigned loopback port. No shared mutable service, database, fixture or fixed port is introduced.
- Do not change build files, translations, launcher scripts, permissions, OSGi exports or persisted preference formats. If packaging encounters the specified Italian translation task failure, exclude only `:freeplane:check_translation` after observing that exact failure and retain its output. Do not format or edit translations.
- Preserve the approved worktree and host boundary. No host power, sleep, display-manager, session or PM-host action is part of this work. If evidence establishes a required host transition, write `reboot-required.json` only at the worktree root with `{schema, trigger, evidence, provenance}`. Set schema to 1, use one of the four approved substantive trigger values, store captured artifact paths and SHA-256 digests in evidence, and record `run_id`, `lane`, `attempt`, `dispatch_key` and `observed_boot_id` in provenance. Report the file and stop without acting.

### Requirement-to-task coverage

| Review obligation | Plan tasks | Coverage boundary |
| --- | --- | --- |
| R01 first visible restore and real `Format → Node core` identity under pointer input | 3, 4, 5, 6 | Classifier and repair in production, exact path in the live acceptance |
| R02 authorized production files and preserved behavior | 1, 3, 4, 5, 6 | Startup/API guard, no-seed controls, learned branch and live popup checks |
| R03 separate coordinate representations, exact copies and scale-2 rounding | 1, 2, 3, 4, 5 | Seed ownership, snapshots, current alignment and the width-1200/1201 regression |
| R04 installation, eligibility, admission, precedence and irreversible retirement | 1, 3, 4, 5 | One-shot install and seed lifecycle, then all terminal paths |
| R05 callback classifier, timing, budgets, reservations and stale fencing | 3, 4, 5 | Strict transition table, seeded pair and property fallback |
| R06 learned target and ordinary behavior | 1, 3, 4, 6 | Source-backed wait/publication, no-seed parity and X11 control |
| R07 pair preflight, width states, root healing, cleanup and convergence | 4 | Seeded pair stages and post-pair confirmation |
| R08 immutable property evidence and safe single legacy request | 2, 5 | Capture and pure validator, then episode-level authorization |
| R09 publication barrier and failure recovery | 4, 5 | All existing entry points, strict confirmation and legacy confirmation |
| R10 Java 8 compatibility and deterministic focused tests | 1, 2, 3, 4, 5, 6 | EDT test fixtures and explicit compatibility/package checks |
| R11 managed-X11 acceptance artifacts and evidence | 6 | Runner and agent only, with independent geometry and popup ownership |
| R12 deterministic task ownership and validation | 1–6 | Explicit interfaces, file-order edges, resources, argv and commits |

## Task 1: Wire the startup AWT target into a one-shot seed

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java:333-370`
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:50-74,105-437,2234-2355`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:765-1338,1680-1720,3720-3835`
- Test: `freeplane/src/test/java/org/freeplane/main/application/FrameMenuBarInstallerTest.java:1-73`

**Interfaces:**
- Consumes: existing `ApplicationViewController.getStoredFrameBounds(Component): Rectangle`, `FrameMenuBarInstaller.install(JFrame, JMenuBar): void`, and `FrameResynchronizer.install(JFrame): void`.
- Produces: public `FrameResynchronizer.install(JFrame, Rectangle, boolean): void`, package-private `FrameResynchronizer.install(JFrame, GeometryAccess, DeferredActions, TimeSource, Rectangle, boolean): FrameResynchronizer`, and package-private `ApplicationViewController.restoreFrameGeometry(JFrame, Rectangle, int, boolean, ComponentOrientation): void`.
- Produces: enums `StartupSeedState = { UNUSED, IN_EPISODE, RETIRED }` and `StartupTargetSelection = { NONE, STARTUP_AWT, LEARNED_LEGACY }`, listener fields `FrameResynchronizer.startupRestoreBounds: Rectangle`, `startupSeedState: StartupSeedState` and `startupSeedOwner: OriginEpisode`, and episode fields `OriginEpisode.startupRestoreBounds: Rectangle`, `expectedNormalBounds: Rectangle`, `startupTargetSelection: StartupTargetSelection`, `receivedStartupSeed: boolean` and `admissionOriginalGeometry: Rectangle`. Retain existing `OriginEpisode.originalGeometry: Rectangle` and listener `normalBounds: Rectangle`. Rectangle fields and the seed owner may be null when absent. `receivedStartupSeed` distinguishes seeded learned selection from ordinary no-seed recovery. Copy startup and learned rectangles separately at admission, keep selection fixed, and preserve the admission rectangle before the pair can replace `originalGeometry`.
- Produces: `originDiagnostics(): OriginDiagnostics` extensions `OriginDiagnostics.startupSeedState: StartupSeedState`, `startupRestoreBounds: Rectangle` and `targetSelection: StartupTargetSelection`. Every returned rectangle is a defensive copy, including a null-preserving copy of the separate startup target. Enum snapshots cannot mutate listener or episode state.
- Produces test support `PrincipalHarness.createWithStartupSeed(Rectangle, boolean): PrincipalHarness`, which uses the package-private injected installation overload and preserves the existing listener collection and callback queue behavior.

**Prerequisites:**
- None

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `restore-core` / startup wiring and ownership

**Specification coverage:** Design sections “Startup seed ownership and installation” and “Target precedence and ordered observation algorithm”. Specification sections 1, 3, 4.1, 5.1–5.3 and 12.1. The production edit is the approved local startup seam only.

- [ ] **Step 1: Add failing EDT startup-order and lifetime tests**

Add this test to `FrameMenuBarInstallerTest`. Add imports for `java.awt.Frame` and `java.awt.ComponentOrientation`. Add a `StartupRecordingFrame` subclass whose `setExtendedState` override stores the root-pane listener in `listenerAtStateApplication`, records `listenerWasInstalledAtStateApplication`, and then delegates to `super.setExtendedState`.

```java
@Test
public void restoreFrameGeometryInstallsBeforeApplyingSavedState() throws Exception {
    onEdt(() -> {
        StartupRecordingFrame frame = new StartupRecordingFrame();
        Rectangle stored = new Rectangle(224, 140, 1792, 1120);
        try {
            ApplicationViewController.restoreFrameGeometry(frame, stored,
                    Frame.MAXIMIZED_BOTH, false, ComponentOrientation.LEFT_TO_RIGHT);
            assertThat(frame.listenerWasInstalledAtStateApplication).isTrue();
            assertThat(frame.getBounds()).isEqualTo(stored);
            assertThat(installedListener(frame)).isNotNull();
            FrameMenuBarInstaller.install(frame, new JMenuBar());
            assertThat(installedListener(frame)).isSameAs(frame.listenerAtStateApplication);
            assertThat(frame.getWindowListeners()).containsExactly(frame.listenerAtStateApplication);
            assertThat(frame.getWindowStateListeners()).containsExactly(frame.listenerAtStateApplication);
            assertThat(frame.getComponentListeners()).containsExactly(frame.listenerAtStateApplication);
        }
        finally {
            frame.dispose();
        }
    });
}
```

Add this nested frame class to the test file.

```java
private static final class StartupRecordingFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    boolean listenerWasInstalledAtStateApplication;
    FrameResynchronizer listenerAtStateApplication;

    @Override
    public void setExtendedState(final int state) {
        listenerAtStateApplication = installedListener(this);
        listenerWasInstalledAtStateApplication = listenerAtStateApplication != null;
        super.setExtendedState(state);
    }
}
```

Add a `PrincipalHarness` test that mutates the caller rectangle after seeded installation, confirms the listener copy stays unchanged, sets `actualVisible = false` before the pre-show normal-to-full-maximized notification, and confirms the seed remains `UNUSED`. Set `actualVisible = true` before the first visible full restore and confirm transfer to `IN_EPISODE`. Deliver `windowClosed` and confirm `RETIRED`. Queue two `sampleWithoutPosition()` native samples and `new FrameResynchronizer.AwtSnapshot(null, null, false)` for the restore so the first episode remains active without relying on environment geometry.

- [ ] **Step 2: Run the red focused test selection**

Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest --tests org.freeplane.main.application.FrameMenuBarInstallerTest`.

Expected result before implementation is compilation failure for `restoreFrameGeometry`, the seeded install overload and the new diagnostics. Existing listener order tests remain intact.

- [ ] **Step 3: Implement ordered startup and seed ownership**

Use this exact routine shape in `ApplicationViewController` and have `initFrame` parse the stored integer before calling it.

```java
static void restoreFrameGeometry(final JFrame frame, final Rectangle storedBounds,
        final int savedState, final boolean macOsX, final ComponentOrientation orientation) {
    final int effectiveState = (savedState & Frame.ICONIFIED) != 0 ? Frame.NORMAL : savedState;
    final boolean applySavedState = !macOsX
            || (effectiveState & Frame.MAXIMIZED_BOTH) == 0;
    final boolean effectivelyInitialMaximized = applySavedState
            && (effectiveState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
            && (effectiveState & Frame.ICONIFIED) == 0;
    frame.setBounds(new Rectangle(storedBounds));
    final Rectangle startupRestoreBounds = new Rectangle(frame.getBounds());
    FrameResynchronizer.install(frame, startupRestoreBounds, effectivelyInitialMaximized);
    frame.applyComponentOrientation(orientation);
    if (applySavedState) {
        frame.setExtendedState(effectiveState);
    }
}
```

Keep icon, close-listener, close-operation and focus setup before this routine and keep the macOS full-screen listener registration after it. Both public install overloads inspect the root-pane property before collaborator construction. The injected overload returns the existing instance unchanged, copies a first eligible target, checks the X11 toolkit, and registers one window, one window-state and one component listener. The no-argument overload delegates with `null` and `false` seed inputs.

Retain the first pre-show normal-to-full-maximized event as startup initialization. Retire an unused seed on pre-show iconification, partial transition, departure from the intended full-maximized state, failed current restore admission, hide or close. Transfer it exactly once on a visible, displayable full restore whose old state is full-maximized without iconification, whose new state is `Frame.NORMAL`, and whose actual state is normal. Copy both startup and learned destinations into the episode, set `receivedStartupSeed` on transfer, and preserve a separate `admissionOriginalGeometry` copy. Learned bounds win when present. `closeOriginEpisode` retires an owned seed idempotently. Every new diagnostic rectangle is copied on return.

- [ ] **Step 4: Run and confirm the startup tests pass**

Run the same Gradle argv from Step 2. Also retain the existing `FrameMenuBarInstallerTest` assertion that null menus do nothing and a later non-null menu installation preserves the exact installed instance.

Expected result is PASS for the two selected classes. Seed eligibility cases cover both maximize bits, partial maximize, normal state, saved iconification, X11 false, and the macOS skipped-maximize branch. Include a current full-restore notification that fails a visibility/displayability gate and prove it cannot transfer the seed. Cover a valid first restore with and without `windowOpened`. Retire on hide, close, dispose, state interruption and supersession. Replay canceled timers and barriers and prove no extra reads, requests or publication occur. A copied target on a secondary-screen logical coordinate remains unchanged. A normal launch followed by later maximize/restore has `RETIRED` seed state and no startup target. No menu installer listener-returning API is added.

- [ ] **Step 5: Commit the task**

```sh
git add freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java freeplane/src/test/java/org/freeplane/main/application/FrameMenuBarInstallerTest.java && git commit -m "Wire startup restore seed ownership fix-startup-maximized-menu-restore"
```

## Task 2: Capture immutable native-property evidence

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:240-335,1219-1610,1620-1735,2200-2230`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:765-1180,1516-1532,2472-2478,3900-4128,4288-4325,4400-4889`

**Interfaces:**
- Consumes: Task 1 startup state only through shared-file ordering. Existing `readNativeGeometry(Component, X11, NativePeerAccess): NativeSample` and `readNativeGeometryWithCopier(Component, X11, NativePeerAccess, PropertyCopier): NativeSample` remain the production capture paths.
- Produces: immutable `LegacyPropertyMetadata(int status, long actualType, int format, long itemCount, long bytesAfter, boolean pointerPresent, int nativeLongSize, int payloadLength)` with final fields of those exact names/types and equality over all eight fields, enum `LegacyDecodePath = { SLOTS_READ, NO_PAYLOAD, SUCCESSFUL_ABSENCE, NONZERO_STATUS, UNSUPPORTED_FORMAT, POINTER_UNAVAILABLE, TOO_FEW_ITEMS, INVALID_NATIVE_LONG_SIZE, TRUNCATED_PAYLOAD }`, and immutable `LegacyFallbackValidation(boolean eligible, String reason, LegacyDecodePath decodePath)` with final fields `eligible: boolean`, `reason: String` and `decodePath: LegacyDecodePath`.
- Produces: `NativeSample.legacyExtents: int[]` with exactly four elements, `legacyRawExtents: long[]` with exactly four elements when present, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean`, `legacyFallbackValidation: LegacyFallbackValidation`, and package-private `validateLegacyFallback(String, boolean, LegacyPropertyMetadata, long[], int[]): LegacyFallbackValidation`. Raw slots and metadata are nullable only under their specified absence rules. Arrays are defensively copied, and the immutable validation result retains the supported reason and actual decoder path.
- Produces test fixture `queueObservation(PrincipalHarness, FrameResynchronizer.NativeSample, FrameResynchronizer.AwtSnapshot): void`, which queues native, AWT and native in the production triple order.

**Prerequisites:**
- Task 1 — orders the shared `FrameResynchronizer.java` and `FrameResynchronizerTest.java` edits before adding property snapshot fields and updating their sample fixtures.

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `restore-core` / native capture and property validation

**Specification coverage:** Specification sections 2, 4.2–4.4, 10.1–10.3 and 12.5. Preserve the scale-2 fixture in section 12.2 and its current test at `FrameResynchronizerTest.java:4097-4132`.

- [ ] **Step 1: Add failing captured-evidence tests**

Add tests through `NativeGeometryFixture` and `PropertyFixture`, rather than manufacturing trusted evidence from decoded integers.

```java
@Test
public void readNativeGeometry_distinguishesSuccessfulAbsenceFromMissingPayload() {
    NativeGeometryFixture absent = NativeGeometryFixture.create(
            PropertyFixture.withoutPointer(0, 0, 0, 0, 0));
    FrameResynchronizer.NativeSample absentSample = FrameResynchronizer.readNativeGeometry(
            absent.component, absent.x11, absent.access);
    assertThat(absentSample.unavailableReason).isEqualTo("PROPERTY_UNAVAILABLE");
    assertThat(absentSample.propertyPayloadPresent).isTrue();
    assertThat(absentSample.legacyPropertyMetadata.actualType).isZero();
    assertThat(absentSample.legacyExtents).containsExactly(0, 0, 0, 0);
    assertThat(absentSample.legacyRawExtents).isNull();
    assertThat(absentSample.legacyFallbackValidation.eligible).isTrue();

    NativeGeometryFixture missing = NativeGeometryFixture.create(
            PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 1, 1, 34, 5));
    missing.atomMissing = true;
    FrameResynchronizer.NativeSample missingSample = FrameResynchronizer.readNativeGeometry(
            missing.component, missing.x11, missing.access);
    assertThat(missingSample.unavailableReason).isEqualTo("FRAME_EXTENTS_ATOM_UNAVAILABLE");
    assertThat(missingSample.propertyPayloadPresent).isFalse();
    assertThat(missingSample.legacyPropertyMetadata).isNull();
    verify(missing.x11, never()).XGetWindowProperty(any(X11.Display.class), any(X11.Window.class),
            any(X11.Atom.class), any(NativeLong.class), any(NativeLong.class), anyBoolean(),
            any(X11.Atom.class), any(X11.AtomByReference.class), any(IntByReference.class),
            any(NativeLongByReference.class), any(NativeLongByReference.class), any(PointerByReference.class));
}
```

Add static Mockito imports for `anyBoolean` and `never` to the test file. This assertion proves atom failure happened before the property query.

Add a captured wraparound test using `PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 4294966306L, 1010L, 10L, 10L)`. Assert `PROPERTY_EXTENT_OUT_OF_RANGE`, the preserved signed legacy cast, a present raw snapshot whose masked first slot is `4294966306L`, and `eligible == false`. Add a positive four-slot wrong-type control with representable extents. Exercise native slot widths 4 and 8 through the pure validator and decoder fixtures.

- [ ] **Step 2: Run the red capture-test selection**

Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest`.

Expected result before implementation is compilation failure for the new `NativeSample` evidence fields and validator. Existing native pointer cleanup assertions remain active.

- [ ] **Step 3: Capture metadata, raw slots and decoder path before every return**

Capture `LegacyPropertyMetadata` immediately after constructing each non-null `PropertyPayload`. Capture the first four slots from the same copied byte array before `decodeLegacyExtents` narrows values. Retain null raw slots only when a proven legacy decoder early-return path prevented reads. Pass evidence through transform, rectangle, root-mismatch and unavailable-return paths. Keep the original pointer local, free it once when returned, and close the display in `finally`.

Recognize successful absence before generic type rejection with the exact predicate below.

```java
private static boolean isSuccessfulPropertyAbsence(final PropertyPayload property) {
    return property != null && property.status == 0 && property.actualType == 0
            && property.format == 0 && property.itemCount == 0 && property.bytesAfter == 0
            && !property.pointerPresent;
}
```

Implement `validateLegacyFallback` as a pure comparison over the captured reason, payload presence, metadata, raw slots and decoded ints. Accept only `FRAME_EXTENTS_ATOM_UNAVAILABLE`, exact `PROPERTY_UNAVAILABLE`, `PROPERTY_TYPE_NOT_CARDINAL`, `PROPERTY_BYTES_REMAIN`, `PROPERTY_EXTENTS_UNAVAILABLE`, `PROPERTY_FORMAT_UNSUPPORTED`, `PROPERTY_POINTER_UNAVAILABLE`, `PROPERTY_NATIVE_LONG_SIZE_INVALID` and `PROPERTY_PAYLOAD_TRUNCATED` under the row conditions in specification section 10.3. For each readable slot compute `cardinal = raw[i] & 0xffffffffL`, require `cardinal <= Integer.MAX_VALUE`, and compare `(long) legacyExtents[i] == cardinal`. Reject `PROPERTY_EXTENT_OUT_OF_RANGE`, `PROPERTY_ITEM_COUNT_INVALID`, null-payload query/copy failures, count mismatches and all unlisted reasons. A payload-bearing row requires status zero. Exact successful absence is the sole permitted zero-item payload row.

Every property failure result records its actual path. Use `NO_PAYLOAD` only for atom lookup failure before property capture and `SUCCESSFUL_ABSENCE` for the exact non-null absent-property tuple. Use `SLOTS_READ` only when four raw slots were captured. Other zero-return paths identify their exact early check so no zero array can masquerade as actual extents.

Update all 12 direct `NativeSample` test constructions to supply explicit property facts. The test helper that creates a strict sample must encode a valid CARDINAL payload and metadata from its raw slots. It must not infer eligibility from `legacyExtents`.

- [ ] **Step 4: Run and confirm captured-evidence tests pass**

Run the Task 2 Gradle argv. Preserve `readNativeGeometry_convertsStrictGeometryWithJavaRounding` for native client width 1200, producing strict `(114,106,600,400)` and legacy `(114,107,601,401)`. Preserve the width-1201 counterpart with legacy width 602. Verify cleanup on atom absence, query failure, copy failure, short copied payload, root mismatch and transform failure.

Expected result is PASS with strict `extents`, `legacyRawExtents` and decoded `legacyExtents` remaining separate. Null metadata occurs only when no `PropertyPayload` was created.

- [ ] **Step 5: Commit the task**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java && git commit -m "Capture startup restore property evidence fix-startup-maximized-menu-restore"
```

## Task 3: Classify strict first-restore observations

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1630-1735,1740-1920,2090-2195,2210-2230`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:1339-1688,2700-3108,3200-3335,3460-3510`

**Interfaces:**
- Consumes: Task 1 enums `StartupSeedState = { UNUSED, IN_EPISODE, RETIRED }` and `StartupTargetSelection = { NONE, STARTUP_AWT, LEARNED_LEGACY }`, `OriginEpisode.startupRestoreBounds: Rectangle`, `expectedNormalBounds: Rectangle`, `startupTargetSelection: StartupTargetSelection`, `receivedStartupSeed: boolean`, `admissionOriginalGeometry: Rectangle` and existing `originalGeometry: Rectangle`, plus listener `startupSeedState: StartupSeedState` and `startupSeedOwner: OriginEpisode`. Absent rectangles/owner remain null, destination copies stay separate, and selection and the admission snapshot stay fixed. Task 1 `originDiagnostics(): OriginDiagnostics` exposes defensive `OriginDiagnostics.startupSeedState: StartupSeedState`, `startupRestoreBounds: Rectangle` and `targetSelection: StartupTargetSelection` snapshots.
- Consumes: Task 2 `NativeSample.legacyExtents: int[]`, `legacyRawExtents: long[]`, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean` and `legacyFallbackValidation: LegacyFallbackValidation`. Legacy arrays have four elements when present. Raw slots and metadata retain their null-presence semantics. `LegacyPropertyMetadata(int status, long actualType, int format, long itemCount, long bytesAfter, boolean pointerPresent, int nativeLongSize, int payloadLength)` has immutable fields of those exact names/types. `LegacyFallbackValidation(boolean eligible, String reason, LegacyDecodePath decodePath)` exposes those immutable typed fields. `LegacyDecodePath = { SLOTS_READ, NO_PAYLOAD, SUCCESSFUL_ABSENCE, NONZERO_STATUS, UNSUPPORTED_FORMAT, POINTER_UNAVAILABLE, TOO_FEW_ITEMS, INVALID_NATIVE_LONG_SIZE, TRUNCATED_PAYLOAD }`.
- Consumes: existing `captureOriginTriple(): OriginTriple`, `sameLongArray(long[], long[]): boolean`, `OriginTriple.first: NativeSample`, `awt: AwtSnapshot`, `second: NativeSample`, `internallyStable: boolean`, `outerMatches: boolean`, `originsMatch: boolean`, and `firstNanos: long`, `awtNanos: long`, `secondNanos: long`. Existing `NativeSample` geometry fields are `shell: long`, `root: long`, `clientX: int`, `clientY: int`, `clientWidth: int`, `clientHeight: int`, `extents: long[]`, `extentsValid: boolean`, `transform: AffineTransform`, `logicalClient: Point`, `logicalClientSize: Dimension`, `logicalExtents: int[]`, `strictOuter: Rectangle`, `legacyOuter: Rectangle` and `unavailableReason: String`. Existing `AwtSnapshot` fields are `outer: Rectangle`, `rootOrigin: Point` and `available: boolean`. Preserve the native → AWT → native order and one counted triple per callback.
- Produces: enum `StartupObservationPhase = { CLASSIFYING_TARGET, NATIVE_TARGET_QUALIFIED, ORIGIN_CANDIDATE, STARTUP_PENDING_CONFIRMATION, CLOSED }` and immutable `NativeTargetKey` with `shell: long`, `root: long`, `transform: double[]`, `strictOuter: Rectangle`, `legacyOuter: Rectangle`, `clientX: int`, `clientY: int`, `clientWidth: int`, `clientHeight: int`, `extentsValid: boolean`, `extents: long[]`, `logicalClient: Point`, `logicalClientSize: Dimension`, `logicalExtents: int[]`, `legacyExtents: int[]`, `legacyRawExtents: long[]`, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean` and `legacyFallbackValidation: LegacyFallbackValidation`. The transform array holds all six `AffineTransform.getMatrix` values in their source order. Extent arrays hold four values when present. Key construction copies every array, rectangle, point and dimension from the captured sample and preserves every null-presence distinction. Immutable metadata/validation values may be shared.
- Produces: `OriginEpisode.qualifiedNativeContext: NativeTargetKey`, `startupTargetCandidateCount: int`, `startupOffTargetCandidateCount: int`, `startupNativeTargetQualified: boolean`, `startupBoundsRequestStarted: boolean`, `startupObservationPhase: StartupObservationPhase`, `sameStartupNativeKey(NativeTargetKey, NativeTargetKey): boolean` and `classifyStartupTransition(OriginEpisode, OriginTriple): void`. The qualified field is null before qualification or after qualification is discarded. Equality compares every key field exactly, array contents, all six transform values, payload/raw presence, all metadata values and validation eligibility/reason/path. It excludes AWT alignment. Store an owned defensive key at qualification and prohibit later alias mutation.
- Produces: defensive `OriginDiagnostics.startupTargetCandidateCount: int`, `startupOffTargetCandidateCount: int`, `startupNativeTargetQualified: boolean`, `startupBoundsRequestStarted: boolean`, `startupObservationPhase: StartupObservationPhase` and `qualifiedNativeContext: NativeTargetKey`. A diagnostic key is a deep copy using the same null-preserving copy and equality contract.

**Prerequisites:**
- Task 1 — supplies the transferred seed, fixed destination selection and lifecycle-owned episode used by the classifier.
- Task 2 — supplies immutable property evidence and `legacyFallbackValidation` for the ordered fallback-before-generic-incomplete branch.

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `restore-core` / strict transition classifier and copied-target request

**Specification coverage:** Specification sections 2.3, 5.2–5.3, 6, 7, 8.1–8.2 and 12.3. The task owns the strict and stable off-target transition table. Eligible legacy fallback rows remain bounded in this task and are completed in Task 5.

- [ ] **Step 1: Add falsifiable consecutive-candidate and crossing tests**

Use a seeded `PrincipalHarness`, `queueObservation`, the explicit callback queue and the new diagnostics. The default strict fixture represents `strictOuter == (227,180,1904,1017)`, shell 100, root 1, identity transform and extents `(1,1,34,5)`.

```java
@Test
public void startupTargetNeedsTwoDistinctMatchingCallbacksAndIgnoresAwtDrift() throws Exception {
    onEdt(() -> {
        Rectangle target = new Rectangle(227, 180, 1904, 1017);
        PrincipalHarness h = PrincipalHarness.createWithStartupSeed(target, true);
        h.frameBounds = new Rectangle(0, 0, 2240, 1400);
        h.screenBounds = new Rectangle[] { new Rectangle(0, 0, 2240, 1400) };
        FrameResynchronizer.NativeSample targetSample = sampleAt(new Point(228, 214));
        queueObservation(h, targetSample,
                new FrameResynchronizer.AwtSnapshot(new Rectangle(0, 0, 2240, 1400), new Point(0, 34), true));
        h.restore();
        assertThat(h.listener.originDiagnostics().startupTargetCandidateCount).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().startupNativeTargetQualified).isFalse();

        queueObservation(h, targetSample,
                new FrameResynchronizer.AwtSnapshot(new Rectangle(80, 80, 1600, 900), new Point(229, 214), true));
        h.advanceMillis(200);
        assertThat(h.listener.originDiagnostics().startupNativeTargetQualified).isTrue();
        assertThat(h.listener.originDiagnostics().startupBoundsRequestStarted).isFalse();
        assertThat(h.legacyBoundsRequests).isEmpty();
        assertThat(h.boundsRequests).isEmpty();
    });
}
```

Add separate `T,O,T` and `O,T,O` tests. Each queues one triple per callback and asserts the returning class count is one, the competing count is zero and no target qualification or `DISTINCT_MOVEMENT` closure occurred. Add an unstable-native-pair case that clears both counts. Parameterize target-key changes in shell/root, every transform value, native position/dimensions, strict/legacy outer, extents/validity, logical fields and property evidence. Prove changed target keys restart at one. Add a maximized-to-intermediate native transition while AWT remains stale, repeated original-maximized waiting, and a stable three-callback unrelated off-target close.

- [ ] **Step 2: Run the red classifier tests**

Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest`.

Expected result before implementation is a failing target-candidate assertion or missing diagnostic members. The existing no-seed movement tests remain green.

- [ ] **Step 3: Implement the ordered startup classifier and request guard**

For a startup-selected episode, dispatch to the classifier before `hasComparableMovement`. Count the initial synchronous capture once. Each additional strict target or off-target count is earned only by a later origin callback scheduled for 200 ms. Retain the hard 11-triple budget and count final/inter-request/post-pair/confirmation triples in later tasks against this same field.

A strict tuple key `N` contains `(shell, root, all six transform values, strictOuter, legacyOuter, clientX, clientY, clientWidth, clientHeight, extentsValid, rawLeft, rawRight, rawTop, rawBottom, logicalClientX, logicalClientY, logicalClientWidth, logicalClientHeight, logicalLeft, logicalRight, logicalTop, logicalBottom)`, plus exact payload presence, metadata, legacy extent/raw snapshots and row-validation continuity. AWT availability, outer and root remain separate alignment state.

Insert the startup branch after the existing triple capture and one observation increment.

```java
final OriginTriple triple = captureOriginTriple();
episode.observations++;
if (episode.startupTargetSelection == StartupTargetSelection.STARTUP_AWT
        && !episode.startupNativeTargetQualified) {
    classifyStartupTransition(episode, triple);
    return triple;
}
```

Implement `classifyStartupTransition(OriginEpisode, OriginTriple): void` with a `NativeTargetKey` made from the complete `N` tuple. Check stale/lifecycle/state/budget before this branch. A strict tuple is eligible only when both native reads agree on positive shell/root, client dimensions, all transform values, strict raw extents, logical fields, `strictOuter`, `legacyOuter` and captured property evidence.

A first matching `N` stores target count one. A later identical callback qualifies it. A changed target tuple replaces it at one. An eligible legacy fallback row is recognized before generic strict-incomplete handling, clears strict candidates and waits 200 ms without repair in this task. Invalid native facts clear all candidates. Strict non-target likely-maximized geometry waits. Retain the existing maximized predicate exactly. For at least one valid screen/work-area rectangle, frame width and height must each be at least 90 percent of that screen/work-area dimension, and the intersection area must be at least 90 percent of that screen/work-area area. Strict non-target geometry with unavailable or mismatching AWT cannot advance off-target count. An eligible non-maximized off-target key includes `N`, equal available AWT outer and root. Its baseline plus two later exact captures closes at count three as `DISTINCT_MOVEMENT`, at least 400 ms from baseline, with zero requests. Each class crossing clears the competing candidate.

After two matching target captures, retain the exact qualified native tuple, clear transition-era retained positions and track AWT as unavailable, original-maximized, other-stale or target-aligned. AWT changes alone preserve qualification. Test the sequence unavailable AWT, stale non-original AWT, exact original-maximized AWT and target-aligned AWT. Only the exact original-maximized snapshot can start one copied-target request. Before the copied-target request, a changed tuple clears qualification and reclassifies the current stable observation at count one. After request start, a changed tuple closes without a second copied request, root pair or publication.

For off-target candidates, independently change root, transform, native dimensions, extents, native outer position and AWT alignment. Each change replaces or clears the baseline and cannot reuse its count.

Start the copied-target request only for `STARTUP_AWT`, with the qualified native tuple still exact, `admissionOriginalGeometry` satisfying `isLikelyMaximizedGeometry`, available AWT outer exactly equal to that admission rectangle, visible/displayable normal frame, an unused shared request guard and at least 6 remaining triples. Consume the guard and increment request evidence before calling `geometry.requestBounds(new Rectangle(episode.startupRestoreBounds))` and `geometry.validateFrame()` inside `runGuardedResynchronization`. Catch either failure, trace `STARTUP_BOUNDS_REQUEST_FAILED`, close and retire. Target-aligned AWT skips the request. Other stale or unavailable AWT waits. Learned-target episodes continue to use the existing `isWaitingForRestoreGeometry` and existing learned-target request with a fresh copy of `expectedNormalBounds`.

- [ ] **Step 4: Run the classifier and preserved behavior tests**

Run the Task 3 Gradle argv. Assert the first and second strict target callbacks, changed native key reset, AWT-only change preservation, original-maximized-only request, request exception, request validation exception, five-versus-six reservation boundary, 11-triple exhaustion, and the exact off-target three-callback closure. Run the existing ordinary restore, movement-history, partial maximize, multi-screen and non-X11 cases in `FrameResynchronizerTest`.

Expected result is PASS. AWT drift cannot cause the first startup transition to close as `DISTINCT_MOVEMENT`. No learned branch issues the copied startup request. Cover stale generations, hidden/disposed/non-normal frames, unavailable and other-stale AWT, changed shell/root/transform/client position or dimensions/extents/validity, and five-versus-six remaining triples at the copied-request boundary. After a request starts, a native context change closes without another copied-target request, root pair or publication. The eleven-triple budget cannot be replenished by component events. Existing no-seed request and candidate predicates remain unchanged.

- [ ] **Step 5: Commit the task**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java && git commit -m "Classify startup restore target observations fix-startup-maximized-menu-restore"
```

## Task 4: Repair seeded origin pairs and confirm publication

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:295-437,1740-2025,2090-2230,2234-2513`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:765-1688,2140-2300,2460-3185,3460-3510,4096-4134`

**Interfaces:**
- Consumes: Task 3's integrated episode contract `OriginEpisode.startupRestoreBounds: Rectangle`, `expectedNormalBounds: Rectangle`, `startupTargetSelection: StartupTargetSelection`, `receivedStartupSeed: boolean`, `admissionOriginalGeometry: Rectangle`, `originalGeometry: Rectangle`, `qualifiedNativeContext: NativeTargetKey`, `startupNativeTargetQualified: boolean`, `startupBoundsRequestStarted: boolean`, `startupObservationPhase: StartupObservationPhase`, and existing `observations: int`. `StartupTargetSelection = { NONE, STARTUP_AWT, LEARNED_LEGACY }` and `StartupObservationPhase = { CLASSIFYING_TARGET, NATIVE_TARGET_QUALIFIED, ORIGIN_CANDIDATE, STARTUP_PENDING_CONFIRMATION, CLOSED }`. Retain fixed defensive destination/admission copies and the same 11-triple accounting. For a seeded learned selection, populate the same qualified field from current measured context after the source wait and seeded candidate qualification.
- Consumes: Task 3 `NativeTargetKey` with `shell: long`, `root: long`, `transform: double[]`, `strictOuter: Rectangle`, `legacyOuter: Rectangle`, `clientX: int`, `clientY: int`, `clientWidth: int`, `clientHeight: int`, `extentsValid: boolean`, `extents: long[]`, `logicalClient: Point`, `logicalClientSize: Dimension`, `logicalExtents: int[]`, `legacyExtents: int[]`, `legacyRawExtents: long[]`, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean` and `legacyFallbackValidation: LegacyFallbackValidation`, plus `sameStartupNativeKey(NativeTargetKey, NativeTargetKey): boolean`. The transform contains all six `AffineTransform.getMatrix` values in source order. Extent arrays contain four elements when present. Construction and diagnostics deep-copy mutable values and preserve null presence. Equality compares all fields, array contents, transform values, payload/raw presence, every metadata value and validation eligibility/reason/path, with AWT alignment kept separate. The qualified key remains an immutable owned snapshot across the pair's explicitly permitted stage differences.
- Consumes: Task 2 `NativeSample.legacyExtents: int[]`, `legacyRawExtents: long[]`, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean`, `legacyFallbackValidation: LegacyFallbackValidation`, immutable `LegacyPropertyMetadata(int status, long actualType, int format, long itemCount, long bytesAfter, boolean pointerPresent, int nativeLongSize, int payloadLength)` with fields of those names/types, and immutable `LegacyFallbackValidation(boolean eligible, String reason, LegacyDecodePath decodePath)` with those typed fields. `LegacyDecodePath = { SLOTS_READ, NO_PAYLOAD, SUCCESSFUL_ABSENCE, NONZERO_STATUS, UNSUPPORTED_FORMAT, POINTER_UNAVAILABLE, TOO_FEW_ITEMS, INVALID_NATIVE_LONG_SIZE, TRUNCATED_PAYLOAD }`. Legacy arrays have four elements when present and retain Task 2's absence rules.
- Consumes: existing `captureOriginTriple(): OriginTriple`, `OriginTriple.first: NativeSample`, `awt: AwtSnapshot`, `second: NativeSample`, `internallyStable: boolean`, `outerMatches: boolean`, `originsMatch: boolean`, `firstNanos: long`, `awtNanos: long` and `secondNanos: long`, in native → AWT → native order. Existing `NativeSample` geometry fields are `shell: long`, `root: long`, `clientX: int`, `clientY: int`, `clientWidth: int`, `clientHeight: int`, `extents: long[]`, `extentsValid: boolean`, `transform: AffineTransform`, `logicalClient: Point`, `logicalClientSize: Dimension`, `logicalExtents: int[]`, `strictOuter: Rectangle`, `legacyOuter: Rectangle` and `unavailableReason: String`. `AwtSnapshot` fields are `outer: Rectangle`, `rootOrigin: Point` and `available: boolean`. `PeerSizeTarget` fields are `logicalOuterSize: Dimension`, `nativeClientSize: Dimension`, `shell: long`, `extents: long[]` and `transform: AffineTransform`.
- Produces: seeded `OriginCandidate.outer: Rectangle`, `target: PeerSizeTarget`, `timestamp: long`, `nativeContext: NativeTargetKey`, `nativeLogicalClientOrigin: Point` and `awtRootOrigin: Point`, with owned defensive copies of actual strict/AWT geometry, peer target and the exact native/AWT pair. Extends `OriginEpisode` with `startupConfirmationQualified: boolean`, `publicationCallOwner: OriginEpisode`, `publicationCount: int` and `secondPeerRequestAttempted: boolean`. The publication owner is null except during that same episode's authorized call.
- Produces: defensive `OriginDiagnostics.expectedNormalBounds: Rectangle`, `normalBounds: Rectangle`, `pendingConfirmation: boolean`, `publicationCount: int`, `secondPeerRequestAttempted: boolean`, `nativeLogicalClientOrigin: Point` and `awtRootOrigin: Point`, preserving null for absent geometry/pairs. Produces `legacyWidthMatchesThisSample(NativeSample, int, int): boolean` and `rememberConfirmedStartupBounds(OriginEpisode, Rectangle): boolean` as the only startup-selected publication entry point.
- Produces: episode counters `OriginEpisode.preflightAttempts: int`, `peerResizeAttempts: int` and `originBoundsRequestAttempts: int`, initialized to zero per episode, and matching final snapshot fields `OriginDiagnostics.preflightAttempts: int`, `peerResizeAttempts: int` and `originBoundsRequestAttempts: int` returned by package-private `originDiagnostics(): OriginDiagnostics`. Retain existing `OriginEpisode.requests: int`, `repairAttempts: int` and final `OriginDiagnostics.requests: int`, `repairAttempts: int`. `requests` counts each episode-owned `GeometryAccess.requestBounds(Rectangle): void`, `requestOriginBounds(Rectangle): void` or `resizePeer(int, int): boolean` invocation once. Increment each new attempt counter in production immediately before its corresponding `GeometryAccess.preflightPeerResize(PeerSizeTarget): PeerResizePreflight`, `resizePeer(int, int): boolean` or `requestOriginBounds(Rectangle): void` invocation, before collaborator no-op deduplication, readiness/effectiveness rejection or exceptions. Preflight does not increment `requests`. Include owed cleanup calls. Snapshots read only episode counters, perform no geometry reads, return zero without an episode and retain closed-episode totals until the next admission. Neither rejected confirmation nor closure resets these counters.

**Prerequisites:**
- Task 2 — supplies exact native/property context and copied `NativeSample` evidence for seeded candidate and confirmation equality.
- Task 3 — supplies qualified startup-target phase, fixed target selection and the same 11-triple observation lifecycle.

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `restore-core` / seeded origin-pair repair, confirmation and publication

**Specification coverage:** Specification sections 2.1–2.3, 4.1–4.4, 7, 9, 11, 12.2 and 12.4. Keep every no-seed pair test and the width-1200/1201 source rounding behavior.

- [ ] **Step 1: Add failing pair, confirmation and learned-target tests**

Use the existing `PrincipalHarness` callback queue directly so every intermediate capture is visible in the test. `sampleAt(new Point(228, 214))` is the strict target `(227,180,1904,1017)` with native logical client origin `(228,214)`.

```java
@Test
public void seededPairAcceptsRootHealingAndPublishesOnlyOnLaterConfirmation() throws Exception {
    onEdt(() -> {
        Rectangle target = new Rectangle(227, 180, 1904, 1017);
        PrincipalHarness h = PrincipalHarness.createWithStartupSeed(target, true);
        h.frameBounds = new Rectangle(0, 0, 2240, 1400);
        h.screenBounds = new Rectangle[] { new Rectangle(0, 0, 2240, 1400) };
        h.staleAwtRoot = new Point(229, 214);
        FrameResynchronizer.NativeSample targetSample = sampleAt(new Point(228, 214));
        FrameResynchronizer.AwtSnapshot stale =
                new FrameResynchronizer.AwtSnapshot(target, new Point(229, 214), true);
        queueObservation(h, targetSample, stale);
        h.restore();

        h.frameBounds = new Rectangle(target);
        h.legacyNativeBounds = new Rectangle(target);
        queueObservation(h, targetSample, stale);
        h.advanceMillis(200);
        h.afterBoundsRequest = () -> h.staleAwtRoot = new Point(228, 214);
        queueObservation(h, targetSample, stale);
        queueObservation(h, targetSample, stale);
        h.advanceMillis(200);

        assertThat(h.boundsRequests).containsExactly(new Rectangle(227, 180, 1905, 1017));
        assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
        assertThat(h.listener.originDiagnostics().requests).isEqualTo(2);
        assertThat(h.listener.originDiagnostics().preflightAttempts).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().originBoundsRequestAttempts).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().peerResizeAttempts).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().pendingConfirmation).isTrue();
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        assertThat(h.listener.originDiagnostics().active).isTrue();
        h.advanceMillis(199);
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        h.advanceMillis(1);
        assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
        assertThat(h.listener.originDiagnostics().publicationCount).isEqualTo(1);
    });
}
```

Add this publication regression using the existing injected native-capture fixture. It queues the captured sample through the matching-origin path, reaches pending confirmation without a peer pair, and rejects the narrowed legacy dimension at the publication gate.

```java
@Test
public void startupConfirmationRejectsCapturedLegacyWidthNarrowingOverflow() throws Exception {
    onEdt(() -> {
        NativeGeometryFixture source = NativeGeometryFixture.create(PropertyFixture.values(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 0, 0, 0, 0));
        source.clientX = 0;
        source.clientY = 0;
        source.clientWidth = 1073741824;
        source.clientHeight = 100;
        double scale = 1073741824.0 / 2147483647.5;
        when(source.access.transform(source.component))
                .thenReturn(AffineTransform.getScaleInstance(scale, scale));
        FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                source.component, source.x11, source.access);
        assertThat(sample.extentsValid).isTrue();
        assertThat(sample.unavailableReason).isNull();
        assertThat(sample.extents).containsExactly(0, 0, 0, 0);
        assertThat(sample.strictOuter).isEqualTo(new Rectangle(0, 0, 2147483647, 200));
        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(0, 0, Integer.MIN_VALUE, 200));
        assertThat(Math.abs((long) sample.strictOuter.width - sample.legacyOuter.width))
                .isEqualTo(4294967295L);
        verify(source.x11).XFree(source.property.rawPointer);
        verify(source.x11).XCloseDisplay(source.display);

        Rectangle target = new Rectangle(sample.strictOuter);
        PrincipalHarness h = PrincipalHarness.createWithStartupSeed(target, true);
        h.frameBounds = new Rectangle(target);
        h.legacyNativeBounds = new Rectangle(sample.legacyOuter);
        h.staleAwtRoot = new Point(sample.logicalClient);
        FrameResynchronizer.AwtSnapshot aligned = new FrameResynchronizer.AwtSnapshot(
                target, new Point(sample.logicalClient), true);
        queueObservation(h, sample, aligned);
        h.restore();
        assertThat(h.listener.originDiagnostics().startupTargetCandidateCount).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().normalBounds).isNull();
        queueObservation(h, sample, aligned);
        h.advanceMillis(200);
        assertThat(h.listener.originDiagnostics().startupNativeTargetQualified).isTrue();
        queueObservation(h, sample, aligned);
        queueObservation(h, sample, aligned);
        h.advanceMillis(200);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(4);
        assertThat(h.listener.originDiagnostics().pendingConfirmation).isTrue();
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        queueObservation(h, sample, aligned);
        h.advanceMillis(199);
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        h.advanceMillis(1);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(5);
        assertThat(h.listener.originDiagnostics().active).isTrue();
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        assertThat(h.listener.originDiagnostics().normalBounds).isNull();
        for (int observation = 6; observation <= 11; observation++) {
            queueObservation(h, sample, aligned);
            h.advanceMillis(200);
        }
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(11);
        assertThat(h.listener.originDiagnostics().closureReason)
                .isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
        assertThat(h.listener.originDiagnostics().startupSeedState)
                .isEqualTo(FrameResynchronizer.StartupSeedState.RETIRED);
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        assertThat(h.listener.originDiagnostics().normalBounds).isNull();
        assertThat(h.legacyBoundsRequests).isEmpty();
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
    });
}
```

Keep the inclusive four-pixel positive and five-pixel negative publication controls for width and height independently and together, covering both signs. With all other confirmation gates satisfied, an absolute difference of four publishes one defensive legacy copy and five leaves `normalBounds` null with zero publications. Preserve the source legacy rounding and long-to-int narrowing, including the captured `Integer.MIN_VALUE` width. Widen only the new startup publication comparisons before subtraction and absolute value.

Update the harness's `requestOriginBounds` fixture to derive `legacyNativeBounds.width` and height from its changed native client dimensions, current raw legacy extents and transform. Add a third-root negative where `afterBoundsRequest` changes to a point distinct from both the qualified stale point and native origin. Assert `INTER_REQUEST_CONTEXT_CHANGED`, one owed original-width `peerSizes` cleanup, no second full bounds request and no publication. Add matching-origin convergence with one reserved later callback and a 2-versus-3 remaining-triple pair reservation test.

- [ ] **Step 2: Run the red seeded-pair tests**

Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest`.

Expected result before implementation is failure because the current pair closes immediately after its post-pair triple and accepts neither seeded pair equality nor delayed publication state.

- [ ] **Step 3: Implement seeded pair equality, cleanup and delayed publication**

For seeded episodes, require stable present equal native logical origins and a present AWT root in every candidate capture. Candidate and final authorization carry the exact same origin pair and full native/property context. A changed pair replaces the candidate at count one. Matching roots skip the repair and reserve one later confirmation. Mismatched roots must remain the exact qualified pair through final pre-request and immediately before the first `requestOriginBounds(intermediate)` call.

After final authorization, require 3 remaining triples before preflight. Capture `original` as a defensive copy of the currently aligned strict/AWT outer rectangle. Construct `intermediate` with the same x/y/height and width `original.width + 1`, or `original.width - 1` when the original width is `Integer.MAX_VALUE`. Preserve exact preflight shell/client dimensions, one pair attempt, existing reflective live-peer checks and existing failure names. The selected learned target remains separate from actual `original`.

Record attempts on the production path. Put `episode.preflightAttempts++` immediately before every episode-owned `geometry.preflightPeerResize(target)` call, `episode.originBoundsRequestAttempts++` immediately before `geometry.requestOriginBounds(intermediate)`, and `episode.peerResizeAttempts++` immediately before `geometry.resizePeer(size.width, size.height)` in `restorePeerSize`, including owed cleanup. Retain exactly one existing `episode.requests++` for each bounds or peer-size invocation and count strict/legacy copied-target requests before `geometry.requestBounds` can return without changing equal bounds. Count invocations that throw or return false. Keep these increments ahead of all collaborator no-op returns and independent of effective-geometry lists in `PrincipalHarness`. Extend the `OriginDiagnostics` constructor and `originDiagnostics()` to copy the three new primitive counters without changing request guards, budgets or geometry behavior.

For startup request checks preserve a defensive `admissionOriginalGeometry` copy before the repair path replaces `originalGeometry` with the actual aligned rectangle. Keep the copied startup target, learned legacy target, admission geometry and pair `original` in their own fields. During the inter-request triple accept strict and AWT widths independently as original or intermediate. Each sample's native and logical client widths must convert to that sample's strict width. Its `legacyOuter.width` must be derived from that same sample's native width, raw/decoded legacy extents and transform. Keep all other fields exact. Permit `awt.rootOrigin` to equal only the qualified stale point or the unchanged native origin.

During the inter-request triple, bind each allowed strict width to the legacy result from that same native sample.

```java
final boolean staleOrAlignedRoot = qualifiedAwtRoot.equals(triple.awt.rootOrigin)
        || nativeLogicalClientOrigin.equals(triple.awt.rootOrigin);
final boolean strictWidthAllowed = nativeBounds.width == original.width
        || nativeBounds.width == intermediate.width;
final boolean awtWidthAllowed = awtBounds.width == original.width
        || awtBounds.width == intermediate.width;
if (!staleOrAlignedRoot || !strictWidthAllowed || !awtWidthAllowed
        || !legacyWidthMatchesThisSample(triple.first, original.width, intermediate.width)
        || !legacyWidthMatchesThisSample(triple.second, original.width, intermediate.width)) {
    episode.abortReason = "INTER_REQUEST_CONTEXT_CHANGED";
    return null;
}
```

`legacyWidthMatchesThisSample` recomputes the existing legacy conversion from that sample's `clientWidth`, decoded/raw legacy extents and transform. Keep x/y/height, shell/root, transform, native and logical positions/heights, strict extents, property metadata and presence exact. This permits the first leg to align the AWT root and excludes any third mismatched point.

Once the first leg starts, mark `episode.secondPeerRequestAttempted` before invoking the second leg. Every failure path owes one original-size peer request unless that second leg was attempted. Retain this obligation across exceptions, disposal and validation failure. Reset the resynchronization guard in `finally`. Post-pair checks require actual original strict/AWT geometry, original native/property context including the original converted `legacyOuter.width`, unchanged native origin and AWT root aligned to it. A passing post-pair check schedules a confirmation exactly 200 ms later. It does not publish or close. Confirmations consume the same 11-triple budget and cannot start another pair.

Keep the source-backed learned-target wait exactly. If AWT outer, AWT snapshot availability or strict outer is absent, return `expectedNormalBounds != null`. With complete measured geometry and admission `originalGeometry` already nonmaximized, return false without comparing `legacyOuter` with `expectedNormalBounds`. With maximized admission geometry, wait until both measured AWT outer and strict outer equal the fixed legacy-native `expectedNormalBounds`. Preserve the existing learned-target request guard, which requires stable native context, strict outer equal to that target and AWT outer equal to the admission-time original maximized rectangle, then requests a fresh target copy. The already-normal learned admission bypasses the wait and request branch. After the wait, seeded candidate, pair and confirmation checks use current strict/AWT alignment and actual captured geometry without comparing `legacyOuter` to the historical learned rectangle. Preserve immediate `rememberNormalBounds` updates when normal state and the existing four-pixel size gate pass.

Add a startup-selected publication barrier at every `rememberNormalBounds` call site, including the restore-notification tail, stable-state callbacks and deferred callbacks. Only `rememberConfirmedStartupBounds` can publish for the active startup-selected recovery.

```java
private boolean rememberConfirmedStartupBounds(final OriginEpisode episode,
        final Rectangle legacyBounds) {
    if (episode != originEpisode || !episode.active
            || episode.startupTargetSelection != StartupTargetSelection.STARTUP_AWT
            || !episode.startupConfirmationQualified || !episode.restoredGeometryObserved
            || episode.publicationCount != 0 || legacyBounds == null
            || !geometry.visible() || !geometry.displayable()
            || !isNormalWindowState(lastKnownWindowState) || !isNormalWindowState(geometry.state())) {
        return false;
    }
    final Rectangle frameBounds = geometry.bounds();
    if (Math.abs((long) frameBounds.width - legacyBounds.width) > RESYNCHRONIZATION_TOLERANCE
            || Math.abs((long) frameBounds.height - legacyBounds.height) > RESYNCHRONIZATION_TOLERANCE) {
        return false;
    }
    episode.publicationCallOwner = episode;
    try {
        rememberNormalBounds(new Rectangle(legacyBounds));
    }
    finally {
        episode.publicationCallOwner = null;
    }
    episode.publicationCount++;
    return true;
}
```

Make `rememberNormalBounds` return without effect for a startup-selected episode unless `publicationCallOwner == episode`. Apply the same barrier to component and deferred correction entry points. A failed or canceled episode cannot publish. A later ordinary no-seed episode clears the completed startup barrier and uses the unchanged source path.

- [ ] **Step 4: Run pair, learned-target and preserved regression tests**

Run the focused three-class selection that Task 6 will use as the final deterministic gate. Keep `FrameResynchronizerPopupFactoryTest` coverage for both popup-weight preferences and shared `PopupFactory` identity.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest
```

Cover root healing, third-root rejection, exact pair identity, missing/changing native and AWT points, and matching-origin convergence with one reserved callback. Test permitted strict intermediate width while AWT remains original using a non-unit transform and decoration extents, and bind the observed legacy width to the same sample's native width. Assert exact unaffected fields. Inject unrelated movement at final qualification, inter-request, immediate post-pair and delayed confirmation. Assert owed size-only cleanup after first-leg exception, validation exception, third-root rejection, disposal and resize failure. Verify preflight failure, ineffective resize, pair failure, post-pair failure, confirmation unavailability, budget exhaustion, cancellation, supersession and state interruption. Replay canceled callbacks and prove counts and effects remain unchanged. Test both seeded selections and ordinary no-seed controls.

Verify the diagnostic increments in these existing pair/failure fixtures. The passing pair above has `requests == 2`, `preflightAttempts == 1`, `originBoundsRequestAttempts == 1` and `peerResizeAttempts == 1` before delayed confirmation and retains those totals after closure. A failed or thrown preflight has one preflight attempt and zero origin-bounds/peer-resize attempts. A thrown first origin-bounds leg still counts that attempt and its one owed peer-size cleanup. A rejected or ineffective peer resize still counts its invocation. Compare preflight and peer-resize diagnostic totals with `h.preflightCalls` and `h.peerResizeCalls`, whose existing increments precede their readiness/effectiveness checks. Preserve effective request-list assertions as additional geometry evidence.

Retain scale-2 client width 1200 and 1201. For both, learned admission and fixed `expectedNormalBounds` are `(114,107,601,401)`, strict/AWT current outer is `(114,106,600,400)`, and width 1201 immediately updates the learned value to `(114,107,602,401)` through source state and size gates. A later failure keeps that update. A stable mismatched pair confirms against actual `(114,106,600,400)` geometry. Maximized learned admission retains source wait and request behavior. Neither learned selection uses the copied startup target. No-seed cases preserve source waits, requests and publication.

Expected result is PASS. Seeded startup `normalBounds` remains null at restore notification, candidate creation, copied-target request, first pair leg, immediate post-pair verification and every rejected confirmation. Only the scheduled passing confirmation publishes once. Learned publication remains immediate and is never rolled back. Retain the existing focused regressions for ordinary restore, remembered bounds, fresh native movement, partial maximization, multi-screen selection, missing frame extents and non-X11 behavior. Run both seeded selections and ordinary no-seed controls.

- [ ] **Step 5: Commit the task**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java && git commit -m "Confirm seeded restore origin repair fix-startup-maximized-menu-restore"
```

## Task 5: Authorize the property-specific legacy fallback

**Implementer tier:** Advanced

**Files:**
- Modify: `freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java:1240-1610,1740-1920,2090-2230,2450-2513`
- Test: `freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java:3900-4128,4400-4889`

**Interfaces:**
- Consumes: Task 2 immutable `LegacyPropertyMetadata(int status, long actualType, int format, long itemCount, long bytesAfter, boolean pointerPresent, int nativeLongSize, int payloadLength)` with final fields of those exact names/types, enum `LegacyDecodePath = { SLOTS_READ, NO_PAYLOAD, SUCCESSFUL_ABSENCE, NONZERO_STATUS, UNSUPPORTED_FORMAT, POINTER_UNAVAILABLE, TOO_FEW_ITEMS, INVALID_NATIVE_LONG_SIZE, TRUNCATED_PAYLOAD }`, immutable `LegacyFallbackValidation(boolean eligible, String reason, LegacyDecodePath decodePath)` with those typed fields, `NativeSample.legacyExtents: int[]`, `legacyRawExtents: long[]`, `legacyPropertyMetadata: LegacyPropertyMetadata`, `propertyPayloadPresent: boolean`, `legacyFallbackValidation: LegacyFallbackValidation` and `validateLegacyFallback(String, boolean, LegacyPropertyMetadata, long[], int[]): LegacyFallbackValidation`. Legacy arrays have exactly four elements when present. Raw/metadata absence and defensive copies retain Task 2's contracts.
- Consumes: Task 3's integrated `OriginEpisode.startupRestoreBounds: Rectangle`, `startupTargetSelection: StartupTargetSelection`, `startupBoundsRequestStarted: boolean`, `startupObservationPhase: StartupObservationPhase`, existing `generation: long`, `timerGeneration: long`, `observations: int`, `requests: int` and `active: boolean`. `StartupTargetSelection = { NONE, STARTUP_AWT, LEARNED_LEGACY }` and `StartupObservationPhase = { CLASSIFYING_TARGET, NATIVE_TARGET_QUALIFIED, ORIGIN_CANDIDATE, STARTUP_PENDING_CONFIRMATION, CLOSED }`. The existing listener `notificationLifecycleGeneration: long` and captured callback generations remain the lifecycle fence. Consumes Task 4 `OriginEpisode.startupConfirmationQualified: boolean`, `publicationCallOwner: OriginEpisode`, `publicationCount: int` and `rememberConfirmedStartupBounds(OriginEpisode, Rectangle): boolean`, retaining its sole-publication authorization contract.
- Consumes: existing `OriginTriple.first: NativeSample`, `awt: AwtSnapshot`, `second: NativeSample`, `internallyStable: boolean`, `NativeSample.shell: long`, `root: long`, `clientX: int`, `clientY: int`, `clientWidth: int`, `clientHeight: int`, `extents: long[]`, `extentsValid: boolean`, `transform: AffineTransform`, `legacyOuter: Rectangle`, `unavailableReason: String`, `legacyClientOrigin(): Point`, and `AwtSnapshot.outer: Rectangle`, `rootOrigin: Point`, `available: boolean`. Preserve the native → AWT → native counted capture and existing `scheduleOriginObservation(OriginEpisode): void`, `closeOriginEpisode(String): void` and `runGuardedResynchronization(Runnable): void` behavior.
- Consumes: Task 4 `originDiagnostics(): OriginDiagnostics` with final snapshot fields `requests: int`, `repairAttempts: int`, `preflightAttempts: int`, `peerResizeAttempts: int` and `originBoundsRequestAttempts: int`, backed by the same named `OriginEpisode` fields of type `int`. `requests` counts each episode-owned `GeometryAccess.requestBounds(Rectangle): void`, `requestOriginBounds(Rectangle): void` and `resizePeer(int, int): boolean` invocation once. The other three attempt counters count `GeometryAccess.preflightPeerResize(PeerSizeTarget): PeerResizePreflight`, `resizePeer(int, int): boolean` and `requestOriginBounds(Rectangle): void` invocations respectively. Production increments precede collaborator no-op deduplication, failed readiness/effectiveness checks and exceptions, including owed cleanup. All counters start at zero, and rejected confirmations and closure preserve their accumulated values. Consumes existing harness fields `PrincipalHarness.preflightCalls: int`, `peerResizeCalls: int` and `validationCalls: int`, incremented at collaborator entry before any early return, so this task can independently assert no repair invocation and exactly one fallback validation.
- Produces: immutable `LegacyTargetCandidate(NativeSample sample, long timestamp)` and `LegacyOffTargetCandidate(NativeSample sample, AwtSnapshot awt, long timestamp)` with defensive sample/AWT copies and final fields of those exact names/types, `OriginEpisode.legacyTargetCandidate: LegacyTargetCandidate`, `legacyOffTargetCandidate: LegacyOffTargetCandidate`, `legacyTargetCandidateCount: int`, `legacyOffTargetCandidateCount: int`, `targetQualified: boolean` and `restoredGeometryObserved: boolean`. Diagnostic extensions `OriginDiagnostics.legacyTargetCandidateCount: int` and `legacyOffTargetCandidateCount: int` expose the counts without mutation.
- Produces: `sameStableLegacyTuple(NativeSample, NativeSample): boolean`, `sameLegacyCandidate(LegacyTargetCandidate, NativeSample): boolean`, `withinStartupTolerance(Rectangle, Rectangle): boolean`, `legacyConfirmationMatches(OriginEpisode, OriginTriple): boolean`, one shared strict/legacy copied-target request authorization, and a legacy `STARTUP_PENDING_CONFIRMATION` callback that revalidates the complete property tuple before calling the Task 4 publication entry point. Every tolerance comparison in these helpers widens an operand to `long` before subtraction and applies `Math.abs` to the widened difference. Rectangle x/y/width/height and confirmation AWT root x/y and AWT outer width/height each pass only when the absolute difference is inclusively 0 through 4; a difference of 5 or any larger difference fails in either direction, including `Integer.MIN_VALUE` versus `Integer.MAX_VALUE`.

**Prerequisites:**
- Task 2 — provides captured metadata, raw-slot presence and row-specific decoder-path validation consumed at each legacy observation.
- Task 3 — provides the startup-selected classifier branch, callback generations, copied-target request guard and observation budget.
- Task 4 — provides the only startup-selected publication gate and the episode closure/retirement behavior used by legacy confirmation.

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `restore-core` / strict-unavailable legacy fallback and confirmation

**Specification coverage:** Design section “Strict-unavailable legacy fallback”. Specification sections 4.2–4.3, 6, 8.1, 10, 11.1, 11.3, 12.5 and 12.6.

- [ ] **Step 1: Add failing end-to-end fallback and wraparound tests**

Use `NativeGeometryFixture` to create real captured `FrameResynchronizer.NativeSample` evidence for reachable capture reasons, then queue the captured object through `PrincipalHarness`. For exact successful absence, set the fixture client to the target origin and size so zero-return legacy extents yield a target-shaped legacy rectangle.

Cover `PROPERTY_EXTENTS_UNAVAILABLE` only as an explicit input to the pure validator. Current production capture cannot emit it because every strict-decoding failure has an earlier structural/range reason, while payloads passing those checks decode successfully. Add this separate validator test without constructing a `NativeSample`.

```java
@Test
public void propertyExtentsUnavailableIsCoveredAsPureValidatorInput() {
    FrameResynchronizer.LegacyPropertyMetadata metadata =
            new FrameResynchronizer.LegacyPropertyMetadata(0, X11.XA_CARDINAL.longValue(),
                    32, 4, 0, true, 8, 32);
    FrameResynchronizer.LegacyFallbackValidation validation =
            FrameResynchronizer.validateLegacyFallback("PROPERTY_EXTENTS_UNAVAILABLE", true,
                    metadata, new long[] { 10, 10, 10, 10 }, new int[] { 10, 10, 10, 10 });
    assertThat(validation.eligible).isTrue();
    assertThat(validation.decodePath).isEqualTo(FrameResynchronizer.LegacyDecodePath.SLOTS_READ);
}
```

In the separate capture-backed matrix of valid payloads and reachable failures, assert `assertThat(sample.unavailableReason).isNotEqualTo("PROPERTY_EXTENTS_UNAVAILABLE")` on every production-captured sample. Keep those samples on `readNativeGeometry`/`readNativeGeometryWithCopier`. Do not fabricate a trusted sample or add/change a production classification path solely to force this reason.

```java
@Test
public void successfulAbsentPropertyUsesOneValidatedRequestAndDelayedConfirmation() throws Exception {
    onEdt(() -> {
        Rectangle target = new Rectangle(1000, 100, 800, 600);
        NativeGeometryFixture source = NativeGeometryFixture.create(
                PropertyFixture.withoutPointer(0, 0, 0, 0, 0));
        source.clientX = target.x;
        source.clientY = target.y;
        source.clientWidth = target.width;
        source.clientHeight = target.height;
        FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                source.component, source.x11, source.access);
        PrincipalHarness h = PrincipalHarness.createWithStartupSeed(target, true);
        h.frameBounds = new Rectangle(0, 0, 2240, 1400);
        h.screenBounds = new Rectangle[] { new Rectangle(0, 0, 2240, 1400) };
        queueObservation(h, sample,
                new FrameResynchronizer.AwtSnapshot(target, new Point(target.x, target.y), true));
        h.restore();
        assertThat(h.listener.originDiagnostics().legacyTargetCandidateCount).isEqualTo(1);
        queueObservation(h, sample,
                new FrameResynchronizer.AwtSnapshot(target, new Point(target.x, target.y), true));
        h.advanceMillis(200);
        assertThat(h.legacyBoundsRequests).containsExactly(target);
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        queueObservation(h, sample,
                new FrameResynchronizer.AwtSnapshot(target, new Point(target.x, target.y), true));
        h.advanceMillis(200);
        assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
        assertThat(h.listener.originDiagnostics().publicationCount).isEqualTo(1);
    });
}
```

Add direct `FrameResynchronizerTest` regressions for `withinStartupTolerance`. In `withinStartupToleranceIncludesFourAndRejectsFiveForEveryRectangleField`, vary x, y, width and height independently while holding the other fields equal, and assert both signed differences of four pass and both signed differences of five fail. In `withinStartupToleranceRejectsIntegerExtremeDifferencesInBothDirectionsForEveryField`, exercise `actual == Integer.MIN_VALUE` with `expected == Integer.MAX_VALUE` and the reverse independently for x, y, width and height. Each extreme comparison must fail.

Add a capture-backed `legacyFallbackRejectsIntegerExtremeTargetGeometryWithoutRequestOrPublication` regression. Parameterize x, y, width and height so an otherwise eligible production-captured legacy rectangle is at one integer extreme and the corresponding startup target field is at the other. Run the bounded episode to retirement and assert no copied-target, origin-bounds or peer-size request, zero publication and null `normalBounds`.

Add `legacyConfirmationRejectsIntegerExtremeAwtRootsAndSizes` using a `NativeSample` obtained through `NativeGeometryFixture` and `readNativeGeometry` or `readNativeGeometryWithCopier`. Under an identity transform and successful-absence property evidence, capture `clientX == Integer.MIN_VALUE`, `clientY == Integer.MAX_VALUE`, and positive `clientWidth == clientHeight == Integer.MAX_VALUE`. Use a startup target copied from the captured sample's `legacyOuter`, then supply a confirmation AWT snapshot with the same outer x/y, `width == height == Integer.MIN_VALUE`, and root `(Integer.MAX_VALUE, Integer.MIN_VALUE)`. The old int subtractions would wrap each AWT size/root difference to an apparent magnitude of one. First establish the single valid fallback request, then supply that extreme AWT snapshot at confirmation. Assert the request count remains exactly one, no second request occurs, publication remains zero and `normalBounds` remains null. Do not manufacture a trusted `NativeSample` for these confirmation cases.

### Independent AWT confirmation overflow cases (PLAN-FE-09)

Retain the combined case above and add these four behavior-focused tests to `FrameResynchronizerTest`. Each test has two independently initialized fixture directions. Every sample comes from production `readNativeGeometry` with `PropertyFixture.withoutPointer(0, 0, 0, 0, 0)`, positive native client dimensions and a supported transform. The literal expected rectangles and root points below pin production capture. For the reverse size direction, native dimension `1073741824` divided by scale `0.5` rounds to long `2147483648` and the preserved legacy narrowing produces `Integer.MIN_VALUE`. Keep that source conversion unchanged.

```java
@Test
public void legacyConfirmationRejectsIntegerExtremeAwtWidthInBothDirections() throws Exception {
    onEdt(() -> {
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.WIDTH,
                new Rectangle(0, 0, Integer.MAX_VALUE, 600), 1.0, 1.0,
                new Rectangle(0, 0, Integer.MAX_VALUE, 600), new Point(0, 0), Integer.MIN_VALUE);
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.WIDTH,
                new Rectangle(0, 0, 1073741824, 600), 0.5, 1.0,
                new Rectangle(0, 0, Integer.MIN_VALUE, 600), new Point(0, 0), Integer.MAX_VALUE);
    });
}

@Test
public void legacyConfirmationRejectsIntegerExtremeAwtHeightInBothDirections() throws Exception {
    onEdt(() -> {
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.HEIGHT,
                new Rectangle(0, 0, 800, Integer.MAX_VALUE), 1.0, 1.0,
                new Rectangle(0, 0, 800, Integer.MAX_VALUE), new Point(0, 0), Integer.MIN_VALUE);
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.HEIGHT,
                new Rectangle(0, 0, 800, 1073741824), 1.0, 0.5,
                new Rectangle(0, 0, 800, Integer.MIN_VALUE), new Point(0, 0), Integer.MAX_VALUE);
    });
}

@Test
public void legacyConfirmationRejectsIntegerExtremeAwtRootXInBothDirections() throws Exception {
    onEdt(() -> {
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.ROOT_X,
                new Rectangle(Integer.MIN_VALUE, 100, 800, 600), 1.0, 1.0,
                new Rectangle(Integer.MIN_VALUE, 100, 800, 600),
                new Point(Integer.MIN_VALUE, 100), Integer.MAX_VALUE);
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.ROOT_X,
                new Rectangle(Integer.MAX_VALUE, 100, 800, 600), 1.0, 1.0,
                new Rectangle(Integer.MAX_VALUE, 100, 800, 600),
                new Point(Integer.MAX_VALUE, 100), Integer.MIN_VALUE);
    });
}

@Test
public void legacyConfirmationRejectsIntegerExtremeAwtRootYInBothDirections() throws Exception {
    onEdt(() -> {
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.ROOT_Y,
                new Rectangle(100, Integer.MIN_VALUE, 800, 600), 1.0, 1.0,
                new Rectangle(100, Integer.MIN_VALUE, 800, 600),
                new Point(100, Integer.MIN_VALUE), Integer.MAX_VALUE);
        assertIsolatedExtremeConfirmationRejected(ConfirmationField.ROOT_Y,
                new Rectangle(100, Integer.MAX_VALUE, 800, 600), 1.0, 1.0,
                new Rectangle(100, Integer.MAX_VALUE, 800, 600),
                new Point(100, Integer.MAX_VALUE), Integer.MIN_VALUE);
    });
}

private enum ConfirmationField { WIDTH, HEIGHT, ROOT_X, ROOT_Y }

private static void assertIsolatedExtremeConfirmationRejected(final ConfirmationField field,
        final Rectangle nativeClient, final double scaleX, final double scaleY,
        final Rectangle expectedLegacy, final Point expectedRoot, final int awtExtreme) {
    NativeGeometryFixture source = NativeGeometryFixture.create(
            PropertyFixture.withoutPointer(0, 0, 0, 0, 0));
    source.clientX = nativeClient.x;
    source.clientY = nativeClient.y;
    source.clientWidth = nativeClient.width;
    source.clientHeight = nativeClient.height;
    when(source.access.transform(source.component))
            .thenReturn(AffineTransform.getScaleInstance(scaleX, scaleY));
    FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
            source.component, source.x11, source.access);
    assertThat(sample.unavailableReason).isEqualTo("PROPERTY_UNAVAILABLE");
    assertThat(sample.extentsValid).isFalse();
    assertThat(sample.propertyPayloadPresent).isTrue();
    assertThat(sample.legacyPropertyMetadata).isNotNull();
    assertThat(sample.legacyRawExtents).isNull();
    assertThat(sample.legacyExtents).containsExactly(0, 0, 0, 0);
    assertThat(sample.legacyFallbackValidation.eligible).isTrue();
    assertThat(sample.legacyFallbackValidation.decodePath)
            .isEqualTo(FrameResynchronizer.LegacyDecodePath.SUCCESSFUL_ABSENCE);
    assertThat(sample.legacyOuter).isEqualTo(expectedLegacy);
    assertThat(sample.legacyClientOrigin()).isEqualTo(expectedRoot);
    verify(source.x11, never()).XFree(any(Pointer.class));
    verify(source.x11).XCloseDisplay(source.display);

    Rectangle target = new Rectangle(sample.legacyOuter);
    Rectangle rejectedOuter = new Rectangle(target);
    Point rejectedRoot = new Point(expectedRoot);
    final int nativeExtreme;
    switch (field) {
    case WIDTH:
        nativeExtreme = target.width;
        rejectedOuter.width = awtExtreme;
        break;
    case HEIGHT:
        nativeExtreme = target.height;
        rejectedOuter.height = awtExtreme;
        break;
    case ROOT_X:
        nativeExtreme = expectedRoot.x;
        rejectedRoot.x = awtExtreme;
        break;
    case ROOT_Y:
        nativeExtreme = expectedRoot.y;
        rejectedRoot.y = awtExtreme;
        break;
    default:
        throw new AssertionError(field);
    }
    assertThat(Math.abs((long) awtExtreme - nativeExtreme)).isEqualTo(4294967295L);
    FrameResynchronizer.AwtSnapshot aligned = new FrameResynchronizer.AwtSnapshot(
            target, expectedRoot, true);
    FrameResynchronizer.AwtSnapshot rejected = new FrameResynchronizer.AwtSnapshot(
            rejectedOuter, rejectedRoot, true);
    String direction = field + " native=" + nativeExtreme + " awt=" + awtExtreme;
    assertCapturedLegacyConfirmationOutcome(sample, target, expectedRoot, aligned, true, direction);
    assertCapturedLegacyConfirmationOutcome(sample, target, expectedRoot, rejected, false, direction);
}

private static void assertCapturedLegacyConfirmationOutcome(
        final FrameResynchronizer.NativeSample sample, final Rectangle target,
        final Point expectedRoot, final FrameResynchronizer.AwtSnapshot confirmation,
        final boolean expectedMatch, final String direction) {
    PrincipalHarness h = PrincipalHarness.createWithStartupSeed(target, true);
    try {
        h.frameBounds = new Rectangle(0, 0, 2240, 1400);
        h.screenBounds = new Rectangle[] { new Rectangle(0, 0, 2240, 1400) };
        h.legacyNativeBounds = new Rectangle(target);
        h.staleAwtRoot = new Point(expectedRoot);
        FrameResynchronizer.AwtSnapshot aligned = new FrameResynchronizer.AwtSnapshot(
                target, expectedRoot, true);
        queueObservation(h, sample, aligned);
        h.restore();
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().legacyTargetCandidateCount).isEqualTo(1);
        assertThat(h.legacyBoundsRequests).isEmpty();
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        assertThat(h.listener.originDiagnostics().normalBounds).isNull();
        queueObservation(h, sample, aligned);
        h.advanceMillis(200);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
        final FrameResynchronizer.OriginDiagnostics afterRequest = h.listener.originDiagnostics();
        assertThat(afterRequest.requests).as(direction).isEqualTo(1);
        assertThat(afterRequest.repairAttempts).as(direction).isZero();
        assertThat(afterRequest.preflightAttempts).as(direction).isZero();
        assertThat(afterRequest.peerResizeAttempts).as(direction).isZero();
        assertThat(afterRequest.originBoundsRequestAttempts).as(direction).isZero();
        assertThat(h.preflightCalls).as(direction).isZero();
        assertThat(h.peerResizeCalls).as(direction).isZero();
        assertThat(h.validationCalls).as(direction).isEqualTo(1);
        assertThat(h.legacyBoundsRequests).containsExactly(target);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
        assertThat(h.frameBounds).isEqualTo(target);
        assertThat(h.listener.originDiagnostics().pendingConfirmation).isTrue();
        assertThat(h.listener.originDiagnostics().startupBoundsRequestStarted).isTrue();
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        assertThat(h.listener.originDiagnostics().normalBounds).isNull();
        queueObservation(h, sample, confirmation);
        h.advanceMillis(199);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
        assertThat(h.listener.originDiagnostics().publicationCount).isZero();
        h.advanceMillis(1);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
        if (expectedMatch) {
            assertThat(h.listener.originDiagnostics().publicationCount).as(direction).isEqualTo(1);
            assertThat(h.listener.originDiagnostics().normalBounds).isEqualTo(target);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
        }
        else {
            for (int observation = 3; observation <= 11; observation++) {
                final FrameResynchronizer.OriginDiagnostics afterConfirmation =
                        h.listener.originDiagnostics();
                assertThat(afterConfirmation.observations).isEqualTo(observation);
                assertThat(afterConfirmation.requests).as(direction).isEqualTo(afterRequest.requests);
                assertThat(afterConfirmation.repairAttempts).as(direction)
                        .isEqualTo(afterRequest.repairAttempts);
                assertThat(afterConfirmation.preflightAttempts).as(direction)
                        .isEqualTo(afterRequest.preflightAttempts);
                assertThat(afterConfirmation.peerResizeAttempts).as(direction)
                        .isEqualTo(afterRequest.peerResizeAttempts);
                assertThat(afterConfirmation.originBoundsRequestAttempts).as(direction)
                        .isEqualTo(afterRequest.originBoundsRequestAttempts);
                assertThat(h.preflightCalls).as(direction).isZero();
                assertThat(h.peerResizeCalls).as(direction).isZero();
                assertThat(h.validationCalls).as(direction).isEqualTo(1);
                assertThat(afterConfirmation.publicationCount).as(direction).isZero();
                assertThat(afterConfirmation.normalBounds).as(direction).isNull();
                assertThat(h.legacyBoundsRequests).as(direction).containsExactly(target);
                assertThat(h.boundsRequests).as(direction).isEmpty();
                assertThat(h.peerSizes).as(direction).isEmpty();
                if (observation < 11) {
                    assertThat(h.listener.originDiagnostics().active).isTrue();
                    queueObservation(h, sample, confirmation);
                    h.advanceMillis(200);
                }
            }
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(11);
            assertThat(h.listener.originDiagnostics().remaining).isZero();
            assertThat(h.listener.originDiagnostics().closureReason)
                    .isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
        }
        assertThat(h.listener.originDiagnostics().requests).as(direction).isEqualTo(1);
        assertThat(h.listener.originDiagnostics().repairAttempts).as(direction).isZero();
        assertThat(h.listener.originDiagnostics().preflightAttempts).as(direction).isZero();
        assertThat(h.listener.originDiagnostics().peerResizeAttempts).as(direction).isZero();
        assertThat(h.listener.originDiagnostics().originBoundsRequestAttempts).as(direction).isZero();
        assertThat(h.preflightCalls).as(direction).isZero();
        assertThat(h.peerResizeCalls).as(direction).isZero();
        assertThat(h.validationCalls).as(direction).isEqualTo(1);
        assertThat(h.legacyBoundsRequests).containsExactly(target);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
        assertThat(h.listener.originDiagnostics().active).isFalse();
        assertThat(h.listener.originDiagnostics().startupSeedState)
                .isEqualTo(FrameResynchronizer.StartupSeedState.RETIRED);
    }
    finally {
        h.deliverWindowClosed();
        h.deliverStoppedCallbacks();
        h.deliverBarriers();
        h.disposeHost();
    }
}
```

### Attempt-level confirmation evidence (PLAN-FE-10)

Every one of the eight isolated negative directions executes the common `assertCapturedLegacyConfirmationOutcome` helper above. After the second observation issues the valid fallback request, it snapshots `originDiagnostics()` and asserts `requests == 1`, `repairAttempts == 0`, `preflightAttempts == 0`, `peerResizeAttempts == 0` and `originBoundsRequestAttempts == 0`. It also asserts `h.preflightCalls == 0`, `h.peerResizeCalls == 0` and `h.validationCalls == 1`. After the invalid confirmation at observation 3, and after every subsequent invalid confirmation through observation 11, it compares all five diagnostic values with that baseline and repeats the harness-entry assertions, zero publication, null `normalBounds` and unchanged effective-geometry lists. At observation 11 it requires `remaining == 0`, `OBSERVATION_BUDGET_EXHAUSTED`, an inactive episode and a `RETIRED` seed, with the same attempt totals. The separate aligned control retains one request attempt, zero preflight/origin-bounds/peer-resize attempts and one validation while publishing once. Keep attempt counters as production-path evidence recorded before `PrincipalHarness` can deduplicate an equal-bounds call, reject an unprepared resize or record an effective geometry change.

All four tests execute on the EDT. The confirmation helper remains the production `legacyConfirmationMatches(OriginEpisode, OriginTriple)` from PLAN-FE-08, with every width, height, root x and root y comparison widening before subtraction and absolute value, passing inclusively 0..4 and rejecting 5 or larger in either direction. Each negative snapshot changes exactly one of those four fields. Target x/y/width/height, the other three AWT confirmation fields, sample/property evidence, availability, normal state and lifecycle remain aligned and valid. Keep `h.frameBounds` equal to the requested target throughout confirmation and vary only the queued `AwtSnapshot`, so Task 4's separate publication size gate cannot mask a removed AWT-size comparison. The separate aligned control for every fixture direction must publish once with the same captured sample and all other gates unchanged.

In disposable verification copies during Task 5 implementation, remove only the selected field's comparison from `legacyConfirmationMatches` while leaving the other three widened. Separately replace only that field's widened subtraction with int subtraction. Execute each of the eight fixture directions independently for both mutations. Each must fail its zero-publication assertion at the first rejected confirmation, with exactly one prior fallback request. Restore the comparison and require the corresponding direction and complete four-test selection to pass. These are implementation verification obligations, with no claim of execution during plan repair. Keep the direct `withinStartupTolerance` boundary/extreme tests, Task 4's captured publication overflow test, all raw-property negatives and the legacy narrowing contract unchanged.

Add a present wrong-type zero-item payload test using `PropertyFixture.withoutPointer(0, 99, 0, 0, 0)`. It remains distinct from successful absence and records zero requests/publications through budget retirement. Add the representable four-slot wrong-type positive control.

- [ ] **Step 2: Run the red fallback test selection**

Run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --tests org.freeplane.core.ui.components.FrameResynchronizerTest`.

Expected result before implementation is failure because the valid row remains a bounded wait and no legacy target candidate or request is recorded.

- [ ] **Step 3: Implement the single-request legacy state machine**

Only a `STARTUP_AWT` selection can enter fallback. The allowed row evidence is exhaustive.

| Reason | Required property evidence |
| --- | --- |
| `FRAME_EXTENTS_ATOM_UNAVAILABLE` | No payload or metadata, four-zero legacy decoder result, null raw snapshot |
| `PROPERTY_UNAVAILABLE` | Non-null status-zero payload with type, format, item count and bytes-after all zero and no pointer, metadata present, four-zero result, null raw snapshot |
| `PROPERTY_TYPE_NOT_CARDINAL` | Nonzero non-CARDINAL type, format 32, exactly four items, pointer present, slot size 4 or 8, four complete raw slots and representable raw/int equality |
| `PROPERTY_BYTES_REMAIN` or `PROPERTY_EXTENTS_UNAVAILABLE` | All legacy read prerequisites, exactly four complete raw slots and representable raw/int equality |
| `PROPERTY_FORMAT_UNSUPPORTED` | CARDINAL type, format other than 32, four items, metadata proves format-check zero return, null raw snapshot |
| `PROPERTY_POINTER_UNAVAILABLE` | CARDINAL, format 32, four items, zero bytes-after, absent pointer, pointer-check zero return and null raw snapshot |
| `PROPERTY_NATIVE_LONG_SIZE_INVALID` | CARDINAL, format 32, four items, zero bytes-after, pointer present, slot size outside 4/8, slot-size zero return and null raw snapshot |
| `PROPERTY_PAYLOAD_TRUNCATED` | CARDINAL, format 32, four items, zero bytes-after, pointer present, slot size 4/8, fewer than four copied slots and length-check zero return |

Every payload row has status zero. Every row requires usable positive shell/root, client position and dimensions, a supported exact transform, `extentsValid == false`, equal legacy extents and exact metadata/read-path evidence. Only exact successful absence may have zero items. Reject `PROPERTY_EXTENT_OUT_OF_RANGE`, `PROPERTY_ITEM_COUNT_INVALID`, fewer/extra items under earlier type/format diagnoses, and every query/copy/root/transform/native failure.

Call `validateLegacyFallback` for each native sample and again for every callback. Build `L` from positive matching shell/root, supported full transform, client x/y and positive dimensions, strict extent presence/content, exact legacy decoded/raw arrays, payload presence, all metadata fields, row result, reason and non-null `legacyOuter`. Both native samples and all qualifying callbacks must carry the same complete `L`.

```java
if (episode.startupTargetSelection == StartupTargetSelection.STARTUP_AWT
        && sameStableLegacyTuple(triple.first, triple.second)
        && triple.second.legacyFallbackValidation.eligible
        && withinStartupTolerance(triple.second.legacyOuter, episode.startupRestoreBounds)) {
    if (!sameLegacyCandidate(episode.legacyTargetCandidate, triple.second)) {
        episode.legacyTargetCandidate = new LegacyTargetCandidate(triple.second, time.nanoTime());
        episode.legacyTargetCandidateCount = 1;
        scheduleOriginObservation(episode);
        return;
    }
    episode.legacyTargetCandidateCount++;
    if (time.nanoTime() - episode.legacyTargetCandidate.timestamp < ORIGIN_QUALIFICATION_NANOS) {
        scheduleOriginObservation(episode);
        return;
    }
    if (MAX_ORIGIN_OBSERVATIONS - episode.observations < 1) {
        closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
        return;
    }
    episode.targetQualified = true;
    episode.restoredGeometryObserved = true;
    episode.startupBoundsRequestStarted = true;
    episode.requests++;
    try {
        runGuardedResynchronization(() -> {
            geometry.requestBounds(new Rectangle(episode.startupRestoreBounds));
            geometry.validateFrame();
        });
    }
    catch (Throwable failure) {
        closeOriginEpisode("STARTUP_BOUNDS_REQUEST_FAILED");
        return;
    }
    episode.startupObservationPhase = StartupObservationPhase.STARTUP_PENDING_CONFIRMATION;
    scheduleOriginObservation(episode);
    return;
}
```

The actual second-callback path also checks current episode/lifecycle, visible/displayable normal frame, the shared request guard and the exact callback identity before consuming it. A target-matching legacy rectangle must be within 4 inclusive logical pixels of startup target on x/y/width/height. Implement each field comparison as `Math.abs((long) actual.x - expected.x) <= RESYNCHRONIZATION_TOLERANCE`, with the corresponding exact `y`, `width` and `height` fields. The cast must occur before subtraction, and `Math.abs` must receive the resulting `long`. Differences 0 through 4 pass. Five or any larger difference fails regardless of sign or overflow direction. The first qualifying callback stores count one. Only a later callback exactly 200 ms later with identical `L` reaches count two. An eligible legacy row is evaluated before generic strict-incomplete handling.

After the request, the scheduled callback runs this confirmation decision with a fresh counted triple.

```java
if (episode.startupObservationPhase == StartupObservationPhase.STARTUP_PENDING_CONFIRMATION) {
    if (legacyConfirmationMatches(episode, triple)) {
        episode.startupConfirmationQualified = true;
        try {
            if (rememberConfirmedStartupBounds(episode,
                    new Rectangle(triple.second.legacyOuter))) {
                closeOriginEpisode("ORIGIN_CONVERGED");
                return;
            }
        }
        finally {
            episode.startupConfirmationQualified = false;
        }
    }
    if (episode.observations >= MAX_ORIGIN_OBSERVATIONS) {
        closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
        return;
    }
    scheduleOriginObservation(episode);
    return;
}
```

`legacyConfirmationMatches(OriginEpisode, OriginTriple): boolean` revalidates both native reads, the complete authorized property row, exact metadata/raw/decode-path continuity and normal visible/displayable lifecycle. It checks legacy target tolerance through `withinStartupTolerance`. Let `legacyClientOrigin` be `triple.second.legacyClientOrigin()`. Use these widened comparisons for every target, AWT-size and AWT-root tolerance field.

```java
Math.abs((long) actual.x - expected.x) <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) actual.y - expected.y) <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) actual.width - expected.width) <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) actual.height - expected.height) <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) triple.awt.outer.width - triple.second.legacyOuter.width)
        <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) triple.awt.outer.height - triple.second.legacyOuter.height)
        <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) triple.awt.rootOrigin.x - legacyClientOrigin.x)
        <= RESYNCHRONIZATION_TOLERANCE
Math.abs((long) triple.awt.rootOrigin.y - legacyClientOrigin.y)
        <= RESYNCHRONIZATION_TOLERANCE
```

In every expression, `(long)` is applied to an operand before subtraction and `Math.abs` is applied to the widened difference. Each tolerance is inclusive 0 through 4 and rejects 5 or any larger difference regardless of overflow direction. It cannot issue a second request. Transient failures continue every 200 ms within the same 11-triple budget. No fallback request or confirmation publishes through any other call site.

Parameterize every allowed row as a pure-validator input with its exact read prerequisites or proven zero-return path. Cover both native slot widths 4 and 8 in readable pure-validator cases. Keep the capture-backed episode tests in a separate matrix containing only reachable reasons. `PROPERTY_EXTENTS_UNAVAILABLE` stays exclusively in pure-validator tests, and every valid/reachable-failure capture asserts it does not emit that reason. Include exact absence, atom failure, wrong-type zero-item rejection, representable four-slot wrong-type acceptance, the `PROPERTY_BYTES_REMAIN` row and every payload-bearing zero-return row. Reject fewer/extra items outside exact successful absence even when an earlier type/format reason is reported. Reject missing zero-return proof, metadata/raw/decoded mismatch, property query/copy failures, root mismatch and every non-property failure. Change each metadata field, payload presence, raw presence, raw slot, decoded extent, reason and native core fact independently across the pair and consecutive captures. Assert candidate reset and zero requests.

Use the mandatory wraparound negative with target `(1000,100,800,600)`, client `(10,110,780,580)`, unit transform, raw slots `(4294966306,1010,10,10)`, and reference actual extents `(10,10,10,10)`. Feed AWT outer `(0,100,800,600)` and root `(10,110)` so the old confirmation dimensions and origin would pass. Repeat the complete tuple through all 11 observations and assert zero copied-target, origin-bounds and peer-size requests, zero publication, null `normalBounds` and retired seed. Repeat for native slot widths 4 and 8.

Repeat the high-value negative under `PROPERTY_TYPE_NOT_CARDINAL` with format 32, exactly four items, zero bytes-after, present pointer and complete copied slots, and under `PROPERTY_BYTES_REMAIN` with CARDINAL type. Strict reason selection stops before raw range diagnosis in both cases. Add positive controls for each structural reason with raw/decoded extents `(10,10,10,10)`, client `(1010,110,780,580)` and target `(1000,100,800,600)`. Two stable captures reach exactly one fallback request and a later callback may publish. Preserve XFree and display-close assertions for failures and controls.

For a valid legacy rectangle outside target tolerance, retain only a stable off-target rule. A likely-maximized legacy rectangle waits. Other off-target `L` requires available AWT outer equal to legacy outer on the baseline and two later exact callbacks. Close on the third as `DISTINCT_MOVEMENT` with zero requests. AWT-stale or unavailable observations clear that candidate. Strict-unavailable fallback never calls origin-bounds or peer-size repair.

- [ ] **Step 4: Run and confirm fallback and complete focused regressions**

Run these complete Java 21 diagnostic commands from the worktree root, first each class independently and then the combined selection. `--rerun-tasks` requires fresh execution for each selection.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest
```

For every invocation retain its exact argv, Java version, exit status and separate unfiltered stdout/stderr logs under a distinct worktree-local evidence directory. Copy that invocation's `freeplane/build/test-results/test/TEST-*.xml` into the same directory before the next command replaces the Gradle results. Inspect the unfiltered output for exception names and stack frames, including callbacks from earlier tests, and report XML test/failure/error/skip counts for each selection. A display skip is unexecuted coverage.

Expected result is PASS for successful absence, absent atom, zero-item wrong type, readable representable wrong type, every allowed zero-return row, signed four-pixel/five-pixel boundaries on all four rectangle fields, both integer-extreme directions on each rectangle field, the retained combined AWT extreme case, and all eight isolated AWT confirmation field/direction cases in the inventory below. Extreme target geometry produces no copied-target, origin-bounds or peer-size request and no publication. Every isolated extreme confirmation direction must establish the valid fallback request at observation 2 with `originDiagnostics().requests == 1`, `repairAttempts == 0`, `preflightAttempts == 0`, `peerResizeAttempts == 0` and `originBoundsRequestAttempts == 0`, plus `h.preflightCalls == 0`, `h.peerResizeCalls == 0` and `h.validationCalls == 1`. After the invalid confirmation at observation 3 and every later rejected callback, assert those attempt and validation values remain unchanged, the single effective fallback request remains the only geometry-list entry, `publicationCount == 0` and `normalBounds == null`. At observation 11 require zero remaining triples, `OBSERVATION_BUDGET_EXHAUSTED`, an inactive episode and seed state `RETIRED`, with the same counters. This verifies no second copied-target attempt and no preflight, origin-bounds or peer-size repair attempt even when the collaborator would return without an effective geometry change. Each aligned control retains the same attempt totals and publishes exactly once. Metadata/raw continuity, range failures, request exceptions, one-triple reservation and delayed publication also remain covered. Fully unavailable or unsupported evidence uses exactly the bounded 11-triple path and never fabricates native data. At every pre-confirmation terminal case, startup-selected `normalBounds` remains null and the seed is retired.

### Fallback verification inventory and coverage summary

| Exact `FrameResynchronizerTest` name | Independent fixture coverage | Required result |
| --- | --- | --- |
| `withinStartupToleranceIncludesFourAndRejectsFiveForEveryRectangleField` | x, y, width and height individually, signed differences ±4 and ±5 | Inclusive four passes and five fails with widened arithmetic |
| `withinStartupToleranceRejectsIntegerExtremeDifferencesInBothDirectionsForEveryField` | Each rectangle field independently at MIN versus MAX and reverse | Every extreme comparison fails |
| `legacyFallbackRejectsIntegerExtremeTargetGeometryWithoutRequestOrPublication` | Production-captured legacy target x, y, width and height extremes | No copied-target, origin-bounds or peer-size request, zero publication and null `normalBounds` |
| `legacyConfirmationRejectsIntegerExtremeAwtWidthInBothDirections` | Captured width MAX → AWT MIN at scales `(1,1)`, captured width MIN → AWT MAX from native width `1073741824` at scales `(0.5,1)` | After valid request, `requests == 1`, `preflightAttempts == 0`, `peerResizeAttempts == 0`, `originBoundsRequestAttempts == 0`. After each invalid confirmation these remain unchanged, `repairAttempts == 0`, `validationCalls == 1`, `publicationCount == 0` and `normalBounds == null`, then budget closure at 11 with zero remaining and seed `RETIRED` |
| `legacyConfirmationRejectsIntegerExtremeAwtHeightInBothDirections` | Captured height MAX → AWT MIN at scales `(1,1)`, captured height MIN → AWT MAX from native height `1073741824` at scales `(1,0.5)` | After valid request, `requests == 1`, `preflightAttempts == 0`, `peerResizeAttempts == 0`, `originBoundsRequestAttempts == 0`. After each invalid confirmation these remain unchanged, `repairAttempts == 0`, `validationCalls == 1`, `publicationCount == 0` and `normalBounds == null`, then budget closure at 11 with zero remaining and seed `RETIRED` |
| `legacyConfirmationRejectsIntegerExtremeAwtRootXInBothDirections` | Captured root x MIN → AWT MAX and MAX → AWT MIN, identity transform, unchanged root y and size | After valid request, `requests == 1`, `preflightAttempts == 0`, `peerResizeAttempts == 0`, `originBoundsRequestAttempts == 0`. After each invalid confirmation these remain unchanged, `repairAttempts == 0`, `validationCalls == 1`, `publicationCount == 0` and `normalBounds == null`, then budget closure at 11 with zero remaining and seed `RETIRED` |
| `legacyConfirmationRejectsIntegerExtremeAwtRootYInBothDirections` | Captured root y MIN → AWT MAX and MAX → AWT MIN, identity transform, unchanged root x and size | After valid request, `requests == 1`, `preflightAttempts == 0`, `peerResizeAttempts == 0`, `originBoundsRequestAttempts == 0`. After each invalid confirmation these remain unchanged, `repairAttempts == 0`, `validationCalls == 1`, `publicationCount == 0` and `normalBounds == null`, then budget closure at 11 with zero remaining and seed `RETIRED` |
| `legacyConfirmationRejectsIntegerExtremeAwtRootsAndSizes` | Retained combined production-captured case | One prior fallback request, no second request and no publication, with null `normalBounds` |
| `startupConfirmationRejectsCapturedLegacyWidthNarrowingOverflow` | Task 4 production-captured legacy width MIN versus strict/current width MAX | Preserved Task 4 publication rejection with no requests, zero publication and null `normalBounds` |

The four new confirmation tests cover eight isolated negative directions and eight aligned positive controls. Each direction uses its own production-captured sample and fresh positive/negative harnesses. Their field-removal and int-subtraction probes each require an independently failing negative in every direction. All other confirmation geometry remains aligned. The existing raw wraparound negatives under `PROPERTY_EXTENT_OUT_OF_RANGE`, `PROPERTY_TYPE_NOT_CARDINAL` and `PROPERTY_BYTES_REMAIN`, both native slot widths, and source legacy conversion/narrowing remain mandatory.

- [ ] **Step 5: Commit the task**

```sh
git add freeplane/src/main/java/org/freeplane/core/ui/components/FrameResynchronizer.java freeplane/src/test/java/org/freeplane/core/ui/components/FrameResynchronizerTest.java && git commit -m "Authorize validated legacy restore fallback fix-startup-maximized-menu-restore"
```

## Task 6: Prove the repaired menu in isolated Java 11 X11

**Implementer tier:** Capable

**Files:**
- Create: `.github/scripts/accept-startup-maximized-menu-restore.py`
- Create: `freeplane/src/test/java/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent.java`

**Interfaces:**
- Consumes: Task 5 completed restore behavior, `UITools.MAIN_FREEPLANE_FRAME`, `Compat.CURRENT_VERSION_DIR`, `ApplicationResourceController.getUserPreferencesFile()`, the strict conversion rule `ceil(value / scale - 0.5)`, existing launcher Java 11 module opens, complete extracted `freeplane.policy`, and `binZip` naming from `bin.dist.gradle`. The JDK-only agent has no Freeplane class linkage.
- Produces: explicit CLI `python3 .github/scripts/accept-startup-maximized-menu-restore.py --archive DIST/freeplane_bin-1.13.6.zip [--include-edge-normalization]`, Java premain bridge `StartupMaximizedMenuAcceptanceAgent.premain(String, Instrumentation): void`, a one-request-at-a-time loopback protocol with schema 1 and increasing echoed request IDs, `main(argv=None): int`, and durable schema-1 results under `freeplane/build/evidence/startup-maximized-menu-restore/` in a unique child directory named from UTC start time and runner PID.

**Prerequisites:**
- Task 5 — provides the completed classifier, pair, property fallback and publication behavior exercised by the two real application profiles.

**Exclusive resources:**
- None

**Validation resources:**
- None

**Lane/category:** `acceptance` / managed Java 11 X11 and packaging verification

**Specification coverage:** Specification sections 1, 13.1–13.8, 14 and 15. The runner stays outside default test and CI registration. The acceptance reports the exact scope it proves.

**Resource scope:** The runner starts and cleans only its own `xvfb-run`, Xvfb, Openbox, Freeplane shell and verified Java child. It binds loopback port zero and records the assigned port. `freeplane/build/**`, the distribution ZIP and evidence directory are worktree-local outputs. No fixed port, shared display, user profile, build file or external service is reserved.

- [ ] **Step 1: Add the JDK-only bridge assertions and executable runner checks**

The agent assertion below is part of the acceptance agent and is driven only after the external pointer moves over the Node core row. Add JDK imports for `JMenuBar`, `JMenu`, `JPopupMenu`, `MenuElement` and `MenuSelectionManager`. In the same step, add this inline Python black-box test. It imports the runner module and asserts the ordinary CLI returns code 2 for a missing archive without creating a profile or launching a process.

```python
import importlib.util
from pathlib import Path

script = Path(".github/scripts/accept-startup-maximized-menu-restore.py")
spec = importlib.util.spec_from_file_location("startup_acceptance", script)
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)
assert module.main(["--archive", "/tmp/missing-freeplane_bin-1.13.6.zip"]) == 2
```

```java
private static void requireSelectedPath(final JMenuBar mainJMenuBar,
        final JMenu formatMenu, final JPopupMenu formatPopup, final JMenu nodeCoreMenu) {
    final MenuElement[] path = MenuSelectionManager.defaultManager().getSelectedPath();
    if (path.length < 4 || path[0].getComponent() != mainJMenuBar
            || path[1].getComponent() != formatMenu
            || path[2].getComponent() != formatPopup
            || path[3].getComponent() != nodeCoreMenu) {
        throw new IllegalStateException("Format to Node core identity path is not selected");
    }
    if (path.length > 4 && path[4] != nodeCoreMenu.getPopupMenu()) {
        throw new IllegalStateException("selected submenu suffix has a different identity");
    }
}
```

The runner returns code 2 for the missing archive through `main(argv=None): int`. The required CLI accepts `--archive` and the optional `--include-edge-normalization` flag. It must reject missing/different archive input before starting the app.

- [ ] **Step 2: Run the red artifact checks**

Run this complete command from the worktree root before creating the runner. It invokes exactly the missing-archive import test from Step 1.

```sh
python3 - <<'PY'
import importlib.util
from pathlib import Path

script = Path(".github/scripts/accept-startup-maximized-menu-restore.py")
spec = importlib.util.spec_from_file_location("startup_acceptance", script)
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)
assert module.main(["--archive", "/tmp/missing-freeplane_bin-1.13.6.zip"]) == 2
PY
```

Expected result is nonzero because the import fails with `FileNotFoundError`, and no application or display process is started. After implementing the ordinary preflight in Step 3, rerun this exact command and require exit 0 from its assertion that the missing exact archive returns code 2. No persistent Python test file is needed.

- [ ] **Step 3: Implement the agent and isolated runner**

The Java agent imports only JDK AWT/Swing, instrumentation, networking and utility APIs. It is packaged in its own system-class-loader agent JAR and does not use dynamic attach, load Freeplane classes by name or mutate OSGi. `premain` connects once to the runner's `127.0.0.1` listener before Freeplane installs its `SecurityManager`, registers its AWT listener before that installation, then serves serialized bounded commands named `inspect`, `set-popup-weight`, `close-popups` and `normal-exit`. Use one outstanding request and an echoed increasing request ID. The EDT owns component lookup, local coordinate conversion, popup preference changes, selection-path reads, popup closure and normal exit dispatch. Socket reads stay off the EDT. A timed-out queued mutation checks a command generation before acting.

The Python runner uses standard library modules. Check `python3`, `xvfb-run`, `Xvfb`, `openbox`, `xprop`, `xwininfo`, `xrandr`, `xdotool`, `wmctrl`, `unzip`, `JAVA11_HOME/bin/java`, the exact ZIP and compiled bridge class. Extract the exact archive to a temporary path without spaces and verify its single application root, launcher and `doc/freeplaneFunctions.mm` before launch. Package `freeplane/build/classes/java/test/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent*.class` including nested classes into a temporary premain JAR and verify the agent bytecode major version is 52.

At entry to outer `main`, start the one monotonic run clock before preflight, extraction or agent packaging. Define these absolute deadlines once. Inner mode receives these same values and never restarts or extends them.

```python
RUN_STARTED = time.monotonic()
WHOLE_DEADLINE = RUN_STARTED + 180.0
CLEANUP_BUDGET_SECONDS = 11
PRIMARY_DEADLINE = WHOLE_DEADLINE - CLEANUP_BUDGET_SECONDS
```

Use an outer Python mode and an inner orchestration mode of this same script. Outer mode validates inputs and creates the unique durable evidence directory within the primary deadline. Inner mode performs archive extraction and agent packaging within that same deadline, records their paths/hashes in evidence, and retains the prepared inputs for its application launches. Outer mode creates a `socket.socketpair()` control channel and launches this concrete argv with `shell=False`. Here `args` is the parsed outer CLI, `evidence_dir` is that absolute unique directory, and `run_id` is its recorded UTC-start/PID run identity.

```python
repo_root = Path(__file__).resolve().parents[2]
archive = Path(args.archive).resolve()
outer_channel, inner_channel = socket.socketpair()
env = os.environ.copy()
env.pop("DISPLAY", None)
env.pop("XAUTHORITY", None)
env["FREEPLANE_STARTUP_ACCEPTANCE_RUN_ID"] = run_id
(evidence_dir / "xvfb.log").touch(exist_ok=False)
inner_argv = [
    "xvfb-run", "--error-file", str(evidence_dir / "xvfb.log"),
    "-a", "--server-args=-screen 0 2560x1600x24",
    "python3", str(Path(__file__).resolve()), "--inner",
    "--archive", str(archive),
    "--evidence-dir", str(evidence_dir),
    "--run-id", run_id,
    "--primary-deadline", repr(PRIMARY_DEADLINE),
    "--whole-deadline", repr(WHOLE_DEADLINE),
    "--owner-fd", str(inner_channel.fileno()),
]
if args.include_edge_normalization:
    inner_argv.append("--include-edge-normalization")
with (evidence_dir / "inner.stdout.log").open("wb") as stdout_log, \
        (evidence_dir / "inner.stderr.log").open("wb") as stderr_log:
    wrapper = subprocess.Popen(
        inner_argv, cwd=str(repo_root), env=env, shell=False,
        stdin=subprocess.DEVNULL, stdout=stdout_log, stderr=stderr_log,
        pass_fds=(inner_channel.fileno(),), start_new_session=True)
inner_channel.close()
```

Without `--error-file`, the installed `xvfb-run` sends Xvfb and xauth diagnostics to `/dev/null`, outside the captured standard streams. Keep `xvfb.log` as a separate durable artifact from `outer.stdout.log`, `outer.stderr.log`, `inner.stdout.log` and `inner.stderr.log`. Outer mode records the absolute path, byte count and SHA-256 for each log on success and every startup, inner-mode or cleanup failure, including failures before an inner result exists. Precreating `xvfb.log` before `Popen` also retains an identifiable empty file when wrapper creation fails. Snapshot and hash the Xvfb log at readiness and before inner exit because the installed wrapper can truncate its error file during xauth cleanup. Retain those snapshots alongside the final `xvfb.log` and its post-cleanup hash. Outer failure handling preserves and hashes the available file even after inner crash, EOF or timeout. Never replace a failed attempt's logs with a later attempt.

The `--server-args=-screen 0 2560x1600x24` value is one argv element. `xvfb-run` starts Xvfb and the inner `python3` command on its allocated display. Inner mode inherits that `DISPLAY` and `XAUTHORITY`, verifies the matching owned Xvfb identity, reports them immediately over the control channel, and starts `openbox --sm-disable`, each extracted Freeplane launcher and every `xrandr`, `xprop`, `xwininfo`, `xdotool` and `wmctrl` probe as its own descendants with that same environment. All pointer/EWMH operations run inside inner mode after the private-display check. Outer mode performs no X11 probing or pointer operation. A missing/mismatched display fails the fixture with code 2 and cannot fall back to the user's display. Internal `--inner` mode requires the inherited control descriptor, matching run ID and verified wrapper/Xvfb ancestry.

Outer mode records the `xvfb-run` PID, `/proc` start time, command and newly owned session ID immediately after creation. It inventories that wrapper's Xvfb child before readiness and records its PID/start time, executable, display argument and authority path. Inner mode registers its own identity and each Openbox, launcher, Java and probe child over the control channel as soon as created. The actual Java child must descend from the recorded launcher and agree with the bridge/main-shell PID evidence because the launcher does not `exec`. Record process ancestry and run identity before a parent exits so later reparenting cannot erase ownership evidence. Verify PID/start time, executable and recorded ownership before any termination. Use individual recorded processes only. Never signal by process name, an inherited process group, or a host/session tree.

The control channel uses bounded schema-1 JSON messages for ownership registration, primary completion/failure and cleanup progress, with the same `run_id`. Send large observations and raw output to the shared evidence directory, and return their paths/digests plus primary code over the channel. Inner mode atomically publishes `inner-result.json` there with `os.replace` before exit, including its primary result, owned-process inventory and app/Openbox cleanup results. Outer mode reads and verifies that result, records the inner/wrapper return codes, completes Xvfb/wrapper cleanup verification, and writes the final schema-1 result with separate primary/cleanup codes. Preserve both raw logs, partial evidence and any inner crash, EOF, timeout or malformed/missing result. A wrapper return code alone cannot become a pass. The control channel and wrapper are supervised through the shared deadlines so a stalled inner process cannot consume the reserved cleanup time.

In inner mode, use `xrandr` to require the single 2560×1600 screen. Bound Xvfb readiness to 5 seconds and then poll `xprop -root _NET_SUPPORTING_WM_CHECK` for Openbox readiness within its own 5 seconds. Fail the fixture if bounds or screen insets cannot be established. Create distinct temporary `HOME` and `XDG_CONFIG_HOME` per profile. Write only `$XDG_CONFIG_HOME/freeplane/1.12.x/auto.properties` with `useSystemLocale=true`, `lookandfeel=Metal`, `appwindow_x`, `appwindow_y`, `appwindow_width`, `appwindow_height` and `appwindow_state`. Use normal control `(224,140,1792,1120,0)` and startup maximized `(224,140,1792,1120,6)`. Run the optional edge pair only after the explicit flag, using `(2500,1550,1792,1120,0)` and `(2500,1550,1792,1120,6)`. Its only claim is the real frame-position normalization. It makes no popup edge-flip or popup-clamp claim.

Launch extracted `freeplane.sh` with `doc/freeplaneFunctions.mm`, `FREEPLANE_JAVA_HOME=/usr/lib/jvm/java-11-openjdk`, `LANG=C.UTF-8`, `LC_ALL=C.UTF-8`, `-Duser.language=en`, `-Duser.country=US`, `-Duser.variant=`, `-Dlookandfeel=Metal`, the premain agent and an effective policy path.

Copy the complete extracted `freeplane.policy` unchanged and append a codeBase grant limited to the temporary agent JAR and exact loopback port. Add only `java.awt.AWTPermission "listenToAllAWTEvents"`, `java.awt.AWTPermission "accessEventQueue"`, `java.lang.RuntimePermission "accessDeclaredMembers"`, `java.lang.reflect.ReflectPermission "suppressAccessChecks"` and a `java.net.SocketPermission` target formed by concatenating `127.0.0.1:` with the decimal port returned by `bind(("127.0.0.1", 0))`, using actions `connect,resolve`. Keep the installed security manager. Verify Java 11, `en_US`, Metal and exactly one visible `mainFreeplaneFrame` before counting menu observations.

Compute expected frame origin independently from profile values, the single graphics configuration and pre-restore insets using the normalization rule implemented by `UITools.getValidFrameBounds`. Let `workX = bounds.x + insets.left`, `workY = bounds.y + insets.top`, `workWidth = bounds.width - insets.left - insets.right` and `workHeight = bounds.height - insets.top - insets.bottom`. For positive requested width and height, clamp each dimension with `min(requested, workDimension)`, then clamp x/y into `[workOrigin, workOrigin + workDimension - frameDimension]`. Never derive expected x/y from the maximized application's post-restore frame, component, popup or X11 origin. Obtain actual shell/client geometry through `xwininfo`, `_NET_FRAME_EXTENTS` through `xprop`, and convert each native field with the stated strict formula. The normal control must pass twice 200 ms apart. The startup-maximized profile must begin at `Frame.MAXIMIZED_BOTH` with native outer geometry within 4 logical pixels of the work area and both EWMH maximize atoms present. Remove both atoms via `wmctrl`. Within 10 seconds require `Frame.NORMAL`, both atoms absent and native geometry within 4 logical pixels of the independently computed target.

Use one absolute deadline per primary stage. Bound every primary operation by `min(stage_deadline, PRIMARY_DEADLINE)`, including input/tool checks, extraction, agent packaging, wrapper/inner startup, readiness, all profiles/trials, channel I/O, native probes, EDT commands, polling and teardown between profiles. Do not start another profile until its predecessor's Java/launcher/probe children are confirmed stopped. That between-profile work consumes primary time and cannot borrow the final cleanup reserve. The process helper uses the shared primary deadline and rejects results completing at or after the effective deadline.

```python
class StageDeadlineExpired(RuntimeError):
    pass


def run_bounded(argv, stage_deadline, primary_deadline):
    cutoff = min(stage_deadline, primary_deadline)
    remaining = cutoff - time.monotonic()
    if remaining <= 0:
        raise StageDeadlineExpired()
    completed = subprocess.run(argv, check=False, timeout=remaining)
    if time.monotonic() >= cutoff:
        raise StageDeadlineExpired()
    return completed
```

Pass the outer `PRIMARY_DEADLINE` or its exact forwarded inner value as `primary_deadline` on every call. Send raw subprocess stdout/stderr to the attempt's durable logs from process creation. Record each argv, start/end time and return code, and retain `TimeoutExpired` partial output and exceptions. Apply the same cutoff and completion check to socket/EDT responses and other non-subprocess waits. A stage or primary deadline expiration records primary code 16 and immediately enters cleanup. Raw failure evidence remains available when cleanup or a later rerun fails. Every process wait uses a remaining absolute allowance. Cleanup uses its own deadlines inside the 11-second reserve and cannot call a helper still capped by the expired primary deadline.

For each required profile and each lightweight/heavyweight trial, locate exactly one visible Format menu and one enabled direct-child Node core menu. Set both popup weight properties before showing. A lightweight popup's Window ancestor must be the invoker's owner. Each heavyweight popup must have a distinct popup Window separate from its invoker owner and the other popup's shell. Use real `xdotool` press/release and hover operations. Obtain the independent client origin from the normalized normal outer origin plus logical left/top extents measured from the normal-control process. Add the locally converted root-pane-to-client offset for root-pane origin. The Format pointer point is the center of its local rectangle relative to that root-pane origin. Convert it to X11 pixels with `Math.round(point * axisScale)` and open it with real `xdotool mousemove --sync`, button press and release. Verify actual popup class/owner mapping, native shell identity and native-derived popup origin including its local offset inside the owning Window. Capture `Menu.menuPopupOffsetX/Y` and `Menu.submenuPopupOffsetX/Y`. For left-to-right layout, expected Format origin is root-pane origin plus `(formatBounds.x + popupOffsetX, formatBounds.y + formatBounds.height + popupOffsetY)`. Expected Node core submenu origin is expected Format origin plus `(row.x + row.width + submenuOffsetX, row.y + submenuOffsetY)`. The popup and submenu must each fit in the known work area. Require Format and Node core visibility within 3 seconds each and selected-path observation within 2 seconds. Assert the exact selected identity prefix with `requireSelectedPath`. Close both popups on the EDT.

Within two seconds of moving the real pointer over Node core, require `MenuSelectionManager.getSelectedPath()` to begin with `[mainJMenuBar, formatMenu, formatPopup, nodeCoreMenu]` by object identity. Permit a suffix only when it is that same `nodeCoreMenu.getPopupMenu()` observed showing. `Copy format` cannot satisfy the path. Do not activate Node core child actions. Close both popups on the EDT.

Capture menu and popup screenshots without additional permissions. On the EDT, call `printAll` for the visible components into a `BufferedImage`, encode with `ImageIO` to a `ByteArrayOutputStream`, return PNG bytes through the agent protocol, and let the runner write them to evidence. Record that these captures are component-render images and preserve the geometry/object-identity observations separately.

The bridge compares already-loaded class provenance through `Instrumentation.getAllLoadedClasses()`, then uses the observed `FrameResynchronizer.class` protection domain and resource bytes to report the loaded class hash. It never asks a class loader to load that class by name. Record the packaged class hash and fail if packaged and loaded bytes differ.

Persist a schema-1 result with run ID, command vector, timestamps, named stages, final/primary/cleanup codes, selected optional profiles and per-profile/per-weight observations. Preserve the raw evidence set with the design identity, integration HEAD and diff identity, archive path/SHA-256, agent JAR/classes SHA-256, Java executable/version and extracted build revision. Include packaged and loaded `FrameResynchronizer` provenance/hash, build and focused-test commands, unfiltered logs, matching JUnit XML counts, owned process IDs, display/WM identity, screen/work area/insets, profile properties, independent target, scale and native extents, timestamped raw geometry and native maximize/fullscreen state, locale/LAF/frame identity, local menu/popup bounds, Metal offsets, external pointer operations, native popup owner/shell and actual offsets, selected component identities, screenshots and capture method, stage durations, raw failure attempts and cleanup results.

Begin a separate cleanup phase on primary completion or failure, and no later than `PRIMARY_DEADLINE`. Record `cleanup_started = time.monotonic()` and `cleanup_deadline = min(cleanup_started + CLEANUP_BUDGET_SECONDS, WHOLE_DEADLINE)`. Outer mode owns this phase clock and sends it to inner mode. A watchdog at the same absolute boundaries lets outer mode perform the remaining owned-process cleanup if inner mode crashes or stalls. Each sequential slot ends at `min(slot_started + allowance, cleanup_deadline)`, and unused time permits the next slot to begin early. No cleanup slot restarts the run clock or extends its deadline.

1. Inner mode requests normal Freeplane exit through the bounded EDT bridge command and waits for its owned Java child for at most 5 seconds total, including the command's 1-second maximum. Skip the request if no app was started, while retaining its owned-process checks.
2. If Java is still alive, terminate only the verified owned Java child and allow at most 2 seconds total for termination, escalation to kill if necessary, descendant/launcher/probe cleanup and bounded reaping. Signal escalation is part of this slot and creates no extra wait allowance. Track Java separately from its shell launcher.
3. Terminate and, if needed, kill/reap the verified owned Openbox child within 2 seconds total. Inner mode publishes its partial/final result and exits after app/Openbox cleanup. Any stuck inner orchestration process is also retired by its verified identity within this slot, after its registered children have been handled.
4. Outer mode allows at most 2 seconds total for `xvfb-run`'s exit trap to stop the recorded Xvfb child and remove its private authority data. Verify that exact Xvfb and wrapper are gone and reap the wrapper. If the trap stalls, terminate/escalate only those recorded owned identities within the same slot. Do not rely on an unbounded wrapper wait or on inner exit alone as proof of Xvfb cleanup.

The sequential allowances total `5 + 2 + 2 + 2 == 11` seconds. Primary work has at most 169 seconds from `RUN_STARTED`, so primary plus cleanup remains within 180 seconds. Check and record final process state and publish accumulated evidence within the cleanup deadline. Every cleanup wait and control-channel exchange uses its slot's remaining time. If a process survives a slot, preserve its verified identity and timeout evidence, attempt the remaining permitted escalation without a new wait allowance, and record cleanup code 18. Retain the original primary code independently. Final code is 18 if cleanup failed, otherwise the primary code. Never replace a primary failure with cleanup success or discard either failure's raw evidence. Never signal inherited session or PM processes.

Document and return these exact runner codes. `0` passes all required profiles/trials and cleanup. Before checking any other prerequisite, validate the requested archive. If it is missing, resolve its path and return `2` after printing exactly one stderr line of the form `archive-preflight: missing <resolved archive path>`. For the supplied missing path, the line must be exactly `archive-preflight: missing /tmp/missing-freeplane_bin-1.13.6.zip`. `2` means a required executable, Java version, exact archive, bridge class or display fixture is unavailable. `10` means extraction or bridge packaging failed. `11` means application startup, locale, Java or LAF verification failed. `12` means restore state or native outer geometry failed. `13` means a required or unique menu component failed. `14` means popup creation, actual weight/owner mapping or placement failed. `15` means selected component identities differ. `16` means a named deadline expired. `17` means agent channel or EDT request failed. `18` means owned-process cleanup exceeded its deadline. `19` means an unexpected runner error occurred. Print the failed stage and observed facts to stderr, and preserve a preceding primary failure separately from cleanup failure.

- [ ] **Step 4: Run final deterministic, Java 8, package and live acceptance gates**

After implementing the runner in Step 3, run this green missing-archive CLI regression. It requires `module.main` to return exactly 2, requires the archive-specific preflight marker in its captured stderr, and records a failure if any child-launch API is attempted. The command keeps its exact outer argv, `main` argv and result, blocked child-launch attempts, runner evidence paths, outer process stdout/stderr files, captured `module.main` stdout/stderr strings in `run.json` and Python process exit in a fresh directory under `freeplane/build/evidence/startup-maximized-menu-restore/`.

```sh
evidence_root="$PWD/freeplane/build/evidence/startup-maximized-menu-restore"
mkdir -p "$evidence_root"
evidence_dir="$(mktemp -d "$evidence_root/task-6-missing-archive.XXXXXX")"
printf '%s\0' python3 - "$evidence_dir" > "$evidence_dir/python-argv.nul"
if python3 - "$evidence_dir" > "$evidence_dir/stdout.log" 2> "$evidence_dir/stderr.log" <<'PY'
from contextlib import ExitStack, redirect_stderr, redirect_stdout
from io import StringIO
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys
from unittest.mock import patch

script = Path(".github/scripts/accept-startup-maximized-menu-restore.py")
missing_archive = Path("/tmp/missing-freeplane_bin-1.13.6.zip")
if missing_archive.exists():
    raise SystemExit(f"expected missing archive exists: {missing_archive}")
evidence_dir = Path(sys.argv[1])
runner_evidence_root = Path("freeplane/build/evidence/startup-maximized-menu-restore")

def child_evidence(root):
    if not root.is_dir():
        return set()
    return {str(path.resolve()) for path in root.iterdir() if path.is_dir()}

runner_evidence_before = child_evidence(runner_evidence_root)
child_launch_attempts = []

def reject_child_launch(api):
    def reject(*args, **kwargs):
        child_launch_attempts.append({"api": api, "args": repr(args)})
        raise RuntimeError(f"child launch blocked by regression guard: {api}")
    return reject

module_return = None
module_stdout = ""
module_stderr = ""
failure = None
try:
    with ExitStack() as guards:
        guards.enter_context(patch("subprocess.Popen",
                                   side_effect=reject_child_launch("subprocess.Popen")))
        for api in ("fork", "forkpty", "posix_spawn", "posix_spawnp", "system", "popen",
                    "spawnl", "spawnle", "spawnlp", "spawnlpe", "spawnv", "spawnve", "spawnvp",
                    "spawnvpe", "_exit", "execl", "execle", "execlp", "execv", "execve",
                    "execvp", "execvpe"):
            if hasattr(os, api):
                guards.enter_context(patch.object(os, api, side_effect=reject_child_launch(f"os.{api}")))
        spec = importlib.util.spec_from_file_location("startup_acceptance", script)
        if spec is None or spec.loader is None:
            raise RuntimeError(f"could not load runner module from {script}")
        module = importlib.util.module_from_spec(spec)
        sys.modules[spec.name] = module
        spec.loader.exec_module(module)
        captured_stdout = StringIO()
        captured_stderr = StringIO()
        try:
            with redirect_stdout(captured_stdout), redirect_stderr(captured_stderr):
                module_return = module.main(["--archive", "/tmp/missing-freeplane_bin-1.13.6.zip"])
        finally:
            module_stdout = captured_stdout.getvalue()
            module_stderr = captured_stderr.getvalue()
except BaseException as error:
    failure = f"{type(error).__name__}: {error}"

runner_evidence_after = child_evidence(runner_evidence_root)
record = {
    "python_argv": ["python3", "-", str(evidence_dir)],
    "main_argv": ["--archive", "/tmp/missing-freeplane_bin-1.13.6.zip"],
    "main_return": module_return,
    "module_stdout": module_stdout,
    "module_stderr": module_stderr,
    "failure": failure,
    "blocked_child_launch_attempts": child_launch_attempts,
    "runner_evidence_paths": sorted(runner_evidence_after - runner_evidence_before),
}
(evidence_dir / "run.json").write_text(json.dumps(record, indent=2) + "\n", encoding="utf-8")
if failure is not None:
    raise SystemExit(failure)
if module_return != 2:
    raise SystemExit(f"expected module.main to return exactly 2, got {module_return!r}")
expected_archive_marker = "archive-preflight: missing /tmp/missing-freeplane_bin-1.13.6.zip"
if expected_archive_marker not in module_stderr.splitlines():
    raise SystemExit(f"expected exact archive preflight marker in module stderr, got {module_stderr!r}")
if child_launch_attempts:
    raise SystemExit(f"runner attempted child creation: {child_launch_attempts!r}")
PY
then
    status=0
else
    status=$?
fi
printf '%s\n' "$status" > "$evidence_dir/exit-status.txt"
test "$status" -eq 0
```

Run these complete Java 21 diagnostic commands from the currently executing Task 6 worktree, first each class independently and then the combined selection. During candidate validation, the currently executing worktree is the staged candidate worktree. Resolve the working directory for each invocation to that worktree's absolute root and record that resolved cwd with the invocation's evidence. Resolve all source files, the `.github/scripts/run-x11-gradle.py` wrapper, JUnit XML, package, class files and evidence paths from that same current worktree. Keep the same absolute Gradle path `/home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle`. `--rerun-tasks` requires fresh execution for each selection.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest

JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH python3 .github/scripts/run-x11-gradle.py -- /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:test --info --rerun-tasks \
  --tests org.freeplane.core.ui.components.FrameResynchronizerTest \
  --tests org.freeplane.core.ui.components.FrameResynchronizerPopupFactoryTest \
  --tests org.freeplane.main.application.FrameMenuBarInstallerTest
```

For the four Gradle invocations, use one unique worktree-local evidence directory under that current worktree, with a distinct child directory for each selection. In each child, retain its `resolved_cwd` as the absolute path of the currently executing worktree, exact argv, selected Java 21 version, exit status and separate unfiltered stdout/stderr logs. Before starting the next Gradle command, copy that invocation's `freeplane/build/test-results/test/TEST-*.xml` files into its child directory. Inspect the unfiltered output for exception names and stack frames and report XML test/failure/error/skip counts separately for all four selections. Retain every failed attempt as well as a later passing rerun. A display skip is unexecuted coverage. Include the green missing-archive command's `run.json`, exact argv, exit status and stdout/stderr alongside the Gradle evidence in the acceptance evidence. Do not add a dependency edge or resource lease for this worktree-locality requirement.

Build and package with Java 21. The command excludes the standard and named custom test tasks while `binZip` builds all subprojects.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH /home/henry/.local/share/gradle/gradle-9.1.0/bin/gradle :freeplane:compileTestJava binZip -x test -x docletTest -x javascriptTest -x browserTest
```

If and only if that run fails at `:freeplane:check_translation` with the recorded Italian translation-format defect, retain the log and repeat with the single additional argument `-x :freeplane:check_translation`. Do not exclude any other task.

Verify both changed class files target major version 52 with these commands.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-21-openjdk/bin/javap -verbose freeplane/build/classes/java/test/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent.class | rg 'major version: 52'
JAVA_HOME=/usr/lib/jvm/java-21-openjdk /usr/lib/jvm/java-21-openjdk/bin/javap -verbose freeplane/build/classes/java/main/org/freeplane/core/ui/components/FrameResynchronizer.class | rg 'major version: 52'
```

Run the independent acceptance against the exact archive.

```sh
JAVA11_HOME=/usr/lib/jvm/java-11-openjdk python3 .github/scripts/accept-startup-maximized-menu-restore.py --archive "$PWD/DIST/freeplane_bin-1.13.6.zip"
```

Run `--include-edge-normalization` only as a separate explicit optional acceptance. Preserve required-profile results even if the optional pair fails.

Expected result is zero focused test failures/errors, zero unexplained skips, Java bytecode major version 52, exact `DIST/freeplane_bin-1.13.6.zip`, and acceptance exit 0 for the required normal and startup-maximized profiles and both popup weights. Every failure retains the exact stage, raw evidence and cleanup result. A passing result claims the managed Java 11/Metal Xvfb/Openbox X11 workflow only.

- [ ] **Step 5: Commit the task**

```sh
git add .github/scripts/accept-startup-maximized-menu-restore.py freeplane/src/test/java/org/freeplane/core/ui/components/StartupMaximizedMenuAcceptanceAgent.java && git commit -m "Verify startup restore menus under managed X11 fix-startup-maximized-menu-restore"
```
