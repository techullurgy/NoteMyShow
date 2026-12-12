# NoteMyShow clients

One Compose Multiplatform codebase (`shared/`) with Android (`androidApp/`), iOS (`iosApp/`) and
Desktop (`desktopApp/`) launchers. A web app (`webApp/`) is also built. The brand colour is `#FD5200`,
and there are light and dark themes.

## Brand and app icons

`brand/` holds the icon artwork: the Android adaptive layers as SVG, plus the Play Store (512) and
App Store (1024) PNGs. `python3 brand/generate_icons.py` (needs `cairosvg`, `pillow`, `shapely`)
regenerates every platform's icon from it:

- Android: adaptive foreground, background and themed (monochrome) vectors, legacy mipmaps, and the
  Android 12+ splash.
- iOS: `AppIcon` in light, dark and tinted variants; the accent colour is the brand colour.
- Desktop: `.icns`, `.ico` and `.png` for packaging. The window icon is drawn from `NmsLogo.AppIcon`.
- Web: `favicon.svg` and `apple-touch-icon.png`.

In the app, `NmsLogo` (`core/designsystem/atoms`) draws the same ticket. The palette in
`theme/Color.kt` comes from the icon: Ember `#FD5200`, its shadow EmberDeep `#B83B00`, and Paper
white. Gold, Mint and Rose are kept only for ratings, success and errors.

## Splash screens

All show the ticket logo on Ember `#FD5200`, in light and dark theme alike.

- **Android:** AndroidX SplashScreen (`res/values/splash.xml`, `Theme.NoteMyShow.Starting`) on every
  API level from 24. `MainActivity` grows and fades the ticket out as it hands over to the app.
- **iOS:** the native launch screen (`Info.plist` `UILaunchScreen` with the `LaunchBackground` colour
  and `LaunchLogo` image), followed by the shared `SplashGate`. It draws the same frame and adds the
  wordmark before it fades into the app.
- **Desktop:** a borderless, centred splash window while Koin starts, then the main window.

`brand/generate_icons.py` also generates the iOS launch assets.

## Source layout

All builds are plain Gradle. `gradle/source-layout.gradle` (repository root) maps each source set to a
flat folder at the module root:

| Source set | Folder |
|---|---|
| `commonMain` / `main` | `src/`, `resources/` |
| `<platform>Main` | `src@<platform>/` (e.g. `src@android`, `src@ios`, `src@jvm`, `src@web`) |
| `commonTest` / `test` | `test/`, `testResources/` |
| `<platform>Test` | `test@<platform>/` (e.g. `test@jvm`, `test@android`) |
| Compose resources | `composeResources/` |
| Android app | `src/AndroidManifest.xml`, `res/`, `assets/` |

## Previews

Every component and screen has one `@Preview` function fed by a `PreviewParameterProvider`, so each
state is a line in a provider rather than a new function (`core/designsystem/preview/PreviewSupport.kt`):

```kotlin
internal class LoginCases : CaseProvider<LoginState>(
    "Empty" named LoginState(),
    "Loading" named LoginState(loading = true),
)

@ScreenPreviews
@Composable
private fun LoginPreview(@PreviewParameter(LoginCases::class) case: PreviewCase<LoginState>) =
    ScreenCase(case) { LoginContent(case.value, {}, {}, {}) }
```

- `@ScreenPreviews` renders each state in every adaptive case: the compact, medium and expanded window
  widths, each in the light and the dark theme, plus large text on a phone.
- `@ComponentPreviews` renders each state in the light theme, the dark theme and with large text.
  Components use `"State" sample { ... }` cases and `ComponentCase`.
- The state's name is drawn on a caption at the top of every image.

The `Branch Release` workflow (`.github/workflows/branch-release.yml`) renders all of them
(`.github/scripts/render-previews.sh`, about 1,000 PNGs) on every push to a branch other than `main`. It
also builds the debug APK, the iOS simulator app, the desktop installers (`.deb`, `.dmg`, `.msi`) and the
fake-server jar, and once every job has passed puts all of them on the branch's single draft release,
`Builds-<branch>` (previews as `Previews-<branch>.zip`). To render previews locally, run
`android preview render` for `:androidApp`.

## Building part of the project

By default Gradle loads every module (`androidApp`, `desktopApp`, `shared`, `webApp`). To load only some,
copy `settings.local.properties.example` to `settings.local.properties` (git-ignored) next to
`settings.gradle.kts`:

```properties
modules=desktopApp
```

Only the listed modules are included, plus the modules they depend on (`shared` here), so a desktop build
does not configure the Android app or the web toolchain. Sync the IDE, or just run Gradle again. Delete the
file to get everything back. CI follows the same idea: the Android job uses no file and builds everything,
the desktop and iOS jobs write one with just their module. `notemyshow-backend` supports the same file
(`modules=booking-service` loads `booking-service` and `platform`).

## Architecture

```
shared/src/com/techullurgy/notemyshow/
  app/        App root, Koin start-up, Navigation 3 graphs (auth / main), transitions
  core/       designsystem (atoms → molecules → organisms), mvi, navigation, network (Ktor),
              result, storage, viewmodel helpers
  feature/    auth · catalog (home, movies, theatres, details) · booking (shows, seats,
              checkout, payment result) · profile
              each split into domain / data / presentation
```

- **Unidirectional data flow (MVI):** every screen has a `State`, `Intent` and one-off `Effect`.
  ViewModels expose `StateFlow`.
- **Component-scoped ViewModels:** components get their own ViewModel through
  `rememberViewModelStoreOwner`, inside a `KoinScope`. `rememberSaveableStateHolder` keeps
  per-tab state.
- **Adaptive layouts:**
  - `NavigationSuiteScaffold` switches between a bottom bar and a rail.
  - The list-detail scene strategy (Navigation 3 + Material Adaptive) shows cinemas beside their details.
  - Grid and FlexBox reflow the content.
- **Shared contract:** DTOs, `ApiRoutes`, `SeatLayoutRules` (contiguous auto-fill and pricing) and
  `BookingPricing` come from `../notemyshow-common`, so the backend computes the same values.

## Demo data vs backend

The apps start with in-memory repositories (`AppConfig.useDemoData = true`). These cover the whole
journey: the OTP is `123456`, and payment uses a test sheet that can succeed or fail.

To use the backend (`docker compose up` in `notemyshow-backend`), or the in-memory fake of it
(`./gradlew run` in `notemyshow-fake-server`, on the same port):

| App | How to point it at the backend |
|---|---|
| Desktop | Pass `-Dnms.demo=false -Dnms.baseUrl=http://localhost:8080` |
| Android | Set `NoteMyShowApplication.USE_DEMO_DATA = false`. The emulator reaches the host at `10.0.2.2:8080` |
| iOS | Pass `useDemoData = false` to `initKoin` |

## Build and test

```bash
gradle :shared:jvmTest
```

Runs the ViewModel and use-case tests (Mokkery mocks plus fakes).

```bash
gradle :androidApp:assembleDebug
```

```bash
gradle :desktopApp:run
```

To build for iOS, open `iosApp/iosApp.xcodeproj` in Xcode.
