# Cursor 6 — Testing Strategy

## Manual test checklist

Run the app (`mvn exec:java`) and verify:

- [ ] **Launch:** App window opens with title "Vercel Desktop (Unofficial)".
- [ ] **Initial load:** WebView loads `https://vercel.com/login`; loading bar appears then disappears.
- [ ] **Login:** Sign in with real Vercel credentials (or OAuth) inside the WebView; redirect to dashboard succeeds.
- [ ] **Logged-in state:** After redirect, "Log out" button is visible; dashboard content is visible.
- [ ] **Back:** Navigate in the dashboard, then click "← Back"; history works.
- [ ] **Reload:** Click "↻ Reload"; page reloads.
- [ ] **Log out:** Click "Log out"; WebView returns to login page; "Log out" button disappears.
- [ ] **Offline/error:** Disconnect network (or use invalid URL in code temporarily); error panel appears with "Retry"; "Retry" reloads.
- [ ] **Resize:** Resize window; WebView and toolbar resize correctly.
- [ ] **Close:** Close window; app exits cleanly.

## Unit tests (JUnit 5)

- **SessionHandler:** URL-based login detection (no WebView): various URLs set `isLoggedIn` correctly; logout clears state and invokes clearStorageAndReload on the manager.
- **Navigation logic:** Tested indirectly via SessionHandler (URL rules). Full WebEngine back/reload requires JavaFX toolkit and is not unit-tested; covered by manual checklist.

## Known untestable areas (WebView limitations)

- **WebEngine load/reload/back:** Requires JavaFX environment and real or mock WebEngine; not run in headless CI without extra setup. Rely on manual tests.
- **Cookie/storage clear:** Executes inside WebView; no API to assert from Java without reading cookies (which we forbid). Verified manually by logging out and confirming login page.
- **Rendering and Vercel-specific JS:** Depends on WebKit and live site; no automated tests.
