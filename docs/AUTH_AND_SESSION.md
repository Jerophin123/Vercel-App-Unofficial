# Cursor 4 — Authentication & Session Handling

## Why auth is delegated to WebView

Vercel’s login is redirect- and cookie-based (including OAuth and possible 2FA). Implementing login ourselves would require:

- Scraping credentials or automating the login form
- Handling OAuth tokens or cookies in our code
- Using private or undocumented APIs

All of that is **out of scope** and would violate our security rules and likely Vercel’s ToS. By loading `https://vercel.com/login` in a normal WebView and letting the user sign in there, we act like a browser window: Vercel sets cookies and redirects; we never see credentials or tokens.

## Cookie handling strategy

- **We do not read cookies.** The WebEngine stores them internally; we never access the cookie store from Java.
- **We do not set cookies.** Vercel sets them; we only clear on logout.
- **Logout:** We run a best-effort clear of in-page storage (`localStorage`/`sessionStorage`) via `WebEngine.executeScript`, then call `engine.load(LOGIN_URL)`. The WebEngine’s cookie store is process-bound; reloading the login URL after clearing storage gives the user a fresh login experience. We do not iterate or read cookie values.
- **Session scope:** One app process = one WebEngine = one session. Closing the app discards it (Phase 1: in-memory only).

## Optional encrypted persistence (Phase 2 – design only)

If we ever add “remember session” across restarts:

- **Do not** persist cookies or tokens in plaintext.
- **Do** use the OS secure store (e.g. Windows Credential Manager, macOS Keychain, libsecret on Linux) only for a minimal indicator (e.g. “user had logged in”) if needed; still do not store actual tokens or cookies ourselves.
- Prefer **no** persistence: closing the app logs the user out. Re-evaluate with a security review before implementing.

## Logout flow

1. User clicks **Log out** in the navigation shell.
2. `SessionHandler.logout()` is called: sets internal “logged in” state to false and calls `WebViewManager.clearStorageAndReload()`.
3. `WebViewManager.clearStorageAndReload()`:
   - Executes `localStorage.clear(); sessionStorage.clear();` in the page context (best effort).
   - Loads `https://vercel.com/login` in the same WebEngine, so the user sees the login page again. Any cookies set by Vercel for that origin remain in the WebEngine until the process exits; for a stronger “full logout” we rely on the user closing the app or on future support for clearing the engine’s cookie store if the API allows.
4. UI updates: “Log out” button is hidden (URL is login again), loading indicator shows until the page loads.

No credentials or tokens are ever read or written by our code during logout.
