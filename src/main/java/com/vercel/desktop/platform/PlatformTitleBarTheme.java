package com.vercel.desktop.platform;

import java.awt.Window;

/**
 * Applies the system light/dark theme to the window's title bar (and decorations) on
 * Windows (DWM), macOS (Cocoa), and Linux (GTK/X11). No-op if unsupported or on failure.
 */
public final class PlatformTitleBarTheme {

    /**
     * Apply system theme to the window. Call after the window is displayed (e.g. from
     * WindowListener.windowOpened). On Windows uses DWM; on macOS uses NSAppearance;
     * on Linux sets _GTK_THEME_VARIANT for GTK-based desktop environments.
     */
    public static void applySystemTheme(Window window) {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.startsWith("windows")) {
            com.vercel.desktop.win32.WindowsTitleBarTheme.applySystemTheme(window);
        } else if (os.startsWith("mac")) {
            MacTitleBarTheme.applySystemTheme(window);
        } else if (os.contains("nux") || os.contains("nix")) {
            LinuxTitleBarTheme.applySystemTheme(window);
        }
    }
}
