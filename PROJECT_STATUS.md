# Project status

- App: Luma
- Application ID: `com.luma.clockwidgets`
- Version: `1.0.0` (debug build)
- Includes Liquid Digital and Pixel Matrix widget providers.
- Both widget providers declare horizontal and vertical resize support.
- Each widget instance has its own 12/24-hour preference and can be tapped to reopen its settings.
- Launcher activity includes visual previews and home-screen setup instructions.
- No foreground service; widget refreshes use an inexact minute alarm.
- Latest source commit: `d2440a772b325cd569ceae625f549e7b32b69731`.
- Latest GitHub Actions build: run `46298535562`, completed successfully; APK artifact uploaded as `Luma-debug`.
- Build verification: Gradle assemble, APK existence check, and artifact upload passed.
- Device-level installation, launcher placement, resizing, and live clock refresh still require an actual Android device test.
- Android limitation: `RemoteViews` cannot refract arbitrary launcher wallpaper pixels. The liquid-glass appearance is rendered artwork.
- Update cadence: Android may batch inexact alarms during Doze or battery restrictions.
