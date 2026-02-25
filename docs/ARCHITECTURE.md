# Cursor 1 — Architecture & Threat Model

**Project:** Vercel Desktop (Unofficial)  
**Phase:** Architecture & Threat Model  
**Defaults in use:** Maven, in-memory session (Phase 1), project under `D:\VercelAPP`.

---

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        Vercel Desktop (Unofficial)                           │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │                     JavaFX Application (Stage)                         │  │
│  │  ┌─────────────────┐  ┌─────────────────────────────────────────────┐  │  │
│  │  │ Navigation Shell │  │              WebView (WebEngine)            │  │  │
│  │  │  [Back][Reload]  │  │  ┌───────────────────────────────────────┐ │  │  │
│  │  │  [Loading bar]   │  │  │  Renders: https://vercel.com/*         │ │  │  │
│  │  └─────────────────┘  │  │  • Login page → user signs in           │ │  │  │
│  │                        │  │  • Dashboard after redirect            │ │  │  │
│  │                        │  │  • Cookies/session managed by engine   │ │  │  │
│  │                        │  └───────────────────────────────────────┘ │  │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │ WebView      │  │ Navigation   │  │ Session      │  │ Error / Offline  │  │
│  │ Manager      │  │ Controller   │  │ Handler      │  │ Handler          │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    │ HTTPS only
                                    ▼
                    ┌───────────────────────────────┐
                    │     Vercel (vercel.com)       │
                    │  Login, OAuth, Dashboard      │
                    └───────────────────────────────┘
```

**Data flow (auth):**

- User opens app → WebView loads `https://vercel.com/login`.
- User enters credentials (or OAuth) in the WebView; all auth is between Vercel and the WebEngine.
- Vercel redirects to dashboard; WebEngine follows redirects and stores cookies in its own context.
- App observes URL changes to infer “logged in” (e.g. URL contains `/dashboard` or leaves `/login`) and updates UI (e.g. loading bar, logout availability).

No credentials or tokens ever leave the WebView; the Java layer does not read cookies or storage.

---

## 2. Component Responsibilities

| Component | Responsibility | Does not |
|-----------|----------------|----------|
| **Application entry** | Bootstrap JavaFX, create Stage, wire main scene and services. | Handle URLs or cookies. |
| **WebView Manager** | Create and configure `WebEngine`/`WebView`, set initial URL, expose reload/back, bind loading state to progress. | Inject JS into auth pages; read cookies or localStorage. |
| **Navigation shell** | Provide Back, Reload, optional address bar; trigger WebView Manager actions. | Interpret page content or tokens. |
| **Session handler** | Interpret URL changes to detect login/logout state; on “logout” clear WebEngine storage (cookies/cache) and reload to login. | Persist or read credentials; access raw cookies. |
| **Error / offline handler** | React to load failures and (where detectable) offline; show user-facing message and retry/reload. | Modify or inspect request/response bodies. |

Boundary rule: **WebView is an opaque browser**. All auth and session state stay inside the WebEngine; the app only drives navigation and reacts to URL/loading state.

---

## 3. Auth & Session Flow Explanation

- **Why auth is delegated to WebView**  
  Vercel’s login is OAuth/redirect-based and may use cookies, redirects, and possibly 2FA. Implementing this ourselves would require scraping, token handling, or private APIs, which we explicitly forbid. Letting the WebView act as a normal browser keeps us ToS-compliant and secure.

- **Flow**  
  1. App loads `https://vercel.com/login`.  
  2. User signs in inside the WebView; Vercel sets cookies and may redirect (e.g. OAuth callback then dashboard).  
  3. WebEngine follows redirects and retains cookies in its in-process profile.  
  4. App observes `location` changes (e.g. via `LocationListener` or equivalent) to infer “logged in” (e.g. no longer on `/login`) and “logged out” (back on login or after we clear storage).  
  5. Logout: app invokes WebEngine cookie/storage clear for our origin(s), then navigates back to `https://vercel.com/login`.

- **No token extraction**  
  We never read cookies, `localStorage`, or any token from the WebView. “Session” in our context means “WebEngine’s built-in session” plus our **observable** URL/loading state.

---

## 4. Threat Model

### 4.1 Cookie handling

| Threat | Mitigation |
|--------|------------|
| App or third-party code reading cookies | We do not expose cookie store to Java; no JS bridge for cookies. WebView used as read-only from our side (we only navigate and clear on logout). |
| Cookie leakage to other apps | WebEngine profile is process-local and (by default) not shared with system browser. Use a dedicated profile/directory so it’s not mixed with other apps. |
| Session fixation / injection | We don’t set or rewrite cookies; Vercel sets them. We only clear on logout. |

**Risk:** If the host machine is compromised, the WebView process memory could be inspected; same as a normal browser. We do not add new exposure beyond “browser in a window.”

### 4.2 Network security

| Threat | Mitigation |
|--------|------------|
| MITM / downgrade | Load only HTTPS; rely on platform TLS. No custom proxy or certificate handling. |
| Mixed content | Rely on WebEngine default behavior; initial URL is HTTPS. |
| SSRF or abuse of app as proxy | We do not issue outbound requests from Java to user-controlled URLs; only the WebView loads Vercel. |

### 4.3 Local persistence risks

| Threat | Mitigation |
|--------|------------|
| Phase 1 (in-memory) | No disk persistence of session; exit clears state. Reduces risk of stolen session from disk. |
| Phase 2 (optional encrypted persistence) | If we ever persist session, design must use OS secure storage (e.g. keychain) and encrypt; no plaintext tokens or cookies on disk. To be detailed in Cursor 4. |
| Cache / temp files | WebEngine may write cache to disk; use app-specific data directory and document that in packaging/security notes. |

### 4.4 Compliance and ToS

- We do not automate login, scrape credentials, or call private APIs.  
- We do not extract or reuse tokens.  
- Session is the same as “user opened a browser and logged in”; we only provide the window.  
- App is clearly labeled “Unofficial” so users and reviewers understand it is not by Vercel.

---

## 5. Assumptions and Limitations

- **WebView compatibility:** Behavior depends on JavaFX WebView (WebKit). If Vercel changes front-end in a way that breaks WebKit, we may need to document limitations or consider alternatives (e.g. JCEF) later; out of scope for Phase 1.
- **Login flow changes:** If Vercel changes URLs or redirect paths, “logged in” detection may need updates (e.g. URL or title checks).
- **No guarantee of “official” support:** This is an unofficial client; Vercel may change the site in ways that affect the app.

---

**Cursor 1 complete.**  
Next: **Cursor 2 — Project scaffolding** (Gradle structure, entry point, WebView manager, navigation shell, README) after your approval.
