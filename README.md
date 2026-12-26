# NewAppHome

Android home app built with Effect, Foldkit and Java. Install the debug APK from Releases, then select NewAppHome in Android's default Home app settings.

Open **All apps** and tap **Pin** or **Dock** under an icon. Tap again to remove it. App icons launch the corresponding activity. The drawer switches between newest installation first and alphabetical order. Tap the column count to cycle between three, four and five columns.

Choose **+ Website** to embed an HTTPS site. Tap the domain to edit it, expand for sign-in, or close to remove it. The site runs in a separate Android WebView with no launcher bridge. Persistent cookies and DOM storage survive restarts. Removing the panel keeps the browser profile. Clear Android app storage to reset both the profile and layout. Sites can expire sessions or block embedded login.

## Build

Use Node 24, pnpm 10, JDK 21 and Android SDK 35. Set ANDROID_HOME, run `pnpm install --frozen-lockfile`, then `bash build.sh`. The output is `android/app/build/outputs/apk/debug/app-debug.apk`.

This preview supports one live site. It lacks Nova features including folders, icon packs, gesture mapping, native widget hosting and layout backups.

## Azure Android 11 emulator

<img src="screenshots/home.png" width="240" alt="Home grid and dock"> <img src="screenshots/website.png" width="240" alt="Wikipedia above pinned apps">

<img src="screenshots/drawer.png" width="240" alt="Newest installed and app selection"> <img src="screenshots/setup.png" width="240" alt="Website setup">
