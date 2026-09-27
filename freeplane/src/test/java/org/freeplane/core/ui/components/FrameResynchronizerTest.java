package org.freeplane.core.ui.components;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.IllegalComponentStateException;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowStateListener;
import java.awt.event.WindowListener;
import java.awt.geom.AffineTransform;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRootPane;

import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.stubbing.Answer;

import com.sun.jna.Memory;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;

public class FrameResynchronizerTest {
    private static final Rectangle PRIMARY_SCREEN = new Rectangle(0, 0, 2560, 1440);
    private static final Rectangle LEFT_SCREEN = new Rectangle(0, 0, 1920, 1080);
    private static final Rectangle RIGHT_SCREEN = new Rectangle(5120, 0, 1920, 1080);
    private static final Rectangle FULL_SCREEN = new Rectangle(0, 0, 1920, 1080);
    private static final Rectangle TOP_PANEL_WORK_AREA = new Rectangle(0, 32, 1920, 1048);

    @Test
    public void findTargetScreenBounds_withNativeGeometry_matchesContainingScreen() {
        // Native geometry reports window on LEFT_SCREEN (0, 0, 1920x1080)
        // even if stale normalBounds was on RIGHT_SCREEN (5120, 0, 1920x1080)
        final Rectangle nativeBounds = new Rectangle(0, 32, 1920, 1048);

        assertThat(FrameResynchronizer.findTargetScreenBounds(nativeBounds,
            new Rectangle[] { LEFT_SCREEN, PRIMARY_SCREEN, RIGHT_SCREEN })).isEqualTo(LEFT_SCREEN);
    }

    @Test
    public void needsNormalWindowResynchronization_withMismatchedPositions_returnsTrue() {
        // KWin placed the normal window on LEFT_SCREEN while AWT still believes it is on RIGHT_SCREEN.
        final Rectangle frameBounds = new Rectangle(2240, 180, 1920, 1080);
        final Rectangle nativeBounds = new Rectangle(5120, 0, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, nativeBounds)).isTrue();
    }

    @Test
    public void needsNormalWindowResynchronization_withMatchingBounds_returnsFalse() {
        final Rectangle frameBounds = new Rectangle(5120, 0, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(frameBounds))).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_withSizeMismatch_returnsFalse() {
        // A size difference means the window manager is still placing the window.
        // Acting on transient geometry must be avoided.
        final Rectangle frameBounds = new Rectangle(5120, 0, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(5120, 0, 1912, 1040))).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_whenMaximized_returnsFalse() {
        final Rectangle frameBounds = new Rectangle(2240, 180, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.MAXIMIZED_BOTH, frameBounds, new Rectangle(5120, 0, 1920, 1080))).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_whenIconified_returnsFalse() {
        final Rectangle frameBounds = new Rectangle(2240, 180, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL | Frame.ICONIFIED, frameBounds, new Rectangle(5120, 0, 1920, 1080))).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_withNonX11Toolkit_returnsFalse() {
        final Rectangle frameBounds = new Rectangle(2240, 180, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            false, Frame.NORMAL, frameBounds, new Rectangle(5120, 0, 1920, 1080))).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_withMissingBounds_returnsFalse() {
        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, null, new Rectangle(5120, 0, 1920, 1080))).isFalse();
        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, new Rectangle(2240, 180, 1920, 1080), null)).isFalse();
    }

    @Test
    public void needsNormalWindowResynchronization_withSmallCoordinateDifference_returnsFalse() {
        final Rectangle frameBounds = new Rectangle(5119, 1, 1920, 1080);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(5120, 0, 1920, 1080))).isFalse();
    }

    @Test
    public void findTargetScreenBounds_returnsScreenWithLargestFrameIntersection() {
        final Rectangle normalBounds = new Rectangle(5270, 84, 1608, 940);

        assertThat(FrameResynchronizer.findTargetScreenBounds(normalBounds,
            new Rectangle[] { LEFT_SCREEN, PRIMARY_SCREEN, RIGHT_SCREEN })).isEqualTo(RIGHT_SCREEN);
    }

    @Test
    public void findTargetScreenBounds_prefersScreenContainingMostOfCrossingFrame() {
        final Rectangle normalBounds = new Rectangle(1800, 100, 1600, 900);

        assertThat(FrameResynchronizer.findTargetScreenBounds(normalBounds,
            new Rectangle[] { LEFT_SCREEN, PRIMARY_SCREEN, RIGHT_SCREEN })).isEqualTo(PRIMARY_SCREEN);
    }

    @Test
    public void findTargetScreenBounds_withMissingOrDisjointBounds_returnsNull() {
        assertThat(FrameResynchronizer.findTargetScreenBounds(null,
            new Rectangle[] { LEFT_SCREEN })).isNull();
        assertThat(FrameResynchronizer.findTargetScreenBounds(new Rectangle(3000, 100, 100, 100),
            new Rectangle[] { LEFT_SCREEN, PRIMARY_SCREEN, RIGHT_SCREEN })).isNull();
    }

    @Test
    public void findTargetScreenBounds_ignoresMissingScreenBounds() {
        final Rectangle normalBounds = new Rectangle(5270, 84, 1608, 940);

        assertThat(FrameResynchronizer.findTargetScreenBounds(normalBounds,
            new Rectangle[] { null, RIGHT_SCREEN })).isEqualTo(RIGHT_SCREEN);
    }

    @Test
    public void needsFrameResynchronization_withStaleNormalX11FrameLocation_returnsTrue() {
        final Rectangle restoredBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsFrameResynchronization(
            true, Frame.NORMAL, new Rectangle(1920, 0, 1912, 1008), restoredBounds)).isTrue();
    }

    @Test
    public void needsFrameResynchronization_withCurrentNormalFrameLocation_returnsFalse() {
        final Rectangle restoredBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsFrameResynchronization(
            true, Frame.NORMAL, restoredBounds, restoredBounds)).isFalse();
    }

    @Test
    public void needsFrameResynchronization_withNonX11Toolkit_returnsFalse() {
        final Rectangle restoredBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsFrameResynchronization(
            false, Frame.NORMAL, new Rectangle(1920, 0, 1912, 1008), restoredBounds)).isFalse();
    }

    @Test
    public void needsFrameResynchronization_whenIconified_returnsFalse() {
        final Rectangle restoredBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsFrameResynchronization(
            true, Frame.NORMAL | Frame.ICONIFIED, new Rectangle(1920, 0, 1912, 1008), restoredBounds)).isFalse();
    }

    @Test
    public void needsFrameResynchronization_withMissingBounds_returnsFalse() {
        final Rectangle restoredBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsFrameResynchronization(
            true, Frame.NORMAL, null, restoredBounds)).isFalse();
        assertThat(FrameResynchronizer.needsFrameResynchronization(
            true, Frame.NORMAL, new Rectangle(1920, 0, 1912, 1008), null)).isFalse();
    }

    @Test
    public void needsNormalFrameResynchronization_whenLeavingMaximizedWithStaleLocation_returnsTrue() {
        final Rectangle normalBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsNormalFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, Frame.NORMAL, new Rectangle(1920, 0, 1912, 1008), normalBounds)).isTrue();
    }

    @Test
    public void needsNormalFrameResynchronization_whenStillMaximized_returnsFalse() {
        final Rectangle normalBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsNormalFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, Frame.MAXIMIZED_BOTH,
            new Rectangle(1920, 0, 1912, 1008), normalBounds)).isFalse();
    }

    @Test
    public void needsNormalFrameResynchronization_whenNotLeavingMaximized_returnsFalse() {
        final Rectangle normalBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsNormalFrameResynchronization(
            true, Frame.NORMAL, Frame.NORMAL, new Rectangle(1920, 0, 1912, 1008), normalBounds)).isFalse();
    }

    @Test
    public void needsNormalFrameResynchronization_whenIconified_returnsFalse() {
        final Rectangle normalBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsNormalFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, Frame.ICONIFIED,
            new Rectangle(1920, 0, 1912, 1008), normalBounds)).isFalse();
    }

    @Test
    public void needsNormalFrameResynchronization_withNonX11Toolkit_returnsFalse() {
        final Rectangle normalBounds = new Rectangle(2616, 363, 1912, 1008);

        assertThat(FrameResynchronizer.needsNormalFrameResynchronization(
            false, Frame.MAXIMIZED_BOTH, Frame.NORMAL,
            new Rectangle(1920, 0, 1912, 1008), normalBounds)).isFalse();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withStaleX11FrameLocation_returnsTrue() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, new Rectangle(150, 100, 2560, 1440), PRIMARY_SCREEN)).isTrue();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withNonX11Toolkit_returnsFalse() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            false, Frame.MAXIMIZED_BOTH, new Rectangle(150, 100, 2560, 1440), PRIMARY_SCREEN)).isFalse();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withoutBothMaximizeStateBits_returnsFalse() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_HORIZ, new Rectangle(150, 100, 2560, 1440), PRIMARY_SCREEN)).isFalse();
    }

    @Test
    public void needsMaximizedFrameResynchronization_whenIconified_returnsFalse() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, new Rectangle(150, 100, 2560, 1440), PRIMARY_SCREEN)).isFalse();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withCurrentSecondaryScreenOrigin_returnsFalse() {
        final Rectangle secondaryScreen = new Rectangle(2560, 0, 1920, 1080);

        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, new Rectangle(2560, 0, 1920, 1080), secondaryScreen)).isFalse();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withStaleSecondaryScreenLocation_returnsTrue() {
        final Rectangle secondaryScreen = new Rectangle(2560, 0, 1920, 1080);

        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, new Rectangle(150, 100, 1920, 1080), secondaryScreen)).isTrue();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withMissingBounds_returnsFalse() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, null, PRIMARY_SCREEN)).isFalse();
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, PRIMARY_SCREEN, null)).isFalse();
    }

    @Test
    public void getWorkAreaBounds_withTopInset_returnsUsableArea() {
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(32, 0, 0, 0)))
            .isEqualTo(TOP_PANEL_WORK_AREA);
    }

    @Test
    public void getWorkAreaBounds_withZeroInsets_preservesFullScreen() {
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(0, 0, 0, 0)))
            .isEqualTo(FULL_SCREEN);
    }

    @Test
    public void getWorkAreaBounds_withMissingBoundsOrInsets_returnsNull() {
        assertThat(FrameResynchronizer.getWorkAreaBounds(null, new Insets(0, 0, 0, 0))).isNull();
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, null)).isNull();
    }

    @Test
    public void getWorkAreaBounds_withNonPositiveDerivedDimensions_returnsNull() {
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(0, 1920, 0, 0))).isNull();
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(1080, 0, 0, 0))).isNull();
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(0, 1921, 0, 0))).isNull();
        assertThat(FrameResynchronizer.getWorkAreaBounds(FULL_SCREEN, new Insets(1081, 0, 0, 0))).isNull();
    }

    @Test
    public void findTargetMaximizedBounds_withNativeGeometry_selectsInsetWorkArea() {
        assertThat(FrameResynchronizer.findTargetMaximizedBounds(
            new Rectangle(TOP_PANEL_WORK_AREA), null,
            new Rectangle[] { TOP_PANEL_WORK_AREA }, null))
            .isEqualTo(TOP_PANEL_WORK_AREA);
    }

    @Test
    public void findTargetMaximizedBounds_withDisjointNativeGeometry_usesNormalBoundsThenFallback() {
        final Rectangle fallback = new Rectangle(1920, 0, 1920, 1080);
        assertThat(FrameResynchronizer.findTargetMaximizedBounds(
            new Rectangle(4000, 0, 100, 100), new Rectangle(TOP_PANEL_WORK_AREA),
            new Rectangle[] { TOP_PANEL_WORK_AREA }, fallback))
            .isEqualTo(TOP_PANEL_WORK_AREA);
        assertThat(FrameResynchronizer.findTargetMaximizedBounds(
            new Rectangle(4000, 0, 100, 100), null,
            new Rectangle[] { TOP_PANEL_WORK_AREA }, fallback))
            .isEqualTo(fallback);
    }

    @Test
    public void findTargetMaximizedBounds_withoutAnyWorkArea_returnsNull() {
        assertThat(FrameResynchronizer.findTargetMaximizedBounds(
            null, null, new Rectangle[] { null }, null)).isNull();
    }

    @Test
    public void maximizedGuard_allowsExactlyTenRequestsForOneTarget() {
        final FrameResynchronizer.MaximizedResynchronizationGuard guard =
            new FrameResynchronizer.MaximizedResynchronizationGuard();
        final Rectangle current = new Rectangle(20, 32, 1920, 1048);
        final Rectangle target = new Rectangle(TOP_PANEL_WORK_AREA);

        for (int i = 0; i < 10; i++) {
            assertThat(guard.shouldRequest(current, target)).isTrue();
        }

        assertThat(guard.shouldRequest(current, target)).isFalse();
        assertThat(guard.isExhausted()).isTrue();
    }

    @Test
    public void maximizedGuard_targetChangeResetsTheTenRequestBudget() {
        final FrameResynchronizer.MaximizedResynchronizationGuard guard =
            new FrameResynchronizer.MaximizedResynchronizationGuard();
        final Rectangle current = new Rectangle(20, 32, 1920, 1048);
        final Rectangle firstTarget = new Rectangle(TOP_PANEL_WORK_AREA);
        final Rectangle secondTarget = new Rectangle(1920, 0, 1920, 1080);
        for (int i = 0; i < 10; i++) {
            guard.shouldRequest(current, firstTarget);
        }

        assertThat(guard.shouldRequest(current, secondTarget)).isTrue();
    }

    @Test
    public void maximizedGuard_reachingTargetResetsSameTargetBudget() {
        final FrameResynchronizer.MaximizedResynchronizationGuard guard =
            new FrameResynchronizer.MaximizedResynchronizationGuard();
        final Rectangle target = new Rectangle(TOP_PANEL_WORK_AREA);
        final Rectangle stale = new Rectangle(20, 32, 1920, 1048);
        for (int i = 0; i < 10; i++) {
            guard.shouldRequest(stale, target);
        }

        assertThat(guard.shouldRequest(target, target)).isFalse();
        assertThat(guard.shouldRequest(stale, target)).isTrue();
    }

    @Test
    public void shouldScheduleDeferredResynchronization_stopsOnlyStableMaximizedRetries() {
        assertThat(FrameResynchronizer.shouldScheduleDeferredResynchronization(true, true)).isFalse();
        assertThat(FrameResynchronizer.shouldScheduleDeferredResynchronization(true, false)).isTrue();
        assertThat(FrameResynchronizer.shouldScheduleDeferredResynchronization(false, true)).isTrue();
    }

    @Test
    public void needsMaximizedFrameResynchronization_withSizeOnlyDifference_returnsTrue() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH,
            new Rectangle(0, 32, 1920, 1047), new Rectangle(0, 32, 1920, 1048))).isTrue();
    }

    @Test
    public void maximizedComponentEvent_correctsSizeOnlyMismatchThroughActivePath() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 32, 1920, 1048);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(0, 32, 1920, 1047);
            h.legacyNativeBounds = new Rectangle(h.frameBounds);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };

            h.listener.componentResized(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_RESIZED));

            assertThat(h.legacyBoundsRequests).containsExactly(workArea);
            assertThat(h.validationCalls).isEqualTo(1);
        });
    }

    @Test
    public void maximizedWindowOpened_whenNativeAndAwtGeometryAreStable_doesNotScheduleTimer() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 32, 1920, 1048);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(-4, -2, 1928, 1086);
            h.legacyNativeBounds = new Rectangle(workArea);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };
            h.nativeClientX = 1;
            h.nativeClientY = 34;
            h.nativeClientWidth = 1918;
            h.nativeClientHeight = 1041;
            h.staleAwtRoot = new Point(1, 34);

            h.deliverWindowOpened();

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.pendingLegacyCallbacks()).isZero();
        });
    }

    @Test
    public void maximizedComponentEvent_whenNativeBoundsMatchButAwtRootIsStale_requestsOneRefreshUntilConvergence()
            throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 0, 1920, 1080);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.legacyNativeBounds = new Rectangle(workArea);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };
            h.nativeClientX = 1;
            h.nativeClientY = 34;
            h.nativeClientWidth = 1918;
            h.nativeClientHeight = 1041;
            h.nativeExtents = new long[] { 1, 1, 34, 5 };
            h.frameBounds = new Rectangle(-4, -34, 1928, 1120);
            h.staleAwtRoot = new Point(228, 174);

            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).containsExactly(workArea);
            assertThat(h.validationCalls).isEqualTo(1);

            h.staleAwtRoot = new Point(1, 34);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).containsExactly(workArea);

            h.staleAwtRoot = new Point(228, 174);
            h.frameBounds = new Rectangle(-4, -34, 1928, 1120);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).containsExactly(workArea, workArea);
            assertThat(h.validationCalls).isEqualTo(2);
        });
    }

    @Test
    public void normalConvergenceRearmsNextMaximizedOriginRefresh() throws Exception {
        assertNormalStateOriginRefresh(true);
    }

    @Test
    public void normalOriginMismatchKeepsMaximizedRefreshSuppressed() throws Exception {
        assertNormalStateOriginRefresh(false);
    }

    private static void assertNormalStateOriginRefresh(boolean converged) throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 0, 1920, 1080);
            final Rectangle decoratedMaximizedBounds = new Rectangle(-4, -34, 1928, 1120);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.legacyNativeBounds = new Rectangle(workArea);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };
            h.frameBounds = new Rectangle(decoratedMaximizedBounds);
            h.staleAwtRoot = new Point(428, 314);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).containsExactly(workArea);

            h.actualState = Frame.NORMAL;
            h.frameBounds = new Rectangle(227, 180, 1904, 1017);
            h.legacyNativeBounds = new Rectangle(h.frameBounds);
            h.staleAwtRoot = converged ? new Point(228, 214) : new Point(428, 314);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).containsExactly(workArea);

            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(decoratedMaximizedBounds);
            h.legacyNativeBounds = new Rectangle(workArea);
            h.staleAwtRoot = new Point(428, 314);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            if (converged) {
                assertThat(h.legacyBoundsRequests).containsExactly(workArea, workArea);
                assertThat(h.validationCalls).isEqualTo(2);
            }
            else {
                assertThat(h.legacyBoundsRequests).containsExactly(workArea);
                assertThat(h.validationCalls).isEqualTo(1);
            }
        });
    }

    @Test
    public void maximizedOriginRefreshSurvivesMissingFrameExtents() throws Exception {
        onEdt(() -> {
            NativeGeometryFixture f = NativeGeometryFixture.create(
                    PropertyFixture.withoutPointer(0, 0, 0, 0, 0));
            assertMaximizedOriginRefresh(f, new Rectangle(228, 214, 1902, 978), new Point(228, 214));
        });
    }

    @Test
    public void maximizedOriginRefreshSurvivesRejectedFrameExtents() throws Exception {
        onEdt(() -> {
            for (PropertyFixture property : Arrays.asList(
                    PropertyFixture.values(0, 7, 32, 4, 0, 1, 1, 34, 5),
                    PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32, 5, 0, 1, 1, 34, 5, 99),
                    PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32, 4, 1, 1, 1, 34, 5))) {
                NativeGeometryFixture f = NativeGeometryFixture.create(property);
                assertMaximizedOriginRefresh(f, new Rectangle(227, 180, 1904, 1017), new Point(228, 214));
            }
        });
    }

    @Test
    public void maximizedOriginRefreshScalesTranslatedClientCoordinates() throws Exception {
        onEdt(() -> {
            NativeGeometryFixture f = NativeGeometryFixture.create(
                    PropertyFixture.values(0, 7, 32, 4, 0, 1, 1, 34, 5));
            f.clientX = 229;
            f.clientY = -229;
            when(f.access.transform(f.component)).thenReturn(AffineTransform.getScaleInstance(2, 2));
            assertMaximizedOriginRefresh(f, new Rectangle(114, -131, 952, 509), new Point(115, -114));
        });
    }

    private static void assertMaximizedOriginRefresh(NativeGeometryFixture f, Rectangle workArea,
            Point nativeOrigin) {
        FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                f.component, f.x11, f.access);
        assertThat(sample.legacyOuter).isEqualTo(workArea);
        assertThat(sample.legacyClientOrigin()).isEqualTo(nativeOrigin);
        assertThat(sample.extentsValid).isFalse();
        assertThat(sample.strictOuter).isNull();
        assertThat(sample.logicalClient).isNull();

        PrincipalHarness h = PrincipalHarness.create();
        h.actualState = Frame.MAXIMIZED_BOTH;
        h.screenBounds = new Rectangle[] { new Rectangle(workArea) };
        h.legacyNativeBounds = new Rectangle(workArea);
        h.frameBounds = new Rectangle(0, 0, 800, 600);
        h.staleAwtRoot = new Point(nativeOrigin.x + 200, nativeOrigin.y + 100);
        h.queueNative(sample);
        h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
        assertThat(h.legacyBoundsRequests).containsExactly(workArea);

        h.queueNative(sample);
        h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
        assertThat(h.validationCalls).isEqualTo(1);

        h.staleAwtRoot = new Point(nativeOrigin);
        h.queueNative(sample);
        h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
        h.frameBounds = new Rectangle(0, 0, 800, 600);
        h.staleAwtRoot = new Point(nativeOrigin.x + 200, nativeOrigin.y + 100);
        h.queueNative(sample);
        h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
        assertThat(h.legacyBoundsRequests).containsExactly(workArea, workArea);
        assertThat(h.validationCalls).isEqualTo(2);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
    }

    @Test
    public void maximizedOriginRefreshRejectsUnavailableNativeCoordinates() throws Exception {
        onEdt(() -> {
            NativeGeometryFixture f = NativeGeometryFixture.create(
                    PropertyFixture.withoutPointer(0, 0, 0, 0, 0));
            f.translateResult = false;
            FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                    f.component, f.x11, f.access);
            assertThat(sample.unavailableReason).isEqualTo("TRANSLATION_FAILED");

            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 0, 1920, 1080);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };
            h.legacyNativeBounds = new Rectangle(workArea);
            h.queueNative(sample);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.validationCalls).isZero();
        });
    }

    @Test
    public void maximizedComponentEvent_usesLastTrustedNativeNormalBoundsDuringSizeTransition()
            throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle leftScreen = new Rectangle(0, 0, 1920, 1080);
            final Rectangle rightScreen = new Rectangle(1920, 0, 1920, 1080);
            final Rectangle trustedNormalBounds = new Rectangle(100, 100, 1608, 940);
            h.actualState = Frame.NORMAL;
            h.screenBounds = new Rectangle[] { leftScreen, rightScreen };
            h.frameBounds = new Rectangle(trustedNormalBounds);
            h.legacyNativeBounds = new Rectangle(trustedNormalBounds);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).isEmpty();

            h.frameBounds = new Rectangle(2120, 100, 1608, 940);
            h.legacyNativeBounds = new Rectangle(2120, 100, 1600, 932);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            assertThat(h.legacyBoundsRequests).isEmpty();

            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(-4, -34, 1928, 1120);
            h.legacyNativeBounds = new Rectangle(5000, 0, 100, 100);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            assertThat(h.legacyBoundsRequests).containsExactly(leftScreen);
        });
    }

    @Test
    public void maximizedComponentEvent_whenNativeMatchesWorkArea_ignoresDecoratedAwtBounds() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 32, 1920, 1048);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(-4, -2, 1928, 1086);
            h.legacyNativeBounds = new Rectangle(workArea);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };

            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.pendingLegacyCallbacks()).isZero();
        });
    }

    @Test
    public void maximizedComponentEvents_withSameNativeTargetStopAfterTenCorrections() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 32, 1920, 1048);
            final Rectangle decoratedAwtBounds = new Rectangle(-4, -2, 1928, 1086);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.legacyNativeBounds = new Rectangle(20, 32, 1920, 1048);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };

            for (int i = 0; i < 12; i++) {
                h.frameBounds = new Rectangle(decoratedAwtBounds);
                h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            }

            assertThat(h.legacyBoundsRequests).hasSize(10);
        });
    }

    @Test
    public void maximizedComponentEvents_afterLeavingAndReenteringSameTargetResetCorrectionBudget() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            final Rectangle workArea = new Rectangle(0, 32, 1920, 1048);
            final Rectangle staleNativeBounds = new Rectangle(20, 32, 1920, 1048);
            final Rectangle decoratedAwtBounds = new Rectangle(-4, -2, 1928, 1086);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.legacyNativeBounds = new Rectangle(staleNativeBounds);
            h.screenBounds = new Rectangle[] { new Rectangle(workArea) };

            for (int i = 0; i < 10; i++) {
                h.frameBounds = new Rectangle(decoratedAwtBounds);
                h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            }
            assertThat(h.legacyBoundsRequests).hasSize(10);

            h.actualState = Frame.NORMAL;
            h.frameBounds = new Rectangle(decoratedAwtBounds);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.frameBounds = new Rectangle(decoratedAwtBounds);
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            assertThat(h.legacyBoundsRequests).hasSize(11);
        });
    }

    // PRINCIPAL_CONTROL_BEGIN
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
                softly.assertThat(h.nativeOuter).as("exact final native geometry").isEqualTo(original);
                softly.assertThat(h.awtRoot).as("root convergence after effective refresh")
                    .isEqualTo(new java.awt.Point(228, 214));
            });
            assertThat(h.nativeReads).isEqualTo(10);
            assertThat(h.awtSnapshots).isEqualTo(5);
            assertThat(h.preflightCalls).isEqualTo(1);
            assertThat(h.resizeContextReads).isEqualTo(2);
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

    @Test
    public void equalOuterBoundsMatchingRootRequiresNoRequests() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(228, 214);
            h.awtRoot = new Point(228, 214);
            h.restore();
            h.advanceMillis(200);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.validationCalls).isZero();
            assertThat(h.nativeOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(h.staleAwtRoot).isEqualTo(new Point(228, 214));
        });
    }

    static final class PrincipalHarness implements FrameResynchronizer.GeometryAccess,
            FrameResynchronizer.DeferredActions, FrameResynchronizer.TimeSource {
        final JFrame frame;
        final JRootPane rootPane;
        final List<WindowListener> windowListeners = new ArrayList<>();
        final List<WindowStateListener> stateListeners = new ArrayList<>();
        final List<ComponentListener> componentListeners = new ArrayList<>();
        final List<Rectangle> boundsRequests = new ArrayList<>();
        final List<Rectangle> legacyBoundsRequests = new ArrayList<>();
        final List<Dimension> peerSizes = new ArrayList<>();
        final List<Dimension> nativePeerSizes = new ArrayList<>();
        final List<String> peerOperationOrder = new ArrayList<>();
        final List<Handle> legacyCallbacks = new ArrayList<>();
        final List<Handle> originCallbacks = new ArrayList<>();
        final List<Runnable> barriers = new ArrayList<>();
        final List<String> observationOrder = new ArrayList<>();
        final List<String> notificationDiagnostics = new ArrayList<>();
        final Deque<FrameResynchronizer.NativeSample> nativeQueue = new ArrayDeque<>();
        final Deque<FrameResynchronizer.AwtSnapshot> awtQueue = new ArrayDeque<>();

        FrameResynchronizer listener;
        FrameResynchronizer.PeerResizePreflight preflightResult;
        FrameResynchronizer.PeerSizeTarget preparedTarget;
        Rectangle frameBounds = new Rectangle(227, 180, 1904, 1017);
        Rectangle nativeOuter = new Rectangle(frameBounds);
        Point awtRoot = new Point(229, 214);
        Rectangle legacyNativeBounds = new Rectangle(frameBounds);
        Point staleAwtRoot = new Point(229, 214);
        Rectangle[] screenBounds = { new Rectangle(0, 0, 2560, 1440) };
        AffineTransform transform = new AffineTransform();
        int actualState = Frame.NORMAL;
        boolean actualVisible = true;
        boolean actualDisplayable = true;
        boolean x11Toolkit = true;
        int nativeClientX = 228;
        int nativeClientY = 214;
        int nativeClientWidth = 1902;
        int nativeClientHeight = 978;
        long nativeShell = 100;
        long nativeRoot = 1;
        long[] nativeExtents = { 1, 1, 34, 5 };
        int geometryReads;
        int lifecycleStatusReads;
        int nativeReads;
        int awtSnapshots;
        int legacyNativeReads;
        int preflightCalls;
        int resizeContextReads;
        int validationCalls;
        int peerResizeCalls;
        boolean peerResizeEffective = true;
        Runnable afterBoundsRequest;
        Runnable afterPreflight;
        Runnable beforePeerResize;
        Runnable onValidation;
        int throwNativeSampleAt;
        boolean throwAwtSnapshot;
        long now;

        private PrincipalHarness() {
            frame = mock(JFrame.class);
            rootPane = new JRootPane();
            doAnswer(invocation -> {
                windowListeners.add(invocation.getArgument(0));
                return null;
            }).when(frame).addWindowListener(any(WindowListener.class));
            doAnswer(invocation -> {
                stateListeners.add(invocation.getArgument(0));
                return null;
            }).when(frame).addWindowStateListener(any(WindowStateListener.class));
            doAnswer(invocation -> {
                componentListeners.add(invocation.getArgument(0));
                return null;
            }).when(frame).addComponentListener(any(ComponentListener.class));
            when(frame.getRootPane()).thenReturn(rootPane);
        }

        private PrincipalHarness(JFrame realFrame) {
            frame = realFrame;
            rootPane = realFrame.getRootPane();
        }

        static PrincipalHarness create(JFrame realFrame) {
            PrincipalHarness harness = new PrincipalHarness(realFrame);
            harness.installOnRealFrame();
            return harness;
        }

        void installOnRealFrame() {
            listener = FrameResynchronizer.install(frame, this, this, this);
            windowListeners.add(listener);
            stateListeners.add(listener);
            componentListeners.add(listener);
        }

        static PrincipalHarness create() {
            PrincipalHarness harness = new PrincipalHarness();
            harness.listener = FrameResynchronizer.install(harness.frame, harness, harness, harness);
            return harness;
        }

        void restore() {
            deliverWindowState(Frame.MAXIMIZED_BOTH, Frame.NORMAL);
        }

        void deliverWindowState(final int oldState, final int newState) {
            deliverWindowState(oldState, newState, newState);
        }

        void deliverWindowState(final int oldState, final int newState, final int actualStateAfterEvent) {
            actualState = actualStateAfterEvent;
            final WindowEvent event = new WindowEvent(frame, WindowEvent.WINDOW_STATE_CHANGED,
                    null, oldState, newState);
            for (WindowStateListener listener : new ArrayList<>(stateListeners)) {
                listener.windowStateChanged(event);
            }
        }

        void deliverNotification(final int oldState, final int newState, final int actualStateAfterEvent,
                final boolean expectedAcceptedEdge) {
            final int legacyReadsBefore = legacyNativeReads;
            final int legacyRequestsBefore = legacyBoundsRequests.size();
            notificationDiagnostics.add("expected accepted edge=" + expectedAcceptedEdge
                    + ", accepted new state matches actual=" + (newState == actualStateAfterEvent));
            deliverWindowState(oldState, newState, actualStateAfterEvent);
            notificationDiagnostics.add("state-triggered legacy work reads="
                    + (legacyNativeReads - legacyReadsBefore) + ", bounds requests="
                    + (legacyBoundsRequests.size() - legacyRequestsBefore));
        }

        void deliverWindowOpened() {
            final WindowEvent event = new WindowEvent(frame, WindowEvent.WINDOW_OPENED);
            for (WindowListener listener : new ArrayList<>(windowListeners)) {
                listener.windowOpened(event);
            }
        }

        void deliverWindowClosed() {
            final WindowEvent event = new WindowEvent(frame, WindowEvent.WINDOW_CLOSED);
            for (WindowListener listener : new ArrayList<>(windowListeners)) {
                listener.windowClosed(event);
            }
        }

        void deliverComponentShown() {
            final ComponentEvent event = new ComponentEvent(frame, ComponentEvent.COMPONENT_SHOWN);
            for (ComponentListener listener : new ArrayList<>(componentListeners)) {
                listener.componentShown(event);
            }
        }

        void deliverComponentHidden() {
            final ComponentEvent event = new ComponentEvent(frame, ComponentEvent.COMPONENT_HIDDEN);
            for (ComponentListener listener : new ArrayList<>(componentListeners)) {
                listener.componentHidden(event);
            }
        }

        Runnable pendingBarrier(final int index) {
            return barriers.size() > index ? barriers.get(index) : null;
        }

        void runBarrier(final Runnable barrier) {
            if (barrier != null) {
                barriers.remove(barrier);
                barrier.run();
            }
        }

        int cancelledLegacyCallbacks() {
            int cancelled = 0;
            for (Handle callback : legacyCallbacks) {
                if (callback.cancelled && !callback.invoked) {
                    cancelled++;
                }
            }
            return cancelled;
        }

        void advanceMillis(final long millis) {
            now += millis * 1_000_000L;
            final List<Handle> due = new ArrayList<>();
            for (Handle callback : originCallbacks) {
                if (!callback.cancelled && !callback.invoked && callback.dueAt <= now) {
                    due.add(callback);
                }
            }
            for (Handle callback : due) {
                callback.invoke();
            }
        }

        void deliverLegacyTimers() {
            final List<Handle> due = new ArrayList<>();
            for (Handle callback : legacyCallbacks) {
                if (!callback.cancelled && !callback.invoked && callback.dueAt <= now) {
                    due.add(callback);
                }
            }
            for (Handle callback : due) {
                callback.invoke();
            }
        }

        void deliverStoppedCallbacks() {
            final List<Handle> callbacks = new ArrayList<>();
            callbacks.addAll(legacyCallbacks);
            callbacks.addAll(originCallbacks);
            for (Handle callback : callbacks) {
                if (callback.cancelled) {
                    callback.invoke();
                }
            }
        }

        void deliverBarriers() {
            final List<Runnable> pending = new ArrayList<>(barriers);
            barriers.clear();
            for (Runnable barrier : pending) {
                barrier.run();
            }
        }

        void deliverComponentEvents() {
            final ComponentEvent moved = new ComponentEvent(frame, ComponentEvent.COMPONENT_MOVED);
            final ComponentEvent resized = new ComponentEvent(frame, ComponentEvent.COMPONENT_RESIZED);
            for (ComponentListener listener : new ArrayList<>(componentListeners)) {
                listener.componentMoved(moved);
                listener.componentResized(resized);
            }
        }

        void rememberNormalBounds(final Rectangle bounds) {
            final int previousState = actualState;
            final Rectangle previousFrameBounds = new Rectangle(frameBounds);
            final Rectangle previousNativeBounds = legacyNativeBounds == null
                    ? null : new Rectangle(legacyNativeBounds);
            actualState = Frame.NORMAL;
            frameBounds = new Rectangle(bounds);
            legacyNativeBounds = new Rectangle(bounds);
            deliverComponentEvents();
            actualState = previousState;
            frameBounds = previousFrameBounds;
            legacyNativeBounds = previousNativeBounds;
        }

        void queueNative(final FrameResynchronizer.NativeSample sample) {
            nativeQueue.addLast(sample);
        }

        void queueAwt(final FrameResynchronizer.AwtSnapshot snapshot) {
            awtQueue.addLast(snapshot);
        }

        void setNativePosition(final Point position) {
            nativeClientX = position.x;
            nativeClientY = position.y;
            nativeOuter = new Rectangle(nativeClientX - (int) nativeExtents[0],
                    nativeClientY - (int) nativeExtents[2],
                    nativeClientWidth + (int) nativeExtents[0] + (int) nativeExtents[1],
                    nativeClientHeight + (int) nativeExtents[2] + (int) nativeExtents[3]);
        }

        Point nativeClientOrigin() {
            return new Point(nativeClientX, nativeClientY);
        }

        int originBoundsRequestsTo(final Rectangle target) {
            int matches = 0;
            for (final Rectangle request : boundsRequests) {
                if (request.equals(target)) {
                    matches++;
                }
            }
            return matches;
        }

        CountSnapshot snapshotCounts() {
            return new CountSnapshot(nativeReads, awtSnapshots, preflightCalls, validationCalls,
                    boundsRequests.toString(), peerSizes.toString(), legacyBoundsRequests.toString());
        }

        static final class CountSnapshot {
            private final List<Object> values;

            CountSnapshot(int nativeReads, int awtSnapshots, int preflightCalls, int validations,
                    String bounds, String sizes, String legacyBounds) {
                values = java.util.Collections.unmodifiableList(Arrays.asList(
                        nativeReads, awtSnapshots, preflightCalls, validations, bounds, sizes,
                        legacyBounds));
            }

            @Override
            public boolean equals(Object other) {
                return other instanceof CountSnapshot && values.equals(((CountSnapshot) other).values);
            }

            @Override
            public int hashCode() {
                return values.hashCode();
            }
        }

        int pendingOriginCallbacks() {
            return pendingCallbacks(originCallbacks);
        }

        int pendingLegacyCallbacks() {
            return pendingCallbacks(legacyCallbacks);
        }

        private static int pendingCallbacks(final List<Handle> callbacks) {
            int pending = 0;
            for (Handle callback : callbacks) {
                if (!callback.cancelled && !callback.invoked) {
                    pending++;
                }
            }
            return pending;
        }

        void disposeHost() {
            for (Handle callback : legacyCallbacks) {
                callback.cancel();
            }
            for (Handle callback : originCallbacks) {
                callback.cancel();
            }
            actualDisplayable = false;
            actualVisible = false;
        }

        @Override
        public boolean isX11Toolkit() {
            return x11Toolkit;
        }

        @Override
        public int state() {
            geometryReads++;
            return actualState;
        }

        @Override
        public boolean visible() {
            lifecycleStatusReads++;
            return actualVisible;
        }

        @Override
        public boolean displayable() {
            lifecycleStatusReads++;
            return actualDisplayable;
        }

        @Override
        public Rectangle bounds() {
            geometryReads++;
            return new Rectangle(frameBounds);
        }

        @Override
        public FrameResynchronizer.AwtSnapshot awt() {
            observationOrder.add("AWT");
            awtSnapshots++;
            if (throwAwtSnapshot) {
                throw new IllegalStateException("AWT snapshot failed");
            }
            if (!awtQueue.isEmpty()) {
                return awtQueue.removeFirst();
            }
            return new FrameResynchronizer.AwtSnapshot(new Rectangle(frameBounds),
                    new Point(staleAwtRoot.x, staleAwtRoot.y), true);
        }

        @Override
        public Rectangle legacyOuterBounds() {
            legacyNativeReads++;
            return legacyNativeBounds == null ? null : new Rectangle(legacyNativeBounds);
        }

        @Override
        public FrameResynchronizer.NativeSample nativeSample() {
            nativeReads++;
            observationOrder.add("N" + nativeReads);
            if (nativeReads == throwNativeSampleAt) {
                throw new IllegalStateException("native sample failed");
            }
            if (!nativeQueue.isEmpty()) {
                return nativeQueue.removeFirst();
            }
            long left = nativeExtents[0];
            long right = nativeExtents[1];
            long top = nativeExtents[2];
            long bottom = nativeExtents[3];
            Rectangle strictOuter = new Rectangle((int) (nativeClientX - left),
                    (int) (nativeClientY - top),
                    (int) (nativeClientWidth + left + right),
                    (int) (nativeClientHeight + top + bottom));
            nativeOuter = new Rectangle(strictOuter);
            return new FrameResynchronizer.NativeSample(legacyNativeBounds == null ? null
                    : new Rectangle(legacyNativeBounds), nativeShell,
                    nativeRoot, nativeClientX, nativeClientY, nativeClientWidth, nativeClientHeight,
                    nativeExtents, true, transform, new Point(nativeClientX, nativeClientY),
                    new Dimension(nativeClientWidth, nativeClientHeight),
                    new int[] { (int) left, (int) right, (int) top, (int) bottom },
                    strictOuter, null);
        }

        @Override
        public Rectangle[] screens() {
            final Rectangle[] copy = new Rectangle[screenBounds.length];
            for (int i = 0; i < screenBounds.length; i++) {
                copy[i] = screenBounds[i] == null ? null : new Rectangle(screenBounds[i]);
            }
            return copy;
        }

        @Override
        public void requestBounds(final Rectangle bounds) {
            final Rectangle copy = new Rectangle(bounds);
            if (copy.equals(frameBounds)) {
                return;
            }
            legacyBoundsRequests.add(copy);
            peerOperationOrder.add("BOUNDS_REQUEST");
            frameBounds = copy;
        }

        @Override
        public void requestOriginBounds(final Rectangle bounds) {
            final Rectangle copy = new Rectangle(bounds);
            if (copy.equals(frameBounds)) {
                return;
            }
            peerOperationOrder.add("BOUNDS_REQUEST");
            boundsRequests.add(copy);
            frameBounds = new Rectangle(copy);
            nativeClientWidth = copy.width - (int) (nativeExtents[0] + nativeExtents[1]);
            nativeClientHeight = copy.height - (int) (nativeExtents[2] + nativeExtents[3]);
            nativeOuter = new Rectangle(copy);
            if (afterBoundsRequest != null) {
                afterBoundsRequest.run();
            }
        }

        @Override
        public FrameResynchronizer.PeerResizePreflight preflightPeerResize(
                final FrameResynchronizer.PeerSizeTarget target) {
            preflightCalls++;
            resizeContextReads++;
            peerOperationOrder.add("PREFLIGHT");
            preparedTarget = null;
            FrameResynchronizer.PeerResizePreflight result = preflightResult == null
                    ? FrameResynchronizer.PeerResizePreflight.ready(target.shell,
                            target.nativeClientSize.width, target.nativeClientSize.height)
                    : preflightResult;
            if (result.ready) {
                preparedTarget = new FrameResynchronizer.PeerSizeTarget(target.logicalOuterSize,
                        target.nativeClientSize, target.shell, target.extents, target.transform);
            }
            if (afterPreflight != null) {
                final Runnable callback = afterPreflight;
                afterPreflight = null;
                callback.run();
            }
            return result;
        }

        @Override
        public boolean resizePeer(final int width, final int height) {
            peerResizeCalls++;
            if (beforePeerResize != null) {
                final Runnable callback = beforePeerResize;
                beforePeerResize = null;
                callback.run();
            }
            if (!actualDisplayable || preparedTarget == null || width <= 0 || height <= 0) {
                return false;
            }
            resizeContextReads++;
            peerOperationOrder.add("PEER_SIZE_REQUEST");
            Dimension nativeSize = new Dimension(preparedTarget.nativeClientSize);
            nativePeerSizes.add(nativeSize);
            peerSizes.add(new Dimension(width, height));
            if (!peerResizeEffective) {
                return false;
            }
            nativeClientWidth = nativeSize.width;
            nativeClientHeight = nativeSize.height;
            frameBounds = new Rectangle(frameBounds.x, frameBounds.y, width, height);
            if (legacyNativeBounds != null) {
                legacyNativeBounds = new Rectangle(legacyNativeBounds.x, legacyNativeBounds.y, width, height);
            }
            staleAwtRoot = new Point(nativeClientX, nativeClientY);
            awtRoot = new Point(staleAwtRoot);
            nativeOuter = new Rectangle(nativeClientX - (int) nativeExtents[0],
                    nativeClientY - (int) nativeExtents[2], width, height);
            return true;
        }

        @Override
        public void validateFrame() {
            validationCalls++;
            peerOperationOrder.add("VALIDATE");
            if (onValidation != null) {
                onValidation.run();
            }
        }

        @Override
        public FrameResynchronizer.Cancellation later(final int delayMillis, final Runnable action) {
            return schedule(delayMillis, action, legacyCallbacks);
        }

        @Override
        public FrameResynchronizer.Cancellation originLater(final int delayMillis, final Runnable action) {
            return schedule(delayMillis, action, originCallbacks);
        }

        private FrameResynchronizer.Cancellation schedule(final int delayMillis, final Runnable action,
                final List<Handle> callbacks) {
            final Handle handle = new Handle(now + delayMillis * 1_000_000L, action);
            callbacks.add(handle);
            return handle;
        }

        @Override
        public void barrier(final Runnable action) {
            barriers.add(action);
        }

        @Override
        public long nanoTime() {
            return now;
        }

        private static final class Handle implements FrameResynchronizer.Cancellation {
            private final long dueAt;
            private final Runnable action;
            private boolean cancelled;
            private boolean invoked;

            private Handle(final long dueAt, final Runnable action) {
                this.dueAt = dueAt;
                this.action = action;
            }

            @Override
            public void cancel() {
                cancelled = true;
            }

            private void invoke() {
                if (!invoked) {
                    invoked = true;
                    action.run();
                }
            }
        }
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
    // PRINCIPAL_CONTROL_END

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

    @Test
    public void malformedReadyPreflightClosesBeforeEitherRequest() throws Exception {
        onEdt(() -> {
            for (FrameResynchronizer.PeerResizePreflight result : Arrays.asList(
                    FrameResynchronizer.PeerResizePreflight.ready(101, 1902, 978),
                    FrameResynchronizer.PeerResizePreflight.ready(100, 1903, 978),
                    FrameResynchronizer.PeerResizePreflight.ready(100, 1902, 979))) {
                PrincipalHarness h = PrincipalHarness.create();
                h.preflightResult = result;
                h.restore();
                h.advanceMillis(200);
                assertThat(h.peerOperationOrder).containsExactly("PREFLIGHT");
                assertThat(h.listener.originDiagnostics().closureReason)
                        .isEqualTo("PEER_PREFLIGHT_TARGET_CONTEXT_CHANGED");
                assertThat(h.listener.originDiagnostics().repairAttempts).isZero();
                assertThat(h.nativeReads).isEqualTo(6);
                assertThat(h.awtSnapshots).isEqualTo(3);
                assertThat(h.validationCalls).isZero();
                assertThat(h.boundsRequests).isEmpty();
                assertThat(h.peerSizes).isEmpty();
                assertThat(h.pendingOriginCallbacks()).isZero();
            }
        });
    }

    @Test
    public void interRequestNativeWidthMayBeIntermediateWhileAwtHasAlreadyReset() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.afterBoundsRequest = () -> h.frameBounds.width = 1904;
            h.restore();
            h.advanceMillis(200);
            assertThat(h.boundsRequests).containsExactly(new Rectangle(227, 180, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeReads).isEqualTo(10);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
        });
    }

    @Test
    public void maximumOuterWidthUsesOnePixelDecrease() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.frameBounds = new Rectangle(-100, 180, Integer.MAX_VALUE, 1017);
            h.legacyNativeBounds = new Rectangle(h.frameBounds);
            h.nativeClientX = -99;
            h.nativeClientWidth = Integer.MAX_VALUE - 2;
            h.staleAwtRoot = new Point(-98, 214);
            h.restore();
            h.advanceMillis(200);
            assertThat(h.boundsRequests).containsExactly(new Rectangle(-100, 180, Integer.MAX_VALUE - 1, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(Integer.MAX_VALUE, 1017));
            assertThat(h.nativeOuter).isEqualTo(new Rectangle(-100, 180, Integer.MAX_VALUE, 1017));
            assertThat(h.nativeReads).isEqualTo(10);
        });
    }

    @Test
    public void failedEffectivePeerResizeClosesWithoutPostPairTriple() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.peerResizeEffective = false;
            h.restore();
            h.advanceMillis(200);
            assertThat(h.peerResizeCalls).isEqualTo(1);
            assertThat(h.boundsRequests).hasSize(1);
            assertThat(h.validationCalls).isEqualTo(1);
            assertThat(h.nativeReads).isEqualTo(8);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("PEER_RESIZE_FAILED");
            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void disposalBeforeSecondLegNeverRecreatesPeerOrObservesPostPair() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.afterBoundsRequest = h::disposeHost;
            h.restore();
            h.advanceMillis(200);
            assertThat(h.boundsRequests).hasSize(1);
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.peerResizeCalls).isEqualTo(1);
            assertThat(h.validationCalls).isEqualTo(1);
            assertThat(h.nativeReads).isEqualTo(8);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("PEER_DISPOSED");
            assertThat(h.pendingOriginCallbacks()).isZero();
            verify(h.frame, times(0)).addNotify();
        });
    }

    @Test
    public void insufficientReservationClosesBeforePreflight() throws Exception {
        onEdt(() -> {
            for (int unavailableTicks : new int[] {6, 7}) {
                PrincipalHarness h = PrincipalHarness.create();
                h.throwAwtSnapshot = true;
                h.restore();
                for (int tick = 0; tick < unavailableTicks; tick++) {
                    h.advanceMillis(200);
                }
                h.throwAwtSnapshot = false;
                h.advanceMillis(200);
                h.advanceMillis(200);
                assertThat(h.listener.originDiagnostics().observations).isEqualTo(unavailableTicks + 4);
                assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
                assertThat(h.preflightCalls).isZero();
                assertThat(h.boundsRequests).isEmpty();
                assertThat(h.peerSizes).isEmpty();
            }
        });
    }

    @Test
    public void reservationAndDeferralMatrix() throws Exception {
        onEdt(() -> {
            // Leading unavailable triples, total triples, total requests, validations.
            for (int[] row : new int[][] { {6, 11, 2, 1}, {7, 10, 0, 0}, {11, 11, 0, 0} }) {
                String label = row[0] + " leading unavailable triples";
                PrincipalHarness h = PrincipalHarness.create();
                h.throwAwtSnapshot = true;
                h.restore();
                for (int triple = 1; triple < row[0]; triple++) {
                    h.advanceMillis(200);
                }
                assertOriginMatrixCounts(label + " unavailable", h, row[0], 0, 0);
                h.throwAwtSnapshot = false;
                if (row[0] < 11) {
                    h.advanceMillis(200);
                    assertOriginMatrixCounts(label + " first candidate", h, row[0] + 1, 0, 0);
                    h.advanceMillis(199);
                    assertOriginMatrixCounts(label + " before qualification", h, row[0] + 1, 0, 0);
                    h.advanceMillis(1);
                }
                assertOriginMatrixClosure(label, h, row[1], row[2], row[3]);
                assertThat(h.listener.originDiagnostics().remaining).as(label + " remaining triples")
                        .isEqualTo(11 - row[1]);
                assertClosedOriginIgnoresLateCallbacks(label, h);
            }

            Point position = new Point(228, 214);
            Rectangle outer = new Rectangle(227, 180, 1904, 1017);
            Rectangle widerOuter = new Rectangle(227, 180, 1905, 1017);
            FrameResynchronizer.NativeSample stable = sampleAt(position);
            FrameResynchronizer.NativeSample unavailable = new FrameResynchronizer.NativeSample(
                    null, 0, 0, 0, 0, 0, 0, null, false, null,
                    null, null, null, null, "NATIVE_SAMPLE_UNAVAILABLE");
            FrameResynchronizer.NativeSample wider = sampleWithWiderClient();
            FrameResynchronizer.NativeSample changedShell = sampleAt(position, 101, new AffineTransform());
            FrameResynchronizer.NativeSample changedTransform = new FrameResynchronizer.NativeSample(
                    outer, 100, 1, 456, 428, 3804, 1956, new long[] {2, 2, 68, 10}, true,
                    AffineTransform.getScaleInstance(2, 2), position, new Dimension(1902, 978),
                    new int[] {1, 1, 34, 5}, outer, null);
            Rectangle changedExtentsOuter = new Rectangle(227, 181, 1904, 1017);
            FrameResynchronizer.NativeSample changedExtents = new FrameResynchronizer.NativeSample(
                    changedExtentsOuter, 100, 1, 228, 214, 1902, 978, new long[] {1, 1, 33, 6}, true,
                    new AffineTransform(), position, new Dimension(1902, 978),
                    new int[] {1, 1, 33, 6}, changedExtentsOuter, null);
            FrameResynchronizer.AwtSnapshot stale = new FrameResynchronizer.AwtSnapshot(
                    outer, new Point(229, 214), true);
            FrameResynchronizer.AwtSnapshot widerStale = new FrameResynchronizer.AwtSnapshot(
                    widerOuter, new Point(229, 214), true);
            List<FinalCheckFailure> failures = Arrays.asList(
                    new FinalCheckFailure("unavailable first native", unavailable, stale, stable),
                    new FinalCheckFailure("unavailable second native", stable, stale, unavailable),
                    new FinalCheckFailure("unavailable AWT root", stable,
                            new FrameResynchronizer.AwtSnapshot(outer, null, false), stable),
                    new FinalCheckFailure("native size disagreement", stable, widerStale, wider),
                    new FinalCheckFailure("changed shell", changedShell, stale, changedShell),
                    new FinalCheckFailure("changed transform", changedTransform, stale, changedTransform),
                    new FinalCheckFailure("changed size", wider, widerStale, wider),
                    new FinalCheckFailure("changed extents", changedExtents,
                            new FrameResynchronizer.AwtSnapshot(changedExtentsOuter,
                                    new Point(229, 214), true), changedExtents),
                    new FinalCheckFailure("one-pixel native AWT outer disagreement", stable, widerStale, stable),
                    new FinalCheckFailure("matching origins with unstable native size", stable,
                            new FrameResynchronizer.AwtSnapshot(widerOuter, position, true), wider));

            for (FinalCheckFailure failure : failures) {
                for (boolean recover : new boolean[] {true, false}) {
                    String label = failure.description + (recover ? " then recover" : " then exhaust");
                    PrincipalHarness h = PrincipalHarness.create();
                    h.restore();
                    FrameResynchronizer.OriginDiagnostics admitted = h.listener.originDiagnostics();
                    h.queueNative(stable);
                    h.queueNative(stable);
                    h.queueAwt(stale);
                    h.queueNative(failure.first);
                    h.queueAwt(failure.awt);
                    h.queueNative(failure.second);
                    h.advanceMillis(200);

                    assertOriginMatrixCounts(label + " rejected final check", h, 3, 0, 0);
                    FrameResynchronizer.OriginDiagnostics deferred = h.listener.originDiagnostics();
                    assertThat(deferred.originGeneration).as(label + " same origin generation")
                            .isEqualTo(admitted.originGeneration);
                    assertThat(deferred.lifecycleGeneration).as(label + " same lifecycle generation")
                            .isEqualTo(admitted.lifecycleGeneration);
                    assertThat(deferred.active).as(label + " active after rejection").isTrue();
                    assertThat(deferred.closureReason).as(label + " no premature closure").isNull();
                    assertThat(deferred.remaining).as(label + " remaining after rejection").isEqualTo(8);
                    assertThat(deferred.timerPending).as(label + " deferred timer").isTrue();
                    assertThat(h.pendingOriginCallbacks()).as(label + " one deferred callback").isEqualTo(1);
                    assertThat(originTimerDelay(h)).as(label + " deferred delay").isEqualTo(200);
                    assertThat(h.nativeQueue).as(label + " both native samples consumed").isEmpty();
                    assertThat(h.awtQueue).as(label + " AWT snapshot consumed").isEmpty();

                    if (recover) {
                        h.advanceMillis(199);
                        assertOriginMatrixCounts(label + " before fresh candidate", h, 3, 0, 0);
                        h.advanceMillis(1);
                        assertOriginMatrixCounts(label + " fresh candidate", h, 4, 0, 0);
                        assertThat(h.listener.originDiagnostics().originGeneration)
                                .as(label + " requalification retains generation").isEqualTo(admitted.originGeneration);
                        assertThat(h.listener.originDiagnostics().active).as(label + " candidate remains active").isTrue();
                        assertThat(h.listener.originDiagnostics().remaining).as(label + " candidate remaining")
                                .isEqualTo(7);
                        assertThat(h.pendingOriginCallbacks()).as(label + " requalification callback").isEqualTo(1);
                        assertThat(originTimerDelay(h)).as(label + " fresh qualification delay").isEqualTo(200);
                        h.advanceMillis(199);
                        assertOriginMatrixCounts(label + " before fresh qualification", h, 4, 0, 0);
                        h.advanceMillis(1);
                        assertOriginMatrixClosure(label, h, 8, 2, 1);
                    }
                    else {
                        h.throwAwtSnapshot = true;
                        for (int triple = 4; triple <= 11; triple++) {
                            h.advanceMillis(200);
                            assertOriginMatrixCounts(label + " unavailable triple " + triple, h, triple, 0, 0);
                        }
                        assertOriginMatrixClosure(label, h, 11, 0, 0);
                    }
                    assertClosedOriginIgnoresLateCallbacks(label, h);
                }
            }
        });
    }

    private static final class FinalCheckFailure {
        final String description;
        final FrameResynchronizer.NativeSample first;
        final FrameResynchronizer.AwtSnapshot awt;
        final FrameResynchronizer.NativeSample second;

        FinalCheckFailure(final String description, final FrameResynchronizer.NativeSample first,
                final FrameResynchronizer.AwtSnapshot awt, final FrameResynchronizer.NativeSample second) {
            this.description = description;
            this.first = first;
            this.awt = awt;
            this.second = second;
        }
    }

    private static void assertOriginMatrixCounts(final String label, final PrincipalHarness h,
            final int triples, final int requests, final int validations) {
        FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
        assertThat(diagnostics.observations).as(label + " complete observations").isEqualTo(triples);
        assertThat(h.nativeReads).as(label + " native reads").isEqualTo(2 * triples);
        assertThat(h.awtSnapshots).as(label + " AWT snapshots").isEqualTo(triples);
        List<String> expectedOrder = new ArrayList<>();
        for (int triple = 0; triple < triples; triple++) {
            expectedOrder.add("N" + (2 * triple + 1));
            expectedOrder.add("AWT");
            expectedOrder.add("N" + (2 * triple + 2));
        }
        assertThat(h.observationOrder).as(label + " complete native AWT native ordering")
                .containsExactlyElementsOf(expectedOrder);
        assertThat(diagnostics.requests).as(label + " diagnosed requests").isEqualTo(requests);
        assertThat(h.boundsRequests.size() + h.peerSizes.size()).as(label + " effective origin requests")
                .isEqualTo(requests);
        assertThat(diagnostics.repairAttempts).as(label + " repair attempts").isEqualTo(requests / 2);
        assertThat(h.preflightCalls).as(label + " preflight calls").isEqualTo(requests / 2);
        assertThat(h.validationCalls).as(label + " validation calls").isEqualTo(validations);
        assertThat(h.legacyBoundsRequests).as(label + " legacy requests").isEmpty();
    }

    private static void assertOriginMatrixClosure(final String label, final PrincipalHarness h,
            final int triples, final int requests, final int validations) {
        assertOriginMatrixCounts(label, h, triples, requests, validations);
        FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
        assertThat(diagnostics.active).as(label + " closed episode").isFalse();
        assertThat(diagnostics.timerPending).as(label + " no origin timer").isFalse();
        assertThat(h.pendingOriginCallbacks()).as(label + " no pending origin callback").isZero();
        assertThat(h.nativeOuter).as(label + " exact final native geometry")
                .isEqualTo(new Rectangle(227, 180, 1904, 1017));
        assertThat(h.frameBounds).as(label + " exact final AWT geometry")
                .isEqualTo(new Rectangle(227, 180, 1904, 1017));
        if (requests == 2) {
            assertThat(diagnostics.closureReason).as(label + " convergence").isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.staleAwtRoot).as(label + " exact final root").isEqualTo(new Point(228, 214));
            assertThat(h.boundsRequests).as(label + " first request")
                    .containsExactly(new Rectangle(227, 180, 1905, 1017));
            assertThat(h.peerSizes).as(label + " second request").containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativePeerSizes).as(label + " original native client size")
                    .containsExactly(new Dimension(1902, 978));
            assertThat(h.peerOperationOrder).as(label + " exactly one pair")
                    .containsExactly("PREFLIGHT", "BOUNDS_REQUEST", "PEER_SIZE_REQUEST", "VALIDATE");
        }
        else {
            assertThat(diagnostics.closureReason).as(label + " exhausted closure")
                    .isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
            assertThat(h.staleAwtRoot).as(label + " root remains stale").isEqualTo(new Point(229, 214));
            assertThat(h.peerOperationOrder).as(label + " no pair").isEmpty();
        }
    }

    private static void assertClosedOriginIgnoresLateCallbacks(final String label, final PrincipalHarness h) {
        FrameResynchronizer.OriginDiagnostics closed = h.listener.originDiagnostics();
        int validations = h.validationCalls;
        int legacyReads = h.legacyNativeReads;
        assertThat(h.originCallbacks).as(label + " queued origin callbacks available for replay").isNotEmpty();
        for (int width : new int[] {1904, 1905, 1904}) {
            h.frameBounds = new Rectangle(227, 180, width, 1017);
            for (PrincipalHarness.Handle callback : h.originCallbacks) {
                callback.cancel();
                // Model an already queued timer delivery even after its handle was cancelled or fired.
                callback.action.run();
            }
            h.deliverComponentEvents();
            h.advanceMillis(200);
            h.deliverLegacyTimers();
            h.deliverStoppedCallbacks();
            assertOriginMatrixCounts(label + " delayed width " + width, h,
                    closed.observations, closed.requests, validations);
            FrameResynchronizer.OriginDiagnostics after = h.listener.originDiagnostics();
            assertThat(after.originGeneration).as(label + " closed origin generation")
                    .isEqualTo(closed.originGeneration);
            assertThat(after.lifecycleGeneration).as(label + " closed lifecycle generation")
                    .isEqualTo(closed.lifecycleGeneration);
            assertThat(after.active).as(label + " late callback cannot reopen").isFalse();
            assertThat(after.timerPending).as(label + " late callback cannot schedule").isFalse();
            assertThat(after.closureReason).as(label + " closure preserved").isEqualTo(closed.closureReason);
            assertThat(h.pendingOriginCallbacks()).as(label + " no late origin callback").isZero();
        }
        assertThat(h.legacyNativeReads).as(label + " legacy events and timers still run").isGreaterThan(legacyReads);
    }

    @Test
    public void livePeerResizePreflightReportsReadinessWithoutRequests() throws Exception {
        onEdt(() -> {
            assertRequiredModuleAccess();
            PeerResizeFixture good = new PeerResizeFixture();
            FrameResynchronizer.PeerResizePreflight ready = good.geometry.preflightPeerResize(principalTarget());
            assertThat(ready.ready).isTrue();
            assertThat(ready.reason).isEqualTo("READY");
            assertThat(ready.shell).isEqualTo(100);
            assertThat(ready.nativeClientWidth).isEqualTo(1902);
            assertThat(ready.nativeClientHeight).isEqualTo(978);
            assertThat(good.operations).isEmpty();
            assertThat(good.cachedSizes).isEmpty();
            assertThat(good.locks).isEqualTo(1);
            assertThat(good.unlocks).isEqualTo(1);
            assertThat(good.contextReads).isEqualTo(1);
            assertThat(good.locked).isFalse();
            verify(good.frame, times(0)).getLocationOnScreen();
            verify(good.frame, times(0)).getRootPane();
            verify(good.frame, times(0)).setBounds(any(Rectangle.class));
            verify(good.frame, times(0)).validate();

            for (String[] failureCase : new String[][] {
                    {"NOT_X11", "NOT_X11"}, {"PREPARE", "REFLECTION_UNAVAILABLE"},
                    {"LOCK", "REFLECTION_UNAVAILABLE"}, {"PEER", "REFLECTION_UNAVAILABLE"},
                    {"NULL_PEER", "NO_LIVE_PEER"}, {"DISPOSED", "NO_LIVE_PEER"},
                    {"DISPOSED_ACCESS", "REFLECTION_UNAVAILABLE"}, {"SHELL", "REFLECTION_UNAVAILABLE"},
                    {"ZERO_SHELL", "NO_LIVE_PEER"}, {"DISPLAY", "REFLECTION_UNAVAILABLE"},
                    {"NO_DISPLAY", "NO_DISPLAY"}, {"EXTENTS", "NATIVE_CONTEXT_UNAVAILABLE"},
                    {"BAD_EXTENTS", "NATIVE_CONTEXT_UNAVAILABLE"}, {"TRANSFORM", "REFLECTION_UNAVAILABLE"},
                    {"UNSUPPORTED_TRANSFORM", "UNSUPPORTED_TRANSFORM"},
                    {"CONTEXT_CHANGED", "TARGET_CONTEXT_CHANGED"}, {"UNLOCK", "REFLECTION_UNAVAILABLE"}}) {
                String failure = failureCase[0];
                PeerResizeFixture f = new PeerResizeFixture();
                assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).as(failure).isTrue();
                f.failure = failure;
                int locksBefore = f.locks;
                int unlocksBefore = f.unlocks;
                FrameResynchronizer.PeerResizePreflight unavailable = f.geometry.preflightPeerResize(principalTarget());
                assertThat(unavailable.ready).as(failure).isFalse();
                assertThat(unavailable.reason).as(failure).isEqualTo(failureCase[1]);
                assertThat(unavailable.shell).isZero();
                assertThat(f.unlocks - unlocksBefore).as(failure).isEqualTo(f.locks - locksBefore);
                assertThat(f.locked).isFalse();
                f.failure = "";
                assertThat(f.geometry.resizePeer(1904, 1017)).as("failed preparation clears usable context " + failure)
                        .isFalse();
                assertThat(f.operations).as(failure).isEmpty();
                assertThat(f.cachedSizes).as(failure).isEmpty();
                verify(f.frame, times(0)).validate();
                verify(f.frame, times(0)).addNotify();
            }
            for (FrameResynchronizer.PeerSizeTarget bad : Arrays.asList(
                    new FrameResynchronizer.PeerSizeTarget(new Dimension(0, 1017), new Dimension(1902, 978),
                            100, new long[] {1, 1, 34, 5}, new AffineTransform()),
                    new FrameResynchronizer.PeerSizeTarget(new Dimension(1904, 1017), new Dimension(-1, 978),
                            100, new long[] {1, 1, 34, 5}, new AffineTransform()),
                    new FrameResynchronizer.PeerSizeTarget(new Dimension(1904, 1017), new Dimension(1902, 978),
                            101, new long[] {1, 1, 34, 5}, new AffineTransform()))) {
                PeerResizeFixture f = new PeerResizeFixture();
                FrameResynchronizer.PeerResizePreflight unavailable = f.geometry.preflightPeerResize(bad);
                assertThat(unavailable.ready).isFalse();
                assertThat(unavailable.reason).isEqualTo(bad.shell == 101 ? "TARGET_CONTEXT_CHANGED" : "UNREPRESENTABLE_SIZE");
                assertThat(f.operations).isEmpty();
                assertThat(f.locks).isEqualTo(f.unlocks);
            }
        });
    }

    @Test
    public void livePeerPreflightRejectsEachMalformedExtentPayload() throws Exception {
        onEdt(() -> {
            byte[] values = nativeSlots(NativeLong.SIZE, 1, 1, 34, 5);
            for (FrameResynchronizer.PropertyPayload property : Arrays.asList(
                    new FrameResynchronizer.PropertyPayload(1, 6, 32, 4, 0, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 7, 32, 4, 0, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 16, 4, 0, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 3, 0, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 5, 0, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 4, 1, true, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 4, 0, false, NativeLong.SIZE, values),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 4, 0, true, NativeLong.SIZE,
                            Arrays.copyOf(values, values.length - 1)),
                    new FrameResynchronizer.PropertyPayload(0, 6, 32, 4, 0, true, NativeLong.SIZE,
                            nativeSlots(NativeLong.SIZE, 0x80000000L, 1, 34, 5)))) {
                PeerResizeFixture f = new PeerResizeFixture();
                f.propertyOverride = property;
                FrameResynchronizer.PeerResizePreflight result = f.geometry.preflightPeerResize(principalTarget());
                assertThat(result.ready).isFalse();
                assertThat(result.reason).isEqualTo("NATIVE_CONTEXT_UNAVAILABLE");
                assertThat(f.operations).isEmpty();
                assertThat(f.contextReads).isEqualTo(1);
                assertThat(f.locks).isEqualTo(1);
                assertThat(f.unlocks).isEqualTo(1);
                assertThat(f.geometry.resizePeer(1904, 1017)).isFalse();
            }
        });
    }

    @Test
    public void liveSizeAdapterRejectsUnsupportedTransformsAndUnrepresentableConversions() throws Exception {
        onEdt(() -> {
            for (AffineTransform transform : Arrays.asList(
                    AffineTransform.getScaleInstance(0, 1), AffineTransform.getScaleInstance(-1, 1),
                    AffineTransform.getScaleInstance(Double.NaN, 1),
                    AffineTransform.getScaleInstance(Double.POSITIVE_INFINITY, 1),
                    AffineTransform.getShearInstance(0, 1))) {
                PeerResizeFixture f = new PeerResizeFixture();
                f.transform = transform;
                FrameResynchronizer.PeerResizePreflight result = f.geometry.preflightPeerResize(principalTarget());
                assertThat(result.ready).isFalse();
                assertThat(result.reason).isEqualTo("UNSUPPORTED_TRANSFORM");
                assertThat(f.operations).isEmpty();
                assertThat(f.locks).isEqualTo(f.unlocks);
            }
            for (double scale : new double[] {2, 2_000_000}) {
                PeerResizeFixture f = new PeerResizeFixture();
                assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
                f.shell = 200;
                f.transform = AffineTransform.getScaleInstance(scale, scale);
                f.invalidScaleUp = scale == 2;
                assertThat(f.geometry.resizePeer(1904, 1017)).isFalse();
                assertThat(f.operations).containsExactly("XResizeWindow 200 1902 978", "XSync");
                assertThat(f.locks).isEqualTo(f.unlocks);
            }
        });
    }

    @Test
    public void liveSizeAdapterRechecksCurrentContextAndUsesOneNativeResizeOnly() throws Exception {
        onEdt(() -> {
            PeerResizeFixture f = new PeerResizeFixture();
            assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
            assertThat(f.geometry.resizePeer(1904, 1017)).isTrue();
            assertThat(f.operations).containsExactly("XResizeWindow 100 1902 978", "XSync");
            assertThat(f.cachedSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(f.contextReads).isEqualTo(2);
            assertThat(f.locks).isEqualTo(2);
            assertThat(f.unlocks).isEqualTo(2);
            assertThat(f.geometry.resizePeer(1904, 1017)).as("one prepared allowance").isFalse();
            assertThat(f.operations).hasSize(2);
            assertThat(f.cachedSizes).hasSize(1);
            verify(f.frame, times(0)).setBounds(any(Rectangle.class));
            verify(f.frame, times(0)).setSize(any(Dimension.class));
            verify(f.frame, times(0)).validate();
        });
    }

    @Test
    public void liveSizeAdapterSynchronizesNativeResizeBeforeCachedSizeUpdate() throws Exception {
        onEdt(() -> {
            PeerResizeFixture f = new PeerResizeFixture();
            assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();

            assertThat(f.geometry.resizePeer(1904, 1017)).isTrue();

            assertThat(f.operations).containsExactly("XResizeWindow 100 1902 978", "XSync");
        });
    }

    @Test
    public void liveSizeAdapterRecomputesForCurrentPeerDecorationsAndScale() throws Exception {
        onEdt(() -> {
            PeerResizeFixture f = new PeerResizeFixture();
            assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
            f.currentPeer = new Object();
            f.shell = 200;
            f.transform = AffineTransform.getScaleInstance(2, 2);
            f.extentValues = new long[] {4, 4, 60, 10};
            assertThat(f.geometry.resizePeer(1904, 1017)).isTrue();
            assertThat(f.operations).containsExactly("XResizeWindow 200 3800 1964", "XSync");
            assertThat(f.cachedSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(f.scaleUpCalls).isEqualTo(2);
            assertThat(f.locks).isEqualTo(f.unlocks);
        });
    }

    @Test
    public void liveGeometryDefersX11InitializationUntilAfterToolkitCheck() throws Exception {
        onEdt(() -> {
            PeerResizeFixture peerAccess = new PeerResizeFixture();
            peerAccess.failure = "NOT_X11";
            int[] providerCalls = { 0 };
            FrameResynchronizer.LiveGeometryAccess geometry = new FrameResynchronizer.LiveGeometryAccess(
                    peerAccess.frame, peerAccess, new FrameResynchronizer.X11Provider() {
                        @Override
                        public X11 instance() {
                            providerCalls[0]++;
                            throw new UnsatisfiedLinkError("X11 native support is unavailable");
                        }
                    });

            Throwable legacyFailure = null;
            try {
                assertThat(geometry.legacyOuterBounds()).isNull();
            }
            catch (Throwable failure) {
                legacyFailure = failure;
            }
            Throwable sampleFailure = null;
            FrameResynchronizer.NativeSample sample = null;
            try {
                sample = geometry.nativeSample();
            }
            catch (Throwable failure) {
                sampleFailure = failure;
            }

            assertThat(legacyFailure).isNull();
            assertThat(sampleFailure).isNull();
            assertThat(sample.unavailableReason).isEqualTo("NON_X11_TOOLKIT");
            assertThat(providerCalls[0]).isZero();
        });
    }

    @Test
    public void liveLegacyBoundsContainsNativeInitializationFailures() throws Exception {
        onEdt(() -> {
            for (Error failure : nativeInitializationFailures()) {
                PeerResizeFixture f = new PeerResizeFixture();
                FrameResynchronizer.LiveGeometryAccess geometry = failingNativeGeometry(f, failure);

                assertThat(geometry.legacyOuterBounds()).isNull();
            }
        });
    }

    @Test
    public void liveNativeSampleContainsNativeInitializationFailures() throws Exception {
        onEdt(() -> {
            for (Error failure : nativeInitializationFailures()) {
                PeerResizeFixture f = new PeerResizeFixture();
                FrameResynchronizer.LiveGeometryAccess geometry = failingNativeGeometry(f, failure);

                FrameResynchronizer.NativeSample sample = geometry.nativeSample();

                assertThat(sample.legacyOuter).isNull();
                assertThat(sample.strictOuter).isNull();
                assertThat(sample.logicalClient).isNull();
                assertThat(sample.unavailableReason).isEqualTo("NATIVE_GEOMETRY_UNAVAILABLE");
            }
        });
    }

    @Test
    public void nativeInitializationFailuresDoNotEscapeWindowEvents() throws Exception {
        onEdt(() -> {
            for (Error failure : nativeInitializationFailures()) {
                PeerResizeFixture f = new PeerResizeFixture();
                when(f.frame.getRootPane()).thenReturn(new JRootPane());
                FrameResynchronizer.LiveGeometryAccess geometry = failingNativeGeometry(f, failure);
                FrameResynchronizer listener = FrameResynchronizer.install(f.frame, geometry,
                        mock(FrameResynchronizer.DeferredActions.class), () -> 0L);

                listener.windowOpened(new WindowEvent(f.frame, WindowEvent.WINDOW_OPENED));
                listener.componentMoved(new ComponentEvent(f.frame, ComponentEvent.COMPONENT_MOVED));
                listener.componentResized(new ComponentEvent(f.frame, ComponentEvent.COMPONENT_RESIZED));

                verify(f.frame, times(0)).setBounds(any(Rectangle.class));
                verify(f.frame, times(0)).validate();
            }
        });
    }

    @Test
    public void nativeProviderInitializationFailureDoesNotDisableLaterQueries() {
        NativeGeometryFixture f = NativeGeometryFixture.create(
                PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 1, 1, 34, 5));
        int[] attempts = { 0 };
        FrameResynchronizer.X11Provider provider = () -> {
            if (attempts[0]++ == 0) {
                throw new UnsatisfiedLinkError("first native query failed");
            }
            return f.x11;
        };

        FrameResynchronizer.NativeSample unavailable = FrameResynchronizer.readNativeGeometry(
                f.component, provider, f.access);
        FrameResynchronizer.NativeSample recovered = FrameResynchronizer.readNativeGeometry(
                f.component, provider, f.access);

        assertThat(unavailable.unavailableReason).isEqualTo("NATIVE_GEOMETRY_UNAVAILABLE");
        assertThat(recovered.strictOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
        assertThat(recovered.logicalClient).isEqualTo(new Point(228, 214));
        assertThat(recovered.unavailableReason).isNull();
        verify(f.x11).XCloseDisplay(f.display);
    }

    private static List<Error> nativeInitializationFailures() {
        return Arrays.asList(new UnsatisfiedLinkError("X11 native support is unavailable"),
                new ExceptionInInitializerError("X11 initialization failed"),
                new NoClassDefFoundError("X11 initialization previously failed"));
    }

    private static FrameResynchronizer.LiveGeometryAccess failingNativeGeometry(PeerResizeFixture f,
            Error failure) {
        return new FrameResynchronizer.LiveGeometryAccess(f.frame, f, () -> { throw failure; });
    }

    @Test
    public void failedSecondSizeContextSpendsAllowanceOnPreparedRawDimensionsAndReportsFailure() throws Exception {
        onEdt(() -> {
            for (String failure : Arrays.asList("BAD_EXTENTS", "UNSUPPORTED_TRANSFORM")) {
                PeerResizeFixture f = new PeerResizeFixture();
                assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
                f.currentPeer = new Object();
                f.shell = 200;
                f.failure = failure;
                assertThat(f.geometry.resizePeer(1904, 1017)).as(failure).isFalse();
                assertThat(f.operations).as(failure).containsExactly("XResizeWindow 200 1902 978", "XSync");
                assertThat(f.geometry.resizePeer(1904, 1017)).isFalse();
                assertThat(f.operations).hasSize(2);
                assertThat(f.locks).isEqualTo(f.unlocks);
            }
            PeerResizeFixture disposed = new PeerResizeFixture();
            assertThat(disposed.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
            disposed.failure = "DISPOSED";
            assertThat(disposed.geometry.resizePeer(1904, 1017)).isFalse();
            assertThat(disposed.operations).isEmpty();
            assertThat(disposed.cachedSizes).isEmpty();
            verify(disposed.frame, times(0)).addNotify();
        });
    }

    @Test
    public void cachedSizeUpdateFailureClosesTheSingleResizeAllowance() throws Exception {
        onEdt(() -> {
            PeerResizeFixture f = new PeerResizeFixture();
            assertThat(f.geometry.preflightPeerResize(principalTarget()).ready).isTrue();
            f.failure = "CACHED_SIZE";
            assertThat(f.geometry.resizePeer(1904, 1017)).isFalse();
            assertThat(f.operations).containsExactly("XResizeWindow 100 1902 978", "XSync");
            assertThat(f.cachedSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(f.locks).isEqualTo(2);
            assertThat(f.unlocks).isEqualTo(2);
            assertThat(f.locked).isFalse();
            f.failure = "";
            assertThat(f.geometry.resizePeer(1904, 1017)).isFalse();
            assertThat(f.operations).hasSize(2);
            assertThat(f.cachedSizes).hasSize(1);
        });
    }

    private static void assertRequiredModuleAccess() {
        Module desktop = Frame.class.getModule();
        Module testModule = FrameResynchronizerTest.class.getModule();
        assertThat(desktop.isExported("sun.awt", testModule)).isTrue();
        assertThat(desktop.isOpen("sun.awt.X11", testModule)).isTrue();
    }

    private static final class PeerResizeFixture implements FrameResynchronizer.PeerResizeAccess {
        final JFrame frame = mock(JFrame.class);
        final FrameResynchronizer.LiveGeometryAccess geometry = new FrameResynchronizer.LiveGeometryAccess(frame, this);
        final List<String> operations = new ArrayList<>();
        final List<Dimension> cachedSizes = new ArrayList<>();
        Object currentPeer = new Object();
        String failure = "";
        long shell = 100;
        AffineTransform transform = new AffineTransform();
        long[] extentValues = {1, 1, 34, 5};
        FrameResynchronizer.PropertyPayload propertyOverride;
        boolean invalidScaleUp;
        boolean locked;
        int locks;
        int unlocks;
        int contextReads;
        int scaleUpCalls;

        PeerResizeFixture() {
            when(frame.isDisplayable()).thenReturn(true);
        }

        private void check(String operation) {
            if (failure.equals(operation)) throw new IllegalStateException(operation);
        }

        @Override public boolean isX11Toolkit() { return !failure.equals("NOT_X11"); }
        @Override public void resolveMethods() { check("PREPARE"); }
        @Override public void lock() {
            check("LOCK");
            assertThat(locked).isFalse();
            locked = true;
            locks++;
        }
        @Override public void unlock() {
            assertThat(locked).isTrue();
            locked = false;
            unlocks++;
            check("UNLOCK");
        }
        @Override public Object peer(java.awt.Component component) {
            assertThat(locked).isTrue();
            check("PEER");
            return failure.equals("NULL_PEER") ? null : currentPeer;
        }
        @Override public boolean disposed(Object peer) { check("DISPOSED_ACCESS"); return failure.equals("DISPOSED"); }
        @Override public long shell(Object peer) { check("SHELL"); return failure.equals("ZERO_SHELL") ? 0 : shell; }
        @Override public long display() { check("DISPLAY"); return failure.equals("NO_DISPLAY") ? 0 : 1; }
        @Override public AffineTransform transform(Object peer) {
            check("TRANSFORM");
            return failure.equals("UNSUPPORTED_TRANSFORM") ? AffineTransform.getShearInstance(1, 0) : transform;
        }
        @Override public FrameResynchronizer.PropertyPayload extents(long display, long shell) {
            assertThat(locked).isTrue();
            contextReads++;
            check("EXTENTS");
            if (failure.equals("CONTEXT_CHANGED")) currentPeer = new Object();
            if (propertyOverride != null) return propertyOverride;
            return new FrameResynchronizer.PropertyPayload(0,
                    failure.equals("BAD_EXTENTS") ? 7 : X11.XA_CARDINAL.longValue(), 32, 4, 0,
                    true, NativeLong.SIZE, nativeSlots(NativeLong.SIZE, extentValues));
        }
        @Override public int scaleUp(Object peer, int value) {
            scaleUpCalls++;
            assertThat(peer).isSameAs(currentPeer);
            return invalidScaleUp ? 0 : (int) Math.round(value * transform.getScaleX());
        }
        @Override public void resize(long display, long shell, int width, int height) {
            assertThat(locked).isTrue();
            operations.add("XResizeWindow " + shell + " " + width + " " + height);
        }
        @Override public void sync(long display) {
            assertThat(locked).isTrue();
            operations.add("XSync");
        }
        @Override public void setSize(java.awt.Component component, int width, int height) {
            assertThat(locked).isTrue();
            assertThat(component).isSameAs(frame);
            assertThat(operations).hasSize(2);
            assertThat(operations.get(1)).isEqualTo("XSync");
            cachedSizes.add(new Dimension(width, height));
            check("CACHED_SIZE");
        }
    }

    @Test
    public void changedShellDuringInterRequestStillUsesSingleSizeOnlyCleanup() throws Exception {
        onEdt(() -> assertInterRequestAbortCrossCases("changed shell"));
    }

    @Test
    public void changedTransformDuringInterRequestStillUsesSingleSizeOnlyCleanup() throws Exception {
        onEdt(() -> assertInterRequestAbortCrossCases("changed transform"));
    }

    @Test
    public void unavailableNativePositionDuringInterRequestStillUsesSingleSizeOnlyCleanup() throws Exception {
        onEdt(() -> assertInterRequestAbortCrossCases("unavailable native position"));
    }

    private static void assertInterRequestAbortCrossCases(final String cause) {
        final String[] widthCases = {
                "stale AWT position while native position moved",
                "original AWT width while native width is intermediate",
                "ordinary width increase",
                "maximum-width decrease"
        };
        for (int widthCase = 0; widthCase < widthCases.length; widthCase++) {
            final int originalWidth = widthCase == 3 ? Integer.MAX_VALUE : 1904;
            final PrincipalHarness h = PrincipalHarness.create();
            h.frameBounds = new Rectangle(227, 180, originalWidth, 1017);
            h.legacyNativeBounds = new Rectangle(h.frameBounds);
            h.nativeClientWidth = originalWidth - 2;
            h.nativeOuter = new Rectangle(h.frameBounds);
            final int selectedWidthCase = widthCase;
            h.afterBoundsRequest = () -> {
                if (selectedWidthCase == 0) {
                    h.staleAwtRoot = new Point(228, 214);
                    h.setNativePosition(new Point(428, 314));
                }
                else if (selectedWidthCase == 1) {
                    h.frameBounds.width = originalWidth;
                }
                else if (selectedWidthCase == 2) {
                    h.frameBounds.width = originalWidth + 2;
                }
                else {
                    h.frameBounds.width = Integer.MAX_VALUE - 2;
                }
                if (cause.equals("changed shell")) {
                    h.nativeShell = 101;
                }
                else if (cause.equals("changed transform")) {
                    h.transform = AffineTransform.getScaleInstance(2, 2);
                }
                else {
                    h.queueNative(sampleWithoutPosition());
                    h.queueNative(sampleWithoutPosition());
                }
            };
            h.restore();
            h.advanceMillis(200);

            final Point expectedPosition = selectedWidthCase == 0
                    ? new Point(428, 314) : new Point(228, 214);
            assertInterRequestAbortFixture(h, cause + " / " + widthCases[widthCase],
                    originalWidth, expectedPosition);
        }
    }

    private static void assertInterRequestAbortFixture(final PrincipalHarness h, final String label) {
        assertInterRequestAbortFixture(h, label, 1904, new Point(228, 214));
    }

    private static void assertInterRequestAbortFixture(final PrincipalHarness h, final String label,
            final int originalWidth, final Point expectedPosition) {
        assertThat(h.boundsRequests).as(label + " first request").hasSize(1);
        org.assertj.core.api.SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(h.peerResizeCalls).as(label + " resize calls").isEqualTo(1);
            softly.assertThat(h.peerSizes).as(label + " size-only cleanup")
                    .containsExactly(new Dimension(originalWidth, 1017));
            softly.assertThat(h.nativeOuter.width).as(label + " final native width").isEqualTo(originalWidth);
            softly.assertThat(h.nativeOuter.height).as(label + " final native height").isEqualTo(1017);
            softly.assertThat(h.nativeClientOrigin()).as(label + " current legitimate position")
                    .isEqualTo(expectedPosition);
        });
        assertThat(h.validationCalls).as(label + " validation").isEqualTo(1);
        assertThat(h.nativeReads).as(label + " no post-pair triple").isEqualTo(8);
        assertThat(h.awtSnapshots).as(label + " complete triples").isEqualTo(4);
        assertThat(h.legacyBoundsRequests).as(label + " legacy requests").isEmpty();
        assertThat(h.listener.originDiagnostics().active).as(label + " closed").isFalse();
        assertThat(h.listener.originDiagnostics().timerPending).as(label + " timer").isFalse();
        assertThat(h.pendingOriginCallbacks()).as(label + " callbacks").isZero();

        final PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
        h.advanceMillis(200);
        h.deliverComponentEvents();
        h.deliverStoppedCallbacks();
        assertThat(h.snapshotCounts()).as(label + " closed counts").isEqualTo(closedCounts);
    }

    @Test
    public void firstRequestExceptionStillSpendsSingleSizeOnlyAllowanceBeforeClosing() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.afterBoundsRequest = () -> { throw new IllegalStateException("first request failed after sending"); };
            h.restore();
            h.advanceMillis(200);
            org.assertj.core.api.SoftAssertions.assertSoftly(softly -> {
                softly.assertThat(h.peerResizeCalls).isEqualTo(1);
                softly.assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
                softly.assertThat(h.nativeOuter.width).as("exception cleanup final native width").isEqualTo(1904);
            });
            assertThat(h.validationCalls).isEqualTo(1);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("PAIR_FAILED");
            assertThat(h.listener.originTrace()).extracting(entry -> entry.kind)
                    .endsWith("PEER_SIZE_REQUEST", "CLOSE");
            assertThat(h.nativeReads).isEqualTo(6);
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void interRequestMovementClosesOnlyAfterSizeOnlyCleanup() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.afterBoundsRequest = () -> h.nativeClientX += 100;
            h.restore();
            h.advanceMillis(200);
            org.assertj.core.api.SoftAssertions.assertSoftly(softly -> {
                softly.assertThat(h.peerResizeCalls).isEqualTo(1);
                softly.assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
                softly.assertThat(h.nativeOuter.width).as("movement cleanup final native width").isEqualTo(1904);
            });
            assertThat(h.nativeOuter.x).isEqualTo(327);
            assertThat(h.validationCalls).isEqualTo(1);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("DISTINCT_MOVEMENT");
            assertThat(h.listener.originTrace()).extracting(entry -> entry.kind)
                    .endsWith("PEER_SIZE_REQUEST", "CLOSE");
            assertThat(h.nativeReads).isEqualTo(8);
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void nativePeerSizeContextQueriesExtentsWithoutOriginOrGeometryReads() throws Exception {
        onEdt(() -> {
            PropertyFixture property = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 1, 1, 34, 5);
            NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(property);
            RecordingPeerResizeAccess access = new RecordingPeerResizeAccess() {
                @Override X11 nativeX11() {
                    return nativeFixture.x11;
                }
            };
            FrameResynchronizer.PropertyPayload payload;
            try {
                access.resolveMethods();
                access.lock();
                try {
                    payload = access.extents(Pointer.nativeValue(nativeFixture.displayMemory), 100);
                }
                finally {
                    access.unlock();
                }
            }
            catch (Exception failure) {
                throw new AssertionError(failure);
            }
            assertThat(FrameResynchronizer.decodeStrictExtents(payload)).containsExactly(1, 1, 34, 5);
            assertThat(access.contextReads).isEqualTo(1);
            assertThat(access.locks).isEqualTo(1);
            assertThat(access.unlocks).isEqualTo(1);
            assertThat(access.operations).isEmpty();
            verify(nativeFixture.x11).XInternAtom(nativeFixture.display, "_NET_FRAME_EXTENTS", false);
            verify(nativeFixture.x11).XGetWindowProperty(eq(nativeFixture.display), any(X11.Window.class),
                    eq(nativeFixture.propertyAtom), any(NativeLong.class), any(NativeLong.class), eq(false),
                    any(X11.Atom.class), any(X11.AtomByReference.class), any(IntByReference.class),
                    any(NativeLongByReference.class), any(NativeLongByReference.class), any(PointerByReference.class));
            verify(nativeFixture.x11).XFree(property.rawPointer);
            org.mockito.Mockito.verifyNoMoreInteractions(nativeFixture.x11);
        });
    }

    @Test
    public void realPeerPreflightRejectsEachMissingOrDeniedReflectiveMethod() throws Exception {
        onEdt(() -> {
            assertRequiredModuleAccess();
            for (String name : Arrays.asList("awtLock", "awtUnlock", "getComponentAccessor", "getPeer", "setSize",
                    "getShell", "isDisposed", "getDisplay", "getGraphicsConfiguration", "scaleUp", "XResizeWindow", "XSync")) {
                for (boolean denyAccess : new boolean[] {false, true}) {
                    JFrame frame = mock(JFrame.class);
                    RecordingPeerResizeAccess access = new RecordingPeerResizeAccess();
                    access.blockedMethod = name;
                    access.denyAccess = denyAccess;
                    FrameResynchronizer.LiveGeometryAccess geometry = new FrameResynchronizer.LiveGeometryAccess(frame, access);
                    FrameResynchronizer.PeerResizePreflight result = geometry.preflightPeerResize(principalTarget());
                    assertThat(result.ready).as(name + " access denied=" + denyAccess).isFalse();
                    assertThat(result.reason).isEqualTo("REFLECTION_UNAVAILABLE");
                    assertThat(geometry.resizePeer(1904, 1017)).isFalse();
                    assertThat(access.operations).isEmpty();
                    assertThat(access.locks).isZero();
                    assertThat(access.unlocks).isZero();
                    assertThat(access.contextReads).isZero();
                    verify(frame, times(0)).addNotify();
                }
            }
        });
    }

    private static class RecordingPeerResizeAccess extends FrameResynchronizer.ReflectivePeerResizeAccess {
        final List<String> operations = new ArrayList<>();
        String blockedMethod;
        boolean denyAccess;
        int locks;
        int unlocks;
        int contextReads;

        @Override java.lang.reflect.Method method(String owner, String name, Class<?>... parameters) throws Exception {
            if (name.equals(blockedMethod)) {
                if (denyAccess) throw new IllegalAccessException(name);
                throw new NoSuchMethodException(name);
            }
            return super.method(owner, name, parameters);
        }
        @Override public void lock() throws Exception { super.lock(); locks++; }
        @Override public void unlock() throws Exception { try { super.unlock(); } finally { unlocks++; } }
        @Override public FrameResynchronizer.PropertyPayload extents(long display, long shell) {
            contextReads++;
            return super.extents(display, shell);
        }
        @Override public void resize(long display, long shell, int width, int height) throws Exception {
            operations.add("XResizeWindow " + shell + " " + width + " " + height);
            super.resize(display, shell, width, height);
        }
        @Override public void sync(long display) throws Exception {
            operations.add("XSync");
            super.sync(display);
        }
    }

    private static long originTimerDelay(final PrincipalHarness harness) {
        for (PrincipalHarness.Handle callback : harness.originCallbacks) {
            if (!callback.cancelled && !callback.invoked) {
                return (callback.dueAt - harness.now) / 1_000_000L;
            }
        }
        return -1;
    }

    private static final class NotificationStep {
        final String description;
        final int oldState;
        final int newState;
        final int actualState;
        final boolean expectedAcceptedEdge;
        final int expectedLegacyReads;
        final int expectedLegacyRequests;

        NotificationStep(final String description, final int oldState, final int newState,
                final int actualState, final boolean expectedAcceptedEdge,
                final int expectedLegacyReads, final int expectedLegacyRequests) {
            this.description = description;
            this.oldState = oldState;
            this.newState = newState;
            this.actualState = actualState;
            this.expectedAcceptedEdge = expectedAcceptedEdge;
            this.expectedLegacyReads = expectedLegacyReads;
            this.expectedLegacyRequests = expectedLegacyRequests;
        }
    }

    private static void deliverNotificationSequence(final PrincipalHarness h,
            final NotificationStep... steps) {
        for (NotificationStep step : steps) {
            int readsBefore = h.legacyNativeReads;
            int requestsBefore = h.legacyBoundsRequests.size();
            h.deliverNotification(step.oldState, step.newState, step.actualState,
                    step.expectedAcceptedEdge);
            assertThat(h.legacyNativeReads - readsBefore).as(step.description + " "
                    + h.notificationDiagnostics).isEqualTo(step.expectedLegacyReads);
            assertThat(h.legacyBoundsRequests.size() - requestsBefore).as(step.description + " "
                    + h.notificationDiagnostics).isEqualTo(step.expectedLegacyRequests);
        }
    }

    @Test
    public void isFullRestoreRequiresUniconifiedFullMaximizeAndNormalActualState() {
        assertThat(FrameResynchronizer.isFullRestore(
                Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL)).isTrue();
        assertThat(FrameResynchronizer.isFullRestore(
                Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, Frame.NORMAL, Frame.NORMAL)).isFalse();
        assertThat(FrameResynchronizer.isFullRestore(
                Frame.MAXIMIZED_HORIZ, Frame.NORMAL, Frame.NORMAL)).isFalse();
        assertThat(FrameResynchronizer.isFullRestore(
                Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.MAXIMIZED_BOTH)).isFalse();
    }

    @Test
    public void firstRestoreAfterStartupMaximizeIsAcceptedWithOrWithoutWindowOpened() throws Exception {
        onEdt(() -> {
            assertFirstRestoreAfterMaximizedInstall(false);
            assertFirstRestoreAfterMaximizedInstall(true);
        });
    }

    private static void assertFirstRestoreAfterMaximizedInstall(final boolean deliverOpened) {
        PrincipalHarness h = PrincipalHarness.create();
        Rectangle screen = new Rectangle(PRIMARY_SCREEN);
        Rectangle staleAwtBounds = new Rectangle(227, 180, 1904, 1017);
        Rectangle currentNativeBounds = new Rectangle(800, 240, 1904, 1017);
        h.actualState = Frame.MAXIMIZED_BOTH;
        h.frameBounds = screen;
        h.legacyNativeBounds = new Rectangle(screen);
        if (deliverOpened) {
            h.deliverWindowOpened();
        }
        h.frameBounds = staleAwtBounds;
        h.legacyNativeBounds = currentNativeBounds;

        h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);

        assertThat(h.legacyBoundsRequests).as(h.notificationDiagnostics.toString())
                .containsExactly(currentNativeBounds);
        assertThat(h.nativeReads).isEqualTo(deliverOpened ? 3 : 2);
    }

    @Test
    public void fullRestoreUsesImmediateSecondNativeLegacyBoundsBeforeAnyLegacyRead() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle immediateLegacyBounds = new Rectangle(800, 240, 1904, 1017);
            Rectangle unrelatedLegacyBounds = new Rectangle(1200, 300, 1904, 1017);
            FrameResynchronizer.NativeSample immediate = new FrameResynchronizer.NativeSample(
                    immediateLegacyBounds, 100, 1, 228, 214, 1902, 978,
                    new long[] { 1, 1, 34, 5 }, true, new AffineTransform(),
                    new Point(228, 214), new Dimension(1902, 978), new int[] { 1, 1, 34, 5 },
                    new Rectangle(227, 180, 1904, 1017), null);
            h.legacyNativeBounds = unrelatedLegacyBounds;
            h.queueNative(immediate);
            h.queueNative(immediate);

            h.restore();

            assertThat(h.legacyNativeReads).isZero();
            assertThat(h.legacyBoundsRequests).containsExactly(immediateLegacyBounds);
            assertThat(h.nativeReads).isEqualTo(2);
            assertThat(h.awtSnapshots).isEqualTo(1);
        });
    }

    @Test
    public void fullRestoreDefersWhenNativeGeometryHasTransientDimensions() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle rememberedBounds = new Rectangle(227, 180, 1904, 1017);
            h.frameBounds = new Rectangle(427, 280, 1904, 1017);
            h.staleAwtRoot = new Point(428, 314);
            h.awtRoot = new Point(428, 314);
            h.legacyNativeBounds = new Rectangle(427, 280, 2004, 1017);
            h.nativeClientX = 428;
            h.nativeClientY = 314;
            h.nativeClientWidth = 2002;
            h.rememberNormalBounds(rememberedBounds);

            h.restore();

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.frameBounds).isEqualTo(new Rectangle(427, 280, 1904, 1017));
        });
    }

    @Test
    public void fullRestoreDefersTransientDimensionsEvenWhenNativeBoundsMatchRememberedBounds() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle nativeBounds = new Rectangle(427, 280, 2004, 1017);
            h.frameBounds = new Rectangle(227, 180, 1904, 1017);
            h.legacyNativeBounds = new Rectangle(nativeBounds);
            h.nativeClientX = 428;
            h.nativeClientY = 314;
            h.nativeClientWidth = 2002;
            h.rememberNormalBounds(nativeBounds);

            h.restore();

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.frameBounds).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
            assertThat(h.listener.originDiagnostics().remaining).isEqualTo(10);
            assertThat(h.pendingOriginCallbacks()).isEqualTo(1);
        });
    }

    @Test
    public void fullRestoreKeepsRememberedBoundsFallbackWhenNativeOuterBoundsAreUnavailable() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle rememberedBounds = new Rectangle(227, 180, 1904, 1017);
            h.frameBounds = new Rectangle(427, 280, 1904, 1017);
            h.legacyNativeBounds = null;
            h.rememberNormalBounds(rememberedBounds);

            h.restore();

            assertThat(h.legacyBoundsRequests).containsExactly(rememberedBounds);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.frameBounds).isEqualTo(rememberedBounds);
        });
    }

    @Test
    public void fullRestoreStartsOriginObservationWithoutComponentEvent() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            assertThat(h.nativeReads).isEqualTo(2);
            assertThat(h.awtSnapshots).isEqualTo(1);
            assertThat(originTimerDelay(h)).isEqualTo(200);
            int nativeReads = h.nativeReads;
            int legacyReads = h.legacyNativeReads;
            FrameResynchronizer.OriginDiagnostics beforeComponentEvents = h.listener.originDiagnostics();
            h.deliverLegacyTimers();
            h.deliverComponentEvents();
            assertThat(h.nativeReads).isEqualTo(nativeReads);
            assertThat(h.legacyNativeReads).isGreaterThan(legacyReads);
            assertThat(h.listener.originDiagnostics().originGeneration)
                    .isEqualTo(beforeComponentEvents.originGeneration);
            assertThat(h.listener.originDiagnostics().observations)
                    .isEqualTo(beforeComponentEvents.observations);
            assertThat(originTimerDelay(h)).isEqualTo(200);
            int legacyReadsBeforeOriginTimer = h.legacyNativeReads;
            h.throwAwtSnapshot = true;
            h.advanceMillis(200);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReadsBeforeOriginTimer);
            FrameResynchronizer.OriginDiagnostics afterOriginTimer = h.listener.originDiagnostics();
            int originReadsAfterTimer = h.nativeReads;
            h.deliverLegacyTimers();
            assertThat(h.nativeReads).isEqualTo(originReadsAfterTimer);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(afterOriginTimer.observations);
            assertThat(h.listener.originDiagnostics().originGeneration).isEqualTo(afterOriginTimer.originGeneration);
            assertThat(originTimerDelay(h)).isEqualTo(200);
        });
    }

    @Test
    public void fullRestoreRequiresTwoStableTicksBeforeFinalConvergenceCheck() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(h.nativeClientX, h.nativeClientY);
            h.restore();

            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
            h.advanceMillis(199);
            assertThat(h.nativeReads).isEqualTo(2);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);

            h.advanceMillis(1);

            FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
            assertThat(diagnostics.observations).isEqualTo(3);
            assertThat(diagnostics.active).isFalse();
            assertThat(diagnostics.timerPending).isFalse();
            assertThat(diagnostics.closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.nativeReads).isEqualTo(6);
            assertThat(h.awtSnapshots).isEqualTo(3);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.preflightCalls).isZero();
            assertThat(h.peerSizes).isEmpty();

            Object counts = h.snapshotCounts();
            int geometryReads = h.geometryReads;
            int lifecycleReads = h.lifecycleStatusReads;
            int legacyReads = h.legacyNativeReads;
            int preflightCalls = h.preflightCalls;
            int resizeContextReads = h.resizeContextReads;
            int operationCount = h.peerOperationOrder.size();
            h.deliverStoppedCallbacks();
            assertThat(h.snapshotCounts()).isEqualTo(counts);
            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.lifecycleStatusReads).isEqualTo(lifecycleReads);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReads);
            assertThat(h.preflightCalls).isEqualTo(preflightCalls);
            assertThat(h.resizeContextReads).isEqualTo(resizeContextReads);
            assertThat(h.peerOperationOrder).hasSize(operationCount);
        });
    }

    @Test
    public void onePixelStaleLogicalRootRequiresEffectivePair() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            h.advanceMillis(200);

            FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
            assertThat(diagnostics.observations).isEqualTo(5);
            assertThat(diagnostics.active).isFalse();
            assertThat(diagnostics.timerPending).isFalse();
            assertThat(diagnostics.closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(diagnostics.repairAttempts).isEqualTo(1);
            assertThat(diagnostics.requests).isEqualTo(2);
            assertThat(h.boundsRequests).containsExactly(new Rectangle(227, 180, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.preflightCalls).isEqualTo(1);
            assertThat(h.listener.originTrace()).extracting(entry -> entry.kind)
                    .contains("NATIVE_1", "AWT", "NATIVE_2", "PREFLIGHT", "BOUNDS_REQUEST", "PEER_SIZE_REQUEST");
        });
    }

    @Test
    public void permanentlyUnavailableOriginConsumesExactlyElevenTriples() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.nativeShell = 0;
            h.restore();
            for (int tick = 0; tick < 10; tick++) {
                h.advanceMillis(200);
            }

            FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
            assertThat(diagnostics.observations).isEqualTo(11);
            assertThat(diagnostics.remaining).isZero();
            assertThat(diagnostics.active).isFalse();
            assertThat(diagnostics.timerPending).isFalse();
            assertThat(diagnostics.closureReason).isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
            assertThat(h.nativeReads).isEqualTo(22);
            assertThat(h.awtSnapshots).isEqualTo(11);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.listener.originTrace()).hasSizeLessThanOrEqualTo(64);

            h.deliverComponentEvents();
            Object counts = h.snapshotCounts();
            int geometryReads = h.geometryReads;
            int lifecycleReads = h.lifecycleStatusReads;
            int legacyReads = h.legacyNativeReads;
            int preflightCalls = h.preflightCalls;
            int resizeContextReads = h.resizeContextReads;
            int operationCount = h.peerOperationOrder.size();
            h.deliverStoppedCallbacks();
            assertThat(h.snapshotCounts()).isEqualTo(counts);
            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.lifecycleStatusReads).isEqualTo(lifecycleReads);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReads);
            assertThat(h.preflightCalls).isEqualTo(preflightCalls);
            assertThat(h.resizeContextReads).isEqualTo(resizeContextReads);
            assertThat(h.peerOperationOrder).hasSize(operationCount);
        });
    }

    @Test
    public void selfGeneratedWidthEventsDuringRepairKeepOneActiveEpisode() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            List<Integer> deliveredWidths = new ArrayList<>();
            long[] generation = new long[1];
            h.afterBoundsRequest = () -> {
                assertThat(h.frameBounds.width).isEqualTo(1905);
                assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
                assertActiveWidthEventsPreserveEpisode(h, generation[0], deliveredWidths);
            };
            h.onValidation = () -> {
                assertThat(h.frameBounds.width).isEqualTo(1904);
                assertThat(h.listener.originDiagnostics().observations).isEqualTo(4);
                assertActiveWidthEventsPreserveEpisode(h, generation[0], deliveredWidths);
            };
            h.restore();
            generation[0] = h.listener.originDiagnostics().originGeneration;

            h.advanceMillis(200);

            assertThat(deliveredWidths).containsExactly(1905, 1904);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(5);
            assertThat(h.listener.originDiagnostics().repairAttempts).isEqualTo(1);
            assertThat(h.listener.originDiagnostics().requests).isEqualTo(2);
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.nativeReads).isEqualTo(10);
            assertThat(h.awtSnapshots).isEqualTo(5);
            assertThat(h.boundsRequests).containsExactly(new Rectangle(227, 180, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isZero();
            PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
            h.deliverComponentEvents();
            h.deliverStoppedCallbacks();
            h.advanceMillis(2000);
            assertThat(h.snapshotCounts()).isEqualTo(closedCounts);
        });
    }

    @Test
    public void delayedWidthEventsDuringUnavailableEpisodeCannotReplenishItsBudget() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.nativeShell = 0;
            h.restore();
            long generation = h.listener.originDiagnostics().originGeneration;
            List<Integer> deliveredWidths = new ArrayList<>();
            for (int tick = 0; tick < 10; tick++) {
                for (int width : new int[] { 1905, 1904 }) {
                    h.frameBounds.width = width;
                    assertActiveWidthEventsPreserveEpisode(h, generation, deliveredWidths);
                }
                h.advanceMillis(200);
            }
            assertThat(deliveredWidths).hasSize(20).containsOnly(1905, 1904);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(11);
            assertThat(h.listener.originDiagnostics().remaining).isZero();
            assertThat(h.listener.originDiagnostics().closureReason)
                    .isEqualTo("OBSERVATION_BUDGET_EXHAUSTED");
            assertThat(h.nativeReads).isEqualTo(22);
            assertThat(h.awtSnapshots).isEqualTo(11);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isZero();
            PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
            h.deliverComponentEvents();
            h.deliverStoppedCallbacks();
            h.advanceMillis(2000);
            assertThat(h.snapshotCounts()).isEqualTo(closedCounts);
        });
    }

    private static void assertActiveWidthEventsPreserveEpisode(final PrincipalHarness h,
            final long generation, final List<Integer> deliveredWidths) {
        FrameResynchronizer.OriginDiagnostics before = h.listener.originDiagnostics();
        assertThat(before.active).isTrue();
        assertThat(before.originGeneration).isEqualTo(generation);
        PrincipalHarness.CountSnapshot beforeCounts = h.snapshotCounts();
        deliveredWidths.add(h.frameBounds.width);
        for (int event = 0; event < 3; event++) {
            h.deliverComponentEvents();
        }
        FrameResynchronizer.OriginDiagnostics after = h.listener.originDiagnostics();
        assertThat(h.snapshotCounts()).isEqualTo(beforeCounts);
        assertThat(after.active).isTrue();
        assertThat(after.originGeneration).isEqualTo(generation);
        assertThat(after.observations).isEqualTo(before.observations);
        assertThat(after.remaining).isEqualTo(before.remaining);
        assertThat(after.repairAttempts).isEqualTo(before.repairAttempts);
        assertThat(after.timerPending).isEqualTo(before.timerPending);
        assertThat(h.pendingOriginCallbacks()).isEqualTo(before.timerPending ? 1 : 0);
    }

    @Test
    public void distinctNativeMovementRetiresOriginEpisodeAndItsTimer() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            Point movedClientOrigin = new Point(428, 314);
            h.queueNative(sampleAt(movedClientOrigin));
            h.queueNative(sampleAt(movedClientOrigin));

            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("DISTINCT_MOVEMENT");
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            assertThat(h.nativeReads).isEqualTo(4);
            assertThat(h.awtSnapshots).isEqualTo(2);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
        });
    }

    @Test
    public void fullRestoreWaitsForRememberedNormalGeometryBeforeRequalifyingRoot() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle maximizedOuter = new Rectangle(0, 0, 2240, 1400);
            Rectangle restoredOuter = new Rectangle(427, 280, 1904, 1017);
            Point maximizedClient = new Point(0, 28);
            Point restoredClient = new Point(428, 314);
            h.rememberNormalBounds(restoredOuter);
            h.actualState = Frame.MAXIMIZED_BOTH;
            h.screenBounds = new Rectangle[] { new Rectangle(0, 0, 2240, 1400) };
            h.frameBounds = new Rectangle(maximizedOuter);
            h.legacyNativeBounds = new Rectangle(maximizedOuter);
            h.nativeOuter = new Rectangle(maximizedOuter);
            h.nativeClientX = maximizedClient.x;
            h.nativeClientY = maximizedClient.y;
            h.nativeClientWidth = maximizedOuter.width;
            h.nativeClientHeight = maximizedOuter.height - 39;
            h.staleAwtRoot = new Point(maximizedClient);
            h.awtRoot = new Point(maximizedClient);

            h.restore();
            h.deliverComponentEvents();

            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().closureReason).isNull();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isEqualTo(1);

            h.nativeClientWidth = restoredOuter.width - 2;
            h.nativeClientHeight = restoredOuter.height - 39;
            h.setNativePosition(restoredClient);
            h.legacyNativeBounds = new Rectangle(restoredOuter);
            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            assertThat(h.legacyBoundsRequests).containsExactly(restoredOuter);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.frameBounds).isEqualTo(restoredOuter);

            h.advanceMillis(200);
            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
            assertThat(h.legacyBoundsRequests).containsExactly(restoredOuter);
            assertThat(h.boundsRequests).isEmpty();

            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.legacyBoundsRequests).containsExactly(restoredOuter);
            assertThat(h.boundsRequests).containsExactly(new Rectangle(427, 280, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeClientOrigin()).isEqualTo(restoredClient);
            assertThat(h.staleAwtRoot).isEqualTo(restoredClient);
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void restoreMovementWithinNativeSampleIsRequalifiedAtMatchingAwtBounds() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Point restoredClientOrigin = new Point(428, 314);
            h.restore();

            h.frameBounds = new Rectangle(427, 280, 1904, 1017);
            h.setNativePosition(restoredClientOrigin);
            h.queueNative(sampleAt(new Point(228, 214)));
            h.queueNative(sampleAt(restoredClientOrigin));
            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            assertThat(h.listener.originDiagnostics().closureReason).isNull();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isEqualTo(1);

            h.advanceMillis(200);
            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
            assertThat(h.boundsRequests).isEmpty();

            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.boundsRequests).containsExactly(new Rectangle(427, 280, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeClientOrigin()).isEqualTo(restoredClientOrigin);
            assertThat(h.staleAwtRoot).isEqualTo(restoredClientOrigin);
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void restoreMovementThatSettlesOnCurrentAwtBoundsStillRefreshesStaleRoot() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Point restoredClientOrigin = new Point(428, 314);
            Rectangle restoredOuterBounds = new Rectangle(427, 280, 1904, 1017);
            h.restore();

            h.frameBounds = new Rectangle(restoredOuterBounds);
            h.setNativePosition(restoredClientOrigin);
            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active)
                    .as("a settled native move to the current AWT bounds remains eligible for origin repair")
                    .isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            assertThat(h.listener.originDiagnostics().closureReason).isNull();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isEqualTo(1);

            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("ORIGIN_CONVERGED");
            assertThat(h.boundsRequests).containsExactly(new Rectangle(427, 280, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeClientOrigin()).isEqualTo(restoredClientOrigin);
            assertThat(h.staleAwtRoot).isEqualTo(restoredClientOrigin);
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void mixedContextTripleRetiresWhenFirstSampleMovedWithinRetainedContext() throws Exception {
        onEdt(() -> {
            for (boolean changedShell : new boolean[] { true, false }) {
                PrincipalHarness h = PrincipalHarness.create();
                h.restore();
                h.queueNative(sampleAt(new Point(428, 314)));
                h.queueNative(sampleAt(new Point(628, 414), changedShell ? 101 : 100,
                        changedShell ? new AffineTransform() : AffineTransform.getScaleInstance(2, 2)));

                h.advanceMillis(200);

                assertMovementHistoryClosed(h, 2);
            }
        });
    }

    @Test
    public void replacementContextPositionIsRetainedForLaterMovementDetection() throws Exception {
        onEdt(() -> {
            for (boolean changedShell : new boolean[] { true, false }) {
                PrincipalHarness h = PrincipalHarness.create();
                Point replacement = new Point(428, 314);
                long shell = changedShell ? 101 : 100;
                AffineTransform transform = changedShell ? new AffineTransform()
                        : AffineTransform.getScaleInstance(2, 2);
                h.restore();
                h.queueNative(sampleAt(replacement, shell, transform));
                h.queueNative(sampleAt(replacement, shell, transform));
                h.queueAwt(new FrameResynchronizer.AwtSnapshot(
                        new Rectangle(427, 280, 1904, 1017), new Point(628, 414), true));
                h.advanceMillis(200);
                assertThat(h.listener.originDiagnostics().active).isTrue();
                assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);

                Point moved = new Point(replacement.x + 1, replacement.y);
                h.queueNative(sampleAt(moved, shell, transform));
                h.queueNative(sampleAt(moved, shell, transform));
                h.advanceMillis(200);

                assertMovementHistoryClosed(h, 3);
            }
        });
    }

    private static void assertMovementHistoryClosed(final PrincipalHarness h, final int observations) {
        assertThat(h.listener.originDiagnostics().active).isFalse();
        assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("DISTINCT_MOVEMENT");
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(observations);
        assertThat(h.nativeReads).isEqualTo(observations * 2);
        assertThat(h.awtSnapshots).isEqualTo(observations);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
        assertThat(h.legacyBoundsRequests).isEmpty();
        assertThat(h.pendingOriginCallbacks()).isZero();
        PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
        h.deliverComponentEvents();
        h.deliverStoppedCallbacks();
        h.advanceMillis(2000);
        assertThat(h.snapshotCounts()).isEqualTo(closedCounts);
    }

    @Test
    public void movementFixtureMatrixRetiresMovedTargetsAndCleansCurrentPeer() throws Exception {
        onEdt(() -> {
            final Rectangle retiredA = new Rectangle(227, 180, 1904, 1017);
            final Point currentA = new Point(228, 214);
            final Point currentB = new Point(428, 314);

            PrincipalHarness firstTriple = PrincipalHarness.create();
            firstTriple.queueNative(sampleAt(currentA));
            firstTriple.queueNative(sampleAt(currentB));
            firstTriple.setNativePosition(currentB);
            firstTriple.restore();
            assertMovementFixture("first triple A then B", firstTriple, 1, 2, 1, 0,
                    null, "DISTINCT_MOVEMENT", currentB, retiredA);

            PrincipalHarness candidateThenMove = PrincipalHarness.create();
            candidateThenMove.restore();
            candidateThenMove.queueNative(sampleAt(currentA));
            candidateThenMove.queueNative(sampleAt(currentB));
            candidateThenMove.setNativePosition(currentB);
            candidateThenMove.advanceMillis(200);
            assertMovementFixture("candidate A then second triple A then B", candidateThenMove,
                    2, 4, 2, 0, null, "DISTINCT_MOVEMENT", currentB, retiredA);

            PrincipalHarness finalCheckMove = PrincipalHarness.create();
            finalCheckMove.restore();
            queueStableAThen(finalCheckMove, currentA, currentA, currentA, currentB);
            finalCheckMove.setNativePosition(currentB);
            finalCheckMove.advanceMillis(200);
            assertMovementFixture("two stable A ticks then final check A then B", finalCheckMove,
                    3, 6, 3, 0, null, "DISTINCT_MOVEMENT", currentB, retiredA);

            PrincipalHarness finalCheckB = PrincipalHarness.create();
            finalCheckB.restore();
            queueStableAThen(finalCheckB, currentA, currentA, currentB, currentB);
            finalCheckB.setNativePosition(currentB);
            finalCheckB.advanceMillis(200);
            assertMovementFixture("two stable A ticks then final check B then B", finalCheckB,
                    3, 6, 3, 0, null, "DISTINCT_MOVEMENT", currentB, retiredA);

            PrincipalHarness interRequestMove = PrincipalHarness.create();
            interRequestMove.afterBoundsRequest = () -> {
                interRequestMove.setNativePosition(currentB);
                interRequestMove.queueNative(sampleAt(currentA));
                interRequestMove.queueNative(sampleAt(currentB));
            };
            interRequestMove.restore();
            interRequestMove.advanceMillis(200);
            assertMovementFixture("first request at A then inter-request A then B", interRequestMove,
                    4, 8, 4, 1, new Dimension(1904, 1017), "DISTINCT_MOVEMENT", currentB, retiredA);

            PrincipalHarness intermediateWidth = PrincipalHarness.create();
            intermediateWidth.afterBoundsRequest = () -> intermediateWidth.frameBounds.width = 1904;
            intermediateWidth.restore();
            intermediateWidth.advanceMillis(200);
            assertMovementFixture("inter-request native W+1 while AWT W", intermediateWidth,
                    5, 10, 5, 1, new Dimension(1904, 1017), "ORIGIN_CONVERGED", currentA, retiredA);

            PrincipalHarness movedBeforeFirstSample = PrincipalHarness.create();
            movedBeforeFirstSample.frameBounds = new Rectangle(427, 280, 1904, 1017);
            movedBeforeFirstSample.legacyNativeBounds = new Rectangle(movedBeforeFirstSample.frameBounds);
            movedBeforeFirstSample.staleAwtRoot = new Point(currentA);
            movedBeforeFirstSample.setNativePosition(currentB);
            movedBeforeFirstSample.restore();
            movedBeforeFirstSample.advanceMillis(200);
            assertMovementFixture("move completed before first sample, B qualifies", movedBeforeFirstSample,
                    5, 10, 5, 1, new Dimension(1904, 1017), "ORIGIN_CONVERGED", currentB,
                    new Rectangle(427, 280, 1904, 1017));
        });
    }

    private static void queueStableAThen(final PrincipalHarness h, final Point... positions) {
        for (final Point position : positions) {
            h.queueNative(sampleAt(position));
        }
    }

    private static void assertMovementFixture(final String label, final PrincipalHarness h,
            final int observations, final int nativeReads, final int awtSnapshots,
            final int originRequests, final Dimension expectedPeerSize, final String closureReason,
            final Point expectedPosition, final Rectangle retiredA) {
        assertThat(h.listener.originDiagnostics().observations).as(label + " observations")
                .isEqualTo(observations);
        assertThat(h.nativeReads).as(label + " native reads").isEqualTo(nativeReads);
        assertThat(h.awtSnapshots).as(label + " AWT snapshots").isEqualTo(awtSnapshots);
        assertThat(h.boundsRequests).as(label + " origin requests").hasSize(originRequests);
        assertThat(h.originBoundsRequestsTo(retiredA)).as(label + " requests to retired A")
                .isZero();
        if (expectedPeerSize == null) {
            assertThat(h.peerSizes).as(label + " peer sizes").isEmpty();
        }
        else {
            assertThat(h.peerSizes).as(label + " peer sizes").containsExactly(expectedPeerSize);
        }
        assertThat(h.nativeOuter.width).as(label + " final native outer width").isEqualTo(1904);
        assertThat(h.nativeOuter.height).as(label + " final native outer height").isEqualTo(1017);
        assertThat(h.nativeClientOrigin()).as(label + " current native position")
                .isEqualTo(expectedPosition);
        assertThat(h.listener.originDiagnostics().closureReason).as(label + " closure")
                .isEqualTo(closureReason);
        assertThat(h.listener.originDiagnostics().active).as(label + " active").isFalse();
        assertThat(h.listener.originDiagnostics().timerPending).as(label + " timer").isFalse();
        assertThat(h.pendingOriginCallbacks()).as(label + " pending origin callbacks").isZero();
        assertThat(h.legacyBoundsRequests).as(label + " legacy requests").isEmpty();
        final PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
        h.advanceMillis(200);
        h.deliverComponentEvents();
        h.deliverStoppedCallbacks();
        assertThat(h.snapshotCounts()).as(label + " closed counts").isEqualTo(closedCounts);
    }

    @Test
    public void movementAfterFinalPreRequestRefusesPassingPlacementClaim() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.afterPreflight = () -> h.setNativePosition(new Point(428, 314));
            h.restore();
            h.advanceMillis(200);

            assertThat(h.boundsRequests).containsExactly(new Rectangle(227, 180, 1905, 1017));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeClientOrigin()).isEqualTo(new Point(428, 314));
            assertThat(h.listener.originDiagnostics().closureReason)
                    .isEqualTo("DISTINCT_MOVEMENT");
            assertThat(h.listener.originDiagnostics().closureReason)
                    .isNotEqualTo("ORIGIN_CONVERGED");
            assertThat(h.pendingOriginCallbacks()).isZero();
        });
    }

    @Test
    public void movementAfterInterRequestKeepsCurrentPositionWithoutCompensatingRequest() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.beforePeerResize = () -> h.setNativePosition(new Point(428, 314));
            h.restore();
            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().observations).isEqualTo(5);
            assertThat(h.nativeReads).isEqualTo(10);
            assertThat(h.awtSnapshots).isEqualTo(5);
            assertThat(h.boundsRequests).hasSize(1);
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeOuter.width).isEqualTo(1904);
            assertThat(h.nativeOuter.height).isEqualTo(1017);
            assertThat(h.nativeClientOrigin()).isEqualTo(new Point(428, 314));
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("DISTINCT_MOVEMENT");
            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().timerPending).isFalse();
            assertThat(h.pendingOriginCallbacks()).isZero();
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.validationCalls).isEqualTo(1);
            assertThat(h.peerOperationOrder).containsExactly(
                    "PREFLIGHT", "BOUNDS_REQUEST", "PEER_SIZE_REQUEST", "VALIDATE");
            PrincipalHarness.CountSnapshot closedCounts = h.snapshotCounts();
            assertThat(h.nativeOuter).isEqualTo(new Rectangle(427, 280, 1904, 1017));
            h.deliverComponentEvents();
            h.deliverStoppedCallbacks();
            h.advanceMillis(2000);
            assertThat(h.snapshotCounts()).isEqualTo(closedCounts);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(5);
        });
    }

    @Test
    public void disposedFrameDoesNotAffectAnotherFrameOriginEpisode() throws Exception {
        onEdt(() -> {
            PrincipalHarness disposed = PrincipalHarness.create();
            disposed.afterBoundsRequest = disposed::disposeHost;
            disposed.restore();
            disposed.advanceMillis(200);

            PrincipalHarness other = PrincipalHarness.create();
            other.restore();

            assertThat(disposed.peerSizes).isEmpty();
            assertThat(disposed.listener.originDiagnostics().closureReason).isEqualTo("PEER_DISPOSED");
            assertThat(other.listener.originDiagnostics().active).isTrue();
            assertThat(other.listener.originDiagnostics().observations).isEqualTo(1);
            assertThat(other.pendingOriginCallbacks()).isEqualTo(1);
        });
    }

    @Test
    public void changedNativeTransformInsideFirstTripleDefersUntilFreshStableTicks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.queueNative(sampleWithTransform(new AffineTransform()));
            h.queueNative(sampleWithTransform(AffineTransform.getScaleInstance(2, 2)));

            h.restore();

            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().closureReason).isNull();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
            assertThat(h.nativeReads).isEqualTo(2);
            assertThat(h.awtSnapshots).isEqualTo(1);
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.pendingOriginCallbacks()).isEqualTo(1);
        });
    }

    @Test
    public void changedShellAtFinalCheckDefersInsteadOfRetiringTheEpisode() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            h.queueNative(sampleAt(new Point(228, 214)));
            h.queueNative(sampleAt(new Point(228, 214)));
            h.queueNative(sampleAt(new Point(228, 214), 101, new AffineTransform()));
            h.queueNative(sampleAt(new Point(228, 214), 101, new AffineTransform()));

            h.advanceMillis(200);

            assertFinalContextChangeDefers(h);
        });
    }

    @Test
    public void changedTransformAtFinalCheckDefersInsteadOfRetiringTheEpisode() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            h.queueNative(sampleAt(new Point(228, 214)));
            h.queueNative(sampleAt(new Point(228, 214)));
            h.queueNative(sampleWithTransform(AffineTransform.getScaleInstance(2, 2)));
            h.queueNative(sampleWithTransform(AffineTransform.getScaleInstance(2, 2)));

            h.advanceMillis(200);

            assertFinalContextChangeDefers(h);
        });
    }

    private static void assertFinalContextChangeDefers(final PrincipalHarness h) {
        assertThat(h.listener.originDiagnostics().active).isTrue();
        assertThat(h.listener.originDiagnostics().closureReason).isNull();
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
        assertThat(h.listener.originDiagnostics().timerPending).isTrue();
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
        assertThat(h.pendingOriginCallbacks()).isEqualTo(1);
    }

    @Test
    public void unavailableFirstTripleMustRequalifyAfterGeometryReturns() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.throwNativeSampleAt = 1;
            h.restore();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);

            h.advanceMillis(200);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            assertThat(h.nativeReads).isEqualTo(4);

            h.advanceMillis(199);
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(2);
            h.throwNativeSampleAt = 7;
            h.advanceMillis(1);

            assertThat(h.listener.originDiagnostics().observations).isEqualTo(4);
            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.nativeReads).isEqualTo(8);
            assertThat(h.boundsRequests).isEmpty();
        });
    }

    @Test
    public void unavailableFinalCheckRequiresTwoFreshStableTicks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(h.nativeClientX, h.nativeClientY);
            h.restore();
            h.throwNativeSampleAt = 5;

            assertFinalCheckRequiresTwoFreshStableTicks(h);
        });
    }

    @Test
    public void unstableFinalCheckWithMatchingRootsRequiresTwoFreshStableTicks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(h.nativeClientX, h.nativeClientY);
            h.restore();
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithWiderClient());

            assertFinalCheckRequiresTwoFreshStableTicks(h);
        });
    }

    @Test
    public void outerMismatchedFinalCheckWithMatchingRootsRequiresTwoFreshStableTicks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(h.nativeClientX, h.nativeClientY);
            h.restore();
            h.queueAwt(new FrameResynchronizer.AwtSnapshot(h.frameBounds, h.staleAwtRoot, true));
            h.queueAwt(new FrameResynchronizer.AwtSnapshot(
                    new Rectangle(227, 180, 1905, 1017), h.staleAwtRoot, true));

            assertFinalCheckRequiresTwoFreshStableTicks(h);
        });
    }

    @Test
    public void changedFinalTargetWithMatchingRootsRequiresTwoFreshStableTicks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.staleAwtRoot = new Point(h.nativeClientX, h.nativeClientY);
            h.restore();
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithWiderClient());
            h.queueNative(sampleWithWiderClient());
            h.queueAwt(new FrameResynchronizer.AwtSnapshot(h.frameBounds, h.staleAwtRoot, true));
            h.queueAwt(new FrameResynchronizer.AwtSnapshot(
                    new Rectangle(227, 180, 1905, 1017), h.staleAwtRoot, true));

            assertFinalCheckRequiresTwoFreshStableTicks(h);
        });
    }

    private static FrameResynchronizer.NativeSample sampleWithWiderClient() {
        return new FrameResynchronizer.NativeSample(new Rectangle(227, 180, 1905, 1017),
                100, 1, 228, 214, 1903, 978, new long[] { 1, 1, 34, 5 }, true,
                new AffineTransform(), new Point(228, 214), new Dimension(1903, 978),
                new int[] { 1, 1, 34, 5 }, new Rectangle(227, 180, 1905, 1017), null);
    }

    private static void assertFinalCheckRequiresTwoFreshStableTicks(final PrincipalHarness h) {
        FrameResynchronizer.OriginDiagnostics admitted = h.listener.originDiagnostics();
        h.advanceMillis(200);

        FrameResynchronizer.OriginDiagnostics invalidated = h.listener.originDiagnostics();
        assertThat(invalidated.observations).isEqualTo(3);
        assertThat(invalidated.remaining).isEqualTo(8);
        assertThat(invalidated.originGeneration).isEqualTo(admitted.originGeneration);
        assertThat(invalidated.lifecycleGeneration).isEqualTo(admitted.lifecycleGeneration);
        assertThat(invalidated.active).as("invalid final check cannot converge").isTrue();
        assertThat(invalidated.timerPending).isTrue();
        assertThat(invalidated.closureReason).isNull();
        assertThat(h.nativeReads).isEqualTo(6);
        assertThat(h.awtSnapshots).isEqualTo(3);
        assertThat(h.peerOperationOrder).isEmpty();

        h.advanceMillis(199);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(3);
        h.advanceMillis(1);
        assertThat(h.listener.originDiagnostics().observations)
                .as("first fresh stable tick cannot reuse the rejected qualification").isEqualTo(4);
        assertThat(h.listener.originDiagnostics().remaining).isEqualTo(7);
        assertThat(h.listener.originDiagnostics().active).isTrue();
        assertThat(h.listener.originDiagnostics().timerPending).isTrue();
        assertThat(h.nativeReads).isEqualTo(8);
        assertThat(h.awtSnapshots).isEqualTo(4);
        assertThat(h.peerOperationOrder).isEmpty();

        h.advanceMillis(199);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(4);
        h.advanceMillis(1);
        FrameResynchronizer.OriginDiagnostics converged = h.listener.originDiagnostics();
        assertThat(converged.observations).as("second fresh tick needs its own final check").isEqualTo(6);
        assertThat(converged.remaining).isEqualTo(5);
        assertThat(converged.active).isFalse();
        assertThat(converged.timerPending).isFalse();
        assertThat(converged.closureReason).isEqualTo("ORIGIN_CONVERGED");
        assertThat(converged.repairAttempts).isZero();
        assertThat(converged.requests).isZero();
        assertThat(h.nativeReads).isEqualTo(12);
        assertThat(h.awtSnapshots).isEqualTo(6);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
        assertThat(h.preflightCalls).isZero();
        assertThat(h.peerOperationOrder).isEmpty();
    }

    @Test
    public void supersedingRestoreAndMaximizeRetirePriorOriginCallbacks() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            int readsAfterFirstEpisode = h.nativeReads;

            h.deliverNotification(Frame.NORMAL, Frame.MAXIMIZED_BOTH, Frame.MAXIMIZED_BOTH, true);
            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("STATE_NOT_NORMAL");
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(h.nativeReads).isEqualTo(readsAfterFirstEpisode + 2);

            Object counts = h.snapshotCounts();
            int geometryReads = h.geometryReads;
            int lifecycleReads = h.lifecycleStatusReads;
            int legacyReads = h.legacyNativeReads;
            int preflightCalls = h.preflightCalls;
            int resizeContextReads = h.resizeContextReads;
            int operationCount = h.peerOperationOrder.size();
            h.deliverStoppedCallbacks();
            assertThat(h.snapshotCounts()).isEqualTo(counts);
            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.lifecycleStatusReads).isEqualTo(lifecycleReads);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReads);
            assertThat(h.preflightCalls).isEqualTo(preflightCalls);
            assertThat(h.resizeContextReads).isEqualTo(resizeContextReads);
            assertThat(h.peerOperationOrder).hasSize(operationCount);
            assertThat(h.listener.originDiagnostics().active).isTrue();
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
        });
    }

    @Test
    public void iconificationPartialMaximizeAndNonX11DoNotStartOrRetainOriginEpisodes() throws Exception {
        onEdt(() -> {
            PrincipalHarness iconified = PrincipalHarness.create();
            iconified.restore();
            iconified.deliverNotification(Frame.NORMAL, Frame.ICONIFIED, Frame.ICONIFIED, true);
            assertThat(iconified.listener.originDiagnostics().active).isFalse();
            assertThat(iconified.listener.originDiagnostics().closureReason).isEqualTo("ICONIFIED");
            int iconifiedReads = iconified.nativeReads;
            iconified.deliverStoppedCallbacks();
            assertThat(iconified.nativeReads).isEqualTo(iconifiedReads);

            PrincipalHarness partial = PrincipalHarness.create();
            partial.restore();
            partial.deliverNotification(Frame.NORMAL, Frame.MAXIMIZED_HORIZ,
                    Frame.MAXIMIZED_HORIZ, true);
            assertThat(partial.listener.originDiagnostics().active).isFalse();
            assertThat(partial.listener.originDiagnostics().closureReason).isEqualTo("STATE_NOT_NORMAL");

            PrincipalHarness nonX11 = PrincipalHarness.create();
            nonX11.x11Toolkit = false;
            nonX11.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(nonX11.nativeReads).isZero();
            assertThat(nonX11.listener.originDiagnostics().active).isFalse();
            assertThat(nonX11.listener.originDiagnostics().observations).isZero();
        });
    }

    @Test
    public void actualStateLeavingNormalClosesBeforeAnotherOriginTriple() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            h.actualState = Frame.MAXIMIZED_BOTH;

            h.advanceMillis(200);

            assertThat(h.listener.originDiagnostics().active).isFalse();
            assertThat(h.listener.originDiagnostics().closureReason).isEqualTo("STATE_NOT_NORMAL");
            assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
            assertThat(h.nativeReads).isEqualTo(2);
            assertThat(h.awtSnapshots).isEqualTo(1);
        });
    }

    @Test
    public void originTraceRecordsEachSampleAtItsOwnMonotonicTime() throws Exception {
        onEdt(() -> assertOriginSampleTimestamps(false, false));
    }

    @Test
    public void originTraceStillTimesAllSamplesAfterNativeFailure() throws Exception {
        onEdt(() -> assertOriginSampleTimestamps(true, false));
    }

    @Test
    public void originTraceStillTimesAllSamplesAfterAwtFailure() throws Exception {
        onEdt(() -> assertOriginSampleTimestamps(false, true));
    }

    private static void assertOriginSampleTimestamps(final boolean failNative, final boolean failAwt) {
        PrincipalHarness h = new PrincipalHarness();
        // The clock exposes the acquisition phase. A post-triple logger sees only phase three.
        FrameResynchronizer.TimeSource clock = () -> 100L + 10L * h.observationOrder.size();
        h.listener = FrameResynchronizer.install(h.frame, h, h, clock);
        h.throwNativeSampleAt = failNative ? 1 : 0;
        h.throwAwtSnapshot = failAwt;

        h.restore();

        List<FrameResynchronizer.OriginTraceEntry> trace = h.listener.originTrace();
        assertThat(h.observationOrder).containsExactly("N1", "AWT", "N2");
        assertThat(trace).extracting(entry -> entry.kind).containsExactly("NATIVE_1", "AWT", "NATIVE_2");
        assertThat(trace).as("sample timestamps must be captured at each operation")
                .extracting(entry -> entry.nanos).containsExactly(100L, 110L, 120L);
        assertThat(trace.get(0).reason).isEqualTo(failNative ? "NATIVE_SAMPLE_UNAVAILABLE" : null);
        assertThat(trace.get(1).reason).isEqualTo(failAwt ? "AWT_SNAPSHOT_UNAVAILABLE" : null);
        assertThat(trace.get(2).nativeSample.shell).isEqualTo(100);
        assertThat(h.listener.originDiagnostics().observations).isEqualTo(1);
        assertThat(h.nativeReads).isEqualTo(2);
        assertThat(h.awtSnapshots).isEqualTo(1);
        assertThat(h.boundsRequests).isEmpty();
        assertThat(h.peerSizes).isEmpty();
    }

    @Test
    public void originDiagnosticsAndTraceReadsDoNotPerformGeometryWork() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.restore();
            int geometryReads = h.geometryReads;
            int nativeReads = h.nativeReads;
            int snapshots = h.awtSnapshots;

            FrameResynchronizer.OriginDiagnostics diagnostics = h.listener.originDiagnostics();
            List<FrameResynchronizer.OriginTraceEntry> trace = h.listener.originTrace();
            trace.get(0).nativeSample.extents[0] = 99;
            boolean immutable = false;
            try {
                trace.clear();
            }
            catch (UnsupportedOperationException expected) {
                immutable = true;
            }
            List<FrameResynchronizer.OriginTraceEntry> reread = h.listener.originTrace();

            assertThat(immutable).isTrue();
            assertThat(diagnostics.observations).isEqualTo(1);
            assertThat(reread.get(0).nativeSample.extents[0]).isEqualTo(1);
            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.nativeReads).isEqualTo(nativeReads);
            assertThat(h.awtSnapshots).isEqualTo(snapshots);
        });
    }

    @Test
    public void hiddenAndRecreatedPeersRearmRestoreHistoryOnlyAfterCurrentBarrier() throws Exception {
        onEdt(() -> {
            assertFreshRestoreAfterLifecycle(false);
            assertFreshRestoreAfterLifecycle(true);
        });
    }

    private static void assertFreshRestoreAfterLifecycle(final boolean recreatePeer) {
        PrincipalHarness h = PrincipalHarness.create();
        h.deliverWindowOpened();
        h.deliverNotification(Frame.NORMAL, Frame.MAXIMIZED_BOTH, Frame.MAXIMIZED_BOTH, true);
        h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
        h.legacyBoundsRequests.clear();
        h.frameBounds = new Rectangle(PRIMARY_SCREEN);
        h.legacyNativeBounds = new Rectangle(PRIMARY_SCREEN);

        int readsBeforeLifecycle = h.geometryReads;
        int statusReadsBeforeLifecycle = h.lifecycleStatusReads;
        int nativeReadsBeforeLifecycle = h.nativeReads;
        int legacyRequestsBeforeLifecycle = h.legacyBoundsRequests.size();
        h.actualVisible = false;
        if (recreatePeer) {
            h.actualDisplayable = false;
            h.deliverWindowClosed();
            h.nativeShell = 200;
            h.actualDisplayable = true;
        }
        else {
            h.deliverComponentHidden();
        }
        h.actualState = Frame.MAXIMIZED_BOTH;
        h.frameBounds = new Rectangle(PRIMARY_SCREEN);
        h.legacyNativeBounds = new Rectangle(PRIMARY_SCREEN);
        h.actualVisible = true;
        h.deliverComponentShown();
        h.deliverWindowOpened();
        Runnable currentBarrier = h.pendingBarrier(0);

        h.deliverNotification(Frame.NORMAL, Frame.MAXIMIZED_BOTH, Frame.MAXIMIZED_BOTH, true);
        h.deliverNotification(Frame.MAXIMIZED_BOTH,
                Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, Frame.MAXIMIZED_BOTH, true);
        int readsBeforeBarrier = h.geometryReads;
        int nativeReadsBeforeBarrier = h.nativeReads;
        int requestsBeforeBarrier = h.legacyBoundsRequests.size();
        int barriersBeforeRelease = h.barriers.size();

        Rectangle staleAwtBounds = new Rectangle(227, 180, 1904, 1017);
        Rectangle currentNativeBounds = new Rectangle(800, 240, 1904, 1017);
        h.frameBounds = staleAwtBounds;
        h.legacyNativeBounds = currentNativeBounds;
        h.runBarrier(currentBarrier);
        h.deliverNotification(Frame.NORMAL, Frame.NORMAL, Frame.NORMAL, false);
        h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);

        assertThat(h.legacyBoundsRequests).as(h.notificationDiagnostics.toString())
                .containsExactly(currentNativeBounds);
        assertThat(h.geometryReads).isGreaterThan(readsBeforeBarrier);
        assertThat(readsBeforeBarrier).isEqualTo(readsBeforeLifecycle);
        assertThat(h.lifecycleStatusReads).isGreaterThan(statusReadsBeforeLifecycle);
        assertThat(nativeReadsBeforeBarrier).isEqualTo(nativeReadsBeforeLifecycle);
        assertThat(h.nativeReads).isEqualTo(nativeReadsBeforeLifecycle + 2);
        assertThat(requestsBeforeBarrier).isEqualTo(legacyRequestsBeforeLifecycle);
        assertThat(barriersBeforeRelease).isEqualTo(1);
        assertThat(h.listener).isSameAs(h.rootPane.getClientProperty(FrameResynchronizer.class));
        assertThat(h.windowListeners).containsExactly(h.listener);

        int geometryReadsAfterRestore = h.geometryReads;
        int legacyReadsAfterRestore = h.legacyNativeReads;
        int requestsAfterRestore = h.legacyBoundsRequests.size();
        h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, false);
        assertThat(h.geometryReads).isEqualTo(geometryReadsAfterRestore);
        assertThat(h.legacyNativeReads).isEqualTo(legacyReadsAfterRestore);
        assertThat(h.legacyBoundsRequests).hasSize(requestsAfterRestore);
    }

    @Test
    public void staleLifecycleBarrierAndCancelledTimerCannotReadOrRearmANewerPeer() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.deliverWindowOpened();

            h.actualVisible = false;
            h.deliverComponentHidden();
            int readsAfterHide = h.geometryReads;
            int nativeReadsAfterHide = h.nativeReads;
            int cancelledTimersAfterHide = h.cancelledLegacyCallbacks();
            h.deliverStoppedCallbacks();
            assertThat(cancelledTimersAfterHide).isPositive();
            assertThat(h.geometryReads).isEqualTo(readsAfterHide);
            assertThat(h.nativeReads).isEqualTo(nativeReadsAfterHide);

            h.actualVisible = true;
            h.deliverComponentShown();
            Runnable obsoleteBarrier = h.pendingBarrier(0);

            h.actualVisible = false;
            h.deliverComponentHidden();
            h.actualVisible = true;
            h.deliverComponentShown();
            h.deliverComponentShown();
            h.deliverWindowOpened();
            h.deliverWindowOpened();
            Runnable currentBarrier = h.pendingBarrier(1);
            int geometryReads = h.geometryReads;
            int statusReads = h.lifecycleStatusReads;
            int nativeReads = h.nativeReads;
            int legacyRequests = h.legacyBoundsRequests.size();

            h.runBarrier(obsoleteBarrier);

            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.lifecycleStatusReads).isEqualTo(statusReads);
            assertThat(h.nativeReads).isEqualTo(nativeReads);
            assertThat(h.legacyBoundsRequests).hasSize(legacyRequests);
            assertThat(h.barriers).hasSize(1);

            h.frameBounds = new Rectangle(227, 180, 1904, 1017);
            h.legacyNativeBounds = new Rectangle(800, 240, 1904, 1017);
            h.runBarrier(currentBarrier);
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(h.legacyBoundsRequests)
                    .containsExactly(new Rectangle(800, 240, 1904, 1017));
            assertThat(h.listener).isSameAs(h.rootPane.getClientProperty(FrameResynchronizer.class));
        });
    }

    @Test
    public void barrierKeepsAdmissionDisarmedWhenTheFrameHasNoCurrentPeer() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.deliverWindowOpened();
            h.actualVisible = false;
            h.actualDisplayable = false;
            h.deliverWindowClosed();
            h.actualVisible = true;
            h.deliverComponentShown();
            h.deliverWindowOpened();
            Runnable obsoletePeerBarrier = h.pendingBarrier(0);
            h.actualDisplayable = false;
            h.runBarrier(obsoletePeerBarrier);
            assertThat(h.lifecycleStatusReads).isEqualTo(2);

            int geometryReads = h.geometryReads;
            int lifecycleStatusReads = h.lifecycleStatusReads;
            int legacyReads = h.legacyNativeReads;
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(h.geometryReads).isEqualTo(geometryReads);
            assertThat(h.lifecycleStatusReads).isEqualTo(lifecycleStatusReads);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReads);
            assertThat(h.legacyBoundsRequests).isEmpty();

            h.nativeShell = 200;
            h.actualDisplayable = true;
            h.deliverComponentShown();
            h.deliverWindowOpened();
            Runnable currentPeerBarrier = h.pendingBarrier(0);
            h.frameBounds = new Rectangle(227, 180, 1904, 1017);
            h.legacyNativeBounds = new Rectangle(800, 240, 1904, 1017);
            h.runBarrier(currentPeerBarrier);
            assertThat(h.lifecycleStatusReads).isEqualTo(4);
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(h.legacyBoundsRequests)
                    .containsExactly(new Rectangle(800, 240, 1904, 1017));
        });
    }

    @Test
    public void unchangedEventDoesNotAnchorTheFirstChangingNotification() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle staleAwtBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle currentNativeBounds = new Rectangle(800, 240, 1904, 1017);
            h.deliverNotification(Frame.NORMAL, Frame.NORMAL, Frame.NORMAL, false);
            h.frameBounds = staleAwtBounds;
            h.legacyNativeBounds = currentNativeBounds;

            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);

            assertThat(h.legacyBoundsRequests).as(h.notificationDiagnostics.toString())
                    .containsExactly(currentNativeBounds);
            assertThat(h.nativeReads).isEqualTo(2);
        });
    }

    @Test
    public void orderedQueuedEdgesAdvanceHistoryBeforeActualStateWork() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle rememberedBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle currentNativeBounds = new Rectangle(800, 240, 1904, 1017);
            h.frameBounds = new Rectangle(rememberedBounds);
            h.legacyNativeBounds = new Rectangle(rememberedBounds);

            deliverNotificationSequence(h,
                    new NotificationStep("queued maximize edge", Frame.NORMAL,
                            Frame.MAXIMIZED_BOTH, Frame.NORMAL, true, 0, 0));
            assertThat(h.legacyBoundsRequests).as(h.notificationDiagnostics.toString()).isEmpty();
            h.deliverWindowOpened();
            h.frameBounds = new Rectangle(rememberedBounds);
            h.legacyNativeBounds = currentNativeBounds;
            deliverNotificationSequence(h,
                    new NotificationStep("queued restore edge", Frame.MAXIMIZED_BOTH,
                            Frame.NORMAL, Frame.NORMAL, true, 0, 1));

            assertThat(h.legacyBoundsRequests).as(h.notificationDiagnostics.toString())
                    .containsExactly(currentNativeBounds);
            assertThat(h.nativeReads).isEqualTo(2);
        });
    }

    @Test
    public void duplicateRestoreAndIncompatibleOldStateAreRejectedWithoutBookkeepingWrites() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle rememberedBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle currentNativeBounds = new Rectangle(800, 240, 1904, 1017);
            h.frameBounds = new Rectangle(rememberedBounds);
            h.legacyNativeBounds = new Rectangle(rememberedBounds);
            h.deliverComponentEvents();
            h.frameBounds = new Rectangle(currentNativeBounds);
            h.legacyNativeBounds = new Rectangle(currentNativeBounds);
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            int geometryReadsAfterRestore = h.geometryReads;
            int nativeReadsAfterRestore = h.nativeReads;
            int legacyReadsAfterRestore = h.legacyNativeReads;
            int requestCountAfterRestore = h.legacyBoundsRequests.size();

            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, false);
            h.deliverNotification(Frame.MAXIMIZED_BOTH,
                    Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, Frame.MAXIMIZED_BOTH | Frame.ICONIFIED, false);

            assertThat(h.geometryReads).as(h.notificationDiagnostics.toString()).isEqualTo(geometryReadsAfterRestore);
            assertThat(h.nativeReads).isEqualTo(nativeReadsAfterRestore);
            assertThat(h.legacyNativeReads).isEqualTo(legacyReadsAfterRestore);
            assertThat(h.legacyBoundsRequests).hasSize(requestCountAfterRestore);

            h.deliverNotification(Frame.NORMAL, Frame.MAXIMIZED_BOTH, Frame.NORMAL, true);
            h.frameBounds = new Rectangle(rememberedBounds);
            h.legacyNativeBounds = currentNativeBounds;
            h.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(h.legacyBoundsRequests).contains(currentNativeBounds);
        });
    }

    @Test
    public void iconifiedAndPartialTransitionsKeepLegacyAdmissionWithoutOriginSamples() throws Exception {
        onEdt(() -> {
            PrincipalHarness iconified = PrincipalHarness.create();
            Rectangle rememberedBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle movedBounds = new Rectangle(800, 240, 1904, 1017);
            iconified.frameBounds = new Rectangle(rememberedBounds);
            iconified.legacyNativeBounds = new Rectangle(rememberedBounds);
            iconified.deliverComponentEvents();
            iconified.frameBounds = new Rectangle(movedBounds);
            iconified.legacyNativeBounds = new Rectangle(movedBounds);
            iconified.deliverNotification(Frame.MAXIMIZED_BOTH | Frame.ICONIFIED,
                    Frame.NORMAL, Frame.NORMAL, true);
            assertThat(iconified.legacyBoundsRequests).containsExactly(rememberedBounds);
            assertThat(iconified.nativeReads).isZero();

            PrincipalHarness partial = PrincipalHarness.create();
            partial.deliverNotification(Frame.MAXIMIZED_HORIZ, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(partial.legacyBoundsRequests).as(partial.notificationDiagnostics.toString()).isEmpty();
            assertThat(partial.nativeReads).isZero();

            PrincipalHarness nonX11 = PrincipalHarness.create();
            nonX11.x11Toolkit = false;
            nonX11.frameBounds = new Rectangle(rememberedBounds);
            nonX11.legacyNativeBounds = new Rectangle(movedBounds);
            nonX11.deliverNotification(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.NORMAL, true);
            assertThat(nonX11.legacyBoundsRequests).isEmpty();
            assertThat(nonX11.nativeReads).isZero();
        });
    }

    @Test
    public void supersededRestoreDoesNotRequestRememberedBoundsBeforeComponentCallback() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle rememberedNormalBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle currentBounds = new Rectangle(800, 240, 1904, 1017);
            h.frameBounds = new Rectangle(rememberedNormalBounds);
            h.legacyNativeBounds = new Rectangle(rememberedNormalBounds);
            h.deliverComponentEvents();

            h.deliverWindowState(Frame.NORMAL, Frame.MAXIMIZED_BOTH, Frame.NORMAL);
            h.frameBounds = new Rectangle(currentBounds);
            h.legacyNativeBounds = new Rectangle(currentBounds);
            h.deliverWindowState(Frame.MAXIMIZED_BOTH, Frame.NORMAL, Frame.MAXIMIZED_BOTH);

            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.nativeReads).isZero();

            h.deliverComponentEvents();
            assertThat(h.legacyBoundsRequests).doesNotContain(rememberedNormalBounds);
        });
    }

    @Test
    public void needsNormalWindowResynchronization_honorsFourAndFivePixelBoundaries() {
        final Rectangle frameBounds = new Rectangle(100, 100, 500, 400);

        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(104, 100, 504, 404))).isFalse();
        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(105, 100, 504, 404))).isTrue();
        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(105, 100, 505, 400))).isFalse();
        assertThat(FrameResynchronizer.needsNormalWindowResynchronization(
            true, Frame.NORMAL, frameBounds, new Rectangle(106, 100, 504, 404))).isTrue();
    }

    @Test
    public void liveAwtSnapshotUsesRootPaneScreenOrigin() throws Exception {
        onEdt(() -> {
            JFrame frame = mock(JFrame.class);
            JRootPane rootPane = new JRootPane() {
                @Override
                public Point getLocationOnScreen() {
                    return new Point(228, 214);
                }
            };
            when(frame.getRootPane()).thenReturn(rootPane);
            when(frame.isDisplayable()).thenReturn(true);
            when(frame.getBounds()).thenReturn(new Rectangle(227, 180, 1904, 1017));
            when(frame.getLocationOnScreen()).thenReturn(new Point(227, 180));

            FrameResynchronizer.AwtSnapshot snapshot = liveAwtSnapshot(frame);

            assertThat(snapshot.available).isTrue();
            assertThat(snapshot.outer).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(snapshot.rootOrigin).isEqualTo(new Point(228, 214));
        });
    }

    @Test
    public void liveAwtSnapshotPreservesOuterBoundsWhenRootLocationIsUnavailable() throws Exception {
        onEdt(() -> {
            JFrame frame = mock(JFrame.class);
            JRootPane rootPane = new JRootPane() {
                @Override
                public Point getLocationOnScreen() {
                    throw new IllegalComponentStateException("root pane is not showing");
                }
            };
            when(frame.getRootPane()).thenReturn(rootPane);
            when(frame.isDisplayable()).thenReturn(true);
            when(frame.getBounds()).thenReturn(new Rectangle(227, 180, 1904, 1017));

            FrameResynchronizer.AwtSnapshot snapshot = liveAwtSnapshot(frame);

            assertThat(snapshot.available).isFalse();
            assertThat(snapshot.outer).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(snapshot.rootOrigin).isNull();
        });
    }

    @Test
    public void focusedWorkerHasRequiredDesktopModuleAccess() throws Exception {
        onEdt(() -> {
            Module desktop = Frame.class.getModule();
            Module testModule = FrameResynchronizerTest.class.getModule();

            assertThat(desktop.isExported("sun.awt", testModule)).isTrue();
            assertThat(desktop.isOpen("sun.awt.X11", testModule)).isTrue();
        });
    }

    @Test
    public void defaultNativeSampleExposesPrincipalGeometry() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();

            FrameResynchronizer.NativeSample sample = h.nativeSample();

            assertThat(sample.shell).isEqualTo(100);
            assertThat(sample.root).isEqualTo(1);
            assertThat(sample.clientX).isEqualTo(228);
            assertThat(sample.clientY).isEqualTo(214);
            assertThat(sample.clientWidth).isEqualTo(1902);
            assertThat(sample.clientHeight).isEqualTo(978);
            assertThat(sample.extents).containsExactly(1, 1, 34, 5);
            assertThat(sample.extentsValid).isTrue();
            assertThat(sample.logicalClient).isEqualTo(new Point(228, 214));
            assertThat(sample.logicalClientSize).isEqualTo(new Dimension(1902, 978));
            assertThat(sample.logicalExtents).containsExactly(1, 1, 34, 5);
            assertThat(sample.strictOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
            assertThat(sample.unavailableReason).isNull();
        });
    }

    @Test
    public void logicalField_usesStrictHalfTieRoundingAndRejectsInvalidResults() {
        assertThat(FrameResynchronizer.logicalField(229, 2)).isEqualTo(114);
        assertThat(FrameResynchronizer.logicalField(230, 2)).isEqualTo(115);
        assertThat(FrameResynchronizer.logicalField(-229, 2)).isEqualTo(-115);
        assertThat(FrameResynchronizer.logicalField(-228, 2)).isEqualTo(-114);
        assertThat(FrameResynchronizer.logicalField(1, 2)).isEqualTo(0);
        assertThat(FrameResynchronizer.logicalField(235, 1.5)).isEqualTo(157);
        assertThat(FrameResynchronizer.logicalField(228, 2)).isEqualTo(114);
        assertThat(FrameResynchronizer.logicalField(229, 2)).isEqualTo(114);
        assertThat(FrameResynchronizer.logicalField(1, 0)).isNull();
        assertThat(FrameResynchronizer.logicalField(1, -1)).isNull();
        assertThat(FrameResynchronizer.logicalField(1, Double.NaN)).isNull();
        assertThat(FrameResynchronizer.logicalField(1, Double.POSITIVE_INFINITY)).isNull();
        assertThat(FrameResynchronizer.logicalField(Long.MAX_VALUE, 1)).isNull();
    }

    @Test
    public void readNativeGeometryRejectsGeometryRootMismatchForStrictSample() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(fixture);
        nativeFixture.geometryRoot = new X11.Window(2);

        final FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                nativeFixture.component, nativeFixture.x11, nativeFixture.access);

        assertThat(sample.root).isEqualTo(1);
        assertThat(sample.extentsValid).isTrue();
        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
        assertThat(sample.strictOuter).isNull();
        assertThat(sample.logicalClient).isNull();
        assertThat(sample.unavailableReason).isEqualTo("GEOMETRY_ROOT_MISMATCH");
    }

    @Test
    public void readNativeGeometry_rejectsNonPositiveClientDimensionsWithPositiveOuterDimensions() {
        for (int[] dimensions : new int[][] {
                { 0, 978, 201, 1179 }, { -1, 978, 200, 1179 },
                { 1902, 0, 2103, 201 }, { 1902, -1, 2103, 200 } }) {
            PropertyFixture property = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 100, 101, 100, 101);
            NativeGeometryFixture fixture = NativeGeometryFixture.create(property);
            fixture.clientWidth = dimensions[0];
            fixture.clientHeight = dimensions[1];

            FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                    fixture.component, fixture.x11, fixture.access);

            assertThat(sample.extentsValid).isTrue();
            assertThat(sample.legacyOuter).isEqualTo(new Rectangle(128, 114, dimensions[2], dimensions[3]));
            assertThat(sample.strictOuter).as("strict geometry for client %sx%s",
                    dimensions[0], dimensions[1]).isNull();
            assertThat(sample.logicalClient).isNull();
            assertThat(sample.logicalClientSize).isNull();
            assertThat(sample.logicalExtents).isNull();
            assertThat(sample.unavailableReason).isEqualTo("CLIENT_DIMENSIONS_INVALID");
            verify(fixture.x11, times(1)).XFree(property.rawPointer);
            verify(fixture.x11, times(1)).XCloseDisplay(fixture.display);
        }
    }

    @Test
    public void readNativeGeometry_rejectsClientDimensionsThatRoundToZero() {
        for (boolean width : new boolean[] { true, false }) {
            PropertyFixture property = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 200, 200, 200, 200);
            NativeGeometryFixture fixture = NativeGeometryFixture.create(property);
            fixture.clientWidth = width ? 1 : 1902;
            fixture.clientHeight = width ? 978 : 1;
            when(fixture.access.transform(fixture.component))
                    .thenReturn(AffineTransform.getScaleInstance(width ? 2 : 1, width ? 1 : 2));

            FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                    fixture.component, fixture.x11, fixture.access);

            assertThat(sample.extentsValid).isTrue();
            assertThat(sample.legacyOuter).isEqualTo(width
                    ? new Rectangle(14, 14, 201, 1378) : new Rectangle(28, 7, 2302, 201));
            assertThat(sample.strictOuter).as("rounded-zero %s", width ? "width" : "height").isNull();
            assertThat(sample.logicalClientSize).isNull();
            assertThat(sample.unavailableReason).isEqualTo("LOGICAL_CLIENT_DIMENSIONS_INVALID");
            verify(fixture.x11, times(1)).XFree(property.rawPointer);
            verify(fixture.x11, times(1)).XCloseDisplay(fixture.display);
        }
    }

    @Test
    public void readNativeGeometry_convertsEachAxisAndDecorationIndependently() {
        PropertyFixture property = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 3, 5, 22, 6);
        NativeGeometryFixture fixture = NativeGeometryFixture.create(property);
        fixture.clientX = 229;
        fixture.clientY = -235;
        fixture.clientWidth = 1200;
        fixture.clientHeight = 1548;
        when(fixture.access.transform(fixture.component))
                .thenReturn(AffineTransform.getScaleInstance(2, 4));

        FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                fixture.component, fixture.x11, fixture.access);

        assertThat(sample.unavailableReason).isNull();
        assertThat(sample.logicalClient).isEqualTo(new Point(114, -59));
        assertThat(sample.logicalClientSize).isEqualTo(new Dimension(600, 387));
        assertThat(sample.logicalExtents).containsExactly(1, 2, 5, 1);
        assertThat(sample.strictOuter).isEqualTo(new Rectangle(113, -64, 603, 393));
        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(113, -64, 604, 394));
        assertThat(fixture.component.insetsCalls).isZero();
    }

    @Test
    public void readNativeGeometry_rejectsRotatedTransformAndPreservesLegacyBounds() {
        NativeGeometryFixture fixture = NativeGeometryFixture.create(PropertyFixture.values(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 1, 1, 34, 5));
        when(fixture.access.transform(fixture.component))
                .thenReturn(new AffineTransform(1, 1, -1, 1, 0, 0));

        FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                fixture.component, fixture.x11, fixture.access);

        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(227, 180, 1904, 1017));
        assertThat(sample.strictOuter).isNull();
        assertThat(sample.logicalClient).isNull();
        assertThat(sample.unavailableReason).isEqualTo("GRAPHICS_TRANSFORM_UNSUPPORTED");
    }

    @Test
    public void readNativeGeometry_rejectsOuterCoordinateSubtractionOverflowOnEitherAxis() {
        for (boolean xAxis : new boolean[] { true, false }) {
            NativeGeometryFixture fixture = NativeGeometryFixture.create(PropertyFixture.values(
                    0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 1, 1, 34, 5));
            fixture.clientX = xAxis ? Integer.MIN_VALUE : 228;
            fixture.clientY = xAxis ? 214 : Integer.MIN_VALUE;

            FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                    fixture.component, fixture.x11, fixture.access);

            assertThat(sample.legacyOuter).isEqualTo(xAxis
                    ? new Rectangle(Integer.MAX_VALUE, 180, 1904, 1017)
                    : new Rectangle(227, 2147483614, 1904, 1017));
            assertThat(sample.strictOuter).as("overflow on %s axis", xAxis ? "x" : "y").isNull();
            assertThat(sample.logicalClient).isNull();
            assertThat(sample.unavailableReason).isEqualTo("LOGICAL_OUTER_UNREPRESENTABLE");
        }
    }

    @Test
    public void readNativeGeometry_rejectsOuterDimensionAdditionOverflowOnEitherAxis() {
        for (boolean width : new boolean[] { true, false }) {
            NativeGeometryFixture fixture = NativeGeometryFixture.create(PropertyFixture.values(
                    0, X11.XA_CARDINAL.longValue(), 32, 4, 0, 1, 1, 1, 1));
            fixture.clientX = width ? -228 : 228;
            fixture.clientY = width ? 214 : -214;
            fixture.clientWidth = width ? 1073741822 : 1902;
            fixture.clientHeight = width ? 978 : 1073741822;
            when(fixture.access.transform(fixture.component))
                    .thenReturn(AffineTransform.getScaleInstance(width ? 0.5 : 1, width ? 1 : 0.5));

            FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                    fixture.component, fixture.x11, fixture.access);

            assertThat(sample.legacyOuter).isEqualTo(width
                    ? new Rectangle(-458, 213, Integer.MIN_VALUE, 980)
                    : new Rectangle(227, -430, 1904, Integer.MIN_VALUE));
            assertThat(sample.strictOuter).as("overflowing outer %s", width ? "width" : "height").isNull();
            assertThat(sample.logicalClientSize).isNull();
            assertThat(sample.unavailableReason).isEqualTo("LOGICAL_OUTER_UNREPRESENTABLE");
        }
    }

    @Test
    public void readNativeGeometry_convertsStrictGeometryWithJavaRounding() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 22, 5);
        final NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(fixture);
        doAnswer(invocation -> {
            final IntByReference x = invocation.getArgument(5);
            final IntByReference y = invocation.getArgument(6);
            x.setValue(229);
            y.setValue(235);
            return true;
        }).when(nativeFixture.x11).XTranslateCoordinates(any(X11.Display.class), any(X11.Window.class),
                any(X11.Window.class), eq(0), eq(0), any(IntByReference.class), any(IntByReference.class),
                any(X11.WindowByReference.class));
        doAnswer(invocation -> {
            final X11.WindowByReference returnedRoot = invocation.getArgument(2);
            returnedRoot.getPointer().setNativeLong(0, new NativeLong(nativeFixture.root.longValue()));
            final IntByReference width = invocation.getArgument(5);
            final IntByReference height = invocation.getArgument(6);
            width.setValue(1200);
            height.setValue(774);
            return 1;
        }).when(nativeFixture.x11).XGetGeometry(any(X11.Display.class), any(X11.Drawable.class),
                any(X11.WindowByReference.class), any(IntByReference.class), any(IntByReference.class),
                any(IntByReference.class), any(IntByReference.class), any(IntByReference.class),
                any(IntByReference.class));
        when(nativeFixture.access.transform(nativeFixture.component))
                .thenReturn(new AffineTransform(2, 0, 0, 2, 0, 0));

        final FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                nativeFixture.component, nativeFixture.x11, nativeFixture.access);

        assertThat(sample.logicalClient).isEqualTo(new Point(114, 117));
        assertThat(sample.logicalClientSize).isEqualTo(new Dimension(600, 387));
        assertThat(sample.logicalExtents).containsExactly(0, 0, 11, 2);
        assertThat(sample.strictOuter).isEqualTo(new Rectangle(114, 106, 600, 400));
        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(114, 107, 601, 401));
    }

    @Test
    public void failedPreflightClearsPreviouslyPreparedContext() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            FrameResynchronizer.PeerSizeTarget target = principalTarget();

            assertThat(h.preflightPeerResize(target).ready).isTrue();
            h.preflightResult = FrameResynchronizer.PeerResizePreflight.unavailable("TARGET_CONTEXT_CHANGED");
            FrameResynchronizer.PeerResizePreflight failure = h.preflightPeerResize(target);

            assertThat(failure.ready).isFalse();
            assertThat(h.preparedTarget).isNull();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
            assertThat(h.peerOperationOrder).containsExactly("PREFLIGHT", "PREFLIGHT");
        });
    }

    @Test
    public void peerResizeUsesPreparedRawClientDimensions() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            assertThat(h.preflightPeerResize(principalTarget()).ready).isTrue();

            assertThat(h.resizePeer(1904, 1017)).isTrue();

            assertThat(h.nativePeerSizes).containsExactly(new Dimension(1902, 978));
            assertThat(h.peerSizes).containsExactly(new Dimension(1904, 1017));
            assertThat(h.nativeClientWidth).isEqualTo(1902);
            assertThat(h.nativeClientHeight).isEqualTo(978);
            assertThat(h.staleAwtRoot).isEqualTo(new Point(228, 214));
        });
    }

    @Test
    public void disposedHostDoesNotExecutePeerResize() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            assertThat(h.preflightPeerResize(principalTarget()).ready).isTrue();
            h.disposeHost();
            Point staleRoot = new Point(h.staleAwtRoot);

            assertThat(h.resizePeer(1904, 1017)).isFalse();

            assertThat(h.peerSizes).isEmpty();
            assertThat(h.staleAwtRoot).isEqualTo(staleRoot);
        });
    }

    @Test
    public void originBoundsRequestChangesModeledSwingBoundsAndElidesDuplicate() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle requested = new Rectangle(227, 180, 1905, 1017);

            h.requestOriginBounds(requested);
            assertThat(h.bounds()).isEqualTo(requested);
            h.requestOriginBounds(requested);

            assertThat(h.boundsRequests).containsExactly(requested);
            assertThat(h.peerOperationOrder).containsExactly("BOUNDS_REQUEST");
        });
    }

    @Test
    public void componentCallbacksAndDeferredRetryKeepLegacyTimerOwnership() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));
            int readsAfterMove = h.legacyNativeReads;
            assertThat(readsAfterMove).isPositive();
            assertThat(h.pendingLegacyCallbacks()).isEqualTo(1);

            h.listener.componentResized(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_RESIZED));
            int readsAfterReplacement = h.legacyNativeReads;
            assertThat(readsAfterReplacement).isGreaterThan(readsAfterMove);
            assertThat(h.pendingLegacyCallbacks()).isEqualTo(1);

            h.deliverStoppedCallbacks();
            assertThat(h.legacyNativeReads).isEqualTo(readsAfterReplacement);
            assertThat(h.pendingLegacyCallbacks()).isEqualTo(1);

            h.now += 200_000_000L;
            h.deliverLegacyTimers();
            assertThat(h.legacyNativeReads).isEqualTo(readsAfterReplacement + 1);
            assertThat(h.pendingLegacyCallbacks()).isZero();
        });
    }

    @Test
    public void unavailableLegacyNativeGeometryDoesNotRequestBounds() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.legacyNativeBounds = null;

            h.listener.componentMoved(new ComponentEvent(h.frame, ComponentEvent.COMPONENT_MOVED));

            assertThat(h.legacyNativeReads).isEqualTo(1);
            assertThat(h.legacyBoundsRequests).isEmpty();
            assertThat(h.boundsRequests).isEmpty();
            assertThat(h.peerSizes).isEmpty();
        });
    }

    @Test
    public void unavailableLegacyGeometryRemainsSafeForNativeSampleAndPeerResize() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.legacyNativeBounds = null;

            FrameResynchronizer.NativeSample sample = h.nativeSample();
            assertThat(sample.legacyOuter).isNull();

            assertThat(h.preflightPeerResize(principalTarget()).ready).isTrue();
            assertThat(h.resizePeer(1904, 1017)).isTrue();
            assertThat(h.legacyNativeBounds).isNull();
        });
    }

    @Test
    public void stateNotificationsRestoreMostRecentlyObservedNormalBoundsWhenNativeGeometryIsUnavailable() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            Rectangle firstNormalBounds = new Rectangle(227, 180, 1904, 1017);
            Rectangle latestNormalBounds = new Rectangle(318, 205, 1904, 1017);
            h.frameBounds = new Rectangle(firstNormalBounds);
            h.legacyNativeBounds = new Rectangle(firstNormalBounds);
            h.deliverComponentEvents();
            h.frameBounds = new Rectangle(latestNormalBounds);
            h.legacyNativeBounds = new Rectangle(latestNormalBounds);
            h.deliverComponentEvents();

            h.deliverWindowState(Frame.NORMAL, Frame.MAXIMIZED_BOTH);
            h.legacyNativeBounds = null;
            h.deliverWindowState(Frame.MAXIMIZED_BOTH, Frame.NORMAL);

            assertThat(h.frameBounds).isEqualTo(latestNormalBounds);
            assertThat(h.legacyBoundsRequests).contains(latestNormalBounds);
        });
    }

    private static FrameResynchronizer.OriginTriple captureTriple(final PrincipalHarness h) {
        h.observationOrder.clear();
        h.nativeReads = 0;
        h.awtSnapshots = 0;
        final FrameResynchronizer.OriginTriple triple = h.listener.captureTriple();
        assertThat(h.observationOrder).containsExactly("N1", "AWT", "N2");
        assertThat(h.nativeReads).isEqualTo(2);
        assertThat(h.awtSnapshots).isEqualTo(1);
        return triple;
    }

    private static FrameResynchronizer.NativeSample sampleWithClientX(final int clientX) {
        return new FrameResynchronizer.NativeSample(new Rectangle(227, 180, 1904, 1017),
                100, 1, clientX, 214, 1902, 978, new long[] { 1, 1, 34, 5 }, true,
                new AffineTransform(), new Point(clientX, 214), new Dimension(1902, 978),
                new int[] { 1, 1, 34, 5 }, new Rectangle(clientX - 1, 180, 1904, 1017), null);
    }

    private static FrameResynchronizer.NativeSample sampleAt(final Point position) {
        return new FrameResynchronizer.NativeSample(
                new Rectangle(position.x - 1, position.y - 34, 1904, 1017),
                100, 1, position.x, position.y, 1902, 978,
                new long[] { 1, 1, 34, 5 }, true, new AffineTransform(),
                new Point(position), new Dimension(1902, 978), new int[] { 1, 1, 34, 5 },
                new Rectangle(position.x - 1, position.y - 34, 1904, 1017), null);
    }

    private static FrameResynchronizer.NativeSample sampleWithTransform(final AffineTransform transform) {
        return new FrameResynchronizer.NativeSample(new Rectangle(227, 180, 1904, 1017),
                100, 1, 228, 214, 1902, 978, new long[] { 1, 1, 34, 5 }, true,
                transform, new Point(228, 214), new Dimension(1902, 978),
                new int[] { 1, 1, 34, 5 }, new Rectangle(227, 180, 1904, 1017), null);
    }

    private static FrameResynchronizer.NativeSample sampleAt(final Point position,
            final long shell, final AffineTransform transform) {
        final int scaleX = (int) transform.getScaleX();
        final int scaleY = (int) transform.getScaleY();
        return new FrameResynchronizer.NativeSample(
                new Rectangle(position.x - 1, position.y - 34, 1904, 1017),
                shell, 1, position.x * scaleX, position.y * scaleY, 1902 * scaleX, 978 * scaleY,
                new long[] { scaleX, scaleX, 34 * scaleY, 5 * scaleY }, true, transform,
                new Point(position), new Dimension(1902, 978), new int[] { 1, 1, 34, 5 },
                new Rectangle(position.x - 1, position.y - 34, 1904, 1017), null);
    }

    private static FrameResynchronizer.NativeSample sampleWithoutPosition() {
        return new FrameResynchronizer.NativeSample(new Rectangle(227, 180, 1904, 1017),
                100, 1, 228, 214, 1902, 978, new long[] { 1, 1, 34, 5 }, true,
                new AffineTransform(), null, new Dimension(1902, 978),
                new int[] { 1, 1, 34, 5 }, null, "NATIVE_POSITION_UNAVAILABLE");
    }

    @Test
    public void captureTripleKeepsNativeAwtNativeOrderAndSeparatesResults() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();

            final FrameResynchronizer.OriginTriple triple = captureTriple(h);

            assertThat(triple.internallyStable).isTrue();
            assertThat(triple.outerMatches).isTrue();
            assertThat(triple.originsMatch).isFalse();
        });
    }

    @Test
    public void captureTripleStillCompletesAfterFirstNativeSampleFails() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.throwNativeSampleAt = 1;

            final FrameResynchronizer.OriginTriple triple = captureTriple(h);

            assertThat(triple.first.unavailableReason).isNotEmpty();
            assertThat(triple.second.shell).isEqualTo(100);
            assertThat(triple.internallyStable).isFalse();
        });
    }

    @Test
    public void captureTripleStillCompletesAfterAwtSnapshotFails() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.throwAwtSnapshot = true;

            final FrameResynchronizer.OriginTriple triple = captureTriple(h);

            assertThat(triple.awt.available).isFalse();
            assertThat(triple.first.shell).isEqualTo(100);
            assertThat(triple.second.shell).isEqualTo(100);
            assertThat(triple.outerMatches).isFalse();
        });
    }

    @Test
    public void captureTripleKeepsOuterComparisonWhenAwtRootIsUnavailable() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.queueAwt(new FrameResynchronizer.AwtSnapshot(new Rectangle(h.frameBounds), null, false));

            final FrameResynchronizer.OriginTriple triple = captureTriple(h);

            assertThat(triple.awt.available).isFalse();
            assertThat(triple.outerMatches).isTrue();
            assertThat(triple.originsMatch).isFalse();
        });
    }

    @Test
    public void captureTripleReportsMovementInsideTheCompleteTriple() throws Exception {
        onEdt(() -> {
            PrincipalHarness h = PrincipalHarness.create();
            h.queueNative(sampleWithClientX(228));
            h.queueNative(sampleWithClientX(229));

            final FrameResynchronizer.OriginTriple triple = captureTriple(h);

            assertThat(triple.internallyStable).isFalse();
            assertThat(triple.outerMatches).isFalse();
        });
    }

    @Test
    public void nativeSampleRetainsDefensiveCopiesOfGeometryInputs() {
        final Rectangle legacyOuter = new Rectangle(10, 20, 300, 400);
        final long[] extents = { 1, 2, 3, 4 };
        final AffineTransform transform = new AffineTransform(2, 0, 0, 1.5, 0, 0);
        final Point logicalClient = new Point(5, 6);
        final Dimension logicalClientSize = new Dimension(7, 8);
        final int[] logicalExtents = { 0, 1, 2, 3 };
        final Rectangle strictOuter = new Rectangle(5, 3, 8, 13);
        final FrameResynchronizer.NativeSample sample = new FrameResynchronizer.NativeSample(
                legacyOuter, 100, 1, 11, 12, 13, 14, extents, true, transform,
                logicalClient, logicalClientSize, logicalExtents, strictOuter, null);

        legacyOuter.x = 0;
        extents[0] = 99;
        transform.setToIdentity();
        logicalClient.x = 99;
        logicalClientSize.width = 99;
        logicalExtents[0] = 99;
        strictOuter.x = 99;

        assertThat(sample.legacyOuter).isEqualTo(new Rectangle(10, 20, 300, 400));
        assertThat(sample.extents).containsExactly(1, 2, 3, 4);
        assertThat(sample.transform).isEqualTo(new AffineTransform(2, 0, 0, 1.5, 0, 0));
        assertThat(sample.logicalClient).isEqualTo(new Point(5, 6));
        assertThat(sample.logicalClientSize).isEqualTo(new Dimension(7, 8));
        assertThat(sample.logicalExtents).containsExactly(0, 1, 2, 3);
        assertThat(sample.strictOuter).isEqualTo(new Rectangle(5, 3, 8, 13));
    }

    private static FrameResynchronizer.AwtSnapshot liveAwtSnapshot(final JFrame frame) {
        return new FrameResynchronizer.LiveGeometryAccess(frame).awt();
    }

    private static FrameResynchronizer.PeerSizeTarget principalTarget() {
        return new FrameResynchronizer.PeerSizeTarget(new Dimension(1904, 1017),
                new Dimension(1902, 978), 100, new long[] { 1, 1, 34, 5 }, new AffineTransform());
    }

    @Test
    public void needsMaximizedFrameResynchronization_withCurrentScreenOrigin_returnsFalse() {
        assertThat(FrameResynchronizer.needsMaximizedFrameResynchronization(
            true, Frame.MAXIMIZED_BOTH, new Rectangle(0, 0, 2560, 1440), PRIMARY_SCREEN)).isFalse();
    }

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

    @Test
    public void readNativeGeometry_acceptsStrictCardinalExtentsAndSharesNativeContext() throws Exception {
        onEdt(() -> {
            final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 1, 1, 34, 5);

            assertPropertyCase("strict CARDINAL extents", fixture, true,
                    new Rectangle(227, 180, 1904, 1017));
        });
    }

    @Test
    public void readNativeGeometry_preservesLegacyExtentsWhenStrictMetadataIsRejected() throws Exception {
        onEdt(() -> {
            assertPropertyCase("zero extents", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 0, 0, 0, 0), true,
                    new Rectangle(228, 214, 1902, 978));
            assertPropertyCase("missing type", PropertyFixture.values(0, 0, 32,
                    4, 0, 1, 1, 34, 5), false,
                    new Rectangle(227, 180, 1904, 1017));
            assertPropertyCase("wrong type", PropertyFixture.values(0, 7, 32,
                    4, 0, 1, 1, 34, 5), false,
                    new Rectangle(227, 180, 1904, 1017));
            assertPropertyCase("wrong format", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 16,
                    4, 0, 1, 1, 34, 5), false,
                    new Rectangle(228, 214, 1902, 978));
            assertPropertyCase("three items", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    3, 0, 1, 1, 34), false,
                    new Rectangle(228, 214, 1902, 978));
            assertPropertyCase("five items", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    5, 0, 1, 1, 34, 5, 99), false,
                    new Rectangle(227, 180, 1904, 1017));
            assertPropertyCase("remaining bytes", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 1, 1, 1, 34, 5), false,
                    new Rectangle(227, 180, 1904, 1017));
            assertPropertyCase("null pointer", PropertyFixture.withoutPointer(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 1, 1, 34, 5), false,
                    new Rectangle(228, 214, 1902, 978));
            assertPropertyCase("query failure", PropertyFixture.values(1, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 1, 1, 34, 5), false,
                    new Rectangle(228, 214, 1902, 978));
        });
    }

    @Test
    public void decodeStrictExtents_rejectsShortPayloadBeforeReadingFourthSlot() throws Exception {
        onEdt(() -> {
            for (int nativeLongSize : new int[] {4, 8}) {
                final byte[] shortPayload = nativeSlots(nativeLongSize, 1, 1, 34);
                final FrameResynchronizer.PropertyPayload property = new FrameResynchronizer.PropertyPayload(
                        0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, nativeLongSize, shortPayload);

                assertThat(FrameResynchronizer.decodeStrictExtents(property))
                        .as("three slots with native-long width %s", nativeLongSize).isNull();
                assertThat(FrameResynchronizer.decodeStrictExtents(new FrameResynchronizer.PropertyPayload(
                        0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, nativeLongSize,
                        Arrays.copyOf(nativeSlots(nativeLongSize, 1, 1, 34, 5), nativeLongSize * 4 - 1))))
                        .as("one byte short with native-long width %s", nativeLongSize).isNull();
            }
        });
    }

    @Test
    public void decodeStrictExtents_validatesNativeLongWidthsAndUnsignedValues() {
        final byte[] fourBytePayload = nativeSlots(4, 1, 1, 34, 5);
        final byte[] eightBytePayload = nativeSlots(8, 1, 1, 34, 5);

        assertThat(FrameResynchronizer.decodeStrictExtents(new FrameResynchronizer.PropertyPayload(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, 4, fourBytePayload)))
                .containsExactly(1, 1, 34, 5);
        assertThat(FrameResynchronizer.decodeStrictExtents(new FrameResynchronizer.PropertyPayload(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, 8, eightBytePayload)))
                .containsExactly(1, 1, 34, 5);
        assertThat(FrameResynchronizer.decodeStrictExtents(new FrameResynchronizer.PropertyPayload(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, 4,
                nativeSlots(4, 0x80000000L, 0, 0, 0))))
                .isNull();
        assertThat(FrameResynchronizer.decodeStrictExtents(new FrameResynchronizer.PropertyPayload(
                0, X11.XA_CARDINAL.longValue(), 32, 4, 0, true, 8,
                nativeSlots(8, 0xffffffffL, 0, 0, 0))))
                .isNull();
    }

    @Test
    public void readNativeGeometry_keepsLegacySignedExtentCastsWhenStrictRejectsUnsignedValues() throws Exception {
        onEdt(() -> {
            assertPropertyCase("signed 0x80000000", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 0x80000000L, 0, 0, 0), false, null);
            assertPropertyCase("signed 0xffffffff", PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                    4, 0, 0xffffffffL, 0, 0, 0), false,
                    new Rectangle(229, 214, 1901, 978));
        });
    }

    @Test
    public void readNativeGeometry_releasesPropertyWhenPropertyReadIsUnreadableOrAtomIsMissing() {
        final PropertyFixture unreadable = PropertyFixture.unreadable(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture unreadableFixture = NativeGeometryFixture.create(unreadable);
        final FrameResynchronizer.NativeSample unreadableSample = FrameResynchronizer.readNativeGeometry(
                unreadableFixture.component, unreadableFixture.x11, unreadableFixture.access);
        assertThat(unreadableSample.legacyOuter).isEqualTo(new Rectangle(228, 214, 1902, 978));
        assertThat(unreadableSample.unavailableReason).isNotEmpty();
        verify(unreadableFixture.x11, times(1)).XCloseDisplay(unreadableFixture.display);
        verify(unreadableFixture.x11, times(0)).XFree(any(Pointer.class));
        verify(unreadableFixture.x11, times(1)).XInternAtom(unreadableFixture.display,
                "_NET_FRAME_EXTENTS", false);

        final PropertyFixture missingAtom = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture missingAtomFixture = NativeGeometryFixture.create(missingAtom);
        missingAtomFixture.atomMissing = true;
        final FrameResynchronizer.NativeSample missingAtomSample = FrameResynchronizer.readNativeGeometry(
                missingAtomFixture.component, missingAtomFixture.x11, missingAtomFixture.access);
        assertThat(missingAtomSample.legacyOuter).isEqualTo(new Rectangle(228, 214, 1902, 978));
        assertThat(missingAtomSample.unavailableReason).isNotEmpty();
        verify(missingAtomFixture.x11, times(1)).XCloseDisplay(missingAtomFixture.display);
        verify(missingAtomFixture.x11, times(0)).XGetWindowProperty(any(X11.Display.class),
                any(X11.Window.class), any(X11.Atom.class), any(NativeLong.class), any(NativeLong.class),
                eq(false), any(X11.Atom.class), any(X11.AtomByReference.class), any(IntByReference.class),
                any(NativeLongByReference.class), any(NativeLongByReference.class), any(PointerByReference.class));
        verify(missingAtomFixture.x11, times(0)).XFree(any(Pointer.class));
    }
    @Test
    public void readNativeGeometry_freesPropertyAndClosesDisplayAfterCopyFailure() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(fixture);
        final FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometryWithCopier(
                nativeFixture.component, nativeFixture.x11, nativeFixture.access,
                (pointer, nativeLongSize, count) -> {
                    throw new IllegalStateException("copy failed");
                });

        assertThat(sample.extentsValid).isFalse();
        assertThat(sample.unavailableReason).isNotEmpty();
        verify(nativeFixture.x11, times(1)).XFree(fixture.rawPointer);
        verify(nativeFixture.x11, times(1)).XCloseDisplay(nativeFixture.display);
    }

    @Test
    public void readNativeGeometry_freesFullPointerWhenCopierReturnsShortPayload() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(fixture);
        final FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometryWithCopier(
                nativeFixture.component, nativeFixture.x11, nativeFixture.access,
                (pointer, nativeLongSize, count) -> Arrays.copyOf(fixture.payload, nativeLongSize * 3));

        assertThat(sample.extentsValid).isFalse();
        assertThat(sample.unavailableReason).isNotEmpty();
        verify(nativeFixture.x11, times(1)).XFree(fixture.rawPointer);
        verify(nativeFixture.x11, times(1)).XCloseDisplay(nativeFixture.display);
    }

    @Test
    public void readNativeGeometry_closesDisplayAfterTranslationGeometryPropertyAndTransformFailures() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture translationFailure = NativeGeometryFixture.create(fixture);
        translationFailure.translateResult = false;
        assertThat(FrameResynchronizer.readNativeGeometry(translationFailure.component,
                translationFailure.x11, translationFailure.access).legacyOuter).isNull();
        verify(translationFailure.x11, times(1)).XCloseDisplay(translationFailure.display);

        final NativeGeometryFixture geometryFailure = NativeGeometryFixture.create(fixture);
        geometryFailure.geometryStatus = 0;
        assertThat(FrameResynchronizer.readNativeGeometry(geometryFailure.component,
                geometryFailure.x11, geometryFailure.access).legacyOuter).isNull();
        verify(geometryFailure.x11, times(1)).XCloseDisplay(geometryFailure.display);

        final NativeGeometryFixture transformFailure = NativeGeometryFixture.create(fixture);
        when(transformFailure.access.transform(transformFailure.component))
                .thenThrow(new IllegalStateException("transform failed"));
        assertThat(FrameResynchronizer.readNativeGeometry(transformFailure.component,
                transformFailure.x11, transformFailure.access).legacyOuter).isNull();
        verify(transformFailure.x11, times(1)).XFree(fixture.rawPointer);
        verify(transformFailure.x11, times(1)).XCloseDisplay(transformFailure.display);
    }

    @Test
    public void readNativeGeometry_returnsUnavailableWithoutOpeningDisplayWhenShellOrDisplayIsMissing() {
        final PropertyFixture fixture = PropertyFixture.values(0, X11.XA_CARDINAL.longValue(), 32,
                4, 0, 1, 1, 34, 5);
        final NativeGeometryFixture absentShell = NativeGeometryFixture.create(fixture);
        when(absentShell.access.shell(absentShell.component)).thenReturn(0L);
        final FrameResynchronizer.NativeSample absentShellSample = FrameResynchronizer.readNativeGeometry(
                absentShell.component, absentShell.x11, absentShell.access);
        assertThat(absentShellSample.unavailableReason).isNotEmpty();
        verify(absentShell.x11, times(0)).XOpenDisplay((String) null);

        final NativeGeometryFixture absentDisplay = NativeGeometryFixture.create(fixture);
        when(absentDisplay.x11.XOpenDisplay((String) null)).thenReturn(null);
        final FrameResynchronizer.NativeSample absentDisplaySample = FrameResynchronizer.readNativeGeometry(
                absentDisplay.component, absentDisplay.x11, absentDisplay.access);
        assertThat(absentDisplaySample.unavailableReason).isNotEmpty();
        verify(absentDisplay.x11, times(0)).XCloseDisplay(any(X11.Display.class));
        verify(absentDisplay.x11, times(0)).XFree(any(Pointer.class));
    }

    private static void assertPropertyCase(final String name, final PropertyFixture fixture,
            final boolean strictAvailable, final Rectangle expectedLegacy) {
        final NativeGeometryFixture nativeFixture = NativeGeometryFixture.create(fixture);
        final FrameResynchronizer.NativeSample sample = FrameResynchronizer.readNativeGeometry(
                nativeFixture.component, nativeFixture.x11, nativeFixture.access);

        assertThat(sample.extentsValid).as(name).isEqualTo(strictAvailable);
        assertThat(sample.legacyOuter).as(name).isEqualTo(expectedLegacy);
        if (strictAvailable) {
            assertThat(sample.unavailableReason).as(name).isNull();
            final long[] expectedStrictExtents = fixture.expectedStrictExtents;
            assertThat(sample.extents).as(name).containsExactly(expectedStrictExtents);
        }
        else {
            assertThat(sample.unavailableReason).as(name).isNotEmpty();
        }
        assertThat(nativeFixture.component.insetsCalls).as(name).isZero();
        verify(nativeFixture.access, times(1)).shell(nativeFixture.component);
        verify(nativeFixture.access, times(1)).transform(nativeFixture.component);
        verify(nativeFixture.x11, times(1)).XOpenDisplay((String) null);
        verify(nativeFixture.x11, times(1)).XDefaultRootWindow(nativeFixture.display);
        final ArgumentCaptor<X11.Window> translationShell = ArgumentCaptor.forClass(X11.Window.class);
        final ArgumentCaptor<X11.Drawable> geometryShell = ArgumentCaptor.forClass(X11.Drawable.class);
        final ArgumentCaptor<X11.Window> propertyShell = ArgumentCaptor.forClass(X11.Window.class);
        verify(nativeFixture.x11, times(1)).XTranslateCoordinates(eq(nativeFixture.display),
                translationShell.capture(), eq(nativeFixture.root), eq(0), eq(0), any(IntByReference.class),
                any(IntByReference.class), any(X11.WindowByReference.class));
        verify(nativeFixture.x11, times(1)).XGetGeometry(eq(nativeFixture.display),
                geometryShell.capture(), any(X11.WindowByReference.class), any(IntByReference.class),
                any(IntByReference.class), any(IntByReference.class), any(IntByReference.class),
                any(IntByReference.class), any(IntByReference.class));
        verify(nativeFixture.x11, times(1)).XInternAtom(nativeFixture.display,
                "_NET_FRAME_EXTENTS", false);
        verify(nativeFixture.x11, times(1)).XGetWindowProperty(eq(nativeFixture.display),
                propertyShell.capture(), any(X11.Atom.class), any(NativeLong.class), any(NativeLong.class),
                eq(false), any(X11.Atom.class), any(X11.AtomByReference.class), any(IntByReference.class),
                any(NativeLongByReference.class), any(NativeLongByReference.class), any(PointerByReference.class));
        assertThat(translationShell.getValue().longValue()).as("%s translation shell", name)
                .isEqualTo(nativeFixture.shell);
        assertThat(geometryShell.getValue().longValue()).as("%s geometry shell", name)
                .isEqualTo(nativeFixture.shell);
        assertThat(propertyShell.getValue().longValue()).as("%s property shell", name)
                .isEqualTo(nativeFixture.shell);
        if (fixture.rawPointer != null) {
            verify(nativeFixture.x11, times(1)).XFree(fixture.rawPointer);
        }
        else {
            verify(nativeFixture.x11, times(0)).XFree(any(Pointer.class));
        }
        verify(nativeFixture.x11, times(1)).XCloseDisplay(nativeFixture.display);
    }

    private static byte[] nativeSlots(final int nativeLongSize, final long... values) {
        final ByteBuffer buffer = ByteBuffer.allocate(nativeLongSize * values.length)
                .order(ByteOrder.nativeOrder());
        for (long value : values) {
            if (nativeLongSize == 4) {
                buffer.putInt((int) value);
            }
            else if (nativeLongSize == 8) {
                buffer.putLong(value);
            }
            else {
                throw new IllegalArgumentException("unsupported native long size " + nativeLongSize);
            }
        }
        return buffer.array();
    }

    private static final class PropertyFixture {
        final int status;
        final long actualType;
        final int format;
        final long nitems;
        final long bytesAfter;
        final byte[] payload;
        final boolean throwsOnRead;
        final long[] expectedStrictExtents;
        final Memory rawPointer;

        private PropertyFixture(final int status, final long actualType, final int format,
                final long nitems, final long bytesAfter, final byte[] payload,
                final boolean throwsOnRead, final boolean pointerPresent) {
            this.status = status;
            this.actualType = actualType;
            this.format = format;
            this.nitems = nitems;
            this.bytesAfter = bytesAfter;
            this.payload = payload == null ? new byte[0] : payload.clone();
            this.throwsOnRead = throwsOnRead;
            this.expectedStrictExtents = valuesFromPayload(this.payload);
            if (pointerPresent) {
                final long advertisedSlots = Math.max(4L, Math.max(0L, nitems));
                final long allocationSize = Math.max(this.payload.length,
                        advertisedSlots * NativeLong.SIZE);
                this.rawPointer = new Memory(allocationSize);
                if (this.payload.length > 0) {
                    this.rawPointer.write(0, this.payload, 0, this.payload.length);
                }
            }
            else {
                this.rawPointer = null;
            }
        }

        static PropertyFixture values(final int status, final long actualType, final int format,
                final long nitems, final long bytesAfter, final long... values) {
            return new PropertyFixture(status, actualType, format, nitems, bytesAfter,
                    nativeSlots(NativeLong.SIZE, values), false, true);
        }

        static PropertyFixture unreadable(final int status, final long actualType, final int format,
                final long nitems, final long bytesAfter, final long... values) {
            return new PropertyFixture(status, actualType, format, nitems, bytesAfter,
                    nativeSlots(NativeLong.SIZE, values), true, true);
        }

        static PropertyFixture withoutPointer(final int status, final long actualType, final int format,
                final long nitems, final long bytesAfter, final long... values) {
            return new PropertyFixture(status, actualType, format, nitems, bytesAfter,
                    nativeSlots(NativeLong.SIZE, values), false, false);
        }


        private static long[] valuesFromPayload(final byte[] payload) {
            if (payload.length < NativeLong.SIZE * 4) {
                return new long[0];
            }
            final ByteBuffer buffer = ByteBuffer.wrap(payload).order(ByteOrder.nativeOrder());
            final long[] values = new long[4];
            for (int i = 0; i < values.length; i++) {
                values[i] = NativeLong.SIZE == 4 ? buffer.getInt() & 0xffffffffL : buffer.getLong();
            }
            return values;
        }
    }

    private static final class CountingComponent extends java.awt.Container {
        int insetsCalls;

        @Override
        public java.awt.Insets getInsets() {
            insetsCalls++;
            return super.getInsets();
        }
    }

    private static final class NativeGeometryFixture {
        final CountingComponent component = new CountingComponent();
        final X11 x11 = mock(X11.class);
        final X11.Display display = new X11.Display();
        final Memory displayMemory = new Memory(NativeLong.SIZE);
        final X11.Window root = new X11.Window(1);
        X11.Window geometryRoot = root;
        final long shell = 100L;
        final X11.Atom propertyAtom = new X11.Atom(42);
        final FrameResynchronizer.NativePeerAccess access = mock(FrameResynchronizer.NativePeerAccess.class);
        final PropertyFixture property;
        boolean atomMissing;
        boolean translateResult = true;
        int geometryStatus = 1;
        int clientX = 228;
        int clientY = 214;
        int clientWidth = 1902;
        int clientHeight = 978;

        private NativeGeometryFixture(final PropertyFixture property) {
            this.property = property;
            display.setPointer(displayMemory);
            when(access.isX11Toolkit()).thenReturn(true);
            when(access.shell(component)).thenReturn(shell);
            when(access.transform(component)).thenReturn(new AffineTransform());
            when(x11.XOpenDisplay((String) null)).thenReturn(display);
            when(x11.XDefaultRootWindow(display)).thenReturn(root);
            when(x11.XInternAtom(display, "_NET_FRAME_EXTENTS", false)).thenAnswer(invocation ->
                    atomMissing ? null : propertyAtom);
            doAnswer(invocation -> {
                final IntByReference x = invocation.getArgument(5);
                final IntByReference y = invocation.getArgument(6);
                x.setValue(clientX);
                y.setValue(clientY);
                return translateResult;
            }).when(x11).XTranslateCoordinates(any(X11.Display.class), any(X11.Window.class),
                    any(X11.Window.class), eq(0), eq(0), any(IntByReference.class),
                    any(IntByReference.class), any(X11.WindowByReference.class));
            doAnswer(invocation -> {
                final X11.WindowByReference returnedRoot = invocation.getArgument(2);
                returnedRoot.getPointer().setNativeLong(0, new NativeLong(geometryRoot.longValue()));
                final IntByReference rootX = invocation.getArgument(3);
                final IntByReference rootY = invocation.getArgument(4);
                final IntByReference width = invocation.getArgument(5);
                final IntByReference height = invocation.getArgument(6);
                rootX.setValue(0);
                rootY.setValue(0);
                width.setValue(clientWidth);
                height.setValue(clientHeight);
                return geometryStatus;
            }).when(x11).XGetGeometry(any(X11.Display.class), any(X11.Drawable.class),
                    any(X11.WindowByReference.class), any(IntByReference.class),
                    any(IntByReference.class), any(IntByReference.class), any(IntByReference.class),
                    any(IntByReference.class), any(IntByReference.class));
            doAnswer((Answer<Integer>) invocation -> {
                if (this.property.throwsOnRead) {
                    throw new IllegalStateException("property read failed");
                }
                final X11.AtomByReference actualType = invocation.getArgument(7);
                final IntByReference format = invocation.getArgument(8);
                final NativeLongByReference nitems = invocation.getArgument(9);
                final NativeLongByReference bytesAfter = invocation.getArgument(10);
                final PointerByReference pointer = invocation.getArgument(11);
                actualType.getPointer().setNativeLong(0, new NativeLong(this.property.actualType));
                format.setValue(this.property.format);
                nitems.setValue(new NativeLong(this.property.nitems));
                bytesAfter.setValue(new NativeLong(this.property.bytesAfter));
                pointer.setValue(this.property.rawPointer);
                return this.property.status;
            }).when(x11).XGetWindowProperty(any(X11.Display.class), any(X11.Window.class),
                    any(X11.Atom.class), any(NativeLong.class), any(NativeLong.class), eq(false),
                    any(X11.Atom.class), any(X11.AtomByReference.class), any(IntByReference.class),
                    any(NativeLongByReference.class), any(NativeLongByReference.class),
                    any(PointerByReference.class));
        }

        static NativeGeometryFixture create(final PropertyFixture property) {
            return new NativeGeometryFixture(property);
        }
    }
}
