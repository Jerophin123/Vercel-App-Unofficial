# Cursor 2 — JCEF Setup & Build Integration

## How to obtain JCEF binaries

- **Option A (recommended for dev):** Use the **jcefmaven** Maven dependency (`me.friwi:jcefmaven`). On first run, jcefmaven can **download and extract** the correct CEF/JCEF natives for your platform into a directory (e.g. `jcef-bundle` in the working directory). No manual download required for development.
- **Option B (reproducible / offline):** Add the **platform-specific native dependency** to `pom.xml` (e.g. `me.friwi:jcef-natives-windows` for Windows x64). Each native artifact is large (~100MB). Include only one such dependency per build target (one build per platform for distribution).
- **Option C (manual):** Download a JCEF/CEF build for your platform from an official or jcefmaven release, extract it, and point the app to that directory if the API supports a custom path (e.g. via `CefAppBuilder.setInstallDir()`).

This project uses **Option A** by default: `me.friwi:jcefmaven` with no native artifact. First run will download natives into `jcef-bundle` (or the path configured in `CefAppBuilder.setInstallDir()`).

---

## Platform-specific requirements

| Platform | Notes |
|----------|--------|
| **Windows** | x64 supported. For ARM64, check jcefmaven; OSR (off-screen rendering) may have limitations. |
| **macOS** | Add JVM args: `--add-opens java.desktop/sun.awt=ALL-UNNAMED --add-opens java.desktop/sun.lwawt=ALL-UNNAMED --add-opens java.desktop/sun.lwawt.macosx=ALL-UNNAMED`. |
| **Linux** | x64, arm64 typically supported. Ensure required system libraries (e.g. for Chromium) are installed. |

---

## Maven configuration

- **Dependencies:** `me.friwi:jcefmaven` (version set in `pom.xml`). JavaFX dependencies are **removed** for this edition.
- **Optional:** To bundle natives in the build (e.g. for a single-platform installer), add one of:
  - `me.friwi:jcef-natives-windows`
  - `me.friwi:jcef-natives-linux`
  - `me.friwi:jcef-natives-macosx`
  (exact artifact names may vary by jcefmaven version; check their releases page.)
- **Exec plugin:** Main class is the Swing/JCEF entry point. No JavaFX module args; add `--add-opens` for AWT if needed (see README).

---

## Native library loading strategy

1. **First run:** jcefmaven runs, detects OS/arch, downloads the matching CEF/JCEF native archive from its default mirrors (e.g. GitHub, Maven Central), and extracts to `CefAppBuilder.setInstallDir()` (default `jcef-bundle`).
2. **Subsequent runs:** The same directory is used; if present and valid, no download.
3. **Working directory:** The app must run with a working directory that is writable (for first-run extraction) and stable (so the same install dir is used). When running from IDE, use the project root (or the path you pass to `setInstallDir()`).
4. **Distribution:** For a distributable package, either ship the extracted `jcef-bundle` (or equivalent) next to the JAR/executable, or use the Maven native artifact so natives are inside the classpath and extracted at runtime to a temp or app dir.

---

## Folder structure (after JCEF migration)

```
VercelAPP/
├── pom.xml                          # Maven: Java 17, jcefmaven; no JavaFX
├── README.md                        # Run instructions, JVM args, “Unofficial”
├── docs/
│   ├── JCEF_ARCHITECTURE.md         # Cursor 1
│   ├── JCEF_SETUP.md               # This file (Cursor 2)
│   ├── AUTH_AND_SESSION.md         # Still valid (auth in browser)
│   ├── PACKAGING.md                # Updated for JCEF (Cursor 7)
│   └── ...
├── jcef-bundle/                    # Created on first run (natives)
├── src/main/java/com/vercel/desktop/
│   ├── VercelDesktopApp.java       # Swing main; builds CefApp, opens JFrame
│   ├── BrowserController.java     # Owns CefClient/CefBrowser; back/forward/reload
│   ├── MainFrame.java              # JFrame + toolbar + browser component
│   ├── SessionHandler.java        # URL-based login state (no JavaFX)
│   └── ClearStorageAndReload.java # Interface for logout action
└── src/test/java/...
```

---

**Cursor 2 complete.**  
Next: Cursor 3 — Minimal Chromium window (MVP).
