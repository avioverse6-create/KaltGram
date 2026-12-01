# KaltGram

KaltGram is a native Android messenger project built with Kotlin, Jetpack Compose and Glasmio.

## First implementation

- Dark, solid-black application canvas.
- Glasmio's native `GlasmioNavigationBar` with its glass material, lens/refraction, interaction and spring motion.
- Three root sections: Chats, Contacts and Profile.
- SF Symbols are rendered from Glasmio's SFCompose symbol catalog into the recorded backdrop at the tab bar's measured icon slots. This keeps the glyphs inside the native glass sampling path.
- The bar is placed above Android's navigation/gesture inset, not underneath the system gesture handle.
- SF Pro regular/bold font files can be supplied by the host app.

## Technology

- Kotlin
- Jetpack Compose
- Glasmio 0.1.4
- Android API 31+ (AGSL refraction is available on API 33+)

## Fonts

Place authorized font files in `app/src/main/assets/fonts/`:

- `SF-Pro.ttf`
- `SF-Pro-Bold.ttf`

The app falls back to the Android sans family if they are not present. Glasmio does not bundle Apple's font files.

## Build

The GitHub Actions workflow builds a debug APK on every push to `main`, and can also be started manually from the Actions tab. Download the `KaltGram-debug` artifact from the completed workflow.

The project uses JDK 21, Gradle 9.6.0, Android Gradle Plugin 9.4.1, and Android SDK 37.
