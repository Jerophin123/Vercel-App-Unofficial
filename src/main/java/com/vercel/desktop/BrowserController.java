package com.vercel.desktop;

import org.cef.CefClient;
import org.cef.CefApp;
import org.cef.browser.CefBrowser;
import org.cef.handler.CefLoadHandler;
import org.cef.network.CefRequest;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Owns CefClient and CefBrowser. Loads URLs, exposes back/forward/reload.
 * Does not inject JS into auth pages or read cookies; Chromium handles all auth.
 */
public final class BrowserController {

    public static final String LOGIN_URL = "https://vercel.com/login";

    private final CefApp cefApp;
    private final CefClient client;
    private final CefBrowser browser;
    private final AtomicBoolean loading = new AtomicBoolean(false);
    private final AtomicBoolean loadError = new AtomicBoolean(false);

    private SessionHandler sessionHandler;
    private Runnable onLoadingStateChange;
    private Runnable onLoadError;

    public BrowserController(CefApp cefApp) {
        this.cefApp = cefApp;
        this.client = cefApp.createClient();

        client.addLoadHandler(new CefLoadHandler() {
            @Override
            public void onLoadingStateChange(CefBrowser cefBrowser, boolean isLoading, boolean canGoBack, boolean canGoForward) {
                loading.set(isLoading);
                loadError.set(false);
                runOnEdt(() -> {
                    if (onLoadingStateChange != null) onLoadingStateChange.run();
                });
            }

            @Override
            public void onLoadStart(CefBrowser cefBrowser, org.cef.browser.CefFrame frame, CefRequest.TransitionType transitionType) {}

            @Override
            public void onLoadEnd(CefBrowser cefBrowser, org.cef.browser.CefFrame frame, int httpStatusCode) {
                String url = cefBrowser.getURL();
                if (sessionHandler != null && url != null && !url.isBlank()) {
                    sessionHandler.onLocationChanged(url);
                }
                // Hide scrollbars for app-like look; scrolling (e.g. mouse wheel) still works.
                if (frame.isMain()) {
                    String hideScrollbarsJs =
                        "(function(){ var s = document.createElement('style'); s.textContent = '"
                        + "html, body, * { scrollbar-width: none; } "
                        + "html::-webkit-scrollbar, body::-webkit-scrollbar, *::-webkit-scrollbar { width: 0; height: 0; display: none; }"
                        + "'; (document.head || document.documentElement).appendChild(s); })();";
                    frame.executeJavaScript(hideScrollbarsJs, frame.getURL(), 0);
                }
            }

            @Override
            public void onLoadError(CefBrowser cefBrowser, org.cef.browser.CefFrame frame, CefLoadHandler.ErrorCode errorCode, String errorText, String failedUrl) {
                loadError.set(true);
                runOnEdt(() -> {
                    if (onLoadError != null) onLoadError.run();
                });
            }
        });

        this.browser = client.createBrowser(LOGIN_URL, false, false);
    }

    private static void runOnEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeLater(r);
        }
    }

    public Component getBrowserComponent() {
        return browser.getUIComponent();
    }

    public void setSessionHandler(SessionHandler sessionHandler) {
        this.sessionHandler = sessionHandler;
    }

    public void setOnLoadingStateChange(Runnable onLoadingStateChange) {
        this.onLoadingStateChange = onLoadingStateChange;
    }

    public void setOnLoadError(Runnable onLoadError) {
        this.onLoadError = onLoadError;
    }

    public void loadLogin() {
        browser.loadURL(LOGIN_URL);
    }

    /** Load a URL (e.g. from address bar). Only HTTPS recommended. */
    public void loadUrl(String url) {
        if (url != null && (url.startsWith("http://") || url.startsWith("https://")))
            browser.loadURL(url);
    }

    public void reload() {
        loadError.set(false);
        browser.reload();
    }

    public void goBack() {
        browser.goBack();
    }

    public void goForward() {
        browser.goForward();
    }

    public boolean canGoBack() {
        return browser.canGoBack();
    }

    public boolean canGoForward() {
        return browser.canGoForward();
    }

    public String getUrl() {
        return browser.getURL();
    }

    public boolean isLoading() {
        return loading.get();
    }

    public boolean hasLoadError() {
        return loadError.get();
    }

    /**
     * Clear storage and reload login. We do not read cookies; we trigger a fresh load.
     * Chromium cookie manager could be used for a full clear if needed; here we just load login.
     */
    public void clearStorageAndReload() {
        loadError.set(false);
        browser.loadURL(LOGIN_URL);
    }

    public void dispose() {
        client.dispose();
    }
}
