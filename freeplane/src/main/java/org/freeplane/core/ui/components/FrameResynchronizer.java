package org.freeplane.core.ui.components;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;

/**
 * Repairs the stale AWT window coordinate cache on the X11 toolkit so that
 * heavyweight FlatLaf popup windows (menus, combo box dropdowns) open at the
 * correct screen position after the window manager changes the frame geometry
 * (maximize, unmaximize, or arbitrary move). OpenJDK 11 with KWin/X11 keeps
 * reporting the pre-change origin via {@link java.awt.Component#getLocationOnScreen()}
 * long after the native window moved, which misplaces popups and makes them
 * dismiss on release.
 *
 * <p>Install once per top-level {@link JFrame} that hosts popup menus; the
 * resynchronizer acts only when the toolkit is X11 and the cached coordinates
 * actually differ from the native geometry.</p>
 */
public final class FrameResynchronizer extends WindowAdapter implements ComponentListener {
	private static final String X11_TOOLKIT_CLASS_NAME = "sun.awt.X11.XToolkit";
	private static final int RESYNCHRONIZATION_TOLERANCE = 4;

	/**
	 * Installs a {@link FrameResynchronizer} on the given frame. The listener
	 * must be added before the frame is shown so that startup-maximized windows
	 * are covered by {@code windowOpened} as well.
	 */
	public static void install(final JFrame frame) {
		final JRootPane rootPane = frame.getRootPane();
		if (rootPane.getClientProperty(FrameResynchronizer.class) != null) {
			return;
		}
		install(frame, new LiveGeometryAccess(frame), new SwingDeferredActions(), new SystemTimeSource());
	}

	static FrameResynchronizer install(final JFrame frame, final GeometryAccess geometry,
			final DeferredActions deferred, final TimeSource time) {
		final JRootPane rootPane = frame.getRootPane();
		final Object existing = rootPane.getClientProperty(FrameResynchronizer.class);
		if (existing instanceof FrameResynchronizer) {
			return (FrameResynchronizer) existing;
		}
		final FrameResynchronizer frameResynchronizer = new FrameResynchronizer(frame, geometry, deferred, time);
		rootPane.putClientProperty(FrameResynchronizer.class, frameResynchronizer);
		frame.addWindowListener(frameResynchronizer);
		frame.addWindowStateListener(frameResynchronizer);
		frame.addComponentListener(frameResynchronizer);
		return frameResynchronizer;
	}

	interface Cancellation {
		void cancel();
	}

	interface DeferredActions {
		Cancellation later(int delayMillis, Runnable action);

		Cancellation originLater(int delayMillis, Runnable action);

		void barrier(Runnable action);
	}

	interface TimeSource {
		long nanoTime();
	}

	interface NativePeerAccess {
		long shell(Component component);

		AffineTransform transform(Component component);

		boolean isX11Toolkit();
	}

	interface X11Provider {
		com.sun.jna.platform.unix.X11 instance();
	}

	interface PropertyCopier {
		byte[] copy(com.sun.jna.Pointer pointer, int nativeLongSize, int count);
	}

	static final class PropertyPayload {
		final int status;
		final long actualType;
		final int format;
		final long itemCount;
		final long bytesAfter;
		final boolean pointerPresent;
		final int nativeLongSize;
		final byte[] bytes;

		PropertyPayload(final int status, final long actualType, final int format, final long itemCount,
				final long bytesAfter, final boolean pointerPresent, final int nativeLongSize,
				final byte[] bytes) {
			this.status = status;
			this.actualType = actualType;
			this.format = format;
			this.itemCount = itemCount;
			this.bytesAfter = bytesAfter;
			this.pointerPresent = pointerPresent;
			this.nativeLongSize = nativeLongSize;
			this.bytes = bytes == null ? new byte[0] : bytes.clone();
		}
	}

	interface GeometryAccess {
		boolean isX11Toolkit();

		int state();

		boolean visible();

		boolean displayable();

		Rectangle bounds();

		AwtSnapshot awt();

		Rectangle legacyOuterBounds();

		NativeSample nativeSample();

		Rectangle[] screens();

		void requestBounds(Rectangle bounds);

		void requestOriginBounds(Rectangle bounds);

		PeerResizePreflight preflightPeerResize(PeerSizeTarget target);

		boolean resizePeer(int width, int height);

		void validateFrame();
	}

	static final class PeerResizePreflight {
		final boolean ready;
		final String reason;
		final long shell;
		final int nativeClientWidth;
		final int nativeClientHeight;

		private PeerResizePreflight(final boolean ready, final String reason, final long shell,
				final int nativeClientWidth, final int nativeClientHeight) {
			this.ready = ready;
			this.reason = reason;
			this.shell = shell;
			this.nativeClientWidth = nativeClientWidth;
			this.nativeClientHeight = nativeClientHeight;
		}

		static PeerResizePreflight ready(final long shell, final int nativeClientWidth,
				final int nativeClientHeight) {
			if (shell <= 0 || nativeClientWidth <= 0 || nativeClientHeight <= 0) {
				return unavailable("NATIVE_CONTEXT_UNAVAILABLE");
			}
			return new PeerResizePreflight(true, "READY", shell, nativeClientWidth, nativeClientHeight);
		}

		static PeerResizePreflight unavailable(final String reason) {
			final String diagnostic = reason == null || reason.length() == 0
					? "NATIVE_CONTEXT_UNAVAILABLE" : reason;
			return new PeerResizePreflight(false, diagnostic, 0, 0, 0);
		}
	}

	static final class PeerSizeTarget {
		final Dimension logicalOuterSize;
		final Dimension nativeClientSize;
		final long shell;
		final long[] extents;
		final AffineTransform transform;

		PeerSizeTarget(final Dimension logicalOuterSize, final Dimension nativeClientSize, final long shell,
				final long[] extents, final AffineTransform transform) {
			this.logicalOuterSize = logicalOuterSize == null ? null : new Dimension(logicalOuterSize);
			this.nativeClientSize = nativeClientSize == null ? null : new Dimension(nativeClientSize);
			this.shell = shell;
			this.extents = extents == null ? null : extents.clone();
			this.transform = transform == null ? null : new AffineTransform(transform);
		}
	}

	static final class AwtSnapshot {
		final Rectangle outer;
		final Point rootOrigin;
		final boolean available;

		AwtSnapshot(final Rectangle outer, final Point rootOrigin, final boolean available) {
			this.outer = outer == null ? null : new Rectangle(outer);
			this.rootOrigin = rootOrigin == null ? null : new Point(rootOrigin);
			this.available = available && this.outer != null && this.rootOrigin != null;
		}
	}

	static final class NativeSample {
		final Rectangle legacyOuter;
		final long shell;
		final long root;
		final int clientX;
		final int clientY;
		final int clientWidth;
		final int clientHeight;
		final long[] extents;
		final boolean extentsValid;
		final AffineTransform transform;
		final Point logicalClient;
		final Dimension logicalClientSize;
		final int[] logicalExtents;
		final Rectangle strictOuter;
		final String unavailableReason;

		NativeSample(final Rectangle legacyOuter, final long shell, final long root, final int clientX,
				final int clientY, final int clientWidth, final int clientHeight, final long[] extents,
				final boolean extentsValid, final AffineTransform transform, final Point logicalClient,
				final Dimension logicalClientSize, final int[] logicalExtents, final Rectangle strictOuter,
				final String unavailableReason) {
			this.legacyOuter = legacyOuter == null ? null : new Rectangle(legacyOuter);
			this.shell = shell;
			this.root = root;
			this.clientX = clientX;
			this.clientY = clientY;
			this.clientWidth = clientWidth;
			this.clientHeight = clientHeight;
			this.extents = extents == null ? null : extents.clone();
			this.extentsValid = extentsValid;
			this.transform = transform == null ? null : new AffineTransform(transform);
			this.logicalClient = logicalClient == null ? null : new Point(logicalClient);
			this.logicalClientSize = logicalClientSize == null ? null : new Dimension(logicalClientSize);
			this.logicalExtents = logicalExtents == null ? null : logicalExtents.clone();
			this.strictOuter = strictOuter == null ? null : new Rectangle(strictOuter);
			this.unavailableReason = unavailableReason;
		}

		Point legacyClientOrigin() {
			if (legacyOuter == null) {
				return null;
			}
			final double scaleX = transform == null ? 1.0 : transform.getScaleX();
			final double scaleY = transform == null ? 1.0 : transform.getScaleY();
			return new Point((int) Math.round(clientX / (scaleX > 0 ? scaleX : 1.0)),
					(int) Math.round(clientY / (scaleY > 0 ? scaleY : 1.0)));
		}
	}

	static final class OriginTriple {
		final NativeSample first;
		final AwtSnapshot awt;
		final NativeSample second;
		final boolean internallyStable;
		final boolean outerMatches;
		final boolean originsMatch;
		final long firstNanos;
		final long awtNanos;
		final long secondNanos;

		OriginTriple(final NativeSample first, final AwtSnapshot awt, final NativeSample second,
				final boolean internallyStable, final boolean outerMatches, final boolean originsMatch,
				final long firstNanos, final long awtNanos, final long secondNanos) {
			this.first = first;
			this.awt = awt;
			this.second = second;
			this.internallyStable = internallyStable;
			this.outerMatches = outerMatches;
			this.originsMatch = originsMatch;
			this.firstNanos = firstNanos;
			this.awtNanos = awtNanos;
			this.secondNanos = secondNanos;
		}
	}

	static final class OriginDiagnostics {
		final long lifecycleGeneration;
		final long originGeneration;
		final int observations;
		final int remaining;
		final int repairAttempts;
		final int requests;
		final boolean active;
		final boolean timerPending;
		final String closureReason;

		OriginDiagnostics(final long lifecycleGeneration, final long originGeneration,
				final int observations, final int remaining, final int repairAttempts,
				final int requests, final boolean active, final boolean timerPending,
				final String closureReason) {
			this.lifecycleGeneration = lifecycleGeneration;
			this.originGeneration = originGeneration;
			this.observations = observations;
			this.remaining = remaining;
			this.repairAttempts = repairAttempts;
			this.requests = requests;
			this.active = active;
			this.timerPending = timerPending;
			this.closureReason = closureReason;
		}
	}

	static final class OriginTraceEntry {
		final String kind;
		final long nanos;
		final NativeSample nativeSample;
		final AwtSnapshot awtSnapshot;
		final Rectangle requestedBounds;
		final Dimension requestedSize;
		final Boolean effective;
		final String reason;

		OriginTraceEntry(final String kind, final long nanos, final NativeSample nativeSample,
				final AwtSnapshot awtSnapshot, final Rectangle requestedBounds,
				final Dimension requestedSize, final Boolean effective, final String reason) {
			this.kind = kind;
			this.nanos = nanos;
			this.nativeSample = copyNativeSample(nativeSample);
			this.awtSnapshot = copyAwtSnapshot(awtSnapshot);
			this.requestedBounds = requestedBounds == null ? null : new Rectangle(requestedBounds);
			this.requestedSize = requestedSize == null ? null : new Dimension(requestedSize);
			this.effective = effective;
			this.reason = reason;
		}
	}

	private static NativeSample copyNativeSample(final NativeSample sample) {
		if (sample == null) {
			return null;
		}
		return new NativeSample(sample.legacyOuter, sample.shell, sample.root, sample.clientX,
				sample.clientY, sample.clientWidth, sample.clientHeight, sample.extents,
				sample.extentsValid, sample.transform, sample.logicalClient, sample.logicalClientSize,
				sample.logicalExtents, sample.strictOuter, sample.unavailableReason);
	}

	private static AwtSnapshot copyAwtSnapshot(final AwtSnapshot snapshot) {
		if (snapshot == null) {
			return null;
		}
		return new AwtSnapshot(snapshot.outer, snapshot.rootOrigin, snapshot.available);
	}

	private static final class ComparablePosition {
		final long shell;
		final long root;
		final Point logicalClient;
		final AffineTransform transform;

		ComparablePosition(final long shell, final long root, final Point logicalClient,
				final AffineTransform transform) {
			this.shell = shell;
			this.root = root;
			this.logicalClient = new Point(logicalClient);
			this.transform = transform == null ? null : new AffineTransform(transform);
		}

		boolean sameContext(final ComparablePosition other) {
			return other != null && shell == other.shell && root == other.root
					&& sameTransform(transform, other.transform);
		}

		boolean sameLogicalPosition(final ComparablePosition other) {
			return other != null && logicalClient.equals(other.logicalClient);
		}

		@Override
		public boolean equals(final Object other) {
			if (!(other instanceof ComparablePosition)) {
				return false;
			}
			final ComparablePosition position = (ComparablePosition) other;
			return sameContext(position) && sameLogicalPosition(position);
		}

		@Override
		public int hashCode() {
			int result = (int) (shell ^ shell >>> 32);
			result = 31 * result + (int) (root ^ root >>> 32);
			result = 31 * result + logicalClient.hashCode();
			return 31 * result + (transform == null ? 0 : transform.hashCode());
		}
	}

	private static final class OriginCandidate {
		final Rectangle outer;
		final PeerSizeTarget target;
		final long timestamp;

		OriginCandidate(final Rectangle outer, final PeerSizeTarget target, final long timestamp) {
			this.outer = new Rectangle(outer);
			this.target = target;
			this.timestamp = timestamp;
		}
	}

	private static final class OriginEpisode {
		final long generation;
		final List<ComparablePosition> retainedPositions = new ArrayList<>();
		int observations;
		OriginCandidate candidate;
		PeerSizeTarget eligibleTarget;
		Cancellation timer;
		long timerGeneration;
		Rectangle originalGeometry;
		Rectangle expectedNormalBounds;
		boolean restoredGeometryObserved;
		boolean restoreBoundsRequestIssued;
		Rectangle intermediateGeometry;
		String closureReason;
		String abortReason;
		boolean active = true;
		int repairAttempts;
		int requests;

		OriginEpisode(final long generation) {
			this.generation = generation;
		}
	}

	interface PeerResizeAccess {
		boolean isX11Toolkit();
		void resolveMethods() throws Exception;
		void lock() throws Exception;
		void unlock() throws Exception;
		Object peer(Component component) throws Exception;
		boolean disposed(Object peer) throws Exception;
		long shell(Object peer) throws Exception;
		long display() throws Exception;
		AffineTransform transform(Object peer) throws Exception;
		PropertyPayload extents(long display, long shell) throws Exception;
		int scaleUp(Object peer, int value) throws Exception;
		void resize(long display, long shell, int width, int height) throws Exception;
		void sync(long display) throws Exception;
		void setSize(Component component, int width, int height) throws Exception;
	}

	static final class LiveGeometryAccess implements GeometryAccess, NativePeerAccess {
		private final JFrame frame;
		private final PeerResizeAccess peerAccess;
		private final X11Provider x11Provider;
		private PeerSizeTarget preparedTarget;

		LiveGeometryAccess(final JFrame frame) {
			this(frame, new ReflectivePeerResizeAccess(), new X11Provider() {
				@Override
				public com.sun.jna.platform.unix.X11 instance() {
					return com.sun.jna.platform.unix.X11.INSTANCE;
				}
			});
		}

		LiveGeometryAccess(final JFrame frame, final PeerResizeAccess peerAccess) {
			this(frame, peerAccess, new X11Provider() {
				@Override
				public com.sun.jna.platform.unix.X11 instance() {
					return com.sun.jna.platform.unix.X11.INSTANCE;
				}
			});
		}

		LiveGeometryAccess(final JFrame frame, final PeerResizeAccess peerAccess, final X11Provider x11Provider) {
			this.frame = frame;
			this.peerAccess = peerAccess;
			this.x11Provider = x11Provider;
		}

		@Override
		public boolean isX11Toolkit() {
			return peerAccess.isX11Toolkit();
		}

		@Override
		public long shell(final Component component) {
			return resolveShell(component);
		}

		@Override
		public AffineTransform transform(final Component component) {
			final GraphicsConfiguration graphicsConfiguration = component.getGraphicsConfiguration();
			return graphicsConfiguration == null ? null
					: new AffineTransform(graphicsConfiguration.getDefaultTransform());
		}

		@Override
		public int state() {
			return frame.getExtendedState();
		}

		@Override
		public boolean visible() {
			return frame.isVisible();
		}

		@Override
		public boolean displayable() {
			return frame.isDisplayable();
		}

		@Override
		public Rectangle bounds() {
			return new Rectangle(frame.getBounds());
		}

		@Override
		public AwtSnapshot awt() {
			final Rectangle outer = frame.getBounds();
			Point rootOrigin = null;
			try {
				if (frame.isDisplayable()) {
					rootOrigin = frame.getRootPane().getLocationOnScreen();
				}
			}
			catch (Throwable ignored) {
			}
			return new AwtSnapshot(outer, rootOrigin, true);
		}

		@Override
		public Rectangle legacyOuterBounds() {
			return nativeSample().legacyOuter;
		}

		@Override
		public NativeSample nativeSample() {
			return readNativeGeometry(frame, x11Provider, this);
		}

		@Override
		public Rectangle[] screens() {
			final Rectangle[] screenBounds = getScreenBounds();
			final Rectangle[] copy = new Rectangle[screenBounds.length];
			for (int i = 0; i < screenBounds.length; i++) {
				copy[i] = screenBounds[i] == null ? null : new Rectangle(screenBounds[i]);
			}
			return copy;
		}

		@Override
		public void requestBounds(final Rectangle bounds) {
			frame.setBounds(new Rectangle(bounds));
		}

		@Override
		public void requestOriginBounds(final Rectangle bounds) {
			frame.setBounds(new Rectangle(bounds));
		}

		@Override
		public PeerResizePreflight preflightPeerResize(final PeerSizeTarget target) {
			preparedTarget = null;
			try {
				if (!peerAccess.isX11Toolkit()) {
					return PeerResizePreflight.unavailable("NOT_X11");
				}
				peerAccess.resolveMethods();
				peerAccess.lock();
				try {
					final Object peer = livePeer();
					final long shell = peerAccess.shell(peer);
					if (shell <= 0) {
						return PeerResizePreflight.unavailable("NO_LIVE_PEER");
					}
					final long display = peerAccess.display();
					if (display == 0) {
						return PeerResizePreflight.unavailable("NO_DISPLAY");
					}
					final SizeContext context = sizeContext(peer, display, shell);
					final Dimension size = nativeSize(target, context);
					if (shell != target.shell || !sameTransform(context.transform, target.transform)
							|| !sameLongArray(context.extents, target.extents) || peer != livePeer()) {
						return PeerResizePreflight.unavailable("TARGET_CONTEXT_CHANGED");
					}
					preparedTarget = new PeerSizeTarget(target.logicalOuterSize, size, shell,
							context.extents, context.transform);
					return PeerResizePreflight.ready(shell, size.width, size.height);
				}
				finally {
					peerAccess.unlock();
				}
			}
			catch (PeerResizeUnavailable failure) {
				preparedTarget = null;
				return PeerResizePreflight.unavailable(failure.reason);
			}
			catch (Throwable failure) {
				preparedTarget = null;
				return PeerResizePreflight.unavailable("REFLECTION_UNAVAILABLE");
			}
		}

		@Override
		public boolean resizePeer(final int width, final int height) {
			final PeerSizeTarget target = preparedTarget;
			preparedTarget = null;
			if (target == null || target.logicalOuterSize.width != width || target.logicalOuterSize.height != height) {
				return false;
			}
			boolean locked = false;
			try {
				peerAccess.lock();
				locked = true;
				final Object peer = livePeer();
				final long shell = peerAccess.shell(peer);
				final long display = peerAccess.display();
				if (shell <= 0 || display == 0) {
					return false;
				}
				Dimension size = new Dimension(target.nativeClientSize);
				boolean validContext = true;
				try {
					size = nativeSize(target, sizeContext(peer, display, shell));
				}
				catch (Exception failure) {
					// A started pair still owes its single live size-only cleanup request.
					validContext = false;
				}
				if (peer != livePeer()) {
					return false;
				}
				peerAccess.resize(display, shell, size.width, size.height);
				peerAccess.sync(display);
				peerAccess.setSize(frame, width, height);
				return validContext;
			}
			catch (Throwable failure) {
				return false;
			}
			finally {
				if (locked) {
					try {
						peerAccess.unlock();
					}
					catch (Exception ignored) {
					}
				}
			}
		}

		private Object livePeer() throws Exception {
			if (!frame.isDisplayable()) {
				throw new PeerResizeUnavailable("NO_LIVE_PEER");
			}
			final Object peer = peerAccess.peer(frame);
			if (peer == null || peerAccess.disposed(peer)) {
				throw new PeerResizeUnavailable("NO_LIVE_PEER");
			}
			return peer;
		}

		private SizeContext sizeContext(final Object peer, final long display, final long shell) throws Exception {
			final long[] extents;
			try {
				extents = decodeStrictExtents(peerAccess.extents(display, shell));
			}
			catch (Exception failure) {
				throw new PeerResizeUnavailable("NATIVE_CONTEXT_UNAVAILABLE");
			}
			if (extents == null) {
				throw new PeerResizeUnavailable("NATIVE_CONTEXT_UNAVAILABLE");
			}
			final AffineTransform transform = peerAccess.transform(peer);
			if (!supportedSizeTransform(transform)) {
				throw new PeerResizeUnavailable("UNSUPPORTED_TRANSFORM");
			}
			return new SizeContext(peer, shell, extents, transform);
		}

		private Dimension nativeSize(final PeerSizeTarget target, final SizeContext context) throws Exception {
			if (target == null || target.logicalOuterSize == null || target.nativeClientSize == null
					|| target.logicalOuterSize.width <= 0 || target.logicalOuterSize.height <= 0
					|| target.nativeClientSize.width <= 0 || target.nativeClientSize.height <= 0) {
				throw new PeerResizeUnavailable("UNREPRESENTABLE_SIZE");
			}
			final double scaleX = context.transform.getScaleX();
			final double scaleY = context.transform.getScaleY();
			final Integer left = logicalField(context.extents[0], scaleX);
			final Integer right = logicalField(context.extents[1], scaleX);
			final Integer top = logicalField(context.extents[2], scaleY);
			final Integer bottom = logicalField(context.extents[3], scaleY);
			if (left == null || right == null || top == null || bottom == null) {
				throw new PeerResizeUnavailable("UNREPRESENTABLE_SIZE");
			}
			final long logicalWidth = (long) target.logicalOuterSize.width - left - right;
			final long logicalHeight = (long) target.logicalOuterSize.height - top - bottom;
			if (logicalWidth <= 0 || logicalHeight <= 0 || logicalWidth > Integer.MAX_VALUE
					|| logicalHeight > Integer.MAX_VALUE) {
				throw new PeerResizeUnavailable("UNREPRESENTABLE_SIZE");
			}
			final Dimension size;
			if (context.shell == target.shell && sameTransform(context.transform, target.transform)
					&& sameLongArray(context.extents, target.extents)) {
				size = new Dimension(target.nativeClientSize);
			}
			else {
				final double rawWidth = logicalWidth * scaleX;
				final double rawHeight = logicalHeight * scaleY;
				if (!Double.isFinite(rawWidth) || !Double.isFinite(rawHeight)
						|| rawWidth > Integer.MAX_VALUE || rawHeight > Integer.MAX_VALUE) {
					throw new PeerResizeUnavailable("UNREPRESENTABLE_SIZE");
				}
				size = new Dimension(peerAccess.scaleUp(context.peer, (int) logicalWidth),
						peerAccess.scaleUp(context.peer, (int) logicalHeight));
			}
			final Integer checkedWidth = logicalField(size.width, scaleX);
			final Integer checkedHeight = logicalField(size.height, scaleY);
			if (size.width <= 0 || size.height <= 0 || checkedWidth == null || checkedHeight == null
					|| checkedWidth.longValue() + left + right != target.logicalOuterSize.width
					|| checkedHeight.longValue() + top + bottom != target.logicalOuterSize.height) {
				throw new PeerResizeUnavailable("UNREPRESENTABLE_SIZE");
			}
			return size;
		}

		@Override
		public void validateFrame() {
			frame.validate();
		}

		Rectangle graphicsConfigurationBounds() {
			final GraphicsConfiguration graphicsConfiguration = frame.getGraphicsConfiguration();
			if (graphicsConfiguration == null) {
				return null;
			}
			try {
				return getWorkAreaBounds(graphicsConfiguration.getBounds(),
						Toolkit.getDefaultToolkit().getScreenInsets(graphicsConfiguration));
			}
			catch (RuntimeException unavailableInsets) {
				return null;
			}
		}
	}

	private static final class PeerResizeUnavailable extends Exception {
		private static final long serialVersionUID = 1L;
		final String reason;

		PeerResizeUnavailable(final String reason) {
			this.reason = reason;
		}
	}

	private static final class SizeContext {
		final Object peer;
		final long shell;
		final long[] extents;
		final AffineTransform transform;

		SizeContext(final Object peer, final long shell, final long[] extents, final AffineTransform transform) {
			this.peer = peer;
			this.shell = shell;
			this.extents = extents;
			this.transform = transform;
		}
	}

	private static boolean supportedSizeTransform(final AffineTransform transform) {
		if (transform == null) {
			return false;
		}
		final double[] matrix = new double[6];
		transform.getMatrix(matrix);
		for (final double value : matrix) {
			if (!Double.isFinite(value)) {
				return false;
			}
		}
		return matrix[0] > 0 && matrix[3] > 0 && matrix[1] == 0 && matrix[2] == 0;
	}

	static class ReflectivePeerResizeAccess implements PeerResizeAccess {
		private java.lang.reflect.Method awtLock;
		private java.lang.reflect.Method awtUnlock;
		private java.lang.reflect.Method componentAccessor;
		private java.lang.reflect.Method getPeer;
		private java.lang.reflect.Method setSize;
		private java.lang.reflect.Method getShell;
		private java.lang.reflect.Method isDisposed;
		private java.lang.reflect.Method getDisplay;
		private java.lang.reflect.Method getConfiguration;
		private java.lang.reflect.Method scaleUp;
		private java.lang.reflect.Method resizeWindow;
		private java.lang.reflect.Method sync;

		java.lang.reflect.Method method(final String owner, final String name, final Class<?>... parameters)
				throws Exception {
			final java.lang.reflect.Method method = Class.forName(owner).getDeclaredMethod(name, parameters);
			method.setAccessible(true);
			return method;
		}

		@Override
		public boolean isX11Toolkit() {
			return FrameResynchronizer.isX11Toolkit();
		}

		@Override
		public void resolveMethods() throws Exception {
			awtLock = method("sun.awt.SunToolkit", "awtLock");
			awtUnlock = method("sun.awt.SunToolkit", "awtUnlock");
			componentAccessor = method("sun.awt.AWTAccessor", "getComponentAccessor");
			getPeer = method("sun.awt.AWTAccessor$ComponentAccessor", "getPeer", Component.class);
			setSize = method("sun.awt.AWTAccessor$ComponentAccessor", "setSize", Component.class, int.class, int.class);
			getShell = method("sun.awt.X11.XDecoratedPeer", "getShell");
			isDisposed = method("sun.awt.X11.XBaseWindow", "isDisposed");
			getDisplay = method("sun.awt.X11.XToolkit", "getDisplay");
			getConfiguration = method("sun.awt.X11.XComponentPeer", "getGraphicsConfiguration");
			scaleUp = method("sun.awt.X11.XWindow", "scaleUp", int.class);
			resizeWindow = method("sun.awt.X11.XlibWrapper", "XResizeWindow",
					long.class, long.class, int.class, int.class);
			sync = method("sun.awt.X11.XlibWrapper", "XSync", long.class, int.class);
		}

		@Override public void lock() throws Exception { awtLock.invoke(null); }
		@Override public void unlock() throws Exception { awtUnlock.invoke(null); }
		@Override public Object peer(final Component component) throws Exception {
			return getPeer.invoke(componentAccessor.invoke(null), component);
		}
		@Override public boolean disposed(final Object peer) throws Exception {
			return (Boolean) isDisposed.invoke(peer);
		}
		@Override public long shell(final Object peer) throws Exception {
			return ((Number) getShell.invoke(peer)).longValue();
		}
		@Override public long display() throws Exception { return ((Number) getDisplay.invoke(null)).longValue(); }
		@Override public AffineTransform transform(final Object peer) throws Exception {
			final GraphicsConfiguration configuration = (GraphicsConfiguration) getConfiguration.invoke(peer);
			return configuration == null ? null : new AffineTransform(configuration.getDefaultTransform());
		}
		@Override public int scaleUp(final Object peer, final int value) throws Exception {
			return ((Number) scaleUp.invoke(peer, value)).intValue();
		}
		@Override public void resize(final long display, final long shell, final int width, final int height)
				throws Exception {
			resizeWindow.invoke(null, display, shell, width, height);
		}
		@Override public void sync(final long display) throws Exception {
			sync.invoke(null, display, 0);
		}
		@Override public void setSize(final Component component, final int width, final int height) throws Exception {
			setSize.invoke(componentAccessor.invoke(null), component, width, height);
		}

		com.sun.jna.platform.unix.X11 nativeX11() {
			return com.sun.jna.platform.unix.X11.INSTANCE;
		}

		@Override
		public PropertyPayload extents(final long displayPointer, final long shell) {
			final com.sun.jna.platform.unix.X11 x11 = nativeX11();
			final com.sun.jna.platform.unix.X11.Display display = new com.sun.jna.platform.unix.X11.Display();
			display.setPointer(new com.sun.jna.Pointer(displayPointer));
			final com.sun.jna.ptr.PointerByReference data = new com.sun.jna.ptr.PointerByReference();
			try {
				final com.sun.jna.platform.unix.X11.Atom property = x11.XInternAtom(display, "_NET_FRAME_EXTENTS", false);
				final com.sun.jna.platform.unix.X11.AtomByReference type = new com.sun.jna.platform.unix.X11.AtomByReference();
				final com.sun.jna.ptr.IntByReference format = new com.sun.jna.ptr.IntByReference();
				final com.sun.jna.ptr.NativeLongByReference count = new com.sun.jna.ptr.NativeLongByReference();
				final com.sun.jna.ptr.NativeLongByReference remaining = new com.sun.jna.ptr.NativeLongByReference();
				final int status = x11.XGetWindowProperty(display, new com.sun.jna.platform.unix.X11.Window(shell),
						property, new com.sun.jna.NativeLong(0), new com.sun.jna.NativeLong(4), false,
						new com.sun.jna.platform.unix.X11.Atom(0), type, format, count, remaining, data);
				final byte[] bytes = status == 0 && format.getValue() == 32 && count.getValue().longValue() == 4
						&& data.getValue() != null ? data.getValue().getByteArray(0, 4 * com.sun.jna.NativeLong.SIZE) : null;
				return new PropertyPayload(status, type.getValue() == null ? 0 : type.getValue().longValue(),
						format.getValue(), count.getValue().longValue(), remaining.getValue().longValue(),
						data.getValue() != null, com.sun.jna.NativeLong.SIZE, bytes);
			}
			finally {
				if (data.getValue() != null) {
					x11.XFree(data.getValue());
				}
			}
		}
	}

	private static final class SwingDeferredActions implements DeferredActions {
		@Override
		public Cancellation later(final int delayMillis, final Runnable action) {
			return createTimer(delayMillis, action);
		}

		@Override
		public Cancellation originLater(final int delayMillis, final Runnable action) {
			return createTimer(delayMillis, action);
		}

		private static Cancellation createTimer(final int delayMillis, final Runnable action) {
			final javax.swing.Timer timer = new javax.swing.Timer(delayMillis,
					event -> action.run());
			timer.setRepeats(false);
			timer.start();
			return new Cancellation() {
				@Override
				public void cancel() {
					timer.stop();
				}
			};
		}

		@Override
		public void barrier(final Runnable action) {
			SwingUtilities.invokeLater(action);
		}
	}

	private static final class SystemTimeSource implements TimeSource {
		@Override
		public long nanoTime() {
			return System.nanoTime();
		}
	}

	static boolean needsFrameResynchronization(final boolean isX11Toolkit, final int windowState,
			final Rectangle frameBounds, final Rectangle targetBounds) {
		return isX11Toolkit && (windowState & Frame.ICONIFIED) == 0
				&& frameBounds != null && targetBounds != null
				&& (frameBounds.x != targetBounds.x || frameBounds.y != targetBounds.y);
	}

	static boolean needsNormalWindowResynchronization(final boolean isX11Toolkit, final int windowState,
			final Rectangle frameBounds, final Rectangle nativeBounds) {
		if (!isX11Toolkit
				|| (windowState & (Frame.MAXIMIZED_BOTH | Frame.ICONIFIED)) != 0
				|| frameBounds == null || nativeBounds == null) {
			return false;
		}
		// Only trust the native geometry while the window sizes agree. A size
		// difference indicates the window manager is still placing or resizing the
		// window, and acting on such transient geometry makes the window shrink.
		if (Math.abs(frameBounds.width - nativeBounds.width) > RESYNCHRONIZATION_TOLERANCE
				|| Math.abs(frameBounds.height - nativeBounds.height) > RESYNCHRONIZATION_TOLERANCE) {
			return false;
		}
		return Math.abs(frameBounds.x - nativeBounds.x) > RESYNCHRONIZATION_TOLERANCE
				|| Math.abs(frameBounds.y - nativeBounds.y) > RESYNCHRONIZATION_TOLERANCE;
	}

	static boolean needsMaximizedFrameResynchronization(final boolean isX11Toolkit, final int windowState,
			final Rectangle nativeBounds, final Rectangle targetBounds) {
		return (windowState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
				&& isX11Toolkit && (windowState & Frame.ICONIFIED) == 0
				&& nativeBounds != null && targetBounds != null
				&& !nativeBounds.equals(targetBounds);
	}

	static boolean needsNormalFrameResynchronization(final boolean isX11Toolkit, final int oldState,
			final int newState, final Rectangle frameBounds, final Rectangle normalBounds) {
		return (oldState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
				&& (newState & Frame.MAXIMIZED_BOTH) != Frame.MAXIMIZED_BOTH
				&& needsFrameResynchronization(isX11Toolkit, newState, frameBounds, normalBounds);
	}

	static boolean isFullRestore(final int oldState, final int newState, final int actualState) {
		return (oldState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
				&& (oldState & Frame.ICONIFIED) == 0
				&& newState == Frame.NORMAL && actualState == Frame.NORMAL;
	}

	static Rectangle findTargetScreenBounds(final Rectangle frameBounds, final Rectangle[] screenBounds) {
		if (frameBounds == null || screenBounds == null) {
			return null;
		}
		Rectangle targetBounds = null;
		long largestIntersectionArea = 0;
		for (final Rectangle screenBound : screenBounds) {
			if (screenBound == null) {
				continue;
			}
			final Rectangle intersection = frameBounds.intersection(screenBound);
			final long intersectionArea = (long) Math.max(0, intersection.width)
					* Math.max(0, intersection.height);
			if (intersectionArea > largestIntersectionArea) {
				largestIntersectionArea = intersectionArea;
				targetBounds = screenBound;
			}
		}
		return targetBounds == null ? null : new Rectangle(targetBounds);
	}

	static boolean shouldScheduleDeferredResynchronization(final boolean maximized, final boolean stable) {
		return !maximized || !stable;
	}

	static Rectangle getWorkAreaBounds(final Rectangle screenBounds, final Insets insets) {
		if (screenBounds == null || insets == null) {
			return null;
		}
		final int width = screenBounds.width - insets.left - insets.right;
		final int height = screenBounds.height - insets.top - insets.bottom;
		if (width <= 0 || height <= 0) {
			return null;
		}
		return new Rectangle(screenBounds.x + insets.left, screenBounds.y + insets.top, width, height);
	}

	static Rectangle findTargetMaximizedBounds(final Rectangle nativeBounds, final Rectangle normalBounds,
			final Rectangle[] workAreaBounds, final Rectangle fallbackWorkArea) {
		Rectangle targetBounds = findTargetScreenBounds(nativeBounds, workAreaBounds);
		if (targetBounds == null) {
			targetBounds = findTargetScreenBounds(normalBounds, workAreaBounds);
		}
		if (targetBounds != null) {
			return targetBounds;
		}
		return fallbackWorkArea == null ? null : new Rectangle(fallbackWorkArea);
	}

	static final class MaximizedResynchronizationGuard {
		private static final int MAX_ATTEMPTS = 10;
		private Rectangle targetBounds;
		private int attempts;

		boolean shouldRequest(final Rectangle currentBounds, final Rectangle targetBounds) {
			if (currentBounds == null || targetBounds == null || currentBounds.equals(targetBounds)) {
				reset();
				return false;
			}
			if (!targetBounds.equals(this.targetBounds)) {
				this.targetBounds = new Rectangle(targetBounds);
				attempts = 0;
			}
			if (attempts >= MAX_ATTEMPTS) {
				return false;
			}
			attempts++;
			return true;
		}

		boolean isExhausted() {
			return attempts >= MAX_ATTEMPTS;
		}

		void reset() {
			targetBounds = null;
			attempts = 0;
		}
	}

	private static boolean isX11Toolkit() {
		return X11_TOOLKIT_CLASS_NAME.equals(Toolkit.getDefaultToolkit().getClass().getName());
	}

	private boolean resynchronizeMaximizedFrame(final int windowState,
			final Rectangle nativeBounds, final Rectangle normalBounds) {
		final Rectangle graphicsConfigurationWorkArea = geometry instanceof LiveGeometryAccess
				? ((LiveGeometryAccess) geometry).graphicsConfigurationBounds() : null;
		final Rectangle targetBounds = findTargetMaximizedBounds(nativeBounds, normalBounds,
				geometry.screens(), graphicsConfigurationWorkArea);
		if (!needsMaximizedFrameResynchronization(geometry.isX11Toolkit(), windowState,
				nativeBounds, targetBounds)) {
			maximizedResynchronizationGuard.reset();
			return resynchronizeAwtClientOrigin(targetBounds);
		}
		clearAwtCacheResynchronizationRequestIfConverged();
		if (!maximizedResynchronizationGuard.shouldRequest(nativeBounds, targetBounds)) {
			return true;
		}
		geometry.requestBounds(targetBounds);
		geometry.validateFrame();
		return false;
	}

	private boolean resynchronizeAwtClientOrigin(final Rectangle targetBounds) {
		if (targetBounds == null) {
			return true;
		}
		final NativeSample sample = geometry.nativeSample();
		final AwtSnapshot awt = geometry.awt();
		final Point nativeOrigin = sample == null ? null : sample.legacyClientOrigin();
		final Point awtOrigin = awt == null ? null : awt.rootOrigin;
		if (nativeOrigin == null || awtOrigin == null) {
			return true;
		}
		if (!needsAwtClientOriginResynchronization(awtOrigin, nativeOrigin)) {
			awtCacheResynchronizationRequested = false;
			return true;
		}
		if (!awtCacheResynchronizationRequested) {
			awtCacheResynchronizationRequested = true;
			geometry.requestBounds(targetBounds);
			geometry.validateFrame();
		}
		return false;
	}

	private void clearAwtCacheResynchronizationRequestIfConverged() {
		if (!awtCacheResynchronizationRequested) {
			return;
		}
		final NativeSample sample = geometry.nativeSample();
		final AwtSnapshot awt = geometry.awt();
		final Point nativeOrigin = sample == null ? null : sample.legacyClientOrigin();
		final Point awtOrigin = awt == null ? null : awt.rootOrigin;
		if (nativeOrigin != null && awtOrigin != null
				&& !needsAwtClientOriginResynchronization(awtOrigin, nativeOrigin)) {
			awtCacheResynchronizationRequested = false;
		}
	}

	static boolean needsAwtClientOriginResynchronization(final Point awtOrigin, final Point nativeOrigin) {
		return awtOrigin != null && nativeOrigin != null
				&& (Math.abs(awtOrigin.x - nativeOrigin.x) > RESYNCHRONIZATION_TOLERANCE
						|| Math.abs(awtOrigin.y - nativeOrigin.y) > RESYNCHRONIZATION_TOLERANCE);
	}

	private void resynchronizeNormalFrame(final int windowState, final Rectangle nativeBounds) {
		if (needsNormalWindowResynchronization(geometry.isX11Toolkit(), windowState,
				geometry.bounds(), nativeBounds)) {
			geometry.requestBounds(nativeBounds);
			geometry.validateFrame();
		}
	}

	/**
	 * Returns the current window manager frame bounds (including decorations) of the
	 * given component as a screen rectangle in logical pixels, or {@code null} if the
	 * bounds cannot be queried or are implausible (e.g. while the window is still
	 * being placed). Only available on the X11 toolkit and only when the component
	 * has a native shell window.
	 */
	static Rectangle getNativeWindowBounds(final Component component) {
		if (!isX11Toolkit() || component == null) {
			return null;
		}
		final NativePeerAccess access = new NativePeerAccess() {
			@Override
			public long shell(final Component ignored) {
				return resolveShell(component);
			}

			@Override
			public AffineTransform transform(final Component ignored) {
				return readGraphicsTransform(component);
			}

			@Override
			public boolean isX11Toolkit() {
				return true;
			}
		};
		return readNativeGeometry(component, new X11Provider() {
			@Override
			public com.sun.jna.platform.unix.X11 instance() {
				return com.sun.jna.platform.unix.X11.INSTANCE;
			}
		}, access).legacyOuter;
	}

	static Integer logicalField(final long value, final double scale) {
		if (!Double.isFinite(scale) || scale <= 0) {
			return null;
		}
		final double rounded = Math.ceil(value / scale - 0.5d);
		if (!Double.isFinite(rounded) || rounded < Integer.MIN_VALUE
				|| rounded > Integer.MAX_VALUE) {
			return null;
		}
		return (int) rounded;
	}
	static NativeSample readNativeGeometry(final Component component, final X11Provider provider,
			final NativePeerAccess access) {
		if (component == null || provider == null || access == null) {
			return unavailableSample(0, 0, "NATIVE_CONTEXT_UNAVAILABLE");
		}
		try {
			if (!access.isX11Toolkit()) {
				return unavailableSample(0, 0, "NON_X11_TOOLKIT");
			}
		}
		catch (Throwable throwable) {
			return unavailableSample(0, 0, "X11_TOOLKIT_UNAVAILABLE");
		}
		try {
			return readNativeGeometry(component, provider.instance(), access);
		}
		catch (Throwable throwable) {
			return unavailableSample(0, 0, "NATIVE_GEOMETRY_UNAVAILABLE");
		}
	}

	static NativeSample readNativeGeometry(final Component component,
			final com.sun.jna.platform.unix.X11 x11, final NativePeerAccess access) {
		return readNativeGeometryWithCopier(component, x11, access, new PropertyCopier() {
			@Override
			public byte[] copy(final com.sun.jna.Pointer pointer, final int nativeLongSize, final int count) {
				if (pointer == null || nativeLongSize <= 0 || count < 0) {
					throw new IllegalArgumentException("invalid property copy request");
				}
				final long length = (long) nativeLongSize * count;
				if (length > Integer.MAX_VALUE) {
					throw new IllegalArgumentException("property copy is too large");
				}
				return pointer.getByteArray(0, (int) length);
			}
		});
	}

	static long[] decodeStrictExtents(final PropertyPayload property) {
		if (property == null || property.status != 0
				|| property.actualType != com.sun.jna.platform.unix.X11.XA_CARDINAL.longValue()
				|| property.format != 32 || property.itemCount != 4 || property.bytesAfter != 0
				|| !property.pointerPresent || (property.nativeLongSize != 4 && property.nativeLongSize != 8)) {
			return null;
		}
		final long requiredBytes = 4L * property.nativeLongSize;
		if (requiredBytes > Integer.MAX_VALUE || property.bytes.length < requiredBytes) {
			return null;
		}
		final ByteBuffer buffer = ByteBuffer.wrap(property.bytes, 0, (int) requiredBytes)
				.order(ByteOrder.nativeOrder());
		final long[] extents = new long[4];
		for (int i = 0; i < extents.length; i++) {
			final long nativeSlot = property.nativeLongSize == 4
					? buffer.getInt() : buffer.getLong();
			final long protocolValue = nativeSlot & 0xffffffffL;
			if (protocolValue > Integer.MAX_VALUE) {
				return null;
			}
			extents[i] = protocolValue;
		}
		return extents;
	}

	static NativeSample readNativeGeometryWithCopier(final Component component,
			final com.sun.jna.platform.unix.X11 x11, final NativePeerAccess access,
			final PropertyCopier copier) {
		if (component == null || x11 == null || access == null) {
			return unavailableSample(0, 0, "NATIVE_CONTEXT_UNAVAILABLE");
		}
		try {
			if (!access.isX11Toolkit()) {
				return unavailableSample(0, 0, "NON_X11_TOOLKIT");
			}
		}
		catch (Throwable throwable) {
			return unavailableSample(0, 0, "X11_TOOLKIT_UNAVAILABLE");
		}

		final long shell;
		try {
			shell = access.shell(component);
		}
		catch (Throwable throwable) {
			return unavailableSample(0, 0, "SHELL_UNAVAILABLE");
		}
		if (shell <= 0) {
			return unavailableSample(0, shell, "SHELL_UNAVAILABLE");
		}

		com.sun.jna.platform.unix.X11.Display display = null;
		long rootValue = 0;
		try {
			display = x11.XOpenDisplay(null);
			if (display == null) {
				return unavailableSample(shell, 0, "DISPLAY_UNAVAILABLE");
			}
			final com.sun.jna.platform.unix.X11.Window root = x11.XDefaultRootWindow(display);
			if (root == null || root.longValue() <= 0) {
				return unavailableSample(shell, 0, "ROOT_UNAVAILABLE");
			}
			rootValue = root.longValue();
			final com.sun.jna.platform.unix.X11.Window shellWindow =
					new com.sun.jna.platform.unix.X11.Window(shell);
			final com.sun.jna.ptr.IntByReference clientX = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference clientY = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.platform.unix.X11.WindowByReference child =
					new com.sun.jna.platform.unix.X11.WindowByReference();
			if (!x11.XTranslateCoordinates(display, shellWindow, root, 0, 0, clientX, clientY, child)) {
				return unavailableSample(shell, rootValue, "TRANSLATION_FAILED");
			}

			final com.sun.jna.ptr.IntByReference geometryRootX = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference geometryRootY = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference clientWidth = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference clientHeight = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference border = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.ptr.IntByReference depth = new com.sun.jna.ptr.IntByReference();
			final com.sun.jna.platform.unix.X11.WindowByReference geometryRoot =
					new com.sun.jna.platform.unix.X11.WindowByReference();
			final int geometryStatus = x11.XGetGeometry(display,
					new com.sun.jna.platform.unix.X11.Drawable(shell), geometryRoot,
					geometryRootX, geometryRootY, clientWidth, clientHeight, border, depth);
			if (geometryStatus == 0) {
				return unavailableSample(shell, rootValue, clientX.getValue(), clientY.getValue(),
						0, 0, "GEOMETRY_QUERY_FAILED");
			}
			final com.sun.jna.platform.unix.X11.Window geometryRootWindow = geometryRoot.getValue();
			final boolean geometryRootMatches = geometryRootWindow != null
					&& geometryRootWindow.longValue() == rootValue;

			PropertyPayload property = null;
			String propertyFailure = null;
			final com.sun.jna.ptr.PointerByReference propertyReference =
					new com.sun.jna.ptr.PointerByReference();
			try {
				final com.sun.jna.platform.unix.X11.Atom frameExtentsAtom =
						x11.XInternAtom(display, "_NET_FRAME_EXTENTS", false);
				if (frameExtentsAtom == null || frameExtentsAtom.longValue() == 0) {
					propertyFailure = "FRAME_EXTENTS_ATOM_UNAVAILABLE";
				}
				else {
					final com.sun.jna.platform.unix.X11.AtomByReference actualType =
							new com.sun.jna.platform.unix.X11.AtomByReference();
					final com.sun.jna.ptr.IntByReference format = new com.sun.jna.ptr.IntByReference();
					final com.sun.jna.ptr.NativeLongByReference itemCount =
							new com.sun.jna.ptr.NativeLongByReference();
					final com.sun.jna.ptr.NativeLongByReference bytesAfter =
							new com.sun.jna.ptr.NativeLongByReference();
					int status = -1;
					try {
						status = x11.XGetWindowProperty(display, shellWindow, frameExtentsAtom,
								new com.sun.jna.NativeLong(0), new com.sun.jna.NativeLong(4), false,
								new com.sun.jna.platform.unix.X11.Atom(0), actualType, format,
								itemCount, bytesAfter, propertyReference);
					}
					catch (Throwable throwable) {
						propertyFailure = "PROPERTY_QUERY_FAILED";
					}
					final com.sun.jna.platform.unix.X11.Atom actualTypeValue = actualType.getValue();
					final long actualTypeNumber = actualTypeValue == null ? 0 : actualTypeValue.longValue();
					final long itemCountValue = itemCount.getValue() == null ? 0 : itemCount.getValue().longValue();
					final long bytesAfterValue = bytesAfter.getValue() == null ? 0 : bytesAfter.getValue().longValue();
					final com.sun.jna.Pointer pointer = propertyReference.getValue();
					byte[] bytes = new byte[0];
					if (propertyFailure == null && status == 0 && format.getValue() == 32
							&& pointer != null && itemCountValue >= 4) {
						try {
							bytes = (copier == null ? new PropertyCopier() {
								@Override
								public byte[] copy(final com.sun.jna.Pointer source,
										final int nativeLongSize, final int count) {
										final long length = (long) nativeLongSize * count;
										if (length > Integer.MAX_VALUE) {
											throw new IllegalArgumentException("property copy is too large");
										}
										return source.getByteArray(0, (int) length);
									}
							} : copier).copy(pointer, com.sun.jna.NativeLong.SIZE, 4);
						}
						catch (Throwable throwable) {
							propertyFailure = "PROPERTY_COPY_FAILED";
						}
					}
					property = new PropertyPayload(status, actualTypeNumber, format.getValue(),
							itemCountValue, bytesAfterValue, pointer != null, com.sun.jna.NativeLong.SIZE,
							bytes);
					if (propertyFailure == null && status != 0) {
						propertyFailure = "PROPERTY_QUERY_FAILED";
					}
				}
			}
			catch (Throwable throwable) {
				propertyFailure = "PROPERTY_QUERY_FAILED";
			}
			finally {
				final com.sun.jna.Pointer pointer = propertyReference.getValue();
				if (pointer != null) {
					try {
						x11.XFree(pointer);
					}
					catch (Throwable ignored) {
					}
				}
			}

			final AffineTransform transform;
			try {
				transform = access.transform(component);
			}
			catch (Throwable throwable) {
				return new NativeSample(null, shell, rootValue, clientX.getValue(), clientY.getValue(),
						clientWidth.getValue(), clientHeight.getValue(), null, false, null,
						null, null, null, null, "GRAPHICS_TRANSFORM_UNAVAILABLE");
			}

			final long[] strictExtents = decodeStrictExtents(property);
			final boolean extentsValid = strictExtents != null;
			String strictUnavailableReason = !geometryRootMatches ? "GEOMETRY_ROOT_MISMATCH"
					: extentsValid ? null
					: propertyFailure == null ? strictUnavailabilityReason(property) : propertyFailure;
			final int[] legacyExtents = decodeLegacyExtents(property);
			final int left = legacyExtents[0];
			final int right = legacyExtents[1];
			final int top = legacyExtents[2];
			final int bottom = legacyExtents[3];
			final int outerWidth = clientWidth.getValue() + left + right;
			final int outerHeight = clientHeight.getValue() + top + bottom;
			if (outerWidth < 100 || outerHeight < 100) {
				return new NativeSample(null, shell, rootValue, clientX.getValue(), clientY.getValue(),
						clientWidth.getValue(), clientHeight.getValue(), strictExtents, extentsValid,
						transform, null, null, null, null, strictUnavailableReason);
			}
			final double scaleX = transform == null ? 1.0 : transform.getScaleX();
			final double scaleY = transform == null ? 1.0 : transform.getScaleY();
			final double positiveScaleX = scaleX > 0 ? scaleX : 1.0;
			final double positiveScaleY = scaleY > 0 ? scaleY : 1.0;
			final int logicalX = (int) Math.round((clientX.getValue() - left) / positiveScaleX);
			final int logicalY = (int) Math.round((clientY.getValue() - top) / positiveScaleY);
			final int logicalWidth = (int) Math.round(outerWidth / positiveScaleX);
			final int logicalHeight = (int) Math.round(outerHeight / positiveScaleY);
			final Rectangle legacyOuter = new Rectangle(logicalX, logicalY, logicalWidth, logicalHeight);

			Point logicalClient = null;
			Dimension logicalClientSize = null;
			int[] logicalExtents = null;
			Rectangle strictOuter = null;
			if (extentsValid && geometryRootMatches) {
				if (clientWidth.getValue() <= 0 || clientHeight.getValue() <= 0) {
					strictUnavailableReason = "CLIENT_DIMENSIONS_INVALID";
				}
				else if (transform == null) {
					strictUnavailableReason = "GRAPHICS_TRANSFORM_UNSUPPORTED";
				}
				else {
					final double[] matrix = new double[6];
					transform.getMatrix(matrix);
					boolean supportedTransform = true;
					for (final double matrixComponent : matrix) {
						if (!Double.isFinite(matrixComponent)) {
							supportedTransform = false;
							break;
						}
					}
					supportedTransform = supportedTransform && matrix[0] > 0 && matrix[3] > 0
							&& matrix[1] == 0 && matrix[2] == 0;
					if (!supportedTransform) {
						strictUnavailableReason = "GRAPHICS_TRANSFORM_UNSUPPORTED";
					}
				else {
					final Integer strictClientX = logicalField(clientX.getValue(), matrix[0]);
					final Integer strictClientY = logicalField(clientY.getValue(), matrix[3]);
					final Integer strictClientWidth = logicalField(clientWidth.getValue(), matrix[0]);
					final Integer strictClientHeight = logicalField(clientHeight.getValue(), matrix[3]);
					final Integer strictLeft = logicalField(strictExtents[0], matrix[0]);
					final Integer strictRight = logicalField(strictExtents[1], matrix[0]);
					final Integer strictTop = logicalField(strictExtents[2], matrix[3]);
					final Integer strictBottom = logicalField(strictExtents[3], matrix[3]);
					if (strictClientX == null || strictClientY == null || strictClientWidth == null
							|| strictClientHeight == null || strictLeft == null || strictRight == null
							|| strictTop == null || strictBottom == null) {
						strictUnavailableReason = "LOGICAL_GEOMETRY_UNREPRESENTABLE";
					}
					else if (strictClientWidth <= 0 || strictClientHeight <= 0) {
						strictUnavailableReason = "LOGICAL_CLIENT_DIMENSIONS_INVALID";
					}
					else {
						final long strictOuterX = (long) strictClientX - strictLeft;
						final long strictOuterY = (long) strictClientY - strictTop;
						final long strictOuterWidth = (long) strictClientWidth + strictLeft + strictRight;
						final long strictOuterHeight = (long) strictClientHeight + strictTop + strictBottom;
						final long strictRightEndpoint = strictOuterX + strictOuterWidth;
						final long strictBottomEndpoint = strictOuterY + strictOuterHeight;
						if (strictOuterWidth <= 0 || strictOuterHeight <= 0
								|| strictOuterWidth > Integer.MAX_VALUE || strictOuterHeight > Integer.MAX_VALUE
								|| strictOuterX < Integer.MIN_VALUE || strictOuterX > Integer.MAX_VALUE
								|| strictOuterY < Integer.MIN_VALUE || strictOuterY > Integer.MAX_VALUE
								|| strictRightEndpoint < Integer.MIN_VALUE || strictRightEndpoint > Integer.MAX_VALUE
								|| strictBottomEndpoint < Integer.MIN_VALUE || strictBottomEndpoint > Integer.MAX_VALUE) {
							strictUnavailableReason = "LOGICAL_OUTER_UNREPRESENTABLE";
						}
						else {
							logicalClient = new Point(strictClientX, strictClientY);
							logicalClientSize = new Dimension(strictClientWidth, strictClientHeight);
							logicalExtents = new int[] { strictLeft, strictRight, strictTop, strictBottom };
							strictOuter = new Rectangle((int) strictOuterX, (int) strictOuterY,
									(int) strictOuterWidth, (int) strictOuterHeight);
						}
					}
				}
			}
			}
			return new NativeSample(legacyOuter, shell, rootValue, clientX.getValue(), clientY.getValue(),
					clientWidth.getValue(), clientHeight.getValue(), strictExtents, extentsValid,
					transform, logicalClient, logicalClientSize, logicalExtents, strictOuter,
					strictUnavailableReason);
		}
		catch (Throwable throwable) {
			return unavailableSample(shell, rootValue, "NATIVE_GEOMETRY_UNAVAILABLE");
		}
		finally {
			try {
				if (display != null) {
					x11.XCloseDisplay(display);
				}
			}
			catch (Throwable ignored) {
			}
		}
	}

	private static NativeSample unavailableSample(final long shell, final long root,
			final String reason) {
		return new NativeSample(null, shell, root, 0, 0, 0, 0, null, false, null,
				null, null, null, null, reason);
	}

	private static NativeSample unavailableSample(final long shell, final long root, final int clientX,
			final int clientY, final int clientWidth, final int clientHeight, final String reason) {
		return new NativeSample(null, shell, root, clientX, clientY, clientWidth, clientHeight,
				null, false, null, null, null, null, null, reason);
	}

	private static int[] decodeLegacyExtents(final PropertyPayload property) {
		final int[] extents = new int[4];
		if (property == null || property.status != 0 || property.format != 32
				|| !property.pointerPresent || property.itemCount < 4
				|| (property.nativeLongSize != 4 && property.nativeLongSize != 8)) {
			return extents;
		}
		final long requiredBytes = 4L * property.nativeLongSize;
		if (requiredBytes > Integer.MAX_VALUE || property.bytes.length < requiredBytes) {
			return extents;
		}
		final ByteBuffer buffer = ByteBuffer.wrap(property.bytes, 0, (int) requiredBytes)
				.order(ByteOrder.nativeOrder());
		for (int i = 0; i < extents.length; i++) {
			final long value = property.nativeLongSize == 4 ? buffer.getInt() : buffer.getLong();
			extents[i] = (int) value;
		}
		return extents;
	}

	private static String strictUnavailabilityReason(final PropertyPayload property) {
		if (property == null) {
			return "PROPERTY_UNAVAILABLE";
		}
		if (property.status != 0) {
			return "PROPERTY_QUERY_FAILED";
		}
		if (property.actualType != com.sun.jna.platform.unix.X11.XA_CARDINAL.longValue()) {
			return "PROPERTY_TYPE_NOT_CARDINAL";
		}
		if (property.format != 32) {
			return "PROPERTY_FORMAT_UNSUPPORTED";
		}
		if (property.itemCount != 4) {
			return "PROPERTY_ITEM_COUNT_INVALID";
		}
		if (property.bytesAfter != 0) {
			return "PROPERTY_BYTES_REMAIN";
		}
		if (!property.pointerPresent) {
			return "PROPERTY_POINTER_UNAVAILABLE";
		}
		if (property.nativeLongSize != 4 && property.nativeLongSize != 8) {
			return "PROPERTY_NATIVE_LONG_SIZE_INVALID";
		}
		final long requiredBytes = 4L * property.nativeLongSize;
		if (requiredBytes > Integer.MAX_VALUE || property.bytes.length < requiredBytes) {
			return "PROPERTY_PAYLOAD_TRUNCATED";
		}
		final ByteBuffer buffer = ByteBuffer.wrap(property.bytes, 0, (int) requiredBytes)
				.order(ByteOrder.nativeOrder());
		for (int i = 0; i < 4; i++) {
			final long nativeSlot = property.nativeLongSize == 4 ? buffer.getInt() : buffer.getLong();
			if ((nativeSlot & 0xffffffffL) > Integer.MAX_VALUE) {
				return "PROPERTY_EXTENT_OUT_OF_RANGE";
			}
		}
		return "PROPERTY_EXTENTS_UNAVAILABLE";
	}

	private static long resolveShell(final Component component) {
		try {
			return java.security.AccessController.doPrivileged(
					new java.security.PrivilegedExceptionAction<Long>() {
						@Override
						public Long run() throws Exception {
							final Class<?> awtAccessor = Class.forName("sun.awt.AWTAccessor");
							final Object componentAccessor = awtAccessor.getMethod("getComponentAccessor").invoke(null);
							final java.lang.reflect.Method getPeer = Class.forName("sun.awt.AWTAccessor$ComponentAccessor")
									.getMethod("getPeer", Component.class);
							getPeer.setAccessible(true);
							final Object peer = getPeer.invoke(componentAccessor, component);
							if (peer == null) {
								return 0L;
							}
							final java.lang.reflect.Method getShell = peer.getClass().getMethod("getShell");
							getShell.setAccessible(true);
							return ((Number) getShell.invoke(peer)).longValue();
						}
					});
		}
		catch (Throwable throwable) {
			return 0;
		}
	}

	private static AffineTransform readGraphicsTransform(final Component component) {
		final GraphicsConfiguration graphicsConfiguration = component.getGraphicsConfiguration();
		return graphicsConfiguration == null ? null
				: new AffineTransform(graphicsConfiguration.getDefaultTransform());
	}

	private static Rectangle[] getScreenBounds() {
		final GraphicsDevice[] screenDevices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
		final Rectangle[] workAreaBounds = new Rectangle[screenDevices.length];
		final Toolkit toolkit = Toolkit.getDefaultToolkit();
		for (int i = 0; i < screenDevices.length; i++) {
			final GraphicsConfiguration graphicsConfiguration = screenDevices[i].getDefaultConfiguration();
			if (graphicsConfiguration == null) {
				continue;
			}
			try {
				workAreaBounds[i] = getWorkAreaBounds(graphicsConfiguration.getBounds(),
						toolkit.getScreenInsets(graphicsConfiguration));
			}
			catch (RuntimeException unavailableInsets) {
				workAreaBounds[i] = null;
			}
		}
		return workAreaBounds;
	}

	private static final int MAX_ORIGIN_OBSERVATIONS = 11;
	private static final int MAX_ORIGIN_TRACE_ENTRIES = 64;
	private static final int ORIGIN_OBSERVATION_DELAY_MILLIS = 200;
	private static final long ORIGIN_QUALIFICATION_NANOS = 200_000_000L;

	private final JFrame frame;
	private final GeometryAccess geometry;
	private final DeferredActions deferred;
	private final TimeSource time;
	private Rectangle normalBounds;
	private final MaximizedResynchronizationGuard maximizedResynchronizationGuard =
			new MaximizedResynchronizationGuard();
	private int lastKnownWindowState;
	private boolean notificationStateAnchored;
	private boolean admissionArmed = true;
	private long notificationLifecycleGeneration;
	private boolean rearmPending;
	private int lastAcceptedWindowState;
	private boolean isResynchronizing;
	private Cancellation deferredResynchronizationTimer;
	private int deferredResynchronizationGeneration;
	private int deferredResynchronizationAttempts;
	private static final int MAX_DEFERRED_RESYNCHRONIZATION_ATTEMPTS = 10;
	private long originGeneration;
	private OriginEpisode originEpisode;
	private boolean awtCacheResynchronizationRequested;
	private List<OriginTraceEntry> originTrace = new ArrayList<>();

	private FrameResynchronizer(final JFrame frame, final GeometryAccess geometry,
			final DeferredActions deferred, final TimeSource time) {
		this.frame = frame;
		this.geometry = geometry;
		this.deferred = deferred;
		this.time = time;
	}

	OriginTriple captureTriple() {
		final long firstNanos = time.nanoTime();
		final NativeSample first = captureNativeSample();
		final long awtNanos = time.nanoTime();
		final AwtSnapshot awt = captureAwtSnapshot();
		final long secondNanos = time.nanoTime();
		final NativeSample second = captureNativeSample();
		final boolean internallyStable = sameNativeGeometry(first, second);
		final boolean outerMatches = second.strictOuter != null && awt.outer != null
				&& second.strictOuter.equals(awt.outer);
		final boolean originsMatch = first.logicalClient != null && second.logicalClient != null
				&& awt.rootOrigin != null && awt.rootOrigin.equals(first.logicalClient)
				&& awt.rootOrigin.equals(second.logicalClient);
		return new OriginTriple(first, awt, second, internallyStable, outerMatches, originsMatch,
				firstNanos, awtNanos, secondNanos);
	}

	private NativeSample captureNativeSample() {
		try {
			final NativeSample sample = geometry.nativeSample();
			return sample == null ? unavailableSample(0, 0, "NATIVE_SAMPLE_UNAVAILABLE") : sample;
		}
		catch (Throwable throwable) {
			return unavailableSample(0, 0, "NATIVE_SAMPLE_UNAVAILABLE");
		}
	}

	private AwtSnapshot captureAwtSnapshot() {
		try {
			final AwtSnapshot snapshot = geometry.awt();
			return snapshot == null ? new AwtSnapshot(null, null, false) : snapshot;
		}
		catch (Throwable throwable) {
			return new AwtSnapshot(null, null, false);
		}
	}

	private static boolean sameNativeGeometry(final NativeSample first, final NativeSample second) {
		if (first == null || second == null || first.shell <= 0 || second.shell <= 0
				|| first.root <= 0 || second.root <= 0 || first.clientWidth <= 0 || second.clientWidth <= 0
				|| first.clientHeight <= 0 || second.clientHeight <= 0
				|| first.transform == null || second.transform == null) {
			return false;
		}
		return first.shell == second.shell && first.root == second.root
				&& first.clientX == second.clientX && first.clientY == second.clientY
				&& first.clientWidth == second.clientWidth && first.clientHeight == second.clientHeight
				&& first.extentsValid == second.extentsValid
				&& sameLongArray(first.extents, second.extents)
				&& sameTransform(first.transform, second.transform);
	}

	private static boolean sameLongArray(final long[] first, final long[] second) {
		if (first == null || second == null) {
			return first == second;
		}
		if (first.length != second.length) {
			return false;
		}
		for (int index = 0; index < first.length; index++) {
			if (first[index] != second[index]) {
				return false;
			}
		}
		return true;
	}

	private static boolean sameTransform(final AffineTransform first, final AffineTransform second) {
		return first == null ? second == null : first.equals(second);
	}

	private OriginTriple beginOriginEpisode() {
		if (!geometry.isX11Toolkit()) {
			return null;
		}
		if (originEpisode != null && originEpisode.active) {
			closeOriginEpisode("SUPERSEDED");
		}
		originGeneration++;
		originEpisode = new OriginEpisode(originGeneration);
		originEpisode.originalGeometry = geometry.bounds();
		originEpisode.expectedNormalBounds = normalBounds == null ? null : new Rectangle(normalBounds);
		originTrace = new ArrayList<>();
		return observeOriginEpisode(originEpisode, originEpisode.generation, notificationLifecycleGeneration);
	}

	private void observeOriginEpisode() {
		final OriginEpisode episode = originEpisode;
		if (episode == null || !episode.active || episode.generation != originGeneration) {
			return;
		}
		observeOriginEpisode(episode, episode.generation, notificationLifecycleGeneration);
	}

	private OriginTriple observeOriginEpisode(final OriginEpisode episode, final long token,
			final long lifetime) {
		if (token != originGeneration || lifetime != notificationLifecycleGeneration
				|| episode != originEpisode || !episode.active) {
			return null;
		}
		if (geometry.state() != Frame.NORMAL) {
			closeOriginEpisode("STATE_NOT_NORMAL");
			return null;
		}
		if (episode.observations >= MAX_ORIGIN_OBSERVATIONS) {
			closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
			return null;
		}

		final OriginTriple triple = captureOriginTriple();
		episode.observations++;
		if (hasComparableMovement(triple)) {
			final boolean nativeRestoreTargetReached = episode.expectedNormalBounds != null
					&& isLikelyMaximizedGeometry(episode.originalGeometry)
					&& episode.expectedNormalBounds.equals(triple.second.strictOuter);
			if (!nativeRestoreTargetReached && (!triple.outerMatches || !triple.awt.available)) {
				closeOriginEpisode("DISTINCT_MOVEMENT");
				return triple;
			}
			episode.retainedPositions.clear();
			episode.candidate = null;
			episode.eligibleTarget = null;
		}
		if (episode.expectedNormalBounds != null && isLikelyMaximizedGeometry(episode.originalGeometry)
				&& triple.internallyStable && triple.awt.available
				&& episode.expectedNormalBounds.equals(triple.second.strictOuter)
				&& episode.originalGeometry.equals(triple.awt.outer)) {
			if (!episode.restoreBoundsRequestIssued) {
				episode.restoreBoundsRequestIssued = true;
				episode.requests++;
				appendOriginTrace("RESTORE_BOUNDS_REQUEST", time.nanoTime(), triple.second, triple.awt,
						episode.expectedNormalBounds, episode.expectedNormalBounds.getSize(), true, null);
				final Rectangle restoreBounds = new Rectangle(episode.expectedNormalBounds);
				runGuardedResynchronization(new Runnable() {
					@Override
					public void run() {
						geometry.requestBounds(restoreBounds);
						geometry.validateFrame();
					}
				});
			}
			episode.candidate = null;
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return triple;
		}
		if (isWaitingForRestoreGeometry(episode, triple)) {
			episode.candidate = null;
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return triple;
		}
		episode.restoredGeometryObserved = true;
		if (!isCandidateTriple(triple)) {
			episode.candidate = null;
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return triple;
		}

		final PeerSizeTarget target = peerSizeTarget(triple);
		final long now = time.nanoTime();
		if (episode.candidate == null || !sameTarget(episode.candidate, triple, target)) {
			episode.candidate = new OriginCandidate(triple.second.strictOuter, target, now);
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return triple;
		}
		if (episode.eligibleTarget == null && now - episode.candidate.timestamp >= ORIGIN_QUALIFICATION_NANOS) {
			episode.eligibleTarget = target;
		}
		if (episode.eligibleTarget == null) {
			scheduleOriginObservation(episode);
			return triple;
		}
		performFinalPreRequestObservation(episode, token, lifetime);
		return triple;
	}

	private OriginTriple captureOriginTriple() {
		final OriginTriple triple = captureTriple();
		appendOriginTrace("NATIVE_1", triple.firstNanos, triple.first, null, null, null, null,
				triple.first.unavailableReason);
		appendOriginTrace("AWT", triple.awtNanos, null, triple.awt, null, null, null,
				triple.awt.available ? null : "AWT_SNAPSHOT_UNAVAILABLE");
		appendOriginTrace("NATIVE_2", triple.secondNanos, triple.second, null, null, null, null,
				triple.second.unavailableReason);
		return triple;
	}

	private void performFinalPreRequestObservation(final OriginEpisode episode,
			final long token, final long lifetime) {
		if (episode.observations >= MAX_ORIGIN_OBSERVATIONS) {
			closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
			return;
		}
		final OriginCandidate qualified = episode.candidate;
		final PeerSizeTarget eligibleTarget = episode.eligibleTarget;
		final OriginTriple finalCheck = captureOriginTriple();
		episode.observations++;
		if (hasComparableMovement(finalCheck)) {
			final boolean nativeRestoreTargetReached = episode.expectedNormalBounds != null
					&& isLikelyMaximizedGeometry(episode.originalGeometry)
					&& episode.expectedNormalBounds.equals(finalCheck.second.strictOuter);
			if (nativeRestoreTargetReached || finalCheck.outerMatches && finalCheck.awt.available) {
				episode.retainedPositions.clear();
				episode.candidate = null;
				episode.eligibleTarget = null;
				scheduleOriginObservation(episode);
			}
			else {
				closeOriginEpisode("DISTINCT_MOVEMENT");
			}
			return;
		}
		if (isWaitingForRestoreGeometry(episode, finalCheck)) {
			episode.candidate = null;
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return;
		}
		episode.restoredGeometryObserved = true;
		if (!isCandidateTriple(finalCheck)
				|| !sameTarget(qualified, finalCheck, peerSizeTarget(finalCheck))
				|| !samePeerSizeTarget(eligibleTarget, peerSizeTarget(finalCheck))) {
			episode.candidate = null;
			episode.eligibleTarget = null;
			scheduleOriginObservation(episode);
			return;
		}
		if (originConverged(finalCheck)) {
			closeOriginEpisode("ORIGIN_CONVERGED");
			return;
		}
		refreshEligibleTarget(finalCheck);
	}

	private boolean originConverged(final OriginTriple triple) {
		return triple.internallyStable && triple.outerMatches
				&& triple.awt.available && triple.originsMatch;
	}

	private void refreshEligibleTarget(final OriginTriple finalCheck) {
		final OriginEpisode episode = originEpisode;
		if (MAX_ORIGIN_OBSERVATIONS - episode.observations < 2) {
			closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
			return;
		}
		final Rectangle original = new Rectangle(finalCheck.awt.outer);
		final int intermediateWidth = original.width == Integer.MAX_VALUE
				? original.width - 1 : original.width + 1;
		final Rectangle intermediate = new Rectangle(original.x, original.y, intermediateWidth, original.height);
		final PeerSizeTarget target = peerSizeTarget(finalCheck);
		final PeerResizePreflight readiness;
		try {
			readiness = geometry.preflightPeerResize(target);
		}
		catch (Throwable failure) {
			closeOriginEpisode("PEER_PREFLIGHT_REFLECTION_UNAVAILABLE");
			return;
		}
		if (readiness == null || !readiness.ready || readiness.shell != target.shell
				|| readiness.nativeClientWidth != target.nativeClientSize.width
				|| readiness.nativeClientHeight != target.nativeClientSize.height) {
			final String reason = readiness != null && !readiness.ready
					? readiness.reason : "TARGET_CONTEXT_CHANGED";
			appendOriginTrace("PREFLIGHT", time.nanoTime(), null, null, null, null, false, reason);
			closeOriginEpisode("PEER_PREFLIGHT_" + reason);
			return;
		}
		appendOriginTrace("PREFLIGHT", time.nanoTime(), null, null, null,
				new Dimension(readiness.nativeClientWidth, readiness.nativeClientHeight), true, "READY");
		episode.repairAttempts = 1;
		episode.originalGeometry = original;
		episode.intermediateGeometry = intermediate;
		boolean secondAttempted = false;
		isResynchronizing = true;
		try {
			episode.requests++;
			appendOriginTrace("BOUNDS_REQUEST", time.nanoTime(), null, null, intermediate, null, null, null);
			geometry.requestOriginBounds(intermediate);
			final OriginTriple between = consumeReservedInterRequestTriple();
			secondAttempted = true;
			final boolean effective = restorePeerSize(episode);
			if (between == null || !episode.active) {
				closeOriginEpisode(episode.abortReason);
				return;
			}
			if (!effective) {
				closeOriginEpisode(geometry.displayable() ? "PEER_RESIZE_FAILED" : "PEER_DISPOSED");
				return;
			}
			final OriginTriple after = captureOriginTriple();
			episode.observations++;
			if (hasComparableMovement(after)) {
				closeOriginEpisode("DISTINCT_MOVEMENT");
			}
			else {
				closeOriginEpisode(originConverged(after) && original.equals(after.awt.outer)
						? "ORIGIN_CONVERGED" : "POST_PAIR_NOT_CONVERGED");
			}
		}
		catch (Throwable failure) {
			episode.abortReason = "PAIR_FAILED";
		}
		finally {
			if (!secondAttempted) {
				try {
					restorePeerSize(episode);
				}
				catch (Throwable ignored) {
					episode.abortReason = "PEER_RESIZE_FAILED";
				}
			}
			if (episode.abortReason != null) {
				closeOriginEpisode(episode.abortReason);
			}
			isResynchronizing = false;
		}
	}

	private boolean restorePeerSize(final OriginEpisode episode) {
		episode.requests++;
		final Dimension size = episode.originalGeometry.getSize();
		boolean effective = false;
		try {
			effective = geometry.resizePeer(size.width, size.height);
			return effective;
		}
		finally {
			appendOriginTrace("PEER_SIZE_REQUEST", time.nanoTime(), null, null, null, size,
					effective, effective ? null : "PEER_RESIZE_FAILED");
			geometry.validateFrame();
		}
	}

	private OriginTriple consumeReservedInterRequestTriple() {
		final OriginEpisode episode = originEpisode;
		final OriginTriple triple = captureOriginTriple();
		episode.observations++;
		if (hasComparableMovement(triple)) {
			episode.abortReason = "DISTINCT_MOVEMENT";
			return null;
		}
		if (!geometry.displayable()) {
			episode.abortReason = "PEER_DISPOSED";
			return null;
		}
		if (!episode.active || geometry.state() != Frame.NORMAL || !geometry.visible()) {
			episode.abortReason = "PAIR_ABORTED";
			return null;
		}
		final Rectangle nativeBounds = triple.second.strictOuter;
		final Rectangle awtBounds = triple.awt.outer;
		final Rectangle original = episode.originalGeometry;
		final Rectangle intermediate = episode.intermediateGeometry;
		final PeerSizeTarget target = episode.eligibleTarget;
		if (!triple.internallyStable || !triple.awt.available || nativeBounds == null || awtBounds == null
				|| triple.second.shell != target.shell
				|| !sameTransform(triple.second.transform, target.transform)
				|| !sameLongArray(triple.second.extents, target.extents)
				|| nativeBounds.height != original.height || awtBounds.height != original.height
				|| nativeBounds.x != original.x || nativeBounds.y != original.y
				|| awtBounds.x != original.x || awtBounds.y != original.y
				|| (nativeBounds.width != original.width && nativeBounds.width != intermediate.width)
				|| (awtBounds.width != original.width && awtBounds.width != intermediate.width)) {
			episode.abortReason = "INTER_REQUEST_CONTEXT_CHANGED";
			return null;
		}
		return triple;
	}

	private boolean hasComparableMovement(final OriginTriple triple) {
		final OriginEpisode episode = originEpisode;
		if (episode == null) {
			return false;
		}
		final ComparablePosition first = comparablePosition(triple.first);
		final ComparablePosition second = comparablePosition(triple.second);
		if (first != null && second != null && first.sameContext(second)
				&& !first.sameLogicalPosition(second)) {
			return true;
		}
		for (final ComparablePosition position : new ComparablePosition[] { first, second }) {
			if (position == null) {
				continue;
			}
			for (final ComparablePosition retained : episode.retainedPositions) {
				if (retained.sameContext(position) && !retained.sameLogicalPosition(position)) {
					return true;
				}
			}
		}
		retainComparablePosition(episode, first);
		retainComparablePosition(episode, second);
		return false;
	}

	private static void retainComparablePosition(final OriginEpisode episode, final ComparablePosition position) {
		if (position == null) {
			return;
		}
		for (final ComparablePosition retained : episode.retainedPositions) {
			if (retained.sameContext(position) && retained.sameLogicalPosition(position)) {
				return;
			}
		}
		if (episode.retainedPositions.size() < MAX_ORIGIN_OBSERVATIONS * 2) {
			episode.retainedPositions.add(position);
		}
	}

	private static ComparablePosition comparablePosition(final NativeSample sample) {
		if (sample == null || sample.shell <= 0 || sample.root <= 0 || sample.logicalClient == null) {
			return null;
		}
		return new ComparablePosition(sample.shell, sample.root, sample.logicalClient, sample.transform);
	}

	private static boolean isCandidateTriple(final OriginTriple triple) {
		return triple.internallyStable && triple.outerMatches && triple.awt.available
				&& triple.awt.rootOrigin != null && triple.second.strictOuter != null
				&& triple.second.logicalClientSize != null;
	}

	private boolean isWaitingForRestoreGeometry(final OriginEpisode episode, final OriginTriple triple) {
		if (!triple.awt.available || triple.awt.outer == null || triple.second.strictOuter == null) {
			return episode.expectedNormalBounds != null;
		}
		if (episode.expectedNormalBounds != null) {
			if (!isLikelyMaximizedGeometry(episode.originalGeometry)) {
				return false;
			}
			return !episode.expectedNormalBounds.equals(triple.awt.outer)
					|| !episode.expectedNormalBounds.equals(triple.second.strictOuter);
		}
		return isLikelyMaximizedGeometry(episode.originalGeometry)
				&& episode.originalGeometry.equals(triple.awt.outer)
				&& episode.originalGeometry.equals(triple.second.strictOuter) && triple.originsMatch;
	}

	private boolean isLikelyMaximizedGeometry(final Rectangle bounds) {
		if (bounds == null) {
			return false;
		}
		try {
			for (final Rectangle screen : geometry.screens()) {
				if (screen == null || screen.width <= 0 || screen.height <= 0
						|| bounds.width < screen.width * 0.9 || bounds.height < screen.height * 0.9) {
					continue;
				}
				final Rectangle intersection = bounds.intersection(screen);
				final double intersectionArea = (double) Math.max(0, intersection.width)
						* Math.max(0, intersection.height);
				final double screenArea = (double) screen.width * screen.height;
				if (intersectionArea >= screenArea * 0.9) {
					return true;
				}
			}
		}
		catch (RuntimeException unavailableScreens) {
			return false;
		}
		return false;
	}

	private static PeerSizeTarget peerSizeTarget(final OriginTriple triple) {
		final NativeSample sample = triple.second;
		return new PeerSizeTarget(new Dimension(triple.awt.outer.width, triple.awt.outer.height),
				new Dimension(sample.clientWidth, sample.clientHeight), sample.shell, sample.extents, sample.transform);
	}

	private static boolean sameTarget(final OriginCandidate candidate, final OriginTriple triple,
			final PeerSizeTarget target) {
		return candidate != null && candidate.outer.equals(triple.second.strictOuter)
				&& samePeerSizeTarget(candidate.target, target);
	}

	private static boolean samePeerSizeTarget(final PeerSizeTarget first, final PeerSizeTarget second) {
		return first != null && second != null && first.logicalOuterSize.equals(second.logicalOuterSize)
				&& first.nativeClientSize.equals(second.nativeClientSize) && first.shell == second.shell
				&& sameLongArray(first.extents, second.extents) && sameTransform(first.transform, second.transform);
	}

	private void scheduleOriginObservation(final OriginEpisode episode) {
		if (episode != originEpisode || !episode.active) {
			return;
		}
		if (episode.observations >= MAX_ORIGIN_OBSERVATIONS) {
			closeOriginEpisode("OBSERVATION_BUDGET_EXHAUSTED");
			return;
		}
		if (episode.timer != null) {
			episode.timer.cancel();
		}
		final long token = originGeneration;
		final long lifetime = notificationLifecycleGeneration;
		final long timerToken = ++episode.timerGeneration;
		episode.timer = deferred.originLater(ORIGIN_OBSERVATION_DELAY_MILLIS, new Runnable() {
			@Override
			public void run() {
				if (token != originGeneration || lifetime != notificationLifecycleGeneration
						|| episode != originEpisode || !episode.active
						|| timerToken != episode.timerGeneration) {
					return;
				}
				episode.timer = null;
				observeOriginEpisode();
			}
		});
	}

	private void closeOriginEpisode(final String reason) {
		final OriginEpisode episode = originEpisode;
		if (episode == null || !episode.active) {
			return;
		}
		episode.active = false;
		episode.closureReason = reason;
		episode.timerGeneration++;
		if (episode.timer != null) {
			episode.timer.cancel();
			episode.timer = null;
		}
		originGeneration++;
		appendOriginTrace("CLOSE", time.nanoTime(), null, null, null, null, false, reason);
	}

	private void appendOriginTrace(final String kind, final long nanos, final NativeSample nativeSample,
			final AwtSnapshot awtSnapshot, final Rectangle requestedBounds, final Dimension requestedSize,
			final Boolean effective, final String reason) {
		originTrace.add(new OriginTraceEntry(kind, nanos, nativeSample, awtSnapshot,
				requestedBounds, requestedSize, effective, reason));
		if (originTrace.size() > MAX_ORIGIN_TRACE_ENTRIES) {
			originTrace.remove(0);
		}
	}

	OriginDiagnostics originDiagnostics() {
		final OriginEpisode episode = originEpisode;
		return new OriginDiagnostics(notificationLifecycleGeneration, originGeneration,
				episode == null ? 0 : episode.observations,
				episode == null ? MAX_ORIGIN_OBSERVATIONS
						: Math.max(0, MAX_ORIGIN_OBSERVATIONS - episode.observations),
				episode == null ? 0 : episode.repairAttempts,
				episode == null ? 0 : episode.requests,
				episode != null && episode.active,
				episode != null && episode.timer != null,
				episode == null ? null : episode.closureReason);
	}

	List<OriginTraceEntry> originTrace() {
		final List<OriginTraceEntry> copy = new ArrayList<>(originTrace.size());
		for (final OriginTraceEntry entry : originTrace) {
			copy.add(new OriginTraceEntry(entry.kind, entry.nanos, entry.nativeSample,
					entry.awtSnapshot, entry.requestedBounds, entry.requestedSize,
					entry.effective, entry.reason));
		}
		return Collections.unmodifiableList(copy);
	}

	@Override
	public void windowOpened(final WindowEvent event) {
		if (!admissionArmed) {
			scheduleRearmAfterBarrier();
			return;
		}
		lastKnownWindowState = geometry.state();
		final boolean maximized = (lastKnownWindowState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
		final boolean stable = resynchronizeOnStableState();
		if (shouldScheduleDeferredResynchronization(maximized, stable)) {
			scheduleDeferredResynchronization();
		}
	}

	@Override
	public void windowClosed(final WindowEvent event) {
		closeOriginEpisode("WINDOW_CLOSED");
		invalidateNotificationEpoch();
	}

	@Override
	public void windowStateChanged(final WindowEvent event) {
		final int oldState = event.getOldState();
		final int newState = event.getNewState();
		if (!acceptNotification(oldState, newState)) {
			return;
		}
		final int actualState = geometry.state();
		if (newState != actualState) {
			return;
		}
		if (newState != Frame.NORMAL) {
			closeOriginEpisode((newState & Frame.ICONIFIED) != 0 ? "ICONIFIED" : "STATE_NOT_NORMAL");
		}
		lastKnownWindowState = newState;
		if ((oldState & Frame.MAXIMIZED_BOTH) != Frame.MAXIMIZED_BOTH
				&& (newState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH) {
			resynchronizeOnStableState();
		}
		else if (isFullRestore(oldState, newState, actualState)) {
			final OriginTriple immediate = beginOriginEpisode();
			final boolean originRetiredByMovement = originEpisode != null && !originEpisode.active
					&& "DISTINCT_MOVEMENT".equals(originEpisode.closureReason);
			if (!originRetiredByMovement) {
				final Rectangle nativeBounds = immediate == null || immediate.second == null
						? geometry.legacyOuterBounds()
						: immediate.second.legacyOuter == null ? null : new Rectangle(immediate.second.legacyOuter);
				final Rectangle frameBounds = nativeBounds == null ? null : geometry.bounds();
				final boolean restoredGeometryObserved = !geometry.isX11Toolkit()
						|| originEpisode != null && originEpisode.restoredGeometryObserved;
				final boolean nativeBoundsUsable = restoredGeometryObserved
						&& nativeBounds != null && frameBounds != null
						&& Math.abs(frameBounds.width - nativeBounds.width) <= RESYNCHRONIZATION_TOLERANCE
						&& Math.abs(frameBounds.height - nativeBounds.height) <= RESYNCHRONIZATION_TOLERANCE;
				if (nativeBoundsUsable) {
					resynchronizeNormalFrame(newState, nativeBounds);
					rememberNormalBounds(nativeBounds);
				}
				else if (nativeBounds == null && normalBounds != null) {
					resynchronizeFrame(newState, normalBounds);
				}
			}
		}
		else if (needsNormalFrameResynchronization(geometry.isX11Toolkit(), oldState, newState,
				geometry.bounds(), normalBounds)) {
			runGuardedResynchronization(new Runnable() {
				@Override
				public void run() {
					resynchronizeFrame(newState, normalBounds);
					rememberNormalBounds(geometry.legacyOuterBounds());
				}
			});
		}
	}

	private boolean acceptNotification(final int oldState, final int newState) {
		if (!admissionArmed || oldState == newState) {
			return false;
		}
		if (!notificationStateAnchored) {
			notificationStateAnchored = true;
			lastAcceptedWindowState = oldState;
		}
		if (oldState != lastAcceptedWindowState) {
			return false;
		}
		lastAcceptedWindowState = newState;
		return true;
	}

	@Override
	public void componentMoved(final ComponentEvent event) {
		handleComponentGeometryChanged();
	}

	@Override
	public void componentResized(final ComponentEvent event) {
		handleComponentGeometryChanged();
	}

	@Override
	public void componentShown(final ComponentEvent event) {
		scheduleRearmAfterBarrier();
	}

	@Override
	public void componentHidden(final ComponentEvent event) {
		closeOriginEpisode("COMPONENT_HIDDEN");
		invalidateNotificationEpoch();
	}

	private void invalidateNotificationEpoch() {
		notificationLifecycleGeneration++;
		notificationStateAnchored = false;
		admissionArmed = false;
		rearmPending = false;
		deferredResynchronizationGeneration++;
		if (deferredResynchronizationTimer != null) {
			deferredResynchronizationTimer.cancel();
			deferredResynchronizationTimer = null;
		}
	}

	private void scheduleRearmAfterBarrier() {
		if (admissionArmed || rearmPending) {
			return;
		}
		rearmPending = true;
		final long generation = notificationLifecycleGeneration;
		deferred.barrier(new Runnable() {
			@Override
			public void run() {
				if (generation != notificationLifecycleGeneration || !rearmPending) {
					return;
				}
				rearmAfterBarrier();
			}
		});
	}

	private void rearmAfterBarrier() {
		rearmPending = false;
		final boolean visible = geometry.visible();
		final boolean displayable = geometry.displayable();
		if (visible && displayable) {
			notificationStateAnchored = false;
			admissionArmed = true;
		}
	}

	private void handleComponentGeometryChanged() {
		if (!admissionArmed || isResynchronizing) {
			return;
		}
		final int windowState = geometry.state();
		final boolean maximized = (windowState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
		if (!maximized) {
			maximizedResynchronizationGuard.reset();
		}
		final boolean stable;
		if (maximized) {
			stable = resynchronizeOnStableState();
		}
		else if (isNormalWindowState(windowState)) {
			clearAwtCacheResynchronizationRequestIfConverged();
			stable = resynchronizeOnStableState();
		}
		else {
			stable = true;
		}
		if (shouldScheduleDeferredResynchronization(maximized, stable)) {
			scheduleDeferredResynchronization();
		}
	}

	private void scheduleDeferredResynchronization() {
		// The window manager may still be moving the window when the component
		// event is delivered; the AWT position cache is not necessarily updated
		// by the same event. Recheck shortly afterwards until the geometry is
		// stable, but do not retry forever.
		if (deferredResynchronizationTimer != null) {
			deferredResynchronizationTimer.cancel();
		}
		deferredResynchronizationAttempts = 0;
		startDeferredResynchronization(200);
	}

	private void startDeferredResynchronization(final int delay) {
		final int generation = ++deferredResynchronizationGeneration;
		deferredResynchronizationTimer = deferred.later(delay, new Runnable() {
			@Override
			public void run() {
				if (generation != deferredResynchronizationGeneration) {
					return;
				}
				deferredResynchronizationTimer = null;
				final boolean stable = resynchronizeOnStableState();
				if (!stable && deferredResynchronizationAttempts < MAX_DEFERRED_RESYNCHRONIZATION_ATTEMPTS) {
					deferredResynchronizationAttempts++;
					startDeferredResynchronization(200);
				}
			}
		});
	}

	private boolean resynchronizeOnStableState() {
		final boolean[] stable = new boolean[1];
		runGuardedResynchronization(new Runnable() {
			@Override
			public void run() {
				final int windowState = geometry.state();
				lastKnownWindowState = windowState;
				final Rectangle nativeBounds = geometry.legacyOuterBounds();
				if ((windowState & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH) {
					stable[0] = resynchronizeMaximizedFrame(windowState, nativeBounds, normalBounds);
				}
				else if (isNormalWindowState(windowState)) {
					// Native geometry that differs in size is likely transient; keep
					// retrying until the window manager has finished placing the window.
					if (nativeBounds == null) {
						stable[0] = true;
					}
					else {
						final Rectangle frameBounds = geometry.bounds();
						final boolean sizesMatch =
								Math.abs(frameBounds.width - nativeBounds.width) <= RESYNCHRONIZATION_TOLERANCE
										&& Math.abs(frameBounds.height - nativeBounds.height) <= RESYNCHRONIZATION_TOLERANCE;
						stable[0] = sizesMatch && !needsNormalWindowResynchronization(geometry.isX11Toolkit(),
								windowState, frameBounds, nativeBounds);
						if (sizesMatch) {
							resynchronizeNormalFrame(windowState, nativeBounds);
							rememberNormalBounds(nativeBounds);
						}
					}
				}
				else {
					stable[0] = true;
				}
			}
		});
		return stable[0];
	}

	private void resynchronizeFrame(final int windowState, final Rectangle targetBounds) {
		final Rectangle frameBounds = geometry.bounds();
		if (needsFrameResynchronization(geometry.isX11Toolkit(), windowState, frameBounds, targetBounds)) {
			geometry.requestBounds(targetBounds);
			geometry.validateFrame();
		}
	}

	private void runGuardedResynchronization(final Runnable resynchronization) {
		if (isResynchronizing) {
			return;
		}
		isResynchronizing = true;
		try {
			resynchronization.run();
		}
		finally {
			isResynchronizing = false;
		}
	}

	private void rememberNormalBounds(final Rectangle nativeBounds) {
		if (nativeBounds == null || !isNormalWindowState(lastKnownWindowState)
				|| !isNormalWindowState(geometry.state())
				|| originEpisode != null && originEpisode.active && !originEpisode.restoredGeometryObserved) {
			return;
		}
		final Rectangle frameBounds = geometry.bounds();
		if (Math.abs(frameBounds.width - nativeBounds.width) <= RESYNCHRONIZATION_TOLERANCE
				&& Math.abs(frameBounds.height - nativeBounds.height) <= RESYNCHRONIZATION_TOLERANCE) {
			normalBounds = new Rectangle(nativeBounds);
		}
	}

	private static boolean isNormalWindowState(final int windowState) {
		return (windowState & (Frame.MAXIMIZED_BOTH | Frame.ICONIFIED)) == 0;
	}
}
