package com.vercel.desktop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for URL-based login detection and session reset. No WebView or JavaFX Stage required.
 */
class SessionHandlerTest {

    private final boolean[] clearStorageCalled = { false };
    private SessionHandler sessionHandler;

    @BeforeEach
    void setUp() {
        clearStorageCalled[0] = false;
        sessionHandler = new SessionHandler(() -> clearStorageCalled[0] = true);
    }

    @Test
    void initiallyNotLoggedIn() {
        assertFalse(sessionHandler.isLoggedIn());
    }

    @Test
    void loginPageUrlSetsLoggedOut() {
        sessionHandler.onLocationChanged("https://vercel.com/login");
        assertFalse(sessionHandler.isLoggedIn());
    }

    @Test
    void loginPageWithQueryStillLoggedOut() {
        sessionHandler.onLocationChanged("https://vercel.com/login?foo=bar");
        assertFalse(sessionHandler.isLoggedIn());
    }

    @Test
    void dashboardUrlSetsLoggedIn() {
        sessionHandler.onLocationChanged("https://vercel.com/dashboard");
        assertTrue(sessionHandler.isLoggedIn());
    }

    @Test
    void rootUrlSetsLoggedIn() {
        sessionHandler.onLocationChanged("https://vercel.com/");
        assertTrue(sessionHandler.isLoggedIn());
    }

    @Test
    void nonVercelHostDoesNotChangeState() {
        sessionHandler.onLocationChanged("https://vercel.com/dashboard");
        assertTrue(sessionHandler.isLoggedIn());
        sessionHandler.onLocationChanged("https://other.com/");
        // Still logged in: we ignore non-vercel.com
        assertTrue(sessionHandler.isLoggedIn());
    }

    @Test
    void nonHttpsDoesNotChangeState() {
        sessionHandler.onLocationChanged("http://vercel.com/login");
        assertFalse(sessionHandler.isLoggedIn());
    }

    @Test
    void logoutClearsStateAndCallsClearStorage() {
        sessionHandler.onLocationChanged("https://vercel.com/dashboard");
        assertTrue(sessionHandler.isLoggedIn());
        assertFalse(clearStorageCalled[0]);

        sessionHandler.logout();

        assertFalse(sessionHandler.isLoggedIn());
        assertTrue(clearStorageCalled[0]);
    }

    @Test
    void nullOrBlankLocationDoesNotThrow() {
        sessionHandler.onLocationChanged(null);
        sessionHandler.onLocationChanged("");
        sessionHandler.onLocationChanged("   ");
        assertFalse(sessionHandler.isLoggedIn());
    }
}
