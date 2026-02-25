# App icons for packaging

Place the following icon files in this directory so the build scripts can embed them:

| File      | Platform        | Use                          |
|-----------|-----------------|------------------------------|
| **app.ico** | Windows         | jpackage (exe/app icon)      |
| **app.png**  | Linux / macOS   | jpackage (app icon) + window/taskbar |
| **icon.png** | (optional)      | window/taskbar/title bar (fallback if app.png missing) |

- **app.ico**: Windows icon (multi-size .ico, e.g. 16×16, 32×32, 48×48, 256×256).
- **app.png**: PNG for Linux/macOS jpackage and for the in-app window (title bar and taskbar).
- **icon.png**: If present, used as fallback for the window/taskbar icon when app.png is not found.

If these files are missing, the build still succeeds; the packaged app will use the default Java icon.
