package org.freeplane.main.application;

import javax.swing.JFrame;
import javax.swing.JMenuBar;

import org.freeplane.core.ui.components.FrameResynchronizer;

final class FrameMenuBarInstaller {
    private FrameMenuBarInstaller() {
    }

    static void install(final JFrame frame, final JMenuBar menuBar) {
        if (menuBar != null) {
            FrameResynchronizer.install(frame);
        }
    }
}
