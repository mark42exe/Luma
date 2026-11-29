# Luma

Native Android home-screen clock widgets.

- Liquid Digital Clock: layered dark glass-style numerals.
- Pixel Matrix Clock: white 5×7 LED dot matrix with AM/PM.
- Both widgets support horizontal and vertical resizing.
- Per-widget 12/24-hour preferences.
- No foreground service or continuously running app process.

Build: open **Actions → Build Luma APK** or push a change. The workflow builds a debug APK and uploads it as an artifact.

Note: Android launchers render widgets through RemoteViews. The liquid-glass effect is an illustrated approximation, not live background refraction. Android may batch inexact minute alarms during power-saving modes.
