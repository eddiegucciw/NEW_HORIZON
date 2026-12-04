# NEW_HORIZON

Android racing game (Java, no engines or WebView). Screens match the designs in `design/`:
loading, main menu, garage (overview, upgrades, visual customization, tuning, my cars), settings,
character studio, free roam, races, multiplayer, events, mail and shop.

- UI is drawn in code (`ui/`), laid out in the 1376x768 design coordinates and scaled to any screen.
- Backgrounds, logo, avatar, car thumbnails and the car paint mask are generated from `design/` by
  `python3 tools/make_ui_art.py`.
- Profile, garage, settings and character are saved on the device.

Build: `gradle assembleDebug` (CI builds the APK on every push to `main`; download it from Actions).
