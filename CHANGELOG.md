# VaanamGo Changelog

All user-requested updates are logged here and automatically published into each GitHub Release body by `.github/workflows/release-apk.yml`.

## Latest Release Notes
- **Redesigned Alerts (Real Updates Only):** Removed all simulated/random alerts, periodic fake notifications, and test buttons; fully redesigned the **Alerts** tab into a minimal, calm AMOLED layout showing only real app updates, user-saved watchlist routes, and simple notification preferences.
- **Repository Fix & In-App Update Sheet:** Switched GitHub Release checks strictly to `aki28nk/The-flighty-Vaanam` and added an in-app **App Update** sheet displaying version comparison, APK filename/size, and full release notes with a direct APK download link (user-confirmed OS install, no GitHub browsing required).
- **App Update & Push Notifications:** Added dedicated **App Update & Sync** controls inside Settings and Alerts (**Check Updates**, **Update App / Releases**, **Test App Update Notification**), green update badge & Home banner, numeric semver checking, and floating heads-up in-app push notifications alongside high-priority Android shade alerts.
- **Live Alerts, Travel Plan Rules & Widgets:** Added customizable travel plan alerts for **cheaper prices** and **shorter flight hours**, DataStore persistence, Android 13+ notification permission flow, and two AMOLED home screen widgets (**Live Flight** and **Price Watch**) with one-tap pinning.
- **World Map, Calendar, Converter & Launch Polish:** Upgraded Live Radar Map with **Dark / Satellite / Terrain / Radar** views, contrails, strobes, and smooth real-time movement; added standard monthly calendar picker, all world ISO currencies converter, ~240 countries, 14 airlines with sorting/filtering, crisp vector app icon/logo, haptics, and AMOLED launch screen.
- **GitHub Release Sync:** Automatic APK build and release publishing to `aki28nk/The-flighty-Vaanam` on push to `main`/`master` or `v*` tag, plus automatic in-app update polling.
