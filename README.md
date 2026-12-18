# Kiro

Kiro is the user interface framework of Davils: themed components for Compose Multiplatform on the JVM and on
WebAssembly (`wasmJs`), built on Compose Foundation, without Material, and the addons of Kiro for desktop and web
applications on [Kaddon](https://github.com/davils-com/kaddon). It is published under the
[Apache License 2.0](LICENSE).

| Module | Artifact | What it holds |
|---|---|---|
| `kiro-ui-core` | `com.davils:kiro-ui-core` | The theme: colors, typography and the bundled fonts, radii, spacing, borders, elevation, motion, focus and the registry of component styles |
| `kiro-ui-icons` | `com.davils:kiro-ui-icons` | The `Icon` composable and every icon of Lucide, generated from its SVGs |
| `kiro-ui-components` | `com.davils:kiro-ui-components` | Buttons, inputs, menus, dialogs, sheets, tables, calendars, charts and more |
| `kiro-ui-audio` | `com.davils:kiro-ui-audio` | Audio players as a bar, a card, a full view and a mini player, tinted by their cover, and audio visualizers: level meters, goniometer, oscilloscope, spectrum analyzer, spectrogram, desktop visualizers, waveform and timeline clips |
| `kiro-ui-motion` | `com.davils:kiro-ui-motion` | Generative, animated art in layered scenes: twenty-four themeable arts, shader layers, presets, playback, power and quality policies, export and the typewriter |
| `kiro-ui-window` | `com.davils:kiro-ui-window` | The desktop shell (JVM only): windows with a themed title bar that still behave natively, the tray, the native application menu and splash screens |
| `kiro-application-core` | `com.davils:kiro-application-core` | The entry point `kiro { }` of an application, with its coordinated shutdown and its failure handler, and the `Kontext` addon on Kaddon, without a user interface |
| `kiro-application-addon-logging` | `com.davils:kiro-application-addon-logging` | The `Logging` addon: runs [kheck](https://github.com/davils-com/kheck) behind every logger of the application |
| `kiro-application-addon-process` | `com.davils:kiro-application-addon-process` | The `Process` addon: ties the application to the process of the JVM or to the window of the browser |
| `kiro-application-addon-navigation` | `com.davils:kiro-application-addon-navigation` | The `Navigation` addon: typed routes, destinations with their content, the stack and the guards of every window, menus, links and snapshots, and the shells, widgets and hosts that show them on the desktop and in the browser |
| `kiro-application-testing` | `com.davils:kiro-application-testing` | Test support: a test application, and test doubles for the navigation: a test host, recording routers, scripted guards, a fake window platform and a snapshot store in memory |

## Every detail is yours

Every value a component draws comes from the theme, so a theme can change any detail of any component:

```kotlin
val theme = Theme.light().copy(
    radii = Radii.from(base = 6.dp),
    components = ComponentStyles.Default.with(ButtonStyleKey) { _, styles ->
        ButtonStyles { theme, variant, size -> styles.resolve(theme, variant, size).copy(/* ... */) }
    },
)

ThemeProvider(theme = theme) {
    Button(onClick = { }) { Text("Save") }
}
```

A single component takes a `style` parameter on top, and its parts, such as icons, are slots.

## Installation

Kiro is published to the Davils repository, not to Maven Central:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository { maven("https://repo.davils.com/releases") }
            filter { includeGroupAndSubgroups("com.davils") }
        }
        mavenCentral()
        google()
    }
}
```

```kotlin
// build.gradle.kts
dependencies {
    implementation("com.davils:kiro-ui-components:1.0.0")
}
```

## Motion

`kiro-ui-motion` draws generative art behind an interface, calm by default and themeable down to every value:

```kotlin
MotionCanvas(scene = ScenePresets.Orbits, modifier = Modifier.fillMaxSize()) {
    SignInForm(modifier = Modifier.align(Alignment.Center))
}

val custom = scene {
    layer(RidgeArt(style = ridgeArtStyle().copy(lines = 24)))
    layer(GrainArt()) { opacity = 0.4f }
}
```

Scenes stop their clock while the window is unfocused or hidden, step their quality down when frames run late and show
a still frame under reduced motion.

## Desktop shell

`kiro-ui-window` runs on the JVM only and turns a Compose application into a desktop application that looks like
Kiro and still behaves like the operating system:

```kotlin
fun main() {
    DesktopEnvironment.prepare(name = "Studio")
    application {
        ApplicationMenu(onQuitRequest = { request -> request.confirm() })
        Tray(icon = TrayIcon(light = logo), tooltip = "Studio", menu = { item("Quit", onClick = ::exitApplication) })
        ChromeWindow(onCloseRequest = ::exitApplication, title = "Studio", titleBar = {
            start { WindowMenubar { menu("File") { item("Open…", onClick = {}) } } }
            center { WindowTitle("Studio") }
            end { NotificationBell(count = 3, onClick = {}) }
        }) {
            Workspace()
        }
    }
}
```

The window keeps the native frame where the JetBrains Runtime offers it and draws its own frame elsewhere; its title
stays in the middle of the window. `SplitSplash`, `CenteredSplash`, `ChecklistSplash`, `MinimalSplash` and
`HeroSplash` show the start of an application in a `SplashWindow`.

## Application framework

`kiro { }` is the one entry point of an application. It describes a host of
[Kaddon](https://github.com/davils-com/kaddon), in which the addons of Kiro are installed next to the addons of the
application, and gives it the coordinated shutdown and the failure handler of
[Knot](https://github.com/davils-com/knot), which are always there. `kiro-application-core` has no user interface of its
own and runs on the JVM and on WebAssembly; the navigation follows below.

```kotlin
class Ledger(val currency: String)

class Invoices(private val ledger: Ledger)

val Billing = createAddon<Ledger>(id = "com.acme.billing") {
    start { Ledger(currency = "EUR") }
}

val invoices = module("com.acme.invoices") {
    singleAsync { Invoices(ledger = await<Ledger>()) }
}

suspend fun main() {
    val application = kiro {
        identity {
            name = "atlas"
            version = SemanticVersion.parse("1.0.0")
        }
        shutdown { gracePeriod = 20.seconds }
        failure { sinks { sink("disk", crashReports) } }
        kaddon {
            install(Logging) { kheck { console() } }
            install(Process)
            install(Billing)
            install(Kontext) {
                modules(invoices)
                bind(Billing)
            }
        }
    }
    application.run()
}
```

- **The shutdown and the failure handler cannot be switched off or replaced.** `shutdown { }` and `failure { }` only
  tune them, and a fatal failure always runs the shutdown.
- **`Process` ties the application to its process.** It is an addon like any other; `install(Process) { jvm { … } }`
  tunes it on the JVM. An application in production installs it; the record "The application was assembled" shows
  whether it did.

  | | Without `Process` | With `Process` |
  |---|---|---|
  | The process of the JVM ends, such as on `SIGTERM` | No shutdown runs | The shutdown runs |
  | The shutdown hangs on the JVM | Nothing ends it | A watchdog halts the process |
  | An exception no thread handled, or an error of the browser window | What the platform does | Reaches the failure handler |
  | A fatal failure | The shutdown runs, the process goes on | On the JVM the process ends after the crash report; in the browser the shutdown runs |

  Closing a page in the browser runs no shutdown, because a browser does not wait for it. `application.exit()` shuts the
  application down and ends the process of the JVM with the exit code of the shutdown.
- **`Logging` runs kheck** behind the application, its shutdown, its failure handler, its event bus, its host and every
  addon, and closes last. Without it the application writes no log. Its instance is the logging of kheck, so
  `application.host.addons.find(Logging)?.levels?.set("com.acme", LogLevel.Debug)` changes a level while it runs.
- **Both take effect before `kiro { }` returns**, whatever the order of the addons is, and can be unloaded, loaded and
  reloaded while the host runs like every other addon.
- **Every problem is reported at once**, also when a block replaces what the application sets itself, such as the
  shutdown of the host, and a refused description leaves nothing behind. Only what `kheck { }` and `jvm { }` describe is
  checked after everything else was found valid.
- `run()` starts the application and waits for the end of its shutdown; `start()` and `stop()` do the two steps apart,
  such as around the windows of a desktop application. At most one application of a process installs `Process`.

- `Kontext` opens a container of [Kontext](https://github.com/davils-com/kontext) with the tracer, the meters, the
  event bus, the time source and the logger of the host. Its `profile` picks the live or the mock variants of a module.
- `bind(Billing)` makes Kontext start after `Billing` and declares its instance as a single of its type; a block such
  as `bind(Billing) { ledger -> declare(Invoices(ledger)) }` declares what the container should offer instead.
  `bind<Ledger>(AddonId("com.acme.billing"))` binds an addon whose value is not shared, such as one loaded from an
  archive, and fails the start when its instance is of another class.
- The container closes once when Kontext stops: when the host stops or when Kontext is unloaded or reloaded. While it
  binds an addon, unloading that addon is refused, or with `UnloadPolicy.Cascade` unloads Kontext first. A start that
  fails closes the container again. Its health is up while the container runs.
- Everything else, from the containment of the addons to their timeouts, events and health, comes from Kaddon.

## Navigation

`Navigation` in `kiro-application-addon-navigation` gives every window a stack of typed pages. Routes, destinations,
window kinds and menus are top-level values; each destination has an explicit path, so that every page has a deep
link, and carries its content:

```kotlin
object HomeRoute : Route

class ServerRoute(val id: Long) : Route

val Home = destination<HomeRoute, PageRouter>(id = "home", path = "") {
    decode { HomeRoute }
    title { _ -> "Overview" }
    controller { context -> context.pages }
    content { pages -> Overview(pages) }
}

val Server = destination<ServerRoute, ServerRoute>(id = "server", path = "servers/{id}") {
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { route -> set(id, route.id) }
    decode { ServerRoute(id = get(id)) }
    title { route -> "Server ${route.id}" }
    controller { context -> context.route }
    content { route -> ServerDetails(route.id) }
}

val Primary = menuKey(id = "primary")

val Main = windowKind(id = "main") {
    start(Home)
    menus(Primary)
}

fun NavigationBuilder.console() {
    windows(Main)
    destinations(Home, Server)
    menu(Primary) {
        item(destination = Home, label = "Overview")
        item(route = ServerRoute(id = 1), label = "Primary server")
    }
}
```

A route with values implements `equals` and `hashCode`. Guards, roles, conditional redirects, sections, results,
dialogs and sheets are declared on the destination; a page moves on with `pages.navigate(Server, ServerRoute(id = 7))`.

On the desktop, `Windows` shows every window of the router as a `ChromeWindow` with a shell around its pages, keeps
the place and size of each window in the snapshot and restores them onto a screen that is still there:

```kotlin
fun main() {
    val console = kiro {
        identity {
            name = "console"
            version = SemanticVersion.parse("1.0.0")
        }
        kaddon {
            install(Process)
            install(Navigation) {
                console()
                snapshots(store = FileSnapshotStore(path))
            }
        }
    }
    runBlocking { console.start() }
    val router = checkNotNull(console.host.addons.find(Navigation))
    application(exitProcessOnExit = false) {
        ApplicationThemeProvider(theme = Theme.light()) {
            ApplicationMenu(router = router)
            Windows(router = router, shell = SidebarShell(menu = Primary))
        }
    }
    runBlocking { console.stop() }
}
```

What application code throws inside the navigation, such as a guard, a controller or a menu action, is contained, logged
and reported to the failure handler of the application; a failure classified as fatal shuts the application down.

Kiro reads and writes no file: `FileSnapshotStore` stands for the application's own `SnapshotStore`. In the browser,
`WebWindow` shows one window and connects it to the history of the browser, so that the address bar shows the deep
link of the page and back and forward go through the leave guards:

```kotlin
fun main() {
    val console = kiro {
        identity {
            name = "console"
            version = SemanticVersion.parse("1.0.0")
        }
        kaddon {
            install(Process)
            install(Navigation) {
                console()
                platform = WebWindowPlatform(basePath = "/console")
            }
        }
    }
    MainScope().launch {
        console.start()
        val router = checkNotNull(console.host.addons.find(Navigation))
        ComposeViewport {
            ThemeProvider(theme = Theme.light()) {
                WebWindow(router = router, shell = SidebarShell(menu = Primary), basePath = "/console")
            }
        }
    }
}
```

A web application must be served so that its deep links load:

- every path below the base path that is not a file falls back to `index.html`, so that a reload of a deep link works;
- `.wasm` files are served as `application/wasm`;
- `index.html` has a `<base href>` that ends in the `basePath` given to `WebWindow` and `WebWindowPlatform`, such as
  `<base href="/console/">`, or `/` with an empty base path.

`kiro-application-testing` creates an application for a test with `testApplication`, renders a shell
or a widget without a router through `FakeWindowHandle`, records what a page asks of its router with
`RecordingPageRouter` and starts the navigation on a test host.

## Gallery

`kiro-gallery` shows every component in the light and the dark theme, next to the source of its demo:

```bash
./gradlew :kiro-gallery:run
```

```bash
./gradlew :kiro-gallery:wasmJsBrowserDistribution
```

The second command writes the browser version to `kiro-gallery/build/dist/wasmJs/productionExecutable`.

## Building

`./gradlew check` builds, tests and verifies everything; it needs JDK 25 and network access. The rules for
contributions are in [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md).
