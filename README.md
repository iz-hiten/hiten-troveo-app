# Hiten: rewards app

Two screens from the Troveo Figma design, built as a native Android app with Kotlin and Jetpack Compose.

<img src="docs/demo.gif" width="300" alt="The app running: start-up logo, offers, tabs, full scroll, detail screen and back">

[Watch the video](docs/demo.mp4) · [Download the APK](apk/hitenmehta.apk)

## What works

- **Rewards (home):** every section of the design, with a fixed search bar, top tabs and bottom bar
- **Top tabs:** Rewards, Nearby and Favorites scroll to their section, and follow along as you scroll
- **Offers and photo stack:** swipe them, or let them move on their own. They pause while you touch or scroll
- **Reward detail:** tap a McDonald's offer. The back arrow and the phone's Back button return you to the same place
- **Start-up:** the logo shows while the pictures load
- **Any phone width:** the 412-wide design scales to fit, so nothing is cut on narrow phones

Parts with no screen in the design (search, the other bottom tabs, "View all") show a short "coming soon" tip.

## Install

Copy `apk/hitenmehta.apk` to an Android 7.0+ phone and open it. Android may ask you to allow installs from that source.

## Build

Open the folder in Android Studio and press Run, or:

```
./gradlew :app:assembleDebug
```

The APK appears in `app/build/outputs/apk/debug/`.

## Code

Everything is in `app/src/main/java/com/example/myapplication_2/`.

| File | What it holds |
|---|---|
| `MainActivity.kt` | Start-up, width scaling, moving between the two screens |
| `HomeScreen.kt` | The rewards screen |
| `DetailScreen.kt` | The reward detail screen |
| `Components.kt` | Reusable cards, headers, buttons and tips |
| `Carousel.kt` | The photo stack and automatic movement |
| `Loading.kt` | Loads pictures in the background, and the loading logo |
| `Data.kt` | Sample content. An API could replace it |
| `Theme.kt` | Colours, fonts and text style |

## Good to know

- All content is sample data. There is no backend or login.
- The layout ignores the phone's large-text setting, to stay true to the design.
- The APK is a debug build, meant for review and not for the Play Store.
