# Cursor 5 — Session & Security Behavior (JCEF Edition)

## JCEF bundle vs session (portable use / another PC)

- **What `jcef-bundle` is:** The `jcef-bundle` folder (created on first run) contains only **CEF/Chromium binaries** (native libraries and resources). It does **not** contain your login state, cookies, or any session data.
- **Does the app use an existing session?** Session (cookies, localStorage) is stored by Chromium in a **separate cache/profile directory**. This app does not set a custom cache path, so Chromium uses its default (often a temp or app-data location). On the **same PC**, the session may persist across runs depending on that default; the `jcef-bundle` folder itself is not used for session.
- **If you zip `jcef-bundle` and use it on another PC:** Only the **engine** is transferred. **The session will not be transferred.** Cookies and login state live in the cache/profile directory (on the original PC), not inside `jcef-bundle`. So on the new PC you will need to sign in again. Zipping and moving `jcef-bundle` is useful to avoid re-downloading the large native binaries on the other PC; it does not copy your Vercel login.

## Chromium cookie storage

- **Cookies are stored by Chromium** in its own profile (process-bound). JCEF does not expose a high-level “cookie jar” API to Java in the same way a simple WebView might; cookies are managed entirely inside the CEF/Chromium process.
- **We do not read, set, or enumerate cookies** from Java. The application never accesses `CefCookieManager` or any cookie API for credential or token extraction.
- **Session persistence:** For the default setup (no custom cache/persistent profile path), Chromium may use in-process or temporary storage. Closing the app ends the session. If a persistent profile directory were configured in the future, cookies could persist across runs; we do not implement or rely on that for this edition.

## Session persistence behavior

- **Current behavior:** One CefApp, one main CefBrowser. When the user logs in at https://vercel.com/login inside the embedded Chromium, Vercel sets cookies in that browser instance. They remain until the window is closed or the user clicks “Log out” (which loads the login URL again; we do not clear Chromium’s cookie store from Java).
- **Logout:** “Log out” triggers `BrowserController.clearStorageAndReload()`, which loads `https://vercel.com/login` again. We do not clear Chromium cookies programmatically; the user gets a fresh login page. For a full “clear all cookies” experience, the user can close the app or we could document use of Chromium’s built-in clear-data options if we exposed them later.

## Clear logout flow

1. User clicks **Log out** in the toolbar.
2. `SessionHandler.logout()` runs: sets internal “logged in” state to false and calls `ClearStorageAndReload.clearStorageAndReload()` (implemented by `BrowserController`).
3. `BrowserController.clearStorageAndReload()` calls `browser.loadURL(LOGIN_URL)`. No cookie or storage API is invoked from Java.
4. The “Log out” button visibility is updated via `SessionHandler` property change listener.

## What data is NOT accessed or stored

- **No credential scraping:** We never read form fields, passwords, or OAuth tokens from the page.
- **No cookie/token extraction:** We do not read cookies, localStorage, or sessionStorage from Java.
- **No private or undocumented Vercel APIs:** All interaction is the normal web page in Chromium; Vercel’s own JS handles auth.
- **No JS injection into auth flows:** We do not inject scripts into login or OAuth pages.
- **No headless or automated login:** The user always signs in manually in the embedded browser.

Chromium is treated as a **real browser**; our code only drives navigation (load URL, back, forward, reload) and observes URL changes for “logged in” state (toolbar UX).
