# Luma

Luma is a native Android home-screen clock app with two independently configurable widgets.

- **Liquid Digital:** raised, dark glass-style numerals with subtle highlights.
- **Pixel Matrix:** white 5×7 dot-matrix digits with inactive pixels and an AM/PM marker.
- Both widgets declare horizontal and vertical resizing support.
- Each widget instance stores its own 12/24-hour preference. Tap a placed widget to change its format later.
- The launcher app includes live visual previews and setup guidance.
- No foreground service or continuously running app process.

## Add a widget

Long-press the home screen, open **Widgets → Luma**, and drag either clock onto the home screen. Resize it with the launcher handles. Tap it to open its individual format settings.

## Build

Push to `main` or manually run **Actions → Build Luma APK**. The workflow builds a debug APK and uploads it as the `Luma-debug` artifact.

## Android behavior notes

Android home-screen widgets use `RemoteViews`; the liquid-glass appearance is illustrated artwork rather than live wallpaper refraction. Minute refreshes use inexact alarms, which Android may batch during Doze or battery-saving modes. Resizing is declared in widget metadata and redraws the widget when the launcher reports changed options.
