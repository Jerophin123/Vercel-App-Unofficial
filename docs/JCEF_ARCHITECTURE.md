# Cursor 1 — Architecture & Trade-Offs (Vercel Desktop — Chromium Edition)

## Why Swing is required (vs JavaFX)

- **JCEF is built for AWT/Swing.** The CEF (Chromium Embedded Framework) Java bindings expose the browser as an AWT `Component` via `CefBrowser.getUIComponent()`. That component is designed to be embedded in `java.awt.Container` hierarchies (e.g. `JPanel`, `JFrame`). JavaFX’s scene graph is a different toolkit; there is no official JCEF integration that embeds Chromium into a JavaFX `Node`.
- **Avoiding a hybrid:** A JavaFX + JCEF hybrid would require placing an AWT `Canvas`/`Component` inside a JavaFX scene (e.g. via `SwingNode`), which is possible but adds complexity, focus and resize quirks, and is not the path JCEF documents or tests. Using **Swing for the host window and toolbar** is the supported and stable approach.
- **Conclusion:** The host UI for Vercel Desktop (Chromium Edition) is Swing; the browser is a JCEF `CefBrowser` whose UI component is added to a `JFrame`.

---

## High-level architecture (text diagram)

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│              Vercel Desktop (Chromium Edition) — Unofficial                      │
├─────────────────────────────────────────────────────────────────────────────────┤
│  ┌───────────────────────────────────────────────────────────────────────────┐  │
│  │  Swing JFrame                                                              │  │
│  │  ┌─────────────────────────────────────────────────────────────────────┐  │  │
│  │  │  Navigation toolbar (JToolBar): [Back][Forward][Reload] [URL bar]     │  │  │
│  │  │  [Log out]  Loading indicator                                        │  │  │
│  │  └─────────────────────────────────────────────────────────────────────┘  │  │
│  │  ┌─────────────────────────────────────────────────────────────────────┐  │  │
│  │  │  JCEF browser component (AWT Component from CefBrowser.getUIComponent)│  │  │
│  │  │  Renders: https://vercel.com/* (login, OAuth, dashboard)             │  │  │
│  │  │  Cookies/session handled entirely by Chromium                        │  │  │
│  │  └─────────────────────────────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────────────────────────┤
│  Application logic (no credential/token access):                                │
│  • BrowserController: owns CefClient/CefBrowser, back/forward/reload/loadUrl     │
│  • SessionHandler: URL-based “logged in” detection; logout triggers load login  │
│  • Lifecycle: CefApp built once; shutdown hook disposes CefApp cleanly            │
└─────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        │ HTTPS only; Chromium network stack
                                        ▼
                    ┌───────────────────────────────────────┐
                    │  Vercel (vercel.com)                   │
                    │  Login, OAuth, Dashboard               │
                    └───────────────────────────────────────┘
```

---

## JCEF process model

- **Multi-process.** Chromium (and thus JCEF) uses a multi-process model: a browser process and one or more renderer/gpu/utility processes. The JVM runs the browser process logic; native CEF/Chromium code spawns child processes. When the Java application exits, **clean shutdown** is required so CefApp is disposed; otherwise child processes can become zombies.
- **Single CefApp.** Typically one `CefApp` per JVM. It is built (e.g. via jcefmaven’s `CefAppBuilder`) once; multiple `CefClient`/`CefBrowser` instances can be created from it. For Vercel Desktop we use one main browser in one window.
- **Native library loading.** JCEF depends on platform-specific native libraries (CEF/Chromium). jcefmaven can download and extract them on first run into a directory (e.g. `jcef-bundle`), or they can be supplied via platform-specific Maven artifacts. The JVM must be started with the correct working directory or library path so these natives are found.

---

## Risks (binary size, platform builds)

| Risk | Mitigation |
|------|------------|
| **Binary size** | Chromium/CEF natives are large (~100MB+ per platform). Document this; for distribution, one build per platform is recommended. |
| **Platform builds** | Natives are platform- and architecture-specific (e.g. Windows x64, macOS aarch64). Build or download the correct artifact per target OS/arch. |
| **Zombie processes** | Register a shutdown hook and call `CefApp.dispose()` (or equivalent) so CEF shuts down cleanly before JVM exit. |
| **JVM arguments** | JDK 16+ may require `--add-opens` for AWT/CEF. Document required JVM args in README and packaging notes. |
| **No WebView** | This codebase does not use JavaFX WebView; it is replaced entirely by JCEF for this edition. |

---

**Cursor 1 complete.**  
Next: Cursor 2 — JCEF setup & build integration.
