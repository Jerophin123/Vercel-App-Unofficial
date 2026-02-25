package com.vercel.desktop;

import me.friwi.jcefmaven.CefAppBuilder;
import me.friwi.jcefmaven.MavenCefAppHandlerAdapter;
import org.cef.CefApp;

import javax.swing.*;
import java.io.File;

/**
 * Entry point for Vercel Desktop (Chromium Edition — Unofficial).
 * Builds JCEF (CefApp), opens Swing MainFrame with embedded Chromium, registers clean shutdown.
 */
public final class VercelDesktopApp {

    public static void main(String[] args) {
        CefApp cefApp = buildCefApp();
        if (cefApp == null) {
            System.err.println("Failed to initialize JCEF.");
            return;
        }

        SwingUtilities.invokeLater(() -> {
            BrowserController controller = new BrowserController(cefApp);
            SessionHandler sessionHandler = new SessionHandler(controller::clearStorageAndReload);
            controller.setSessionHandler(sessionHandler);

            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
            controller.loadLogin();

            registerShutdown(cefApp, controller, frame);
        });
    }

    /**
     * Build CefApp using jcefmaven. Natives are downloaded to jcef-bundle on first run.
     * Windowed mode (no OSR) for normal embedding in Swing.
     */
    private static CefApp buildCefApp() {
        try {
            CefAppBuilder builder = new CefAppBuilder();
            builder.setInstallDir(new File("jcef-bundle"));
            builder.getCefSettings().windowless_rendering_enabled = false;
            builder.setAppHandler(new MavenCefAppHandlerAdapter() {});
            return builder.build();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void registerShutdown(CefApp cefApp, BrowserController controller, MainFrame frame) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                controller.dispose();
                if (cefApp != null) {
                    cefApp.dispose();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                controller.dispose();
                try {
                    cefApp.dispose();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                System.exit(0);
            }
        });
    }
}
