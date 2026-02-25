package com.vercel.desktop.platform;

import com.sun.jna.Native;
import com.sun.jna.Pointer;

import java.awt.Component;
import java.awt.Window;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Hints GTK-based Linux desktop environments (GNOME, XFCE, etc.) to use dark or light
 * window decorations. Sets the X11 property _GTK_THEME_VARIANT when the window's X11 ID
 * can be obtained (e.g. via reflection on JDKs that still expose the peer). No-op on
 * non-Linux, on Java 9+ (peer API removed), or if X11 fails.
 */
public final class LinuxTitleBarTheme {

    private static final String ATOM_NAME = "_GTK_THEME_VARIANT";

    public static void applySystemTheme(Window window) {
        long xid = getX11WindowId(window);
        if (xid == 0) return;
        boolean dark = isSystemDark();
        setGtkThemeVariant(xid, dark ? "dark" : "light");
    }

    private static long getX11WindowId(Window window) {
        try {
            Component c = window;
            Method getPeer = Component.class.getMethod("getPeer");
            getPeer.setAccessible(true);
            Object peer = getPeer.invoke(c);
            if (peer == null) return 0;
            Class<?> peerClass = peer.getClass();
            // Try common X11 peer class names across JDKs
            for (String fieldName : new String[] { "contentWindow", "window" }) {
                try {
                    Field f = peerClass.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    long id = f.getLong(peer);
                    if (id != 0) return id;
                } catch (NoSuchFieldException ignored) {
                    // try next
                }
            }
            return 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static boolean isSystemDark() {
        try {
            Process p = new ProcessBuilder("gsettings", "get", "org.gnome.desktop.interface", "color-scheme")
                .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            if (out.contains("dark")) return true;
        } catch (Throwable ignored) {
        }
        try {
            Process p = new ProcessBuilder("gsettings", "get", "org.gnome.desktop.interface", "gtk-theme")
                .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim().toLowerCase();
            if (out.contains("dark")) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void setGtkThemeVariant(long windowId, String variant) {
        try {
            X11 lib = Native.load("X11", X11.class);
            long display = lib.XOpenDisplay(null);
            if (display == 0) return;
            try {
                long atom = lib.XInternAtom(display, ATOM_NAME, false);
                if (atom == 0) return;
                byte[] value = (variant + "\0").getBytes();
                lib.XChangeProperty(display, windowId, atom, lib.XA_STRING, 8, 0, value, value.length - 1);
                lib.XFlush(display);
            } finally {
                lib.XCloseDisplay(display);
            }
        } catch (Throwable t) {
            // ignore
        }
    }

    interface X11 extends com.sun.jna.Library {
        long XOpenDisplay(Pointer name);
        int XCloseDisplay(long display);
        long XInternAtom(long display, String name, boolean onlyIfExists);
        int XChangeProperty(long display, long w, long property, long type, int format, int mode, byte[] data, int nelements);
        int XFlush(long display);
        long XA_STRING = 31;
    }
}
