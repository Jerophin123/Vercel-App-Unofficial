# Cursor 7 — Packaging & Distribution

## App labeling (Unofficial)

- **Window title:** "Vercel Desktop (Unofficial)" — set in `VercelDesktopApp`.
- **README and docs** state clearly that this is an **unofficial** app, not by Vercel.
- When using **jpackage**, set the app name to include "Unofficial" (e.g. "Vercel Desktop Unofficial") so installers and menus show it.

---

## jpackage build instructions

**Requirements:** JDK 14+ (for `jpackage`), Maven, and a built project (`mvn package`). JavaFX must be available on the module path or as part of a custom runtime image.

### Option A: jlink + jpackage (recommended for distribution)

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Create a custom runtime image including JavaFX** (example for Linux; adjust for your OS):
   ```bash
   jlink --add-modules java.base,javafx.controls,javafx.web,javafx.graphics \
         --output target/runtime-image
   ```
   On Windows/macOS you may need to point to a JDK that includes JavaFX (e.g. Azul Zulu with FX, or use the same modules from the OpenJFX JARs — see OpenJFX docs for jlink).

3. **Run jpackage** (example: Windows installer, using the runtime image):
   ```bash
   jpackage --type exe \
            --name "Vercel Desktop Unofficial" \
            --app-version 1.0.0 \
            --vendor "Unofficial" \
            --input target \
            --main-jar vercel-desktop-unofficial-1.0.0-SNAPSHOT.jar \
            --main-class com.vercel.desktop.VercelDesktopApp \
            --runtime-image target/runtime-image \
            --dest target/dist
   ```

### Option B: Fat JAR + jpackage

If you use the Maven Shade or Assembly plugin to build a fat JAR that includes JavaFX, you can run jpackage without a custom image:

```bash
jpackage --type app-image \
         --name "Vercel Desktop Unofficial" \
         --app-version 1.0.0 \
         --vendor "Unofficial" \
         --input target \
         --main-jar your-fat-jar.jar \
         --main-class com.vercel.desktop.VercelDesktopApp \
         --dest target/dist
```

You must ensure the JAR is runnable with `java -jar your-fat-jar.jar` (including JavaFX) before packaging.

### Platform-specific notes

- **Windows:** `--type exe` or `msi`; may require WiX for MSI. Use `--win-shortcut` and `--win-menu` if desired.
- **macOS:** `--type dmg` or `pkg`; consider `--mac-package-name "Vercel Desktop Unofficial"`.
- **Linux:** `--type deb` or `rpm` or `app-image`; install to `/opt` or user location.

---

## Known limitations and risks

- **WebKit/JavaFX WebView:** Rendering and behavior depend on the bundled WebKit. If Vercel’s site changes in a way that breaks WebKit, the app may show layout or login issues; document and consider alternatives (e.g. JCEF) later.
- **No auto-updates:** This app does not implement update checks; users must replace the installer/JAR manually.
- **Session:** Session is in-memory per process; closing the app logs the user out. No encrypted persistence in Phase 1.
- **Unofficial:** Not affiliated with Vercel; use at your own risk. Vercel’s ToS and policies apply to your use of their service through this app.
