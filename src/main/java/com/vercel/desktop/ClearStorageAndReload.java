package com.vercel.desktop;

/**
 * Abstraction for "clear WebView storage and reload login". Allows tests to use a mock
 * without constructing a real WebEngine (which requires JavaFX toolkit).
 */
@FunctionalInterface
public interface ClearStorageAndReload {
    void clearStorageAndReload();
}
