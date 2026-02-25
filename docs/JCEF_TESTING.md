# Cursor 6 — Testing & Validation (JCEF Edition)

## Manual test checklist

Run the app (see README for JVM args and `mvn exec:java`). Verify:

- [ ] **Launch:** Window opens with title “Vercel Desktop (Chromium Edition — Unofficial)”.
- [ ] **First run:** If jcefmaven downloads natives, a progress or delay is acceptable; then the window shows.
- [ ] **Initial load:** Browser loads `https://vercel.com/login`; loading indicator appears then disappears.
- [ ] **Login:** Sign in with real Vercel credentials (or OAuth) in the embedded browser; redirect to dashboard succeeds.
- [ ] **Dashboard:** Content matches what you see in Chrome; no white screen or obvious layout break.
- [ ] **Back / Forward:** Use toolbar buttons; history works.
- [ ] **Reload:** Reload works; page refreshes.
- [ ] **Address bar:** Enter a valid https URL and press Enter; page loads.
- [ ] **Log out:** “Log out” button visible when logged in; click it; login page loads again; “Log out” hides.
- [ ] **Shutdown:** Close the window; process exits without zombie Chromium processes (check task manager / process list).

## Login success verification

- After signing in, URL should leave `/login` (e.g. dashboard or account page).
- “Log out” button becomes visible.
- Dashboard content (projects, etc.) is visible and interactive.

## CSP & console error checks

- Open Chromium DevTools if possible (e.g. right-click → Inspect, or via CEF command line / handler). Check console for CSP or script errors.
- If the app does not expose DevTools, test the same flow in Chrome to confirm Vercel’s login/dashboard work; the embedded Chromium should behave similarly.

## Known limitations

- **JCEF/CEF version:** Behavior depends on the Chromium version bundled with the jcefmaven artifact. Newer Vercel front-end features may require a newer JCEF build.
- **Platform:** Natives are platform-specific; run tests on each target OS (Windows, macOS, Linux) if distributing.
- **Unit tests:** Only `SessionHandler` (URL-based login detection and logout) is unit-tested. Browser and JCEF lifecycle are not automated; rely on the manual checklist above.
