# Vercel App (Unofficial)

**This is a desktop application — not a website.**

The Vercel website (dashboard) is **converted into a standalone desktop app** here. Vercel App (Unofficial) is that **standalone app** for Windows, macOS, and Linux — it runs on your computer like any other installed application (e.g. Slack, Discord, or VS Code). You do **not** use it in a web browser; you launch the app from your OS and work with the Vercel dashboard inside the app window.

---

## What this app is

- The **Vercel website (dashboard) is converted into a standalone app** — you get the same experience as the web dashboard, but as a native desktop application.
- **A desktop application** that you install and run on your PC or Mac.
- Uses **JCEF (Chromium)** to show the Vercel dashboard inside the app window. You sign in with Vercel’s normal login inside the app; no credentials or tokens are read or stored by this app.
- **Unofficial** — not made or endorsed by Vercel. Use at your own risk.

**Not a website:** This project is an **app**. You do not open a URL in Chrome or Firefox to use it. You run the executable (or `mvn exec:java` during development) and the app opens in its own window.

---

## Requirements

- **Java 17+**
- **Maven 3.6+**
- Windows, macOS, or Linux (platform-specific JCEF natives; see below)

**Title bar / theme:** The app window’s title bar follows system light/dark mode where supported (Windows DWM, macOS Cocoa, Linux GTK/X11).

**Notifications:** Load errors and other app notifications go to the system notification center (Windows Action Center, macOS Notification Center, Linux notify-send) — no in-app popups.

---

## Setup and run

1. **Clone or open** this project.

2. **Build:**
   ```bash
   mvn clean compile
   ```

3. **Run the app** (from project root so `jcef-bundle` can be created):
   ```bash
   mvn exec:java
   ```
   **First run:** The app may download Chromium/CEF natives (~100MB+) into `jcef-bundle`; this can take a few minutes.

4. **JVM arguments (if needed):** On **JDK 16+** you may need to add these (IDE or command line):
   ```
   --add-opens java.desktop/java.awt.peer=ALL-UNNAMED
   --add-opens java.desktop/sun.awt=ALL-UNNAMED
   --add-opens java.desktop/sun.lwawt=ALL-UNNAMED
   ```
   On **macOS**, also add:
   ```
   --add-opens java.desktop/sun.lwawt.macosx=ALL-UNNAMED
   ```

5. The **app** opens in its own window and loads the Vercel login page. Sign in inside the app; use Back, Forward, Reload, and Log out as needed.

---

## Project layout

- `src/main/java/com/vercel/desktop/` — App code (Swing), `BrowserController` (JCEF), `MainFrame`, `SessionHandler`
- `docs/` — JCEF architecture, setup, session/security, testing, packaging
- `pom.xml` — Maven (Java 17, jcefmaven)
- `jcef-bundle/` — Created on first run (CEF natives; do not commit if large)

---

## Security and compliance

- No credential scraping, no headless login, no token extraction.
- HTTPS only; auth happens entirely inside the embedded Chromium (Vercel’s normal flow).
- This **app** is not by Vercel; use at your own risk. See `docs/JCEF_ARCHITECTURE.md` and `docs/JCEF_SESSION_AND_SECURITY.md`.

---

## Packaging and distribution (build installable app)

- **Icons:** Place `app.ico` (Windows) and `app.png` or `icon.png` (Linux/macOS and in-app window) in `src/main/resources/icons/`. See that folder’s README.
- **Build scripts (jpackage)** — produce installable app images or packages:
  - **Windows:** `.\build.ps1` (or `.\build-exe.ps1`). Output: `target\dist\Vercel Desktop\`.
  - **Linux/macOS (app-image):** `./build.sh` or `./build-linux.sh`. Output: `target/dist/Vercel Desktop/`.
  - **Linux DEB:** `./build-linux-deb.sh` (requires `fakeroot`, `dpkg-dev`). Produces `.deb` in `target/dist/`.
  - **Linux RPM:** `./build-linux-rpm.sh` (requires `rpmbuild`). Produces `.rpm` in `target/dist/`.
- Requires JDK 14+ for `jpackage`. See **docs/JCEF_PACKAGING.md** for details and dev-only usage.
