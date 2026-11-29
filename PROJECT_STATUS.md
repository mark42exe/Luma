# Project status

- App: Luma
- Application ID: `com.luma.clockwidgets`
- Native Android project committed to this repository.
- Includes Liquid Digital and Pixel Matrix widget providers, per-instance 12/24-hour configuration, resizing metadata, launcher activity, and an inexact minute alarm.
- Build workflow: `.github/workflows/android.yml`
- Verification status: source committed; GitHub Actions build and device installation are still pending.
- Android limitation: widgets use RemoteViews and cannot refract arbitrary launcher wallpaper pixels. The liquid-glass appearance is rendered artwork.
- Update cadence: Android may batch inexact alarms during Doze or battery restrictions.
