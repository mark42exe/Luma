# Project status

- App: Luma
- Application ID: `com.luma.clockwidgets`
- Version: `1.0.0` (debug build)
- Includes Liquid Digital and Pixel Matrix widget providers.
- Both widget providers declare horizontal and vertical resize support.
- Each widget instance has its own 12/24-hour preference and can be tapped to reopen its settings.
- Settings previews update when the time format selection changes.
- Launcher activity includes visual previews and home-screen setup instructions.
- Android 15 system-bar insets are handled in the launcher and widget settings screens.
- No foreground service; widget refreshes use an inexact minute alarm.
- Latest app source commit: `0e6bf38834208bedc400c078f48bbc139e92c585`.
- Latest successful app build: GitHub Actions run `46299658290`; APK artifact `Luma-debug` uploaded.
- Cloud Android verification: app installs and opens; both widgets appear in the system widget picker; both can be added and resized horizontally and vertically; widget taps reopen per-instance settings; 12/24-hour previews update; separate Liquid Digital and Pixel Matrix instances retain different formats simultaneously.
- Automatic clock refresh was observed on the cloud Android device after waiting across minute boundaries; physical-device behavior remains unverified.
- Android limitation: `RemoteViews` cannot refract arbitrary launcher wallpaper pixels. The liquid-glass appearance is rendered artwork.
- Update cadence: Android may batch inexact alarms during Doze or battery restrictions.
