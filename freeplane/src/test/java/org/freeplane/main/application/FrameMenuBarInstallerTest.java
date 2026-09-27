package org.freeplane.main.application;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JFrame;
import javax.swing.JMenuBar;

import org.freeplane.core.ui.components.FrameResynchronizer;
import org.junit.Test;

public class FrameMenuBarInstallerTest {
    @Test
    public void installsResynchronizerBeforeMenuBarAssignmentAndOnlyForMenus() throws Exception {
        onEdt(() -> {
            MenuAssignmentFrame frame = new MenuAssignmentFrame();
            try {
                FrameMenuBarInstaller.install(frame, null);
                assertThat(installedListener(frame)).isNull();

                JMenuBar menu = new JMenuBar();
                FrameMenuBarInstaller.install(frame, menu);
                frame.setJMenuBar(menu);

                FrameResynchronizer listener = installedListener(frame);
                assertThat(frame.listenerWasInstalledDuringAssignment).isTrue();
                assertThat(listener).isNotNull();
                assertThat(frame.getWindowListeners()).containsExactly(listener);
                assertThat(frame.getWindowStateListeners()).containsExactly(listener);
                assertThat(frame.getComponentListeners()).containsExactly(listener);

                FrameMenuBarInstaller.install(frame, new JMenuBar());
                assertThat(installedListener(frame)).isSameAs(listener);
                assertThat(frame.getWindowListeners()).containsExactly(listener);
                assertThat(frame.getWindowStateListeners()).containsExactly(listener);
                assertThat(frame.getComponentListeners()).containsExactly(listener);
            }
            finally {
                frame.dispose();
            }
        });
    }

    private static FrameResynchronizer installedListener(JFrame frame) {
        return (FrameResynchronizer) frame.getRootPane().getClientProperty(FrameResynchronizer.class);
    }

    private static void onEdt(Runnable action) throws Exception {
        final java.util.concurrent.atomic.AtomicReference<Throwable> failure =
                new java.util.concurrent.atomic.AtomicReference<>();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            try {
                action.run();
            }
            catch (Throwable caught) {
                failure.set(caught);
            }
        });
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }

    private static final class MenuAssignmentFrame extends JFrame {
        private static final long serialVersionUID = 1L;
        boolean listenerWasInstalledDuringAssignment;

        @Override
        public void setJMenuBar(JMenuBar menuBar) {
            listenerWasInstalledDuringAssignment = installedListener(this) != null;
            super.setJMenuBar(menuBar);
        }
    }
}
