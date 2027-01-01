# Kiro

Kiro is the user interface framework of Davils: themed components for Compose Multiplatform on the JVM and on
WebAssembly (`wasmJs`), built on Compose Foundation, without Material, and the addons of Kiro for desktop and web
applications on [Kaddon](https://github.com/davils-com/kaddon). It is published under the
[Apache License 2.0](LICENSE).

| Module | Artifact | What it holds |
|---|---|---|
| `kiro-ui-core` | `com.davils:kiro-ui-core` | The theme: colors, typography and the bundled fonts, radii, spacing, the sizes of controls, borders, elevation, motion, focus and the registry of component styles |
| `kiro-ui-icons` | `com.davils:kiro-ui-icons` | The `Icon` composable and every icon of Lucide, generated from its SVGs |
| `kiro-ui-components` | `com.davils:kiro-ui-components` | Buttons, inputs, menus, dialogs, sheets, tables, calendars, charts and more |
| `kiro-ui-audio` | `com.davils:kiro-ui-audio` | Audio players as a bar, a card, a full view and a mini player, tinted by their cover, and the playback and the media keys behind them |
| `kiro-ui-ai` | `com.davils:kiro-ui-ai` | Assistant views: chat and composer, reasoning, plans, tasks, tool calls and approvals, sources and inline citations, artifacts, canvas, context meter, persona and pickers of models, voices and microphones |
| `kiro-ui-code` | `com.davils:kiro-ui-code` | Developer views: a code editor, a terminal with ANSI colors, stack traces, test results, commits, package changes, masked environment variables, endpoint schemas, sandboxes with their runs, a web preview frame and the highlighter of code in nineteen languages and in those you describe; they show what you report and run nothing themselves |
| `kiro-ui-data` | `com.davils:kiro-ui-data` | Data views: the data list of one record, trees of files and of nodes, the kanban board, the gantt chart and reference tables of shortcuts and of types |
| `kiro-ui-media` | `com.davils:kiro-ui-media` | Media views: phone and browser frames, a frame for media and panels, an image cropper, an image zoom, a QR code, a signature pad, and a video player with its pictures and captions |
| `kiro-ui-effects` | `com.davils:kiro-ui-effects` | Animated effects made of motion and geometry alone: marquees, a ticker with rolling digits, cursors, a beam between two elements, a path drawn stroke by stroke, testimonials, a circle that opens onto a change and a tilting card, pin and marquee |
| `kiro-ui-map` | `com.davils:kiro-ui-map` | An interactive map that pans and zooms by pointer, touch and keyboard, with markers, popups, routes and controls; tiles come from a source the application supplies, a flat grid by default |
| `kiro-ui-markdown` | `com.davils:kiro-ui-markdown` | Markdown: CommonMark and the additions of GitHub with footnotes, callouts and highlighted code, for texts that stay, long texts and texts that arrive in pieces, an editor with a live preview, and a seam for syntax and views of your own; it runs no HTML and loads nothing itself |
| `kiro-ui-math` | `com.davils:kiro-ui-math` | Formulas in the notation of LaTeX, typeset in STIX Two Math without a web view, spoken in words by a screen reader, on their own and in Markdown |
| `kiro-ui-diagram` | `com.davils:kiro-ui-diagram` | Flowcharts, states, sequences and pies in the notation of Mermaid, drawn by Compose without a web view in the colors of the theme, spoken in words by a screen reader, on their own and in Markdown |
| `kiro-ui-web` | `com.davils:kiro-ui-web` | Web pages with CSS and JavaScript in a composable, shown by the web engine of the system, with their dialogs and failures in the look of the application |
| `kiro-ui-terminal` | `com.davils:kiro-ui-terminal` | The view of a terminal: an immutable screen of cells with colors, lines, wide characters, symbols, cursors and marks, drawn crisp, with input methods and a screen reader; the program behind it is up to the application |
| `kiro-ui-motion` | `com.davils:kiro-ui-motion` | Generative, animated art in layered scenes: twenty-two themeable arts, shader layers, presets, playback, power and quality policies, export and the typewriter |
| `kiro-ui-transfer` | `com.davils:kiro-ui-transfer` | The clipboard, drag and drop, and the file dialog, for texts, links, images, files and objects of the application, within a window, between windows and with other programs |
| `kiro-ui-window` | `com.davils:kiro-ui-window` | The desktop shell (JVM only): windows with a themed title bar that still behave natively, the tray, the native application menu and splash screens |
| `kiro-platform-audio` | `com.davils:kiro-platform-audio` | Sound without a user interface: WAV, AIFF, MP3, FLAC and Ogg Vorbis in Kotlin, AAC, ALAC and, except on Windows, Opus through the operating system, conversion to WAV, a gapless player with an equalizer, analysis, tags and media keys |
| `kiro-platform-video` | `com.davils:kiro-platform-video` | Video without a user interface: the codecs of the operating system behind one decoder, a player that keeps the pictures with the sound, still pictures, and captions in WebVTT and SubRip |
| `kiro-platform-web` | `com.davils:kiro-platform-web` | Web pages without a user interface: the web engine of the system under a policy that refuses by default, files of the application, and messages in both directions |
| `kiro-platform-terminal` | `com.davils:kiro-platform-terminal` | A terminal without a user interface: the sequences of xterm, the VT520 and newer terminals, the screen with its history, search and selection, keys, mouse and pasted text, and on the JVM programs in a terminal of the system and the shells of the computer |
| `kiro-application-core` | `com.davils:kiro-application-core` | The entry point `kiro { }` of an application, with its coordinated shutdown and its failure handler, and the `Kontext` addon on Kaddon, without a user interface |
| `kiro-application-addon-config` | `com.davils:kiro-application-addon-config` | The `Config` addon: the configurations of an application through [konfig](https://github.com/davils-com/konfig), with profiles, a policy and live changes, and its crash reports |
| `kiro-application-addon-translation` | `com.davils:kiro-application-addon-translation` | The `Translation` addon: the language of an application, chosen from the system, by the user or by a policy, and changed while it runs |
| `kiro-application-gradle` | `com.davils:kiro-application-gradle` | The Gradle plugin `com.davils.kiro.application`, which turns translations in YAML into typed Kotlin |
| `kiro-translation-core` | `com.davils:kiro-translation-core` | Language tags, messages and the formats of numbers, currencies, units, dates and lists of CLDR, without a user interface |
| `kiro-translation-data`, `kiro-translation-compiler` | `com.davils:kiro-translation-data`, `com.davils:kiro-translation-compiler` | The data of IANA and CLDR and the compiler the Gradle plugin starts; an application never depends on them |
| `kiro-application-addon-desktop` | `com.davils:kiro-application-addon-desktop` | The `Desktop` addon (JVM only): the splash screen that shows the start of an application, the tray with its menu, and the notifications of the operating system |
| `kiro-application-addon-filesystem` | `com.davils:kiro-application-addon-filesystem` | The `FileSystem` addon: the files of an application through [Katalog](https://github.com/davils-com/katalog) |
| `kiro-application-addon-logging` | `com.davils:kiro-application-addon-logging` | The `Logging` addon: runs [kheck](https://github.com/davils-com/kheck) behind every logger of the application |
| `kiro-application-addon-slf4j` | `com.davils:kiro-application-addon-slf4j` | The `Slf4j` addon (JVM only): what libraries log through SLF4J goes into the logging of the application |
| `kiro-application-addon-process` | `com.davils:kiro-application-addon-process` | The `Process` addon: ties the application to the process of the JVM or to the window of the browser |
| `kiro-application-addon-secret` | `com.davils:kiro-application-addon-secret` | The `Secrets` addon: passwords, tokens and keys encrypted with [Krypt](https://github.com/davils-com/krypt), with the root key in the keychain of macOS, Windows or Linux |
| `kiro-application-addon-shortcut` | `com.davils:kiro-application-addon-shortcut` | The `Shortcuts` addon: keyboard shortcuts for the whole application and for parts of a window, key sequences, bindings that the user and an administrator change, the conflicts between them, and an overview |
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

A `ColorScheme` is a theme from a few colors: it names any of twelve base colors, and every other role follows from them
with enough contrast. Single roles and the sixteen colors of a terminal can be named as well, and `weaknesses()` lists
the pairs that are hard to read. A scheme that names nothing is the light or the dark theme of Kiro.

```kotlin
val meadow = ColorScheme(name = "Night meadow", isDark = true, base = mapOf(BaseColor.Accent to Color(0xFF8FD6A8)))
val theme = meadow.theme()
```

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

### Native code

On the desktop Kiro calls the operating system through `java.lang.foreign` of the JDK, and through a small library of
its own where a call needs the headers of the system. That library is `kiro-platform-foreign-<platform>`, which comes
along at runtime with the modules that use it:

| System | Platforms | What it does |
|---|---|---|
| macOS 13 and later | `macos-aarch64`, `macos-x86_64` | Turns an exception of Objective-C, which would end the process, into a failure |
| Windows 10 and later | `windows-x86_64`, `windows-aarch64` | Toasts, media controls, sound, the codecs and WebView2 |
| Linux | `linux-x86_64`, `linux-aarch64` | The process of its own that shows web pages with WebKitGTK |

- **Start the application with `--enable-native-access=ALL-UNNAMED`.** Without it Kiro calls and loads nothing native,
  and what needs it is absent.
- **Keep Kiro on the class path.** On the module path the library is not found.
- **On macOS and Windows the library is unpacked** into the temporary directory of the user when it is first needed. On
  Windows the copy stays there when the application ends, because Windows does not delete a library that is loaded.
  Where an application may not load it from there, or shall leave nothing behind, leave the artifact of the platform
  out, put the library beside the application and start with `-Dkreate.jni.useLibraryPath=true` and
  `-Djava.library.path=<directory>`.
- **ProGuard has to keep what native code calls by its name.** The release tasks of Compose run ProGuard and do not read
  the rules inside an artifact, so add those of `META-INF/proguard/kiro-platform-foreign.pro` to the
  `configurationFiles` of `buildTypes.release.proguard`:

  ```proguard
  -keepclasseswithmembernames class com.davils.kiro.platform.foreign.** {
      native <methods>;
  }
  -keepclassmembers class com.davils.kiro.platform.foreign.ForeignCallback {
      java.lang.Object call(java.lang.Object[]);
  }
  -keepclassmembers class com.davils.kiro.platform.foreign.windows.MediaBytes {
      int read(long, java.nio.ByteBuffer);
  }
  -keepclassmembers class com.davils.kiro.platform.foreign.windows.ToastCalls {
      void activated(java.lang.String, java.lang.String);
      void dismissed(java.lang.String, int);
      void failed(java.lang.String, int);
  }
  -keepclassmembers class com.davils.kiro.platform.foreign.windows.TransportCalls {
      void placed(long);
      void pressed(int);
  }
  ```

## Accessibility

Kiro follows WCAG 2.2 at the level AA by itself: names and roles for screen readers, texts that grow to three times
their size, a theme of high contrast, reduced motion and a visible focus. [ACCESSIBILITY.md](ACCESSIBILITY.md) says what
that covers on each platform and what it does not.

- **The wishes of the person come from the system**, also when they change: contrast, motion and the size of texts.
  An application overrides them with `Appearance`, a person through the `AppearanceState` the application keeps.
- **A field says everything that belongs to it**, its label, its description, that it is required and what is wrong:

  ```kotlin
  Field(isInvalid = problem != null, isRequired = true) {
      FieldLabel(text = "E-mail")
      Input(value = email, onValueChange = { typed -> email = typed })
      FieldError(messages = listOfNotNull(problem))
  }
  LabelledControl(label = "Send me news") { Checkbox(checked = news, onCheckedChange = { wanted -> news = wanted }) }
  ```

- **What appears by itself is said** with `Modifier.announced(text)`, or with `LocalAnnouncer` for what is not a text on
  the screen.
- **A test finds what is missing** on your own screens: names, roles, labels, small targets and cut texts.

  ```kotlin
  accessibilityFindingsOf(onAllNodes(isRoot()).fetchSemanticsNodes()) shouldBe emptyList()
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

## Clipboard and drag and drop

`kiro-ui-transfer` carries one `TransferContent` in as many forms as it has, so that every program picks the one it
understands:

```kotlin
val InvoiceKey: TransferKey<Invoice> = transferKey("studio.invoice")

val content = transferContent {
    value(InvoiceKey, invoice)
    text(invoice.number)
    file(transferFile(invoice.path))
}

LocalTransferClipboard.current.write(content)

Modifier.dragSource(content = { content }, actions = setOf(TransferAction.Move, TransferAction.Copy))

Modifier.dropTarget(accepts = accepting(InvoiceKey), state = rememberDropTargetState()) { drop ->
    inbox.add(drop.content[InvoiceKey])
}
```

- **Every call answers.** The clipboard returns an `Outcome`: it is busy, the browser denied it, or the content is
  too large. Nothing is swallowed.
- **Objects stay in the application.** A `TransferKey` hands an object from one window to the next as it is; no other
  program sees it or can forge one.
- **Secrets leave again.** `clipboard.hold(content, 30.seconds)` asks the history of the clipboard to leave a password
  out and takes it off after its time. A browser empties the clipboard only while its page has the focus, and some only
  right after a click: `hold` then answers `ClipboardFailure.Kept`, and the password leaves when the person comes back
  to the page.
- **What comes from outside is untrusted.** It is held to `Limits`, never deserialized, and HTML stays text. An image
  that is too large is refused by the size its file names, before its pixels take memory.
- **`DropZone`** of `kiro-ui-components` is the area for it, which also takes the clipboard, the keyboard and a screen
  reader.

In a browser, files can be dropped into the page but neither copied nor dragged out of it, and objects of the
application are not kept on the clipboard.

## Sound

`kiro-platform-audio` reads, converts and plays sound on the desktop and in the browser. `kiro-ui-audio` shows it:

```kotlin
val state = rememberAudioPlayerState(queue = tracks)
val playback = rememberAudioPlayback(state) { track -> disk.file(paths.getValue(track.id)).mediaSource() }

AudioPlayerCard(state = state, onAction = playback::onAction)
AudioSessionEffect(playback = playback, app = SessionApp(id = "console", name = "Console"))
```

`AudioSessionEffect` shows the track at the media controls of the operating system and lets the media keys steer it.

A browser holds sound back until somebody touches the page or presses a key. The player waits at its place then, and
`PlayerState.isHeld` says so.

Without a user interface, a file becomes a WAV file like this:

```kotlin
val converter = AudioConverter()
val conversion = AudioConversion(depth = SampleDepth.Bits24)
val done = converter.convert(source = song, target = target, conversion = conversion) { progress ->
    println(progress)
}
```

| | Reads in Kotlin | Reads through the system | Plays through | Media keys |
|---|---|---|---|---|
| macOS | WAV, AIFF, MP3, FLAC, Ogg Vorbis | AAC, ALAC, Opus | Core Audio | Now Playing |
| Windows | the same | AAC, ALAC | WASAPI | System Media Transport Controls |
| Linux | the same | AAC, ALAC, Opus with GStreamer and its plugins | PulseAudio, also under PipeWire | MPRIS |
| Browser | the same | what the browser reads | Web Audio | Media Session, when the browser shows it |

On the desktop the codecs, the devices and the media keys of macOS and Windows need
`--enable-native-access=ALL-UNNAMED`. Without it Kiro plays through Java Sound and reads what it reads in Kotlin.
`AudioDecoders(isAskingSystem = false)` keeps foreign files away from the codecs of the operating system.

A browser unpacks a sound as a whole. So it only gets files of at most 32 mebibytes that take at most one gibibyte
unpacked; a larger one ends in `TooLarge`. When the file does not tell how long it lasts, as with AC-3, Kiro counts with
the most it can hold, so that only short ones are opened.

## Video

`kiro-platform-video` decodes and plays, `kiro-ui-media` shows it:

```kotlin
val film = remember(path) { disk.file(path).mediaSource() }
val playback = rememberVideoPlayback(source = film)

VideoPlayer(
    state = playback.state,
    onAction = playback::onAction,
    captions = { VideoCaptions(captions = captions, state = playback.state) },
) {
    VideoSurface(player = playback.player, modifier = Modifier.fillMaxSize(), label = "The harbor")
}
```

The sound sets the time and the pictures follow it; a picture that comes too late is left out. A sound that begins later
than the pictures is heard at its own time. `VideoSurface` draws in Compose, so other content can lie over it.
`captionsOf` reads WebVTT and SubRip, and `VideoDecoders().still(…)` takes a picture out of a film for a preview, which
`toImageBitmap()` turns into a picture of Compose.

| | Decodes with | Plays |
|---|---|---|
| macOS | AVFoundation | MP4 and QuickTime with H.264 and H.265 |
| Windows | Media Foundation | MP4 with H.264, and the codecs the user installed from the store of Windows |
| Linux | GStreamer | What its plugins read, such as MP4, WebM and Matroska |
| Browser | its own player | What the browser reads; the whole film is held as a `Blob` of at most one gibibyte |

- The decoder makes the pictures as small as they are shown, and never larger than 1920 by 1920 pixels.
- One caption shows at most 2000 letters.
- Linux needs `gstreamer1.0-plugins-base` and `-good`, and for H.264 and H.265 `gstreamer1.0-libav`. Without them a film
  ends in `VideoFailureReason.NoCodecs`.
- Pictures with a high dynamic range are shown without a tone mapping of their own.
- The desktop needs `--enable-native-access=ALL-UNNAMED`.
- `VideoDecoders(isAskingSystem = false)` keeps foreign films away from the codecs of the operating system; an
  application then reads with a `VideoDecoderFactory` of its own.

## Web pages

`kiro-ui-web` shows pages of the web and of the application with the web engine of the system:

```kotlin
val options = remember {
    WebOptions(
        policy = webPolicy { pages { allow("https://docs.example.com") } },
        resources = WebResources { path -> files[path]?.let { bytes -> WebResource.of(path = path, bytes = bytes) } },
        bridge = webBridge {
            on("save") { message ->
                store.save(message.text)
                "saved"
            }
        },
    )
}
val state = rememberWebViewState(content = WebContent.Resource("index.html"), options = options)

WebView(state = state, modifier = Modifier.fillMaxSize())
```

A page asks with `await kiro.ask('save', text)`, hears with `kiro.on(name, listener)`, and the application speaks with
`state.tell(name, text)`. Without a policy a page may only be a text or a file of the application.

| | Engine | Files, bridge, history, search and print | Menus and dialogs over the page |
|---|---|---|---|
| macOS | WebKit | yes | after `WebEnvironment.prepare()` at the start of `main` |
| Windows | WebView2 | yes | the page steps back meanwhile |
| Linux | WebKitGTK in a process of its own | yes, except that a page cannot open the print dialog by itself | yes |
| Browser | an `iframe` with `sandbox` | a file or text alone with the bridge; no history, search or print | the page steps back meanwhile |

- `state.capabilities` says what works where the application runs. Without an engine the page shows a
  `WebFailureReason.EngineMissing`.
- The desktop needs `--enable-native-access=ALL-UNNAMED`.
- **macOS** keeps a `WebProfile.Stored` from version 14 on. Before that such a page ends in
  `WebFailureReason.Unsupported`.
- **macOS** reaches a server with a full name over `http` only when the `Info.plist` of the application names it, beside
  `allowInsecure`. Name the server and nothing more:

  ```xml
  <key>NSAppTransportSecurity</key>
  <dict>
      <key>NSExceptionDomains</key>
      <dict>
          <key>plc.example.com</key>
          <dict>
              <key>NSExceptionAllowsInsecureHTTPLoads</key>
              <true/>
          </dict>
      </dict>
  </dict>
  ```

- **Windows** needs the WebView2 Runtime 125 or newer, which Windows 11 and an up to date Windows 10 bring along.
- **Linux** needs `webkit2gtk-4.1` 2.42 or newer, GLib 2.70 or newer, `bubblewrap`, in which WebKit locks up its pages,
  and X11 or XWayland. A page there has no menu of its own, no drag and drop and no dialog for files or colors.
- While a page has the keyboard, its keys are its own. In a window a shortcut with `isPreemptive` still runs before it,
  F6 included. In a browser the application hears no key until the frame of the page gives the keyboard up, so no
  shortcut runs, one for a stop neither: keep a button for it beside the page.
- While a dialog, a sheet or a menu of Kiro is open in its window, the page gives the keyboard up and gets it back
  afterwards. On Windows and in a browser, where it would lie over them, it steps back meanwhile. Set `isCovered` for
  what is not one of them, such as a toast over the page or a layer of your own.
- A page never opens a window, a file or a download by itself. `state.events` reports what it asked for.
- Cookies and data go with the page unless the policy names a `WebProfile.Stored`. On Linux one page at a time can use
  a name, on Windows those with the same policy. In a browser they belong to the browser.

## Terminals

`kiro-ui-terminal` shows the screen of a terminal. It starts no program and understands no control sequence: the
application turns what a program says into lines, and what the view hears into what the program understands.
`kiro-platform-terminal` is the other half and knows no user interface: a `Terminal` reads the output of a program and
keeps the screen, `InputWriter` writes keys, the mouse and pasted text, and on the JVM `processStarter` runs a program
in a terminal of the operating system and `ShellSearch` finds the shells of the computer without starting one.

```kotlin
val terminal = Terminal(size = TerminalSize(columns = 120, rows = 40))
val facts = hostFacts()
val command = ProcessCommand(program = "/bin/zsh", folder = facts.home, environment = facts.environment)
val start = processStarter(facts.system).start(command, terminal.size) { bytes, count -> terminal.feed(bytes, to = count) }
```

It knows the pictures of Kitty, Sixel and iTerm2, texts of another size and several cursors. A frame names the pictures,
texts and cursors on the screen, and the application decodes the files among them. A picture comes only with what the
program writes: a name of a file, shared memory, an animation and a place relative to another picture are refused.

A `Terminal` belongs to one thread at a time. What it answers a program holds fixed signs and numbers only, never a text
of a program, and what a program wants from the application, such as a text for the clipboard, comes as an event.

```kotlin
val state = remember { TerminalViewState() }

LaunchedEffect(session) { session.screens.collect { screen -> state.screen = screen } }

TerminalView(state = state, input = session, modifier = Modifier.fillMaxSize())
```

The `input` learns with `resize` how many cells fit. Every key belongs to the terminal, also Tab; Ctrl+Tab and
Ctrl+Shift+Tab leave it. `marks` of the state show a selection, matches of a search and links, and `announcement` is said
by a screen reader. `pictures` and `texts` of a `TerminalScreen` lie over its cells. The colors follow the theme through `TerminalColors`, and `terminalViewStyle()` is where a look of the
application starts from.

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
            menu { WindowMenubar { menu("File") { item("Open…", onClick = {}) } } }
            center { WindowTitle("Studio") }
            end { NotificationBell(count = 3, onClick = {}) }
        }) {
            Workspace()
        }
    }
}
```

The window keeps the native frame where the JetBrains Runtime offers it and draws its own frame elsewhere; its title
stays in the middle of the window. A `WindowMenubar` with `MenubarVariant.Plain` lies in the title bar without a border.
The `menu` slot gives it what the other slots leave, and with `MenubarCollapse.WhenNarrow` it becomes one button there
before it takes the room of the title. `Modifier.menubarKeys(state)` opens it with Alt and F10 and shows the letter of
each menu while Alt is held.
`SplitSplash`, `CenteredSplash` and `HeroSplash` show the start of an application in a `SplashWindow`. An application
described with `kiro { }` gets all of it from the addons `Navigation` and `Desktop` below, without a composition of its
own.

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
    application.exit()
}
```

- **The shutdown and the failure handler cannot be switched off or replaced.** `shutdown { }` and `failure { }` only
  tune them, and a fatal failure always runs the shutdown.
- **A shutdown shares its time.** An addon that hangs in its stop uses at most a quarter of the grace period; then the
  others stop, release and flush, the reports of failures are written and the logging closes last. A flushing task that
  itself comes `after` the logging holds it up for half of the time that is left. An application that
  sets `timeouts { stop = … }` in `kaddon` gives every addon that time instead.
- **A shutdown tells what went wrong.** An addon whose stop fails or runs out of time, or a report of a failure that was
  cut off, reaches the failure handler or the log and makes the report unclean, with the exit code of a failure.
- **A stop gives up a start that is still under way.** The addon that starts is cancelled, every addon that had started
  stops, and `start()` returns `StartFailure.ShuttingDown`. Only an addon that blocks its thread holds that up.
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
  application down, unless it has been already, and ends the process of the JVM with the exit code of the shutdown, that
  of a failure after a start that failed.
- **`Logging` runs kheck** behind the application, its shutdown, its failure handler, its event bus, its host and every
  addon, and closes last. Without it the application writes no log. Its instance is the logging of kheck, so
  `application.host.addons.find(Logging)?.levels?.set("com.acme", LogLevel.Debug)` changes a level while it runs.
- **`Slf4j` brings the libraries along**: `install(Slf4j)` next to `Logging` writes what they log through SLF4J into the
  same logging, also what they logged before the start. SLF4J takes one provider per process, so leave the module out
  of an application that brings another one, such as Logback.
- **`Process` and `Logging` take effect before `kiro { }` returns**, whatever the order of the addons is, and can be
  unloaded, loaded and reloaded while the host runs like every other addon.
- **Every problem is reported at once**, also when a block replaces what the application sets itself, such as the
  shutdown of the host, and a refused description leaves nothing behind. Only what `kheck { }` and `jvm { }` describe is
  checked after everything else was found valid.
- `run()` starts the application and waits for the end of its shutdown, with its windows when an addon such as
  `Navigation` brings a user interface; `start()` and `stop()` do the two steps apart, for an application that composes
  itself. At most one application of a process installs `Process`.

- `Kontext` opens a container of [Kontext](https://github.com/davils-com/kontext) with the tracer, the meters, the
  event bus, the time source and the logger of the host. Its `profile` picks the live or the mock variants of a module.
- `bind(Billing)` makes Kontext start after `Billing` and declares its instance as a single of its type; a block such
  as `bind(Billing) { ledger -> declare(Invoices(ledger)) }` declares what the container should offer instead.
  `bind<Ledger>(AddonId("com.acme.billing"))` binds an addon whose value is not shared, such as one loaded from an
  archive, and fails the start when its instance is of another class.
- The bound instances are declared before the modules load. A definition with `eager = true` may therefore use them, and
  the eager ones are created side by side while Kontext starts.
- The container closes once when Kontext stops: when the host stops or when Kontext is unloaded or reloaded. While it
  binds an addon, unloading that addon is refused, or with `UnloadPolicy.Cascade` unloads Kontext first. A start that
  fails closes the container again. Its health is up while the container runs.
- Everything else, from the containment of the addons to their timeouts, events and health, comes from Kaddon.

## Layers

`kiro-application-core` has the types an application builds its layers from, so that the compiler keeps them apart.
`core.data` holds where the data comes from, `core.domain` what the application is about:

```kotlin
data class ServerRecord(val id: Long, val label: String) : DataTransferObject

interface ServerSource : DataSource {
    val records: StateFlow<List<ServerRecord>>
}

data class Server(val id: Long, val name: String) : DomainModel

class ServerMapper : ToDomainMapper<ServerRecord, Server> {
    override fun toDomain(dto: ServerRecord): Server = Server(id = dto.id, name = dto.label)
}

class ServerRepository(source: ServerSource, private val mapper: ServerMapper) : Repository<ServerSource>(source) {
    val all: LiveValue<List<Server>> = source.records.asLiveValue().map(mapper::toDomainList)
}

class WatchServers(private val servers: ServerRepository) : WatchUseCase<Unit, List<Server>> {
    override fun invoke(input: Unit): LiveValue<List<Server>> = servers.all
}
```

- **A source has two sides.** A `Service` talks to the real thing and a `Mock` keeps everything in memory for tests.
  The repository knows only the interface.
- **A page knows use cases and models only.** A `UseCase` does one thing, a `WatchUseCase` shows one, and both are
  called like a function, `watchServers()`. The controller follows the `changes` of a `LiveValue` with `observe`.
- **A test keeps it that way.** `ArchitectureCheck` of `kiro-application-testing` reads the compiled classes and names
  every class that is of the wrong type for its package or knows a layer it must not know:

```kotlin
class ArchitectureTest : FunSpec({
    test("the layers are kept") {
        val check = ArchitectureCheck(root = "com.acme.console", anchor = Server::class)
        check.violations() shouldBe emptyList()
    }
})
```

With `writers` it also names every class that writes a file by itself, except for those listed there, so that no setting
goes past Konfig.

## Navigation

`Navigation` in `kiro-application-addon-navigation` gives every window a stack of typed pages. Routes, destinations,
window kinds and menus are top-level values; each destination has an explicit path, so that every page has a deep
link, and carries its content:

```kotlin
object HomeRoute : Route

class ServerRoute(val id: Long) : Route

data class ServerState(val server: Server, val isFailed: Boolean = false) : ControllerState

class ServerController(
    private val id: Long,
    private val watchServer: WatchServer,
    private val restartServer: RestartServer,
) : StatefulController<ServerState>(initial = ServerState(watchServer(id).current())) {
    override suspend fun onStart() {
        observe(watchServer(id).changes) { state, server -> state.copy(server = server) }
    }

    fun restart() {
        launch {
            val isRestarted = restartServer(id)
            update { state -> state.copy(isFailed = !isRestarted) }
        }
    }
}

val Home = destination<HomeRoute, NoController>(id = "home", path = "") {
    decode { HomeRoute }
    title { _ -> "Overview" }
    content { _ -> Overview() }
}

val Server = destination<ServerRoute, ServerController>(id = "server", path = "servers/{id}") {
    val id = parameter(name = "id", type = ParameterTypes.Long)
    encode { route -> set(id, route.id) }
    decode { ServerRoute(id = get(id)) }
    title { route -> "Server ${route.id}" }
    controller { context -> ServerController(context.route.id, watchServer, restartServer) }
    content { controller -> ServerDetails(controller) }
}

val Primary = menuKey(id = "primary")

val Main = windowKind<NoController>(id = "main") {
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

A menu grows with the addons that add to it, and its groups with it:

```kotlin
menu(Primary) {
    group(label = "Tools", id = "tools", minimum = 2) { item(destination = Home, label = "Overview") }
}
```

- **Groups of one level with the same `id` are one group**, whoever adds them; the first one gives the label and the
  icon.
- **A group appears once enough belongs together.** Below its `minimum` its entries take its place, on every level.
- **An entry has a state.** `isEnabled` of an `action` disables it at its place, `toggle` and `choice` mark it, and each
  state is a `StateFlow` per window. A state that fails disables only its entry.
- **`command(action)` starts what handles the shortcut in the window right now** and is disabled while nothing does. With
  the `EditActions` the menu Edit works on the text field the user came from.
- **`entries` follows a list**, such as the documents that were opened last, and shows at most 64 of it unless told.
- **`section(id)` is a named place** that other addons add to, between two separators.
- **A menu becomes the menu bar of the application** with `desktop { menuBar(Primary) }` in `ui { }`: the one of the
  system on macOS, and one in the title bar elsewhere, in the windows `isShown` names. A kind of window that names its
  menus names that one too.
- **`MenuSidebar` with `MenuSidebarGroups.Collapsible` shows them as dropdowns** in dropdowns, open at first unless
  `isInitiallyOpen` says otherwise. `MenuBreadcrumb` shows where the active page stands, and each step opens the entries
  next to it.
- **A sidebar can be searched** with `SidebarSearchField` in its header and `SidebarSearchHits` in place of the menu, by
  what an application declares as a `SidebarSearchHit`: ten hits by default, found without regard to case and accents.
  `SidebarHeaderRow` puts a `SidebarTrigger` before the field, which stays there while the sidebar shows only its icons.
- **A sidebar can be resized** with `isResizable`. The user drags its inner edge or moves it with the arrow keys, a double
  click returns to the width of the style, and far below the least width the sidebar collapses. `SidebarState.width` is
  what an application keeps to give the sidebar the same width at the next start.

Behind every page stands a `Controller`, and the compiler asks for it:

- **A controller has one life.** The page starts it once before it is shown: `onStart` begins its work, and what is
  there at once is on the first frame. When the page is gone, `onStop` runs to its end, within `Timeouts.close`. There
  is no `init` block and no scope; `launch` runs what the user does, until the controller stops.
- **It holds the state and offers the actions.** The `state` of a `StatefulController` is a `StateFlow` that only the
  controller changes, with `update`, `updateIf`, `reset` and `observe`; the page reads it with `collectAsState` and calls
  the functions of the controller. A page that has neither state nor actions says so with `NoController`.
- **A failure is reported and spreads nowhere.** What the start or launched work throws reaches the failure handler,
  and the rest of the controller goes on. One that throws while it is created fails the navigation or refuses the
  window, and nothing else changes.
- **A window has one as well.** `windowKind<MainController>` takes a `controller { context -> … }`, which is created
  and started before the first page. The controller of a page finds it with `context.window?.controllerOf(Main)`, a
  shell with `window.controllerOf(Main)`.
- **The splash screen takes one, too**, with `content(controller = { context -> … }) { controller -> … }`; its context
  has the `start` as a `StateFlow`.

A lock page is a `redirectWhen` whose condition is true while the application is locked:

```kotlin
redirectWhen(condition = locked, to = LockRoute) {
    allowAction("app.sign-out")
}
```

- **The window is held at once**, also while the lock page still opens: every other page is refused, and a menu shows
  and starts only what `allow` and `allowAction` name. A shell shows no title of the pages below, and one of your own
  asks `PageRouter.hold` for what it may show.
- **What was open comes back** with its state when the condition ends, the dialogs included.
- **An action of a menu belongs to the application**, not to its entry: it goes on when the entry disappears or the
  window closes, runs once at a time in a window, and does so on the dispatcher of the host. What `Shortcuts` handles
  itself with `handle` is code of the application and is not held; ask the same condition there.
- **When another person signs in**, the pages kept for a step forward and every navigation that waits end. The pages
  that are open stay as far as the roles allow; a `redirectWhen` with `isForced` and `Launch.Reset` begins anew.

`ui { }` shows the navigation: the theme, the shell of every window and its title, next to what exists on one platform
only, in `desktop { }` or `browser { }`. `run()` of the application then does the rest, on the desktop from the splash
screen to the end of the shutdown:

```kotlin
suspend fun main() {
    val console = kiro {
        identity {
            name = "console"
            version = SemanticVersion.parse("1.0.0")
        }
        kaddon {
            install(Process)
            install(Navigation) {
                console()
                ui {
                    theme { appearance -> brandOf(isDark = appearance.isDark(isSystemInDarkTheme())) }
                    shell(SidebarShell(menu = Primary))
                    title { _, text -> "$text · Console" }
                    desktop {
                        name = "Console"
                        settings { router.links.open("/settings") }
                    }
                }
            }
        }
    }
    console.run()
}
```

- **The theme follows the appearance**, light, dark or as the system, and every state it reads. `router.appearance`
  changes it, and reduced motion, the scale of the texts and that of the whole interface apply to every theme. Without
  `theme { }` it is that of Kiro, or the one the person chose.
- **A person brings themes of their own.** `router.themes` lists those of Kiro, of the application and its addons, which
  `extend(Themes, entry)` adds, of the user and of the administrator, and keeps those of the user. `lightTheme` and
  `darkTheme` of the appearance name one for each of the two. An application with a `theme { }` of its own starts from
  `appearanceTheme(appearance)` to follow the choice. A theme that is gone leaves that of Kiro in place until it is back,
  and a high contrast always wins.
- **Every window** is a `ChromeWindow`. With `windows()` of `Config`, or a `SnapshotStore` of its own, an application
  opens them again where they were, on a screen that is still there. Their places are saved when the application stops.
  A window without a place opens in the middle of the screen. Closing a tab of the
  browser stops nothing, so there the address brings the page back.
- **Where a window opens** is a setting of its `windowKind`:

  | Setting | Says | By default |
  |---|---|---|
  | `origin` | where it opens without a kept place: over the window it was opened from, or where `state` says | over that window, for every kind but the first |
  | `memory` | whether its place is kept, for the next opening and the next start | for the first kind only |
  | `rescue` | what happens when the kept place is out of reach, because a screen is gone or the resolution changed: the middle of the primary screen, the nearest screen, or as if nothing was kept | the middle |
  | `isFitted` | whether a window larger than its screen shrinks to it | yes |

  `isAlwaysOnTop` of its `WindowOptions` keeps a window above all others.
- **Quit** asks the leave guards of every window first and then shuts the application down. When macOS asks, the process
  ends right after the shutdown, so work that must always happen belongs into a task of the shutdown.
- **Without `ui { }`** the navigation draws nothing. An application that composes itself starts with `start()` and
  shows the `Router` with `Windows` and `ApplicationMenu`, or with `WebWindow`.

### Keyboard

`Shortcuts` starts actions from the keyboard. An action has a stable id, its default keys and, when it applies only in
a part of a window, a context; what it does is said where it happens:

```kotlin
val Editor = shortcutContext("editor", title = "Editor")

val Save = shortcutAction("editor.save", title = "Save", context = Editor) {
    binding(shortcut("S", KeyModifier.Primary))
}

val Search = shortcutAction("app.search", title = "Search") {
    binding(sequence(shortcut("K", KeyModifier.Primary), shortcut("S", KeyModifier.Primary)))
}

install(Shortcuts) {
    actions(Save)
    handle(Search) { openSearch() }
}
install(Config) { shortcuts() }

ShortcutScope(Editor) {
    ShortcutHandler(Save, isEnabled = canSave) { save() }
}
```

- **`Primary`** is Command on Apple platforms and Control elsewhere. `apple(…)` and `browser(…)` replace the defaults
  only where a platform has a habit of its own.
- **The element with the focus goes first**, then the innermost `ShortcutScope` and outwards, last the whole
  application. So a text field keeps its keys, a key that types never starts an action in one, and while a dialog is
  open the rest of the window rests. `isPreemptive` and `isAvailableInDialogs` are for actions such as an emergency
  stop; such an action also starts while a sequence has begun.
- **A web page keeps its keys** while it has the keyboard, apart from those of an action with `isPreemptive`. In its
  frame in a browser it keeps those too, so that no action starts until the focus leaves it: give an emergency stop a
  button beside the page as well.
- **Every binding can be changed** in `shortcuts.yaml`, while the application runs, and an administrator can enforce it:

  ```yaml
  bindings:
    editor.save: [Primary+Shift+S]
    app.search: ["Primary+K Primary+F", F3]
    navigation.back: []
  sequenceTimeoutMillis: 1500
  ```

  With `sequenceTimeoutMillis: 0` a sequence that has begun waits without a limit.

- **Conflicts are told, never guessed.** Two descriptions with the same keys refuse the start, for every platform at
  once. When a changed binding takes the keys of another action, a policy wins over a protected action, over a change,
  over a default; two of equal weight start neither. The keys of a policy and of a protected action also win over those
  of a context, and a protected action that would lose all its keys keeps its defaults. Each conflict is a warning in the log with both actions, the keys
  and where they come from, an event, a meter and an entry of `Keymap.findings`, and one without a winner degrades the
  health.
- **A settings page of your own** has everything in the `Keymap`: `actions`, `bindingsOf`, `findings`, `check` before a
  change, `rebind` and `reset`, and `rememberShortcutCapture` to record keys. Every shortcut rests while the element
  that records has the focus, and the recording ends when it loses it.
- **A title is a text or a `Message`**, which follows the language of the application.
- **`ShortcutOverview`** shows the shortcuts that work right now, `PendingShortcut` a sequence that has begun, and
  `shortcutTextOf` the keys of an action for a tooltip. `rememberShortcutRunner()` lists the actions that can be started
  right now and runs them without their keys, for a command palette.
- **The title bar belongs to the window.** Its buttons lie beside the content, and the shortcuts of the window work while
  one of them has the focus. Another element beside a `ShortcutHost` gets there with `Modifier.shortcutKeys(state)`, and
  in a `ShortcutHostContent` it also sees and starts the actions of the window.

The navigation brings its own actions, such as `navigation.back` and F6 between the regions of a window, and the
entries of its menus, which always show the keys that work now.

The focus of the keyboard is kept by `kiro-ui-core`: `Modifier.focusScope` returns it to the last element and catches it
when the focused element disappears or is disabled, `initialFocus` says where a page or a dialog begins, and
`focusRegion` makes a region. Dialogs, pages and windows of Kiro use them already.

### Files and configuration

`FileSystem` gives an application its files, and `Config` everything that is configurable, in one block where each
part is switched on by itself:

```kotlin
@Serializable
class Server(val host: String = "localhost", val port: Int = 8080)

val ServerConfig = configuration<Server>("server")

install(FileSystem)
install(Config) {
    profiles("production", "staging") { environment = "CONSOLE_PROFILE" }
    secrets { resolver(environmentSecrets()) }
    configuration(ServerConfig) { environmentPrefix = "SERVER" }
    logging()
    language()
    windows()
    crashReports { keep = 20 }
}

val server = application.host.addons.find(Config)?.find(ServerConfig)
server?.value?.collect { value -> connect(value.host, value.port) }
```

- **`FileSystem`** mounts the directories of the operating system, or the private files of the browser, as `config://`,
  `data://`, `cache://`, `state://` and `logs://`, for the user of the application only. It closes after everything
  else, so the last record of the shutdown still reaches its file.
- **A value comes from five layers**, each above the one before: the defaults, the defaults of the system, the text of
  the user, the environment and the policy of an administrator. The second and the last lie in the directory every user
  shares. Nothing changes a value of the policy, `isEnforced` tells so, and an application whose user could write the
  policy does not start. The files and directories of the policy belong to `root`, or to `Administrators` or `SYSTEM` on
  Windows; while the application runs they are checked again every 30 seconds, and a policy that no longer holds the
  rule keeps its last values and degrades the health.
- **Profiles** are declared in the code, and the environment only picks among them. A configuration of one text lies at
  the root, `language.yaml`; one with profiles has a directory, `server/server.yaml` and
  `server/server.production.yaml`.
- **An administrator uses the same names** below the directory of the machine, so the policy of `server` above, which has
  profiles, is `policy/server/server.yaml`, while the one of `language` is `policy/language.yaml`. Every
  configuration of an application that declares profiles has a directory unless it says `isProfiled = false`.

  | System | Defaults of the machine | Policy |
  |---|---|---|
  | Linux | `/etc/xdg/console/` | `/etc/xdg/console/policy/` |
  | macOS | `/Library/Application Support/console/config/` | `/Library/Application Support/console/config/policy/` |
  | Windows | `C:\ProgramData\console\config\` | `C:\ProgramData\console\config\policy\` |

  A text that lies at the place the configuration would have without its profiles, or with them, still applies and a
  policy there is still enforced, but the health is degraded and the log names the right place. Two different texts at
  both places refuse the start; the same text at both is how an administrator prepares an update that adds profiles.
- **Changes apply while the application runs.** A text that is not valid keeps the last good value, and the log and the
  health say so. When the application starts it refuses to run with one, unless the configuration declares
  `onInvalid = OnInvalidText.Defaults`, as the language does. A changed policy applies even while the text of the user
  is not valid: the last valid values of the user stay in force below it.
- **A text of a newer version** of the application is read as far as this one knows it and never written to, or refuses
  the start, as `onNewer` says. `formerly("studio")` takes over the text of a configuration that had another id before.
- **Many texts of one definition**, such as the themes or the hosts of a user, are `items(definition, directory)`: each
  has a file of its own in that folder, `configs.items(definition)` follows the folder, and the folder of the
  administrator counts before that of the user. `textOf` and `valueOf` of a definition write and read a text somebody
  passes on, with its migrations.
- **`faults` of `Configs`** lists the configurations that run without all of their texts, because one is not valid or
  comes from a newer version, so that the application can tell its user.
- **No text a release wrote is lost to the next one.** `ConfigurationContract` of `kiro-application-testing` keeps the
  schema of every version in the repository, with samples of real texts, and fails when a model changes without a new
  version, a migration in both directions and a sample. `definitionsBelow` finds every definition of a module:

  ```kotlin
  test("every text of an earlier version is still read") {
      ConfigurationContract(definitionsBelow(root = "com.acme.console", anchor = Server::class)).verify()
  }
  ```

- **What an application logs unless somebody says otherwise** goes into `logging(defaults = …)`: a text changes those
  settings one by one, while a sink the code declares cannot be changed by any text. With
  `onInvalid = OnInvalidText.Defaults` a broken `logging.yaml` leaves them in force.
- **A browser may delete the files of an origin** when space runs short. The application asks it to keep them as it
  starts; a refusal is a warning in the log and degrades the health.
- **Another addon** contributes a configuration with `extend(Configurations, configurationOf(BillingConfig))` and reads
  it with `await`.

| Block | Text | Needs |
|---|---|---|
| `logging()` | `logging.yaml`, or `logging/logging.yaml` with profiles: levels, loggers, console, files, rotation, masking, sampling | `Logging` |
| `language()` | `language.yaml`: `language`, `region` | `Translation` |
| `windows()` | `state://windows.snapshot`, written by the application | `Navigation` |
| `crashReports { }` | `state://crashes/`, without the messages of failures | - |

The appearance and the themes of a person have no block: Kiro draws them, the application keeps them. An addon of the
application extends `Appearances` with its `AppearanceState` and `ThemeStores` with its `ThemeStore`, and a `Workspace`
takes a `WorkspaceStore`. Without one, the choice holds until the application ends.

### Secrets

`Secrets` keeps the passwords, tokens and keys of an application. They never stand in a configuration: the text refers
to them, and the vault opens before the configuration is read.

```kotlin
install(FileSystem)
install(Secrets) {
    lockAfter = 15.minutes
    audit {
        isRequired = true
        sink(remoteAudit)
    }
}
install(Config) {
    secretVault()
    configuration(ServerConfig)
}
```

```yaml
# server.yaml
password: ${secret:database/password}
```

```kotlin
val vault = application.host.addons.find(Secrets) ?: return
SecretText.adopt(typed).use { password -> vault.write(SecretName("database/password"), password) }
vault.read(SecretName("database/password")) { password -> connect(password) }
```

- **One encrypted file**, `data://secrets/vault.krypt`, holds every secret, its name and its times. On Windows it lies
  in `state://` when its key is in the Credential Manager, which stays on this computer as well. Krypt encrypts it with
  AES-256-GCM and binds every part to its place, so a file that was changed, mixed or cut off is refused.
- **The root key lies in the keychain**, and so does the last revision of the file, so an old file is refused as well.
  Each vault has entries of its own, so two installations of an application do not disturb each other. Give them a
  `service` of their own where one falls back to a passphrase: such a vault is refused while the keychain knows another
  one under the same name.

| System | Where the root key lies | Needs |
|---|---|---|
| macOS | The keychain, the protected one for an application with the entitlement | `--enable-native-access=ALL-UNNAMED` |
| Windows | The Credential Manager, for this computer only | `--enable-native-access=ALL-UNNAMED` |
| Linux desktop | The Secret Service of GNOME, KDE or KeePassXC, over an encrypted session | - |
| No keychain | A passphrase, through `Desktop` or the console | `timeouts { start = 5.minutes }` in `kaddon` |
| Browser | A key of WebCrypto that cannot be read, in IndexedDB | A secure context |
| Server | A key service of the application, with `keyService(hsm, ledger)` | A ledger, or an old file goes unnoticed |

- **A weaker protection is never silent.** A passphrase and the browser degrade the health and are logged as a warning;
  `minimumProtection = Protection.Keychain` forbids both. A vault never changes to a weaker protection by itself.
- **A keychain that waits for the user** does not hold up the start: after `openWithin`, 20 seconds by default, the
  application starts with a vault that is `Unusable(Locked)`, and it opens once the user has answered. Until then every
  access answers `Locked` at once, and `unlock()` waits for the vault.
- **A configuration never asks for the passphrase while the application runs.** When the vault is locked, its change
  waits, which the log tells, and applies as soon as the vault is open again.
- **The lock** overwrites the keys after `lockAfter` without an access, on `lock()` and when the application stops.
- **The audit trail** in `logs://secrets/audit.log` tells every access, never a value. Its lines are chained and sealed;
  `maintenance.verifyAudit()` finds a change in the file and its archives. With `isRequired`, an access that cannot be
  recorded is refused.
- **There is no way back without the root key.** When the keychain is lost, such as after an administrator reset the
  password of a user, the secrets are lost too, and `maintenance.reset()` begins a new vault. Keep the originals where
  they can be entered again. `KeyUnknown` tells instead that the file came from another computer, where it still opens.
  When the keychain is gone altogether, `reset()` refuses, and `maintenance.resetWithoutKeychain()` begins a vault
  behind a passphrase.

[SECURITY.md](SECURITY.md#the-vault) tells what the vault protects against and what it does not.

### Jobs

`Jobs` runs the recurring, delayed and one-time jobs of an application with [kron](https://github.com/davils-com/kron):
cron expressions, intervals, overlap and misfire policies, timeouts and jitter, with meters, spans and health.

```kotlin
val nightly = (CronExpression.parse("0 3 * * *") as CronParsing.Parsed).expression

val NightlyExport = jobDefinition(id = JobId("billing.export"), trigger = cron(nightly)) {
    options {
        overlap = Overlap.Skip
        misfire = Misfire.RunOnce
        timeout = 20.minutes
    }
    action { addons.find(Billing)?.export(scheduledAt) }
}

install(FileSystem)
install(Jobs) {
    zone = TimeZoneContext.System.get("Europe/Berlin")
    job(NightlyExport)
    job(JobId("cache.refresh"), every(5.minutes)) {
        isPersistent = false
        action { cache.refresh() }
    }
}
install(Config) { jobs() }
```

```yaml
# jobs.yaml, or the policy of an administrator; jobs/jobs.yaml when the application declares profiles
jobs:
  billing.export:
    enabled: false
    cron: "30 4 * * *"
    timeout: 30m
```

- **Every run is bounded.** A job without a timeout gets `defaultTimeout`, 15 minutes, and an infinite one is refused.
  A failure or a timeout ends the run, reaches the failure handler of the application and never stops another job.
  A timeout cancels the coroutine of the run. An action that blocks its thread does not notice, so wrap it, such as in
  `runInterruptible`; a run that goes on after its timeout is logged with its job and degrades the health.
- **Runs of a job never overlap** under `Overlap.Skip` and `Overlap.Queue`, also not across a change of its settings, a
  `cancel` followed by a `schedule` or a reload of the addon that brought it: the new schedule waits for the old run.
- **Persistent jobs**, the default, keep their record in `state://jobs` and continue their schedule after a restart.
  They run only in the instance that holds the lock of that directory; a second instance shows them in standby and takes
  over when the first ends or loses the lock.
- **A run that was cut off runs once more.** A persistent job whose last run never ended, because the process ended, the
  lock was lost or the shutdown did not wait any longer, runs again right after the next start, whatever its trigger is.
  `Misfire.Skip` leaves it out, and a run that is cut off a second time is not tried again. So an action either can be
  repeated or its job says `Misfire.Skip`.
- **A shutdown drains the jobs first**, before the first addon stops: no run starts any more, and runs get up to
  `drainTimeout`, never more than half of the time that is left. What still runs then is cancelled and logged.
- **Administrators steer the jobs** through `jobs()` with every layer of `Config`. A disabled job never fires, not even
  through `runNow`, and a run that waits for its turn is left out; a new cron expression or timeout schedules the job
  anew. A one-time job that is done stays done when only its timeout changes.
- **Addons contribute jobs** through the extension point `JobDefinitions`; they are cancelled with their addon, a run
  that runs included.
- The instance of the addon is the `JobBoard`: `jobs`, `exclusivity`, `schedule` and a `JobHandle` per job that
  pauses, resumes, runs now and cancels it, and answers a refusal as a value.

### Single instance

`Instance` keeps an application to one instance per user, host and installation: a later start hands its arguments,
files and links to the running instance over a local connection that only the same user reaches, and ends before any
job or window starts.

```kotlin
install(FileSystem)
install(Instance) {
    mode = InstanceMode.Single
    schemes("myapp")
    arguments {
        flag("--minimized")
        option("--profile")
    }
    handoff = Handoff.Show
    handoffTimeout = 10.seconds
}
install(Config) { instance() }
```

```yaml
# instance.yaml, or the policy of an administrator; instance/instance.yaml when the application declares profiles
mode: single
forwarding: enabled
schemes: [myapp]
limits:
  forwardsPerSecond: 2
  links: 4
```

- **The running instance** holds the lock `state://instance/instance.lock`. It hands the declared arguments, the
  absolute files and the links of allowed schemes of its own start to the activations of the application, as `Autostart`
  when it was started with `--kiro-autostart`, and opens a Unix domain socket or a named pipe of Windows with konnect.
  A handoff that arrives before the application runs waits until it does.
- **Install it right after `FileSystem`.** Kaddon starts addons in waves of their `requires` and, within a wave, in the
  order they are installed; a later start still starts what comes before `Instance`. An addon that asks the person
  something or reaches outside in its start, such as `Secrets` with its passphrase, belongs after `Instance`. `Config`
  starts after it by itself once `instance()` is connected, so a later start neither opens nor moves a configuration of
  the application: `Instance` reads its own settings on its own.
- **A later start** hands over and ends with `HostOutcome.Concluded`; `Navigation` opens its links and files and, with
  `Handoff.Show`, brings a window to the front. When the running instance does not answer within `handoffTimeout`,
  refuses what came or speaks another protocol, the start fails closed with a `HandoffException`. A handoff counts once
  the running instance took it; its handlers may need longer. A login start with `--kiro-autostart` arrives as
  `Autostart` there too and brings no window to the front.
- **During a shutdown** the running instance takes no handoff anymore, but keeps its lock until every other addon stopped
  and the files are written. A start that comes meanwhile waits for that, up to 25 seconds if need be, and becomes the
  instance; no link gets lost in between.
- **One instance per computer.** On Linux the lock carries a hash of `/etc/machine-id`, so computers that share a home
  over the network run one instance each. On macOS and Windows the state lies on the computer itself. Two sessions of
  one user on one Linux computer count as one instance; one without the `XDG_RUNTIME_DIR` of the other, such as a start
  by cron, cannot reach it and fails closed.
- **Everything that comes over the connection is checked** against `Limits`: 64 KiB a message, 256 arguments, 64 files,
  16 links, a read deadline of five seconds, four connections and ten handoffs a second. An undeclared argument, a link of
  another scheme or with a user and a relative file refuse the handoff with a `ForwardRejection`.
- **Administrators steer it** through `instance()`: `mode`, `forwarding`, `schemes`, which keeps only those of the
  application it names, and `limits`, which may only be stricter.
- **In the browser** the first tab leads through a Web Lock; a later tab hands its address over a `BroadcastChannel`
  with the same checks, when the application allows its scheme, and stays open as `InstanceRole.Secondary`. The lock
  carries the whole name of the application and belongs to the origin: one application under two paths of an origin
  shares its instance, its files and its keys, so give each a name of its own.
- `InstanceEvent` on `kiro.instance`, the meters `kiro.instance.forwards` and `kiro.instance.rejections` and the health,
  degraded when the server cannot be opened, tell what happens; the instance of the addon is the `InstanceState`.

### System events

`System` tells an application what its operating system or the browser does: sleep and wake, the lock of the screen and
the session, the network, jumps of the clock, the time zone, the locale and a pending shutdown, and lets it keep the
system awake only as far as a policy allows.

```kotlin
val Flush = SuspendTask(name = "outbox.flush", budget = 5.seconds) { outbox.flush() }

install(System) {
    allow(Inhibition.Sleep, Inhibition.Display)
    maxInhibition = 1.hours
    ignore(SystemEventKind.Session)
}
install(Config) { system() }

val session = checkNotNull(host.addons.find(System))
session.events.collect { event -> if (event is SystemEvent.Resumed) cache.refresh() }
when (val result = session.inhibit(context.id, Inhibition.Sleep, InhibitReason("backup.upload"), 30.minutes)) {
    is InhibitResult.Granted -> result.handle.use { backup.upload() }
    is InhibitResult.Refused -> log(result.refusal)
}
```

```yaml
# system.yaml, or the policy of an administrator; system/system.yaml when the application declares profiles
inhibit:
  allowed: [sleep]
  maxDuration: 30m
detector:
  interval: 2s
  tolerance: 2s
events:
  network: false
```

- **Inhibitors are denied by default.** A kind that neither the application nor the settings allow is refused with
  `InhibitRefusal.Policy`. Every inhibitor has a reason code and a timeout of at most `maxInhibition`, eight hours at
  most, and ends when it is closed, when its timeout passes, when the settings withdraw its kind, when the addon stops
  and, by the system, when the process ends. `SystemAudit` on `kiro.system.audit` and the log record every grant, end
  and refusal with the addon that holds it, its kind, its duration and its reason code.
- **No silent gaps.** `capabilities` names exactly what the platform tells and does, and the start logs what is
  missing. A detector compares the clock of the application with its monotonic time source on every platform, reports
  a jump as `ClockJumped` and a step of more than 30 seconds as `Resumed` with `EventSource.Detector`, and degrades the
  health when the system claims such an event and stays silent. What the system and the detector both report within ten
  seconds is handed out once.
- **Values come from the system itself.** `TimeZoneChanged` and `LocaleChanged` carry the zone and the languages the
  system names now, and `SystemSession.locales` all languages from the start on; the default zone and locale of the JVM
  are never changed. In the browser a zone other than UTC needs
  the time zone database of kotlinx-datetime.
- **Work before a sleep is bounded.** Addons contribute a `SuspendTask` through `SuspendTasks`; the tasks run at once,
  each within its budget of at most 20 seconds and the deadline of the system, and the sleep is let go once they ended.
- **A pending shutdown drains the application.** `ShutdownPending` starts its shutdown; Windows and logind are asked
  to wait for it at most 20 seconds.
- **With `Jobs`**, a sleep and a jump of the clock reconcile the schedulers of kron, a new zone does while no zone is
  configured, and `keepsAwake = true` keeps the system awake while a job runs. **With `Translation`**, a change of the
  languages of the system renegotiates the language while the application follows the system.

| Event or inhibitor | macOS | Windows | Linux | Browser |
|---|---|---|---|---|
| Sleep and wake | IOKit, waits up to 25 s for the tasks | `WM_POWERBROADCAST`, does not wait | logind `PrepareForSleep` with a delay inhibitor | missing; the detector sees a wake where the monotonic clock of the browser stands still in sleep, which it may not on Windows |
| Lock and session | distributed and workspace notifications | `WM_WTSSESSION_CHANGE` | logind `Lock`, `Unlock`, `LockedHint`, `Active` | missing |
| Network | `nw_path_monitor` | `NotifyNetworkConnectivityHintChange` | NetworkManager | `online`, `offline`, `navigator.connection` |
| Clock jumps | `NSSystemClockDidChangeNotification` | `WM_TIMECHANGE` | `timerfd` | detector only |
| Time zone | `NSSystemTimeZoneDidChangeNotification` | `WM_TIMECHANGE`, `WM_SETTINGCHANGE` and ICU | timedated | `Intl` on `visibilitychange` |
| Locale | `NSCurrentLocaleDidChangeNotification` | `WM_SETTINGCHANGE` | localed | `languagechange` |
| Shutdown | `NSWorkspaceWillPowerOffNotification` | `WM_QUERYENDSESSION`, `WM_ENDSESSION`, waits | logind `PrepareForShutdown`, waits | `pagehide` |
| `Sleep`, `Idle` | IOPMAssertion | `PowerSetRequest` | logind `Inhibit`, or the portal in Flatpak | missing |
| `Shutdown` | missing | `ShutdownBlockReasonCreate` | logind `Inhibit`, or the portal in Flatpak | missing |
| `Display` | IOPMAssertion | `PowerSetRequest` | missing | Screen Wake Lock |

### Autostart

`Autostart` starts a desktop application at the login of the user when the user wishes it and an administrator allows
it, and keeps the entry of the system in line with that wish at every start and every change of the settings.

```kotlin
install(FileSystem)
install(Config) { autostart() }
install(Autostart) {
    launcher = System.getProperty("jpackage.app-path")
    appId = "com.acme.shop"
    name = "Acme Shop"
    reason = "Keeps the shop in sync"
}

val autostart = checkNotNull(host.addons.find(Autostart))
when (val result = autostart.enable()) {
    AutostartResult.Done -> showState(autostart.state.value)
    is AutostartResult.Refused -> explain(result.refusal)
}
```

```yaml
# policy://autostart.yaml, the policy of an administrator; policy://autostart/autostart.yaml when the application declares profiles
enabled: true
locked: true
```

- **The policy wins.** The autostart is `enabled` of the policy, else the wish of the user that `enable` and `disable`
  keep in `config://autostart.yaml`, else `isEnabledByDefault`, `false`. A change against the policy is refused with
  `AutostartRefusal.Policy`, every change under `locked: true` with `AutostartRefusal.Locked`, and nothing changes.
- **The entry follows the wish.** It starts the `launcher` with `--kiro-autostart`, which `Instance` turns into an
  activation of the kind `Autostart`. The login item of a signed bundle on macOS 13 or later cannot carry an argument,
  so a start through it is a `Launch`. An entry that differs is written or removed as `AutostartEvent.Repaired`; one that
  points to another program is replaced or removed and audited as `AutostartEvent.Tampered`.
- **Only a trusted launcher is written.** A launcher that is missing, no file or `.app` bundle, or that lies, also
  through a link, below the temporary directory or the downloads of the user breaks the autostart with
  `AutostartFailure.UntrustedLauncher` or its neighbours. The addon never guesses the launcher: the process of a
  development run is the JVM.
- **The user of the system is respected.** An entry the user turned off in the system is `DisabledByUser` and stays off
  unless the policy enables the autostart; an entry an administrator manages is `Managed` and never touched.
- **No silent gaps.** `state` is `Enabled`, `Disabled`, `DisabledByUser`, `AwaitingApproval`, `Managed`,
  `Unsupported(reason)` or `Broken(failure)`, which degrades the health. `AutostartEvent` on `kiro.autostart` and the
  log show states and codes, never a path or a command line.

| Platform | Entry | Turned off by the user | Managed | Not covered |
|---|---|---|---|---|
| macOS 13 and later, signed bundle | `SMAppService.mainAppService` | `AwaitingApproval` until the user approves it | not detectable | login items of MDM |
| macOS without a bundle or before 13 | launch agent `autostart://<appId>.plist` with `RunAtLoad` | not detectable | - | - |
| Windows | `HKCU\Software\Microsoft\Windows\CurrentVersion\Run`, value `<appId>` | first byte of `StartupApproved\Run` odd | a value of the same name below `HKLM` | MSIX is `Unsupported(Package)`; a value the application wrote before it became a package stays |
| Linux | `autostart://<appId>.desktop` | `Hidden=true` or `X-GNOME-Autostart-enabled=false` | - | `/etc/xdg/autostart` is not read |
| Flatpak | `org.freedesktop.portal.Background.RequestBackground` | denied or cancelled in the portal | - | the portal tells no state, so it is asked at every start; an entry from before the sandbox is out of reach |

### Translations

Translations are YAML files, one folder per bundle and one file per language, with texts in
[MessageFormat 2](https://unicode.org/reports/tr35/tr35-messageFormat.html) of Unicode:

```yaml
# src/commonMain/translations/shop/en.yaml
cart:
  # The headline of the cart.
  title: Cart
  items: |
    .input {$count :integer}
    .match $count
    0   {{Your cart is empty}}
    one {{{$count} item}}
    *   {{{$count} items}}
```

The plugin checks them when the project is built and generates Kotlin from them:

```kotlin
plugins {
    id("com.davils.kiro.application") version "1.0.0"
}

kiroApplication {
    translations {
        packageName = "com.acme.shop"
        source = "en"
        languages("de", "ar", "zh-Hant")
        dialect("de-AT")
        dialect("bar") {
            fallback = "de"
            displayName = "Boarisch"
        }
        bundle("shop")
    }
}
```

```kotlin
install(Translation) { languages(ShopLanguages) }
install(Config) { language() }

Text(ShopTexts.cart.items(count = 3).text())
item(destination = Cart, label = ShopTexts.cart.title)
ShopTexts.cart.title.text(application.formats.value)
```

- **A message is a value.** It becomes text where it is shown and follows the language, also as a title, in a menu, in
  the tray and on the splash screen. Its variables are typed: `:integer` is a `Long`, `:number` and `:percent` a
  `Decimal`, `:currency` a `Money`, `:date`, `:time` and `:datetime` the types of kotlinx-datetime, and
  `{$host :kiro:select values=|female male other|}` an enum. Markup is refused.
- **The build finds what is wrong**, with file, line and column, as JSON and SARIF as well: an unknown tag, a missing or
  surplus key, other variables than in the source language, a missing plural form of the language, a variant nothing
  reaches, invisible characters, a key, a variable or two bundles that Kotlin or the generated code cannot name.
- **An outdated translation breaks the build.** When a text of the source language changes, its translations count as
  outdated until `./gradlew kiroTranslationsReview` confirms them in `translations.lock`; `outdated` makes that a
  warning. A language with `draft = true` may lack texts and is shown only with `isDraftAllowed`.
- **Languages** are tags of BCP 47, checked against the registry of IANA, with scripts, regions, variants and dialects.
  A dialect holds only what differs and takes the rest from its fallback. The wishes of the system or of the browser
  find the closest language, and a script is never confused with another: `yue-HK` finds `zh-Hant`, never `zh-Hans`.
  The JVM tells only the first language of the system, so an application on the desktop that offers none close to it
  starts in its source language.
- **The region is apart from the language**, so English texts can have German dates. `LocalFormats.current` and
  `application.formats` format numbers, currencies, units, dates, relative times and lists without a message, too.
- **The language comes** from the policy, then from `language.yaml`, then from the system. `choose` changes it for every
  window at once and keeps it, the direction of the layout follows, in the browser `lang` and `dir` of the page as well:

```kotlin
val translator = LocalApplication.current?.host?.addons?.find(Translation)
translator?.choose(LanguageChoice(language = LanguageTag.of("de"), region = "AT"))
```

In the browser, the fonts of Kiro have no letters of scripts such as Arabic or Chinese, and the window loads nothing
from another server by itself. Give the theme a font that has them, or name a server of your own with
`browser { fallbackFonts = "/fonts/" }`, which holds the Noto fonts under the paths of Google Fonts.

The texts of Kiro itself are translated to German, and to French, Spanish, Italian, Dutch, Polish, Turkish and Arabic
as drafts. Calendars other than the Gregorian one and the names of time zones are not supported yet.

### Splash screen, tray and notifications

`Desktop` in `kiro-application-addon-desktop`, on the JVM only, is installed next to `Navigation` and adds what a
desktop application has besides its windows:

```kotlin
install(Desktop) {
    splash {
        name = "Console"
        vendor = "Acme"
        step(Billing, "Opening the ledger")
        step(Navigation, "Arranging the pages")
        content { start -> SplitSplash(splash = start.splash, onClose = start.onClose) }
    }
    tray {
        icon { TrayIcon(light = painterResource(Res.drawable.tray)) }
        menu {
            show("Show Console")
            item("New server…", onClick = { session.launch { router.links.open("/servers/new") } })
            separator()
            quit("Quit")
        }
    }
}
```

- **The splash screen shows the real start.** It opens before the first addon starts. The windows are composed
  hidden behind it and take its place in one step once they are ready. An addon with a `step` is named; every addon counts for the progress. When the start fails, it says so
  and stays until the user closes it. It shows a `CenteredSplash` unless `content { }` says otherwise.
  `isAlwaysOnTop = true` keeps it above the windows of every application.
  Settings the user kept are often read while it is on the screen already. With `look = StartLook.Settled()` it waits
  for the kept appearance, half a second at most, and then keeps the theme it opened with; `scaling =
  SplashScaling.Fixed` lets it keep its size whatever scale the user chose. By default it follows both.
- **The tray** shows while the application runs, also without a window when the window kind has
  `onLastClosed = LastWindowPolicy.KeepRunning`. Other addons add entries through `TrayEntries`, and
  `group` puts entries that belong together into a submenu once there are enough of them. On a desktop without a tray
  `unsupported { }` runs instead. `TestTray` reads the menu in a test.
  On Linux it is a `StatusNotifierItem` on the session bus with its menu, on X11 and on Wayland alike. KDE Plasma,
  Xfce, Cinnamon and most bars show it by themselves; GNOME needs the extension AppIndicator and KStatusNotifierItem
  Support. The tray follows its shell: it appears as soon as a shell shows icons and comes back after a restart of it,
  and `trayVisibility` says whether it is really there. In a Flatpak it needs
  `--talk-name=org.kde.StatusNotifierWatcher`.
- **The notifications** are those of the operating system, described with `notifications { }`:

  ```kotlin
  addons.find(Desktop)?.notifications?.send(
      notification("The export is ready") {
          tag = "export"
          action(id = "open", label = "Open") { router.links.open("/exports") }
      },
  )
  ```

  `send` says whether and how it was sent, so that the application can show a toast instead. It never waits for a
  person: while the question for the permission is open, it says `NoPermission` after two seconds at most, and only
  `requestPermission` waits for the answer. One with the same `tag`
  takes the place of the one before. Where the system cannot be used, notifications go to the tray, without actions.

  | System | What it needs |
  |---|---|
  | Linux | A desktop with `org.freedesktop.Notifications`; no native code |
  | macOS | An application that runs from its bundle, so not `./gradlew run`, and `--enable-native-access=ALL-UNNAMED` |
  | Windows | `--enable-native-access=ALL-UNNAMED`; `applicationId` is the AppUserModelID of the shortcut of the installer |

- **The splash screen and the tray use the theme of `Navigation`**, whose windows are described in its `ui { }`, never
  here.

What application code throws inside the navigation, such as a guard, a controller or a menu action, is contained, logged
and reported to the failure handler of the application; a failure classified as fatal shuts the application down.

In the browser the same `run()` shows one window and connects it to the history of the browser, so that the address bar
shows the deep link of the page and back and forward go through the leave guards. `basePath` is the path the application
is served under:

```kotlin
install(Navigation) {
    console()
    ui {
        shell(SidebarShell(menu = Primary))
        browser { basePath = "/console" }
    }
}
```

A web application must be served so that its deep links load:

- every path below the base path that is not a file falls back to `index.html`, so that a reload of a deep link works;
- `.wasm` files are served as `application/wasm`;
- `index.html` has a `<base href>` that ends in the `basePath` of `browser { }`, or of `WebWindow` and
  `WebWindowPlatform`, such as `<base href="/console/">`, or `/` with an empty base path.

`kiro-application-testing` creates an application for a test with `testApplication`, renders a shell
or a widget without a router through `FakeWindowHandle`, records what a page asks of its router with
`RecordingPageRouter` and starts the navigation on a test host. `runController` starts a controller, runs a test with it
and stops it, and fails the test with whatever the controller would only have reported.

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

`./gradlew check` builds, tests and verifies everything. It needs JDK 25, network access, and CMake, Ninja and the
compiler of the system for the native library; [AGENTS.md](AGENTS.md#verify) names the packages. The rules for
contributions are in [CONTRIBUTING.md](CONTRIBUTING.md) and [AGENTS.md](AGENTS.md).
