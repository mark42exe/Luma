# Project status

- App: Luma
- Application ID: `com.luma.clockwidgets`
- Version: `1.0.0` (debug build)
- Includes Liquid Digital and Pixel Matrix widget providers.
- Both widget providers declare horizontal and vertical resize support.
- Each widget instance has its own 12/24-hour preference and can be tapped to reopen its settings.
- Settings preview updates when the time format selection changes.
- Launcher activity includes visual previews and home-screen setup instructions.
- No foreground service; widget refreshes use an inexact minute alarm.
- Latest app source commit: `fc22b60bb2a58b36f14d63a84c0bdcacf0a20ece`.
- Latest app build: GitHub Actions run `46298970670`, completed successfully; APK artifact `Luma-debug` uploaded.
- Build verification: Gradle assemble, APK existence check, and artifact upload passed.
- Device-level installation, launcher placement, resizing, and live clock refresh have not yet been verified on a physical Android device.
- Android limitation: `RemoteViews` cannot refract arbitrary launcher wallpaper pixels. The liquid-glass appearance is rendered artwork.
- Update cadence: Android may batch inexact alarms during Doze or battery restrictions.
