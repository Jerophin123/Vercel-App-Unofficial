package com.vercel.desktop.platform;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

/**
 * Shows notifications in the system notification center (Windows Action Center,
 * macOS Notification Center, Linux notify-send). No tray icon.
 */
public final class SystemNotifications {

    private static final String APP_NAME = "Vercel Desktop";

    /**
     * Show a notification in the system notification center.
     * Safe to call from any thread. No in-app dialog is shown by this class.
     */
    public static void show(String title, String body) {
        if (title == null) title = APP_NAME;
        if (body == null) body = "";
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.startsWith("windows")) {
            showWindows(title, body);
        } else if (os.startsWith("mac")) {
            showMac(title, body);
        } else if (os.contains("nux") || os.contains("nix")) {
            showLinux(title, body);
        }
    }

    private static void showWindows(String title, String body) {
        try {
            String t = escapeXml(title);
            String b = escapeXml(body);
            String titleB64 = Base64.getEncoder().encodeToString(t.getBytes(StandardCharsets.UTF_8));
            String bodyB64 = Base64.getEncoder().encodeToString(b.getBytes(StandardCharsets.UTF_8));
            String script =
                "$null = [Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime]; " +
                "$null = [Windows.Data.Xml.Dom.XmlDocument, Windows.Data.Xml.Dom.XmlDocument, ContentType = WindowsRuntime]; " +
                "$t = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String('" + titleB64 + "')); " +
                "$b = [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String('" + bodyB64 + "')); " +
                "$xml = '<toast><visual><binding template=\"ToastGeneric\"><text>' + $t + '</text><text>' + $b + '</text></binding></visual></toast>'; " +
                "$doc = New-Object Windows.Data.Xml.Dom.XmlDocument; $doc.LoadXml($xml); " +
                "[Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier('VercelDesktop').Show([Windows.UI.Notifications.ToastNotification]::new($doc));";
            new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-Command", script)
                .start();
        } catch (Throwable ignored) {
        }
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static void showMac(String title, String body) {
        try {
            String script = "display notification \"" + escapeOsascript(body) + "\" with title \"" + escapeOsascript(title) + "\"";
            new ProcessBuilder("osascript", "-e", script).start();
        } catch (Throwable ignored) {
        }
    }

    private static void showLinux(String title, String body) {
        try {
            new ProcessBuilder("notify-send", title, body, "-t", "5000").start();
        } catch (Throwable t1) {
            try {
                new ProcessBuilder("/usr/bin/notify-send", title, body, "-t", "5000").start();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String escapeOsascript(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
