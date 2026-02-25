# Vercel Desktop (Chromium Edition — Unofficial)

**Unofficial** Java desktop application that embeds the Vercel web dashboard using **JCEF (Chromium)**. You sign in using Vercel’s official login in the app; no credentials or tokens are read or stored by this app.

---

## Requirements

- **Java 17+**
- **Maven 3.6+**
- Windows, macOS, or Linux (platform-specific JCEF natives; see below)

**Title bar / theme:** The window title bar follows system light/dark mode where supported: Windows (DWM), macOS (Cocoa/NSAppearance), Linux (GTK/X11 `_GTK_THEME_VARIANT` when the window ID is available).

**Notifications:** Load errors and other app notifications are sent only to the system notification center (no in-app dialog): Windows Action Center (toast), macOS Notification Center, Linux notify-send.

---

## Setup and run

1. **Clone or open** this project.

2. **Build:**
   ```bash
   mvn clean compile
   ```

3. **Run** (from project root so `jcef-bundle` can be created):
   ```bash
   mvn exec:java
   ```
   **First run:** jcefmaven may download Chromium/CEF natives (~100MB+) into `jcef-bundle`; this can take a few minutes.

4. **JVM arguments (if needed):** On **JDK 16+** you may need to open AWT packages. From IDE or command line, add:
   ```
   --add-opens java.desktop/java.awt.peer=ALL-UNNAMED
   --add-opens java.desktop/sun.awt=ALL-UNNAMED
   --add-opens java.desktop/sun.lwawt=ALL-UNNAMED
   ```
   On **macOS**, also add:
   ```
   --add-opens java.desktop/sun.lwawt.macosx=ALL-UNNAMED
   ```

5. The window opens and loads **https://vercel.com/login**. Sign in inside the embedded browser; use **Back**, **Forward**, **Reload**, and **Log out** in the toolbar.

---

## Project layout

- `src/main/java/com/vercel/desktop/` — Application (Swing), `BrowserController` (JCEF), `MainFrame`, `SessionHandler`
- `docs/` — JCEF architecture, setup, session/security, testing, packaging
- `pom.xml` — Maven (Java 17, jcefmaven)
- `jcef-bundle/` — Created on first run (CEF natives; do not commit if large)

---

## Security and compliance

- No credential scraping, no headless login, no token extraction.
- HTTPS only; auth is entirely inside the embedded Chromium (Vercel’s normal flow).
- This app is **not** by Vercel; use at your own risk. See `docs/JCEF_ARCHITECTURE.md` and `docs/JCEF_SESSION_AND_SECURITY.md`.

---

## Packaging and distribution

- **Icons:** Place `app.ico` (Windows) and `app.png` (Linux/macOS and window/taskbar) in `src/main/resources/icons/`. See that folder’s README.
- **Build scripts (jpackage):**
  - **Windows:** `.\build.ps1` (optionally `-SkipJpackage` to only run Maven). Output: `target\dist\Vercel Desktop\`.
  - **Linux/macOS (app-image):** `./build.sh` (use `--skip-jpackage` to only run Maven). Output: `target/dist/Vercel Desktop/`.
  - **Linux DEB:** `./build-linux-deb.sh` (requires `fakeroot`, `dpkg-dev`). Produces `.deb` in `target/dist/`.
  - **Linux RPM:** `./build-linux-rpm.sh` (requires `rpmbuild`). Produces `.rpm` in `target/dist/`.
- Requires JDK 14+ (for `jpackage`). Maven build produces a shaded fat JAR; scripts run `jpackage` with the correct main class and optional icon.
- JCEF packaging is complex (large natives, per-platform builds). See **docs/JCEF_PACKAGING.md** for options and **dev-only** usage.
