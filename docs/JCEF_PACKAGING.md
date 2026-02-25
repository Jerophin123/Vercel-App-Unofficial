# Cursor 7 — Packaging & Distribution Notes (JCEF Edition)

## Why packaging is complex with JCEF

- **Native binaries:** JCEF depends on CEF/Chromium native libraries (one set per OS and often per architecture). They are large (~100MB+ per platform) and must be shipped alongside the JAR or embedded in a custom runtime image.
- **No single cross-platform binary:** You typically build or package one artifact per platform (e.g. Windows x64, macOS aarch64, Linux x64).
- **JVM arguments:** On JDK 16+, `--add-opens` for AWT/CEF may be required (see README). Packagers must ensure the launcher or script passes these to the JVM.
- **First-run download:** If you do not bundle natives, jcefmaven will download them on first run; the app needs network access and a writable install dir (e.g. `jcef-bundle`).

## Platform-specific notes

| Platform | Notes |
|----------|--------|
| **Windows** | x64 supported. Use `jcef-natives-windows` if bundling. Ensure working directory or install dir is set so natives are found. |
| **macOS** | Add `--add-opens java.desktop/sun.awt=ALL-UNNAMED` (and similar for `sun.lwawt`, `sun.lwawt.macosx`). ARM64 and x64 have separate native artifacts. |
| **Linux** | x64, arm64 typically supported. Bundle the matching native dependency or let jcefmaven download on first run. |

## Scripted builds (fat JAR + jpackage)

- **Maven:** The project uses **maven-shade-plugin** to produce a fat JAR: `target/vercel-desktop-unofficial-1.0.0-SNAPSHOT-shaded.jar`.
- **Icons:** Put `app.ico` (Windows) and `app.png` (Linux/macOS and in-app window icon) in `src/main/resources/icons/`. Build scripts use them for jpackage and the window/taskbar icon.
- **Windows:** Run `.\build.ps1` (or `.\build.ps1 -SkipJpackage` to only run Maven). Creates `target\dist\Vercel Desktop\` with the executable.
- **Linux/macOS (app-image):** Run `./build.sh` (or `./build.sh --skip-jpackage`). Creates `target/dist/Vercel Desktop/`.
- **Linux DEB:** Run `./build-linux-deb.sh` (needs `fakeroot`, `dpkg-dev`). Produces a `.deb` in `target/dist/`.
- **Linux RPM:** Run `./build-linux-rpm.sh` (needs `rpmbuild`). Produces an `.rpm` in `target/dist/`.
- **Requirements:** JDK 14+ for `jpackage`. Scripts pass the required `--add-opens` for AWT/JCEF.

## Disk size expectations

- **With bundled natives:** Expect ~150–300MB+ per platform (JRE + app JAR + CEF natives).
- **Without bundled natives:** App JAR is small; first run downloads ~100MB+ to the install dir.

## Alternative: “dev-only wrapper” mode

- **Recommended for many users:** Do not distribute a packaged installer. Document:
  - Clone/build the project with Maven.
  - Run with `mvn exec:java` (and required JVM args) from the project root.
  - First run downloads JCEF natives to `jcef-bundle`.
- This avoids packaging complexity and keeps the app clearly “dev-only” while still providing a full Chromium experience for Vercel.

## App labeling (Unofficial)

- Window title and README must state that this is **unofficial** and not affiliated with Vercel.
- Do not imply official support or endorsement.
