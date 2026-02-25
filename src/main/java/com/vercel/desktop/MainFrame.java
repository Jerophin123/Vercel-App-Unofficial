package com.vercel.desktop;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing JFrame with JCEF browser only. No toolbar, no address bar.
 * Title bar follows system theme: Windows (DWM), macOS (Cocoa), Linux (GTK/X11 where supported).
 */
public final class MainFrame extends JFrame {

    private static final String TITLE = "Vercel Desktop";
    private static final int DEFAULT_WIDTH = 1200;
    private static final int DEFAULT_HEIGHT = 800;

    public MainFrame(BrowserController browser) {
        setTitle(TITLE);
        setAppIcon();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(400, 300));
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                com.vercel.desktop.platform.PlatformTitleBarTheme.applySystemTheme(MainFrame.this);
                setAppIcon(); // Re-apply after native window exists (fixes taskbar/title bar on Windows)
            }
        });

        browser.setOnLoadError(() -> {
            String msg = "The page could not be loaded. Check your connection.";
            com.vercel.desktop.platform.SystemNotifications.show(TITLE, msg);
        });

        Color edgeColor = new Color(0x1a, 0x1a, 0x1a); // match dark app so no white line at bottom
        getContentPane().setBackground(edgeColor);
        getContentPane().setLayout(new BorderLayout(0, 0));
        getContentPane().add(browser.getBrowserComponent(), BorderLayout.CENTER);
        getRootPane().setBackground(edgeColor);
        if (browser.getBrowserComponent() != null) {
            browser.getBrowserComponent().setBackground(edgeColor);
        }
    }

    /** Sets window icon from resources (title bar and taskbar/dock). Tries app.png then icon.png. */
    private void setAppIcon() {
        URL url = getClass().getResource("/icons/app.png");
        if (url == null) url = Thread.currentThread().getContextClassLoader().getResource("icons/app.png");
        if (url == null) url = getClass().getResource("/icons/icon.png");
        if (url == null) url = Thread.currentThread().getContextClassLoader().getResource("icons/icon.png");
        if (url == null) return;
        try {
            BufferedImage img = ImageIO.read(url);
            if (img == null) return;
            // Multiple sizes improve taskbar/title bar on Windows and Linux
            int[] sizes = { 16, 32, 48, 64, 128 };
            List<Image> icons = new ArrayList<>();
            for (int size : sizes) {
                if (size <= Math.max(img.getWidth(), img.getHeight()) || img.getWidth() <= 128) {
                    Image scaled = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
                    icons.add(scaled);
                }
            }
            if (icons.isEmpty()) icons.add(img);
            setIconImages(icons);
        } catch (Exception ignored) { }
    }
}
