package com.vercel.desktop.platform;

import javax.swing.JFrame;
import javax.swing.JRootPane;
import java.awt.Window;

/**
 * Sets the window title bar (and chrome) to follow macOS system light/dark appearance.
 * Uses the root pane client property "apple.awt.windowAppearance" when available (Java 9+).
 */
public final class MacTitleBarTheme {

    private static final String PROP_WINDOW_APPEARANCE = "apple.awt.windowAppearance";
    private static final String APPEARANCE_SYSTEM = "system";
    private static final String APPEARANCE_DARK = "NSAppearanceNameDarkAqua";
    private static final String APPEARANCE_LIGHT = "NSAppearanceNameAqua";

    public static void applySystemTheme(Window window) {
        if (!(window instanceof JFrame)) return;
        JRootPane root = ((JFrame) window).getRootPane();
        if (root == null) return;
        try {
            // Prefer "system" so the window follows macOS light/dark automatically
            root.putClientProperty(PROP_WINDOW_APPEARANCE, APPEARANCE_SYSTEM);
        } catch (Throwable t) {
            try {
                boolean dark = isSystemDark();
                root.putClientProperty(PROP_WINDOW_APPEARANCE, dark ? APPEARANCE_DARK : APPEARANCE_LIGHT);
            } catch (Throwable t2) {
                // ignore
            }
        }
    }

    private static boolean isSystemDark() {
        try {
            Process p = new ProcessBuilder("defaults", "read", "-g", "AppleInterfaceStyle")
                .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            return "Dark".equalsIgnoreCase(out);
        } catch (Throwable t) {
            return false;
        }
    }
}
