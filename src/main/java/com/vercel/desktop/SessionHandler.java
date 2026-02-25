package com.vercel.desktop;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Interprets URL changes to detect login/logout state. Does not read cookies or tokens.
 * On "logout" we trigger clearStorageAndReload (BrowserController loads login).
 */
public final class SessionHandler {

    public static final String PROP_LOGGED_IN = "loggedIn";

    private static final String LOGIN_PATH = "/login";

    private final ClearStorageAndReload clearStorageAndReload;
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
    private boolean loggedIn;

    public SessionHandler(ClearStorageAndReload clearStorageAndReload) {
        this.clearStorageAndReload = clearStorageAndReload;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    /**
     * Called when location changes (load ended). We infer "logged in" when we are
     * no longer on the login page (e.g. redirected to dashboard). URL-based only.
     */
    public void onLocationChanged(String location) {
        if (location == null || location.isBlank()) return;
        try {
            java.net.URI uri = java.net.URI.create(location);
            if (!"https".equals(uri.getScheme()) || !"vercel.com".equals(uri.getHost()))
                return;
            String path = uri.getPath();
            boolean onLoginPage = path != null && path.startsWith(LOGIN_PATH);
            boolean newLoggedIn = !onLoginPage;
            if (newLoggedIn != loggedIn) {
                boolean old = loggedIn;
                loggedIn = newLoggedIn;
                pcs.firePropertyChange(PROP_LOGGED_IN, old, loggedIn);
            }
        } catch (Exception e) {
            if (loggedIn) {
                loggedIn = false;
                pcs.firePropertyChange(PROP_LOGGED_IN, true, false);
            }
        }
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    /** Clear session and return to login. */
    public void logout() {
        if (loggedIn) {
            loggedIn = false;
            pcs.firePropertyChange(PROP_LOGGED_IN, true, false);
        }
        clearStorageAndReload.clearStorageAndReload();
    }
}
