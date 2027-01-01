# AGENTS.md

Binding rules for every agent and every person working in this repository. Kiro is the user interface framework of
Davils: themed components for Compose Multiplatform on the JVM and on WebAssembly (`wasmJs`), built on Compose
Foundation and on [Kore](https://github.com/davils-com/kore), and the addons of Kiro for desktop and web applications
on [Kaddon](https://github.com/davils-com/kaddon). It is published under the Apache License 2.0 and built to the same
standard as Kore. Where this file is silent, the rules of Kore apply.

## Repository

| Module | Artifact | Purpose |
|---|---|---|
| `kiro-platform/kiro-platform-foreign` | `com.davils:kiro-platform-foreign` | The way into native code, on the JVM only: native functions through `java.lang.foreign`, the native library in C++ for Windows and in Objective-C for macOS, the helper of the web engine of Linux in C, and the session bus of a Linux desktop; everything in it is `@DavilsInternal` |
| `kiro-platform/kiro-platform-audio` | `com.davils:kiro-platform-audio` | Sound without a user interface: decoders in Kotlin and through the operating system, conversion to WAV, the player and its outputs, analysis, tags and the media controls of the operating system |
| `kiro-platform/kiro-platform-video` | `com.davils:kiro-platform-video` | Video without a user interface: the codecs of the operating system behind one decoder, frames from a fixed pool, the player that keeps the pictures with the sound, and the captions in WebVTT and SubRip |
| `kiro-platform/kiro-platform-web` | `com.davils:kiro-platform-web` | Web pages without a user interface: the engine of the system behind one contract, the policy that refuses by default, the files and texts of the application, the bridge for messages, and the events of a page |
| `kiro-platform/kiro-platform-terminal` | `com.davils:kiro-platform-terminal` | A terminal without a user interface: `Terminal` reads the output of a program and keeps screen and history, `InputWriter` writes keys, mouse and pasted text; on the JVM `processStarter` starts programs in a pseudo terminal or the pseudo console of Windows, and `ShellSearch` finds the shells |
| `kiro-ui/kiro-ui-core` | `com.davils:kiro-ui-core` | The theme: color roles, typography and the bundled fonts, radii and continuous corners, spacing, the sizes of controls, border widths, elevation, motion, the focus ring, icon tokens, interaction states and the `ComponentStyles` registry |
| `kiro-ui/kiro-ui-icons` | `com.davils:kiro-ui-icons` | The `Icon` composable and the complete Lucide set, generated from the SVGs of the pinned Lucide release |
| `kiro-ui/kiro-ui-components` | `com.davils:kiro-ui-components` | The components, from buttons and inputs to menus, dialogs, tables, calendars and charts |
| `kiro-ui/kiro-ui-audio` | `com.davils:kiro-ui-audio` | The audio players: bar, card, full view and mini player, their shared state and controls, tinted by the cover of the track, and the playback and the media keys behind them |
| `kiro-ui/kiro-ui-ai` | `com.davils:kiro-ui-ai` | The assistant views: the chat and its composer, reasoning, plans, tasks and tool calls, sources and citations, artifacts, the canvas, the context meter, the persona and the pickers of models, voices and microphones, around values the caller supplies, without a model or a network |
| `kiro-ui/kiro-ui-code` | `com.davils:kiro-ui-code` | The developer views: the code editor with a highlighter seam, the terminal with ANSI colors, stack traces, test results, commits, package changes, environment variables whose values never leave the screen, schemas of endpoints, sandboxes with their runs, the web preview around a content slot and the highlighter `rememberCodeHighlighter` with its `CodeLanguages`; they show what a caller reports and run nothing themselves |
| `kiro-ui/kiro-ui-data` | `com.davils:kiro-ui-data` | The data views: the data list of one record, the trees of files and of nodes with their shared model, the kanban board, the gantt chart and the reference tables of shortcuts and of types |
| `kiro-ui/kiro-ui-media` | `com.davils:kiro-ui-media` | The media views: device and browser frames drawn from flat shapes, the frame around media and panels, the image cropper and the image zoom, the QR code with its encoder, the signature pad and the video player with its surface and captions, which show what `kiro-platform-video` plays and load nothing themselves |
| `kiro-ui/kiro-ui-effects` | `com.davils:kiro-ui-effects` | The animated effects: marquees, the ticker, cursors, the beam, the drawn path, the testimonials, the reveal and the tilting card, pin and marquee, made of motion and geometry alone: flat colours, no filter, and every clock rests when the motion is reduced or nothing is visible |
| `kiro-ui/kiro-ui-map` | `com.davils:kiro-ui-map` | The map: a surface that pans and zooms by pointer, touch and keyboard, with markers, popups, routes and controls, in Web Mercator; its tiles come from a seam the caller fills, so the module loads nothing itself and shows a flat grid by default |
| `kiro-ui/kiro-ui-markdown` | `com.davils:kiro-ui-markdown` | Markdown: the parser of CommonMark and the additions of GitHub with its immutable tree, the views on `Prose`, `CodeBlock` and `Table`, the state that reads a growing text piece by piece, the editor with its live preview, and the extensions with syntax, transforms and views; it runs no HTML and loads nothing itself |
| `kiro-ui/kiro-ui-math` | `com.davils:kiro-ui-math` | The formulas: the reader of the mathematics of LaTeX, the layout by the rules of TeX with the outlines of STIX Two Math, which the build generates from the font, their spoken text, and the extension for Markdown |
| `kiro-ui/kiro-ui-diagram` | `com.davils:kiro-ui-diagram` | The diagrams: the reader of flowcharts, states, sequences and pies in the notation of Mermaid, their layout in levels and columns, their spoken text, and the extension for Markdown |
| `kiro-ui/kiro-ui-web` | `com.davils:kiro-ui-web` | The web view: `WebView` with its state and style, its dialogs and failures in the look of the application, and the native view of the system in a window of Compose |
| `kiro-ui/kiro-ui-terminal` | `com.davils:kiro-ui-terminal` | The terminal view: `TerminalView` draws an immutable screen of cells with its cursors, marks and pictures and hands over keys, pointer, text and size; it starts no program and understands no control sequence |
| `kiro-ui/kiro-ui-motion` | `com.davils:kiro-ui-motion` | The motion engine: generative art in layered scenes (`Scene`, `Layer`, `MotionCanvas`), twenty-two arts in tiling, geometry, field, particle, gradient, grid and line families, shader arts with a canvas fallback, palettes, playback, power and quality policies, inputs, masks, export, diagnostics and the typewriter |
| `kiro-ui/kiro-ui-transfer` | `com.davils:kiro-ui-transfer` | The transfer of content: one model for texts, links, images, files and objects of the application, the clipboard, drag and drop, and the file dialog, on Linux through the desktop portal; it knows nothing of the theme |
| `kiro-ui/kiro-ui-window` | `com.davils:kiro-ui-window` | The desktop shell, on the JVM only: the `ChromeWindow` with its title bar, the tray, the notifications of the operating system, the native application menu and dock, and the splash screens |
| `build-logic` | - | One convention plugin per Kreate concern, composed by `kiro.kotlin-library`, `kiro.ui-library` and `kiro.root`, and the Lucide generator |
| `kiro-gallery` | - | The gallery: every component in a light and a dark theme with its source, as a desktop application and in the browser; never published |
| `kiro-application/kiro-application-core` | `com.davils:kiro-application-core` | The entry point `kiro { }` with the shutdown, the failure handler and the extension points of an application, and the `Kontext` addon on Kaddon, without a user interface |
| `kiro-application/kiro-application-addon` | - | The parent folder of the addons of Kiro outside of the core; a folder only, not a module |
| `kiro-application/kiro-application-addon/kiro-application-addon-autostart` | `com.davils:kiro-application-addon-autostart` | The `Autostart` addon, on the JVM only: the start of a desktop application at the login of the user through a login item or a launch agent on macOS, the Run key on Windows and an XDG autostart entry or the background portal of Flatpak on Linux, and the block `autostart()` of `Config` |
| `kiro-application/kiro-application-addon/kiro-application-addon-config` | `com.davils:kiro-application-addon-config` | The `Config` addon: the configurations of an application with konfig, and the block `crashReports` |
| `kiro-application/kiro-application-addon/kiro-application-addon-desktop` | `com.davils:kiro-application-addon-desktop` | The `Desktop` addon, on the JVM only: the splash screen of the start, the tray and the notifications |
| `kiro-application/kiro-application-addon/kiro-application-addon-filesystem` | `com.davils:kiro-application-addon-filesystem` | The `FileSystem` addon, the only part of Kiro that touches a file, with Katalog |
| `kiro-application/kiro-application-addon/kiro-application-addon-instance` | `com.davils:kiro-application-addon-instance` | The `Instance` addon: one instance per user, host and installation, the handoff of a later start over a local connection with konnect on the JVM and a `BroadcastChannel` in the browser, and the block `instance()` of `Config` for administrators |
| `kiro-application/kiro-application-addon/kiro-application-addon-job` | `com.davils:kiro-application-addon-job` | The `Jobs` addon: recurring, delayed and one-time jobs with kron, persistent jobs in one instance at a time behind a lock, and the block `jobs()` of `Config` for administrators |
| `kiro-application/kiro-application-addon/kiro-application-addon-logging` | `com.davils:kiro-application-addon-logging` | The `Logging` addon, which runs kheck |
| `kiro-application/kiro-application-addon/kiro-application-addon-process` | `com.davils:kiro-application-addon-process` | The `Process` addon, which ties an application to the process of the JVM or to the window of the browser through Knot |
| `kiro-application/kiro-application-addon/kiro-application-addon-secret` | `com.davils:kiro-application-addon-secret` | The `Secrets` addon: the encrypted vault, its key guards, the keychains of the systems, the lock and the audit trail |
| `kiro-application/kiro-application-addon/kiro-application-addon-slf4j` | `com.davils:kiro-application-addon-slf4j` | The `Slf4j` addon, on the JVM only: what libraries log through SLF4J goes into the logging of the application |
| `kiro-application/kiro-application-addon/kiro-application-addon-system` | `com.davils:kiro-application-addon-system` | The `System` addon: the events of the operating system and the browser, sleep and wake, lock and session, network, clock, time zone, locale and shutdown, the detector, the inhibitors behind a policy, the tasks before a sleep and the block `system()` of `Config` |
| `kiro-application/kiro-application-addon/kiro-application-addon-shortcut` | `com.davils:kiro-application-addon-shortcut` | The `Shortcuts` addon: actions, contexts and key sequences, the keymap with its conflicts, the host that carries them out, the overview and the capture of keys; it knows nothing of the navigation, which builds on it |
| `kiro-application/kiro-application-addon/kiro-application-addon-navigation` | `com.davils:kiro-application-addon-navigation` | The `Navigation` addon: routes, destinations with their content, the stack and the guards of every window, windows, menus, links and snapshots, and on screen the outlets, shells, widgets, inputs and the hosts of the desktop and the browser |
| `kiro-application/kiro-application-testing` | `com.davils:kiro-application-testing` | `testApplication`, and the test doubles of the navigation: a test host, recording page and window routers, scripted guards, a fake window platform and window handle and a snapshot store in memory; `runController` and, on the JVM, `ArchitectureCheck` |
| `kiro-application/kiro-application-addon/kiro-application-addon-translation` | `com.davils:kiro-application-addon-translation` | The `Translation` addon: the language of an application, its choice and its change while it runs, and the block `language()` |
| `kiro-application/kiro-application-gradle` | `com.davils:kiro-application-gradle` | The Gradle plugin `com.davils.kiro.application` for applications on Kiro; its block `translations { }` runs the compiler |
| `kiro-translation/kiro-translation-core` | `com.davils:kiro-translation-core` | Language tags, the negotiation of a language, `Message` and the formats of CLDR, without a user interface |
| `kiro-translation/kiro-translation-data` | `com.davils:kiro-translation-data` | The registry of subtags of IANA and the data of CLDR for the compiler; never part of an application |
| `kiro-translation/kiro-translation-compiler` | `com.davils:kiro-translation-compiler` | The compiler from YAML with MessageFormat 2 to Kotlin; a program of its own that the Gradle plugin starts |

The root package of a module is `com.davils.kiro.<module without kiro- and with dots>`, such as
`com.davils.kiro.ui.core`, and its `Automatic-Module-Name`, or for `kiro-application-core` the module of its
`module-info.java`, has the same name.

## Targets

Every module is a Kotlin Multiplatform library with two targets: `jvm` and `wasmJs`, except `kiro-ui-window`,
`kiro-application-addon-desktop`, `kiro-application-addon-autostart`, `kiro-application-addon-slf4j` and
`kiro-platform-foreign`.

- `kiro-application-core` has no user interface, no Compose and no code of a platform. It applies `kiro.kotlin-library`
  and holds `kiro { }` in its root package, the extension points of an application in `failure`, `logging`,
  `process` and `ui` and the `Kontext` addon. It is a named Java module like `kiro-translation-core`: its
  `src/jvmMain/java/module-info.java` requires `com.davils.kaddon.core` transitively and exports the root package,
  `failure`, `logging`, `process`, `ui` and the package of the addon, never `internal`. Its tests in
  `src/commonUnitTest/kotlin` run on the JVM and under Node.js. A window, a viewport or anything else that draws comes
  from an addon module in `kiro-application-addon`, never from the core.
- `kiro-application-addon-logging` applies `kiro.kotlin-library` and is the only module that depends on kheck. Every
  other module logs through `kore-kheck` alone.
- `kiro-application-addon-process` applies `kiro.kotlin-library`. The process of the JVM is bound in `src/jvmMain`, the
  window of the browser in `src/wasmJsMain` behind the internal `ErrorSource`, so that its logic is tested on the JVM
  with a fake window. `install(Process)` is common, `jvm { }` with the options of Knot exists on the JVM only. The tests
  of the process use `RecordingShutdownRuntime` of `knot-testing`.
- `kiro-application-addon-desktop` is a plain JVM library like `kiro-ui-window`, because the splash screen and the tray
  exist only on the desktop. It composes what `kiro-ui-window` offers and draws nothing of its own.
- `kiro-application-addon-autostart` is a plain JVM library with its code in `src/main/kotlin` and its tests in
  `src/unitTest/kotlin`, because an autostart exists only on the desktop. It applies `kiro.jvm-serialization-library`
  for the settings of `autostart()` and draws nothing.
- `kiro-application-addon-slf4j` is a plain JVM library on `kiro.jvm-library`. It is a module of its own and no part of
  `kiro-application-addon-logging`, because SLF4J takes one provider per process: an application that brings another
  one leaves it out. No module of Kiro depends on it, and no code of Kiro logs through SLF4J.
- `kiro-application-addon-translation` applies `kiro.serialization-library`, knows nothing of Compose and hands the
  formats to the application through `ApplicationTranslations`.
- `kiro-translation-core` applies `kiro.kotlin-library` and depends on Kore only, so that `kiro-ui` can use it.
  `kiro-translation-data` and `kiro-translation-compiler` are plain JVM libraries, and `kiro-application-gradle` is a
  Gradle plugin that knows the compiler only by its coordinates and starts it in a process of its own.
- `kiro-application-testing` applies `kiro.ui-library` and is used by the JVM tests of the navigation and by the tests
  of applications; it holds only test doubles.
- An art of `kiro-ui-motion` follows one pattern: `XArt(style: XArtStyle? = null)` with its `XArtStyle`, `XArtStyles`,
  `XArtStyleKey` and `xArtStyle()`; every visible value, from a size to a period or an alpha, is a field of the style; a
  `null` colour takes the palette of the scene; randomness comes only from the seed of the frame; the parts that never
  move are drawn in `drawStatic`. Defaults stay calm and fit the interface; bold looks come from styles and palettes.
- `kiro-ui-window` is a plain JVM library, because windows, the tray and the menus of the operating system exist only
  on the desktop. Its code lives in `src/main/kotlin`, its tests in `src/unitTest/kotlin`, and it may use AWT and the
  API of the JetBrains Runtime directly, behind seams marked `@DavilsInternal` and bindings marked
  `@DavilsPlatformBinding`.
- The window manager moves and resizes a window whose frame Kiro draws, never Kiro itself where it can be asked: through
  the JetBrains Runtime, or through `X11WindowManager` with `_NET_WM_MOVERESIZE` under XWayland. A plain X11 session
  stays with the runtime, because AWT holds the pointer there and no other connection can release it. The resizer of
  Compose stays off in `NativeWindowHost`, because it lies over `ResizeHandles` and resizes by hand.
- What several modules of `kiro-ui` need to build their styles, such as `textStyleOf`, `tweenOf`, `darkAware` and
  `disabledAlpha`, lives once in `kiro-ui-core` and is marked `@DavilsInternal`; the modules of `kiro-ui` opt in
  through `kiro.compose`. Never copy such a helper into a module.

- Code lives in `src/commonMain/kotlin`. What only the desktop can offer, such as AWT, window menus and native menu
  bars, lives in `src/jvmMain/kotlin`.
- A platform difference hides behind an `internal expect fun` in `<Role>.kt` with its `actual` in `<Role>.jvm.kt` and
  `<Role>.wasmJs.kt`, such as `ResizeCursors` and `PlatformClipboard`. No `expect` or `actual` class.
- Resources, such as the bundled fonts and the license notices, are Compose resources in
  `src/commonMain/composeResources`, never Java resources, so that they load on both targets.

## Verify

```bash
./gradlew check
```

Nothing is done until it is green. `check` runs what the `check` of Kore runs: warnings as errors, Detekt with type
resolution, the Kreate rule set and `allRules`, the tests, Kover, the API and semver check, the license header check,
the changelog check, every Trivy scan and the Kreate assurance gate. It needs the network and JDK 25, and it builds the
native library of the system it runs on, which needs CMake, Ninja and

- on macOS the command line tools of Xcode,
- on Linux a C compiler, `pkg-config`, `libwebkit2gtk-4.1-dev` and `clang-tidy`,
- on Windows Visual Studio with C++ and its Clang tools, in a prompt for developers.

## Theme and styles

These rules are what makes Kiro Kiro. A change that breaks one of them is not merged.

- **Never Material.** No `androidx.compose.material*`, no `org.jetbrains.compose.material*`, no Material icons, not
  even in tests. `kiro.compose` excludes the groups from every configuration and Detekt forbids the imports. Build on
  Compose Foundation.
- **Every detail can be changed.** Every value a component shows or animates, from a color to a radius, a padding, a
  size, a text style, a shadow, a duration, an easing, a fraction or a threshold, is a field of a token of the theme or
  of the style of the component. Nothing visible is a private constant of a composable.
- **Four layers, none of them fixed.** 1. The tokens of `Theme` in `kiro-ui-core`. 2. The default style of a
  component, derived only from the tokens through its `StyleKey`, and the overrides of `Theme.components`. 3. The
  `style` parameter of every component, whose default is the style of the theme. 4. Slots for the parts of a component,
  such as icons, indicators and close buttons, with defaults.
- **Literals belong to the tokens.** Lengths, text sizes, colors and durations are written as literals only in the
  token defaults of `kiro-ui-core`. A default style derives them from the theme, lengths as steps of
  `theme.spacing`, borders from `theme.borders`, colors from `theme.colors`. Unitless values that belong to one
  component only, such as a fraction or an alpha, may appear in its default style factory and nowhere else.
- **Every color comes from a role.** The roles are grouped by what they are for: `surface`, `content`, `accent`,
  `fill`, `stroke` and `status`. A color that no role covers gets a new role in `Colors`, such as `scrim`, `shadow`,
  `knob` and `media`, never a literal in a component.
- **The sizes of controls come from `theme.sizes`.** A height, a padding, a gap and an icon size of a control are a step
  of `ControlSizes`, which the density scales, never a literal of a default style.
- **Values that components hand down come from their style.** `LocalContentColor`, `LocalTextStyle` and
  `LocalIconStyle` are set from the style of the component that provides them.
- **Texts are parameters with a translated default.** Every text a component shows or announces is a parameter, or a
  field of its style; a text with values is a function, such as `progress: (current: Int, total: Int) -> String`. Its
  default comes from the bundle of the module in the language of `Theme.formats`, never from a literal in the code, and
  is English without a language. Formats such as dates come from a formatter parameter or from `Formats`.

## Code rules

- **Every feature is generic and configurable.** What one application asks for becomes a setting with a sensible
  default, never a fixed behaviour of Kiro. Only an application, such as Kide, settles on one way.

The code rules of Kore apply unchanged: the license header, no comments, KDoc on public API only with `@param`,
`@return`, `@throws` and `@since`, no `else`, at most two chained calls, one top-level type per file, no package for a
single file, no `!!` and no `lateinit`, explicit API, immutable values, no public `data class`, explicit return types,
Kotlin first and shared building blocks of Kore first. In addition:

- **A chain of `Modifier` calls** counts as one call: a `Modifier` is the builder of Compose and its chain reads as a
  list. Every other chain follows the limit.
- **Composable functions** are nouns in PascalCase, as Compose requires.
- **Names** carry no prefix of the library, so `Theme` and `ButtonStyle`, never `KiroTheme`. When an internal
  implementation needs the name of its public interface, it is `<Interface>Impl`, such as `CardScopeImpl`.
- **Value types** of the theme and of styles are classes with a `copy` function, `equals`, `hashCode` and `toString`
  over all their values and `@Immutable`, never a `data class`.

## Tests

The test rules of Kore apply. In addition:

- Tests of composables run on the JVM only, in `src/jvmUnitTest/kotlin`, with `runComposeUiTest`: the Wasm runtime of
  Skiko cannot load under Node.js. Tests of plain logic, such as colors, state resolution and the style registry, stay
  in `src/commonUnitTest/kotlin`; `kiro.compose` runs them on the JVM only for the same reason, while `wasmJs` is
  compiled and published.
- Every component has a test that renders it with a changed style and checks that the change shows, and a test that
  each of its slots can be replaced.

## Build

- Every module applies exactly one plugin and declares nothing but its description and its dependencies: `kiro.lucide`
  for `kiro-ui-icons`, `kiro.gallery` for `kiro-gallery`, `kiro.desktop-library` for `kiro-ui-window` and
  `kiro-application-addon-desktop`, `kiro.native-library` for `kiro-platform-foreign`, `kiro.kotlin-library` for
  `kiro-platform-audio`, `kiro-platform-video`, `kiro-platform-web`, `kiro-platform-terminal`, `kiro-application-core`,
  `kiro-application-addon-filesystem`, `kiro-application-addon-logging` and `kiro-application-addon-process`,
  `kiro.serialization-library` for `kiro-application-addon-config`, `kiro-application-addon-instance`,
  `kiro-application-addon-job` and `kiro-application-addon-system`,
  `kiro.ui-serialization-library` for `kiro-application-addon-navigation` and `kiro-application-addon-shortcut`,
  `kiro.jvm-serialization-library` for `kiro-application-addon-autostart`,
  `kiro.ui-library` for the other modules, among them `kiro-application-testing`, `kiro.kotlin-library` for
  `kiro-translation-core`, `kiro.jvm-library` for `kiro-translation-compiler` and
  `kiro-application-addon-slf4j`, `kiro.language-data` for
  `kiro-translation-data`, `kiro.gradle-plugin` for `kiro-application-gradle` and `kiro.serialization-library` for
  `kiro-application-addon-translation`. A module with texts of its own applies `kiro.translations` as well and names its
  package and its bundle.
- The convention plugins follow Kore, with `kiro.` instead of `kore.`. Kiro adds:

  | Plugin | Configures |
  |---|---|
  | `kiro.compose` | The Compose compiler and Compose Multiplatform, the exclusion of Material, the Compose test libraries of the JVM tests and the package of the generated resource class |
  | `kiro.ui-library` | `kiro.kotlin-library` and `kiro.compose` for a module of the user interface |
  | `kiro.serialization` | The serialization plugin, composed with the library plugins by `kiro.serialization-library` and `kiro.ui-serialization-library` |
  | `kiro.desktop-library` | The same conventions as `kiro.ui-library` for a plain JVM module, without the targets of Kotlin Multiplatform and the tools of the web; `kiro.platform`, `kiro.api-validation` and `kiro.compose` apply their multiplatform parts only where the multiplatform plugin is applied |
  | `kiro.jvm-library` | The conventions of a plain JVM library; `kiro.desktop-library` adds Compose to it and `kiro.gradle-plugin` the development of Gradle plugins |
  | `kiro.jvm-serialization-library` | `kiro.jvm-library` and `kiro.serialization` for a plain JVM module with settings of its own |
  | `kiro.language-data` | The archive of CLDR, `generateLanguageData` and `updateLanguageData` |
  | `kiro.language-standards` | The standards of the translations with the gate of `kiro-translation-data` |
  | `kiro.translation-compiler` | The plugin of `kiro-application-gradle` with the compiler of this build instead of a published one |
  | `kiro.translations` | `kiro.translation-compiler` with the languages Kiro speaks, for a module with texts of its own |
  | `kiro.lucide` | The `lucide` configuration and the `generateLucideIcons` task, whose output is part of `commonMain` |
  | `kiro.glyphs` | `kiro.ui-library` and the `generateGlyphs` task, which turns the font of the formulas into Kotlin for `kiro-ui-math` |
  | `kiro.jni` | The native code of a plain JVM module in `jni/`: CMake with Ninja, the loader and one artifact per platform with a list of checksums, which the loader does not compare; the published module names the artifacts as dependencies at runtime |
  | `kiro.webview2` | `kiro.jni` with the pinned SDK of WebView2 on Windows and its license in the artifacts for Windows |
  | `kiro.native-library` | `kiro.jvm-library`, `kiro.jni` and `kiro.webview2` for a module with native code |
  | `kiro.gallery` | The gallery as an application: the desktop main class, the executable of the browser, Binaryen from the repositories of the settings and the sources and films of the demos as Compose resources; it applies neither publishing nor API validation, documentation or coverage |

- **The generators of Lucide, of the language data and of the glyphs are the only exceptions** to the rule of Kore that
  `build-logic` holds no classes and no tasks of its own. The second lives in `com.davils.kiro.gradle.language`, see
  Translations, the third in `com.davils.kiro.gradle.glyph`, see Formulas. The first lives in
  `build-logic/src/main/kotlin/com/davils/kiro/gradle/lucide`, reads the SVGs and metadata of the pinned release
  archive of Lucide, never draws an icon by hand, writes one file per icon with the license header, KDoc and
  `@DavilsGenerated`, and is tested by Kotest in `build-logic/src/test/kotlin`. A new icon set or a new generator is
  agreed on with a maintainer first.
- **`build-logic/application` compiles the sources of `kiro-application-gradle` a second time**, so that the modules of
  Kiro can apply the plugin that is built here. It holds no source of its own, and the plugin must compile without any
  other module of Kiro.
- Lucide, CLDR and Binaryen come from their GitHub releases through `exclusiveContent` Ivy repositories in the
  settings, the SDK of WebView2 from NuGet and the artifacts of AndroidX that Compose needs from Google through two
  more. `gradle/verification-metadata.xml` names the Binaryen and Node.js archives of every platform the pipeline runs
  on. Everything else follows the repository rules of Kore.
- **Coverage** is verified on the JVM at 97 % of lines and instructions and 70 % of branches; the branches of a
  composable are many small layout decisions that the JVM tests reach only in part.
- The assurance gate follows Kore, except that, as in Kide, only CRITICAL findings can never be ignored: Compose
  Desktop loads Skiko and opens links, and kotlinx-coroutines declares its debug agent, which are known properties of
  the libraries Kiro is built on. Each of them has an `ignore` rule in `kiro.assurance` with a reason, the exact module
  and an expiry date no more than six months ahead. A new rule for a HIGH finding needs the approval of a maintainer.
- Google Maven serves no signatures for the POMs of AndroidX; their SHA-256 sums are recorded in
  `gradle/verification-metadata.xml`, checked against the repository, and the marker POM of the serialization plugin of
  `build-logic` trusts the different sums of the Gradle Plugin Portal and Maven Central.

## Application framework

The addons of Kiro are `Kontext` in `kiro-application-core` and `Navigation`, `Shortcuts`, `Desktop`, `Logging`,
`Process`, `FileSystem`, `Config`, `Secrets`, `Instance`, `Jobs`, `System`, `Autostart` and `Translation` in the
modules of `kiro-application-addon`; the addon system is [Kaddon](https://github.com/davils-com/kaddon). An
application describes itself with `kiro { }` and installs the addons of Kiro next to its own in its `kaddon { }`,
such as `install(Navigation) { … }` and `install(Process)`. There is no other kind of addon and no block of `kiro { }` for one. These rules keep them fit for critical infrastructure:

- **`kiro { }` only wires.** It creates the event bus, the meters, the shutdown and the failure handler, hands them to
  one host of Kaddon and takes the builders of Kaddon and Knot as they are, never a copy of one. The host, its
  pipelines and its lifecycle stay in Kaddon; `Application` delegates to it.
- **The shutdown and the failure handler are always there.** No option switches them off or replaces them, and a block
  that overwrites a value the application sets is refused with `ViolationCodes.RESERVED`, never ignored.
- **What must exist before the addons start comes through an extension point.** `kiro { }` installs the internal addon
  `com.davils.kiro.application`, which declares `ApplicationLoggings`, `ApplicationProcesses` and
  `ApplicationInterfaces`, each for one extension, and `ApplicationFailureSinks` for any number. Kaddon fills them once
  the host is built, so the application opens the logging and binds the process before `kiro { }` returns, and follows
  the points while the host runs. Until then every part logs through `LogRelay`, which keeps at most 256 records and
  hands them on.
- **`Logging` and `Process` are the exception to "its stop closes".** They only contribute; the application opens and
  closes what they bring. The logging closes last in the phase `Flush`, after every other task of it, also one that is
  registered later, except the two that come after it, which `ApplicationStage` names: the one that closes the files and
  the one that gives the place of the instance back. Another task that waits for the logging would hold the stop up for
  half of what is left of the grace period. The task `kaddon.<name>.finish` of Kaddon is among them, whose
  name a test guards, because the host still logs after its addons stopped.
- **The shutdown leaves time for everything.** The budget is that of `ShutdownTasks`: reports and events are delivered
  in `Drain`, `HostDispatcher` limits the default stop of an addon to a quarter of the grace period, `AddonStops` turns
  a stop that failed into a failure and an unclean report in `Release`, and `Flush` waits for the tasks that flush, then
  writes the last reports, closes the event bus and the logging. A task never takes more than its share of what is left.
- **A stop ends a start.** `Launch` starts the host under `HostDispatcher`, which ends the time of the addon that starts
  once the shutdown begins, so Kaddon itself rolls the start back. Nothing in Kiro stops addons itself.
- **The sinks of addons are foreign code.** `SinkRelay` writes to them at the same time, each for at most five seconds,
  and turns whatever a sink throws, an error of the machine included, into a log record with the id of its addon. A
  failure of a sink never becomes a failure of the application.
- **Only `Process` touches the process of the JVM and the window of the browser**, through Knot; the core never does.
  The failure handler runs the shutdown on a fatal failure, and once it ended `ApplicationProcess.ended` ends the
  process, so the crash report is always written first; `FatalErrorPolicy.Exit` is refused for the same reason. The
  record "The application was assembled" shows whether the tie is there.
- **`run()` shows the application.** It hands itself to the `ApplicationInterface` an addon brings, which starts the
  host itself so that it can show the start, and ends when the shutdown ended. Only `Navigation` brings one, and only
  with a `ui { }`. An application never needs a composition of its own.
- **`Navigation.ui` describes everything in a window, `Desktop` what is next to the windows.** The theme, the shell,
  titles, title bars and the application menu belong to `ui { }`, the splash screen and the tray to `Desktop`, and the
  theme is set once, in `ui { }`. `Desktop` reaches the navigation through `StartScreens` and `ApplicationParts` only.
- **The splash screen shows the real start.** Its steps are the states of the addons, never a simulation; a step of an
  addon that is not installed is refused, and the reason of a failed start is shown only when the application asks.
- **How calm the splash screen is belongs to the application.** `StartLook.Settled` waits for `AppearanceState.settled`
  and for what the system prefers before the first picture, and freezes both; `SplashScaling.Fixed` takes the density of
  the screen without the scale of the user. The wait has a limit, so that a storage that hangs never holds back a start.
- **The rules of the addon system are those of Kaddon** and of its AGENTS.md: order from `requires` only, a setup that
  only declares, foreign code that runs contained, instances checked against their class instead of cast, and
  nothing that leaks. Kiro builds no host, lookup, pipeline or lifecycle of its own; an addon of Kiro takes what it
  needs from its `AddonContext`, and what Kaddon lacks is added to Kaddon.
- **A Kiro addon is a top-level value** made with `createAddon`, with an id under `com.davils.kiro.`, such as
  `com.davils.kiro.kontext` and `com.davils.kiro.navigation`. In the core it lives in a package of its own below
  `com.davils.kiro.application.core` that `module-info.java` exports, and the root package holds only `kiro { }`; an
  addon module of `kiro-application-addon` holds one addon in its root package, such as
  `com.davils.kiro.application.addon.navigation`.
- **Every description is validated at once.** A rule of the configuration of an addon gets a violation code in
  `ViolationCodes` of its package.
- **What an addon opens, its stop closes.** A resource of an addon is closed in `stop { }`, which Kaddon runs once
  whether the host stops or the addon is unloaded or reloaded, never in a task of the shutdown as well. A start that
  fails or is cancelled closes what it opened before the failure leaves it.
- **Nothing leaks.** `toString` and log records show ids, profiles, counts and states, never a module, a declaration,
  a setting or the message of an exception.

## Files and configuration

- **Only `FileSystem` touches a file.** Every other module of Kiro reads and writes through the file system of Katalog
  that the addon hands out, by the schemes `config`, `data`, `cache`, `state`, `logs`, `system` and `policy`; the scheme
  `autostart`, the launch agents or the XDG autostart directory of the user, belongs to the addon Autostart alone. The one
  exception is `TransferFile` of `kiro-ui-transfer`, which reads, never writes, a file a person dropped, pasted or
  picked through `katalog-files`, up to a limit the caller names; `kiro-ui` cannot depend on an addon.
- **`FileSystem` is the second exception to "its stop closes".** It closes in the phase `Flush` after the task
  `kiro.<name>.logging`, whose name a test guards, because the logging may write to a file until then, and in its stop
  only when it is unloaded. A start that fails or is concluded leaves the files open until `Application.stop()`; the
  addon asks `ApplicationStage` whether the application still starts.
- **`Instance` is the third.** Its stop closes its server; the lock is released in the phase `Flush` after the last flush
  of the application, because another start may begin as soon as it is free, and in its stop only when it is unloaded.
- **There is one `install(Config)`, and the configuration of an addon lives in the addon.** What Kiro has itself is made
  configurable by a function on `ConfigBuilder` that hands it a `ConfigConnector`. The function, its settings and its
  connector lie in the package `config` of the module of the addon they configure, such as
  `com.davils.kiro.application.addon.logging.config`, never in an addon or a module of their own.
- **One text lies at the root, several in a directory.** The description decides it, never what is on the disk: a
  configuration with profiles has the directory of its id. A text of the user at both places refuses the start. The
  defaults of the machine and the policy are read at both places, because Kiro cannot move them: one at the other place
  applies and stays enforced, degrades the health and is told in the log; two different ones refuse the start.
- **The policy wins and fails closed.** It is the last layer, above the environment; it never comes from a place a
  variable of the user names, one the user can change refuses the start, and so does one that is not valid or has an
  unknown key, whatever `onInvalid` says. Its owner decides, not only its write permissions, and links are checked where
  they lead. `PolicyWatch` checks it before it is mounted and every 30 seconds after; `SharedPlaces` mounts nothing that
  was not checked, and withholds one that no longer holds instead of reporting it as gone. `PolicyFirst` applies a
  changed policy while a text of the user is not valid. What has to read the configurations again, such as once a vault
  opened, calls `Configs.reloadAll()`, never `reload()` of one, which reads the text that is held back as it was.
- **A definition with many texts is `items`, never a list in one text**, such as `themes/`. Its name is the name of the
  file; the policy counts before the user, and the user before the machine. A text that is not valid is left out and told
  in `faults` as `themes/name`.
- **What a text may change is a default, never code.** `logging(defaults)` lies below every text. Konfig trusts a
  reference to a secret in a text only, so a key never belongs into defaults.
- **What a person chooses about the look is kept by the application, never by Kiro.** Kiro draws an `Appearance`, its
  themes and a `Workspace`, and asks `Appearances`, `ThemeStores` and `WorkspaceStore` for them. The definitions, their
  versions and their files belong to the application, such as Kide.
- **Nothing fails silently.** A text that is not valid refuses the start, or with `OnInvalidText.Defaults` leaves the
  defaults; while the application runs the last good value stays. Either way the log and the health say so, `faults` of
  `Configs` lets the application tell its user, and the text is never written over.
- **A text of a newer version is read and never written to**, unless `onNewer` says otherwise. A definition that is
  renamed or moves names its former ids with `formerly`, and `Config` takes the text over once.
- **No version changes once it is on `develop`.** `configurations/` of `kiro-application-testing` holds `versions.lock`,
  the schema of every version and samples of texts as an application wrote them, for every configuration of Kiro.
  `KiroConfigurationsTest` checks them with `ConfigurationContract`, which applications use as well. A model that
  changes raises its `version`, gets a `migrate` in both directions and a sample; then the test runs once with
  `KIRO_FREEZE_CONFIGURATIONS=true`. Never change what is frozen. A new configuration of an addon joins that test.
- **No record, event or `toString` shows a value**, and a definition with secrets refuses them in plain text. The one
  exception is a binding of `Shortcuts` that was read and checked, because a conflict cannot be found without its keys.

## Secrets

- **Files go through Katalog only.** The addons use the file system `FileSystem` hands out, a module below them
  `katalog-files`, and neither ever `java.nio.file` or `java.io`. That holds for tests and their fixtures as well.
- **The file comes first, the keychain second.** A change is written to the file, and then the root key and the revision
  to the keychain, so a stop in between never locks anyone out. `VaultKeeper` is the only place that does either, for a
  vault that is open. New keys lie in the keychain as `vault-key-next` before the file needs them, and `StopTest` stops
  every change after every call to the storage and the keychain. A new change belongs in its list.
- **Every vault has entries of its own.** The names in the keychain end with the identifier of the vault, so no
  installation touches the keys of another. The key in use is replaced under the lock of the vault only, and the
  revision never sinks.
- **A failed search is not a lost key.** `KeyLost` and `KeyUnknown` are told under the lock, after the file was read
  again, and never while a part of the keychain is locked.
- **The first format stays readable.** `FirstFormatTest` opens a vault that an earlier version wrote. A change of the
  format raises `VaultHeader.FORMAT` and adds a file of the version before it.
- **A vault never gets weaker by itself.** Only `KeychainFailure.Absent` leads to a passphrase, and only for a new
  vault. Every other failure is told and leaves the vault closed.
- **Everything that is read from the file is hostile.** `ByteReader` checks a length before it takes it, `AttackTest`
  changes every byte, and a new field of the file is part of what is authenticated.
- **A new kind of failure is a value of `SecretFailure`**, never an exception that leaves the addon.
- **No value leaves the vault but through a block.** No record, event, line of the audit trail, exception or `toString`
  shows one; `AttackTest` looks for it.
- **A keychain keeps `keepsItsContract`.** The test runs against fakes everywhere, against the Credential Manager on the
  pipeline, and against the one of this computer with `KIRO_KEYCHAIN_TESTS=true`. It uses names of its own below
  `com.davils.kiro.test` and deletes them.
- **What the numbers of Windows and macOS mean** comes from their headers and is never guessed.

## Jobs

`Jobs` runs the jobs of an application with [kron](https://github.com/davils-com/kron) and builds no scheduler of its
own. These rules keep it fit for critical infrastructure:

- **The settings come before the first run.** The jobs are scheduled in `started { }`, once every addon started, so the
  settings of `jobs()` in `Config` apply before any job fires. A job the application describes and that is refused
  refuses the start, logged with its id and its `JobRefusal`; a job an addon contributes is refused, logged, published
  and degrades the health.
- **Every run is bounded.** The options of a job start at `defaultTimeout`, and an infinite timeout is refused. kron
  takes its `JobBuilder` as it is; `isPersistent` belongs to the definition, and options that change it are refused.
  A definition is checked on a stopped scheduler of kron before it is scheduled, so even a job in standby is checked.
- **Persistent jobs run in one instance at a time.** They run on a scheduler of their own that exists only while the
  instance holds the lock `state://jobs/jobs.lock`; their records lie next to it. An instance without the lock shows them
  in `Standby` and tries again every `standbyPoll`; one that loses the lock closes that scheduler at once, without
  draining, and never deletes a record it does not own. A closed scheduler waits up to two seconds for its cancelled
  runs before the lock is released. `Exclusivity` keeps the times of the lock file and gives the lock up once the file
  at its place is another one.
- **Every run passes `JobRuns`.** It counts the runs per `JobId`, over every placement of the job, so a job is placed
  only once no run of an earlier placement is left, unless its overlap is `Concurrent`. The `RunTicket` of a placement
  decides right before the action whether the run may start: not when the job was disabled, paused or cancelled or the
  shutdown began. kron never shows `Running` during a run, so `JobEntry` takes it from `JobRuns` and ignores that state.
- **A run of a persistent job leaves a mark.** `RunMarks` writes `state://jobs/<id>.run` before the action and deletes it
  after the run ended, never when the run was cut off. `JobRecords`, the store between kron and `KatalogRecordStorage`,
  turns a mark into one repetition, drops a record with the fingerprint of another trigger, and notices a record from
  the future. After every batch of placements the scheduler is reconciled, so that a time of an old clock or zone moves.
- **The administrator wins and fails closed.** A disabled job is never scheduled or is paused, refuses `resume` and
  `runNow`, and stays disabled while the settings are withdrawn. A changed trigger or timeout cancels the job and
  schedules it anew.
- **Storage never stops a job.** `KatalogRecordStorage` writes a record to a temporary file and moves it, never throws,
  reads at most what `RecordLimits` allows and reports a failure through the health and one record per job until it
  heals. A record that is not valid stays reported until the job ran, not only until the next record was written.
- **The shutdown drains the jobs before the first addon stops.** The task `com.davils.kiro.jobs.drain` in the phase
  `Drain` takes at most `drainTimeout` and half of what is left; it is the exception to "never in a task of the
  shutdown", because a run needs the addons it uses. The stop does the same when the addon is unloaded or rolled back,
  and releases the lock however it ends.
- **Nothing leaks.** Records, events and `toString` show ids, states, counts and the names of refusals and failures,
  never an action, a cron text of the settings or the message of an exception.

## Single instance

`Instance` keeps an application to one instance per user, host and installation and builds no transport of its own: the
lock is one of Katalog, the connection one of [konnect](https://github.com/davils-com/konnect). These rules keep it fit
for critical infrastructure:

- **The lock decides.** The instance that holds `state://instance/instance.lock`, on Linux with a hash of the machine id
  in its name, is the primary; a later start that finds it taken hands over and ends with the conclusion
  `instance.handoff` of Kaddon before any job or window. Its order comes from `requires` only: `FileSystem` and the
  application addon. Within its wave Kaddon starts addons in the order they are installed, so a later start still starts
  every addon placed before it: an addon that asks the person something or reaches outside in its start, such as
  `Secrets`, is installed after `Instance`, as the README shows.
- **`Config` starts after `Instance`.** The connector of `instance()` requires `Instance` and hands it an
  `InstanceSource`, with which `Instance` reads only its own settings, read-only and by the same layers, before the
  election. A later start therefore opens and moves no text of the application. What `Config` reads differently later
  degrades the health and applies from the next start on.
- **It fails closed.** A later start that cannot reach the primary within `handoffTimeout`, is refused or meets another
  protocol fails its start with a `HandoffException`; one that cannot take or check the lock does as well. It never
  becomes a second primary. While it waits it asks for the lock again, so that a start during the shutdown of the
  primary becomes the primary once the lock is free; a primary that shuts down leaves the mark `instance.ending`, for
  which a start waits longer than its timeout, but within the start timeout of Kaddon. Only in the browser, where a tab
  cannot end itself, does it stay as a secondary.
- **No handoff is lost.** The server is open before the own launch is handled. A handoff waits until the host runs, is
  closed without a verdict once the shutdown began, and is accepted when it is queued for the handlers, once per request id;
  the stop drains that queue. A start that left before its turn is not taken.
- **Everything from the connection is hostile.** Messages are length-prefixed frames of a fixed binary format, read by
  type and never polymorphically, bounded by `Limits` before they are read and within a read deadline, from at most four
  connections and ten handoffs a second. Only declared arguments, absolute normalized files and links of allowed schemes
  without a user pass; the policy may only make the bounds stricter.
- **Same user only.** The server admits and the client trusts only the current user; a process of another user, a
  squatted socket or a squatted pipe sees nothing.
- **A server that cannot bind degrades the health** and logs an error; the primary runs on without forwarding.
- **Nothing leaks.** Records, events and `toString` show roles, counts and the codes of `ForwardRejection`, never an
  argument, a file, a link or the activation token of the desktop.

## System events

`System` tells what the operating system or the browser does and lets addons hold it off, through
`kiro-platform-foreign` only. These rules keep it fit for critical infrastructure:

- **Deny inhibitors by default.** A kind of inhibitor is refused with `InhibitRefusal.Policy` unless the application
  allows it or the settings of `system()` name it; the policy replaces the kinds of the application and may only
  shorten `maxDuration`. Every inhibitor has a reason code and a timeout of at most `Limits.MAX_INHIBITION`, and ends
  on close, on timeout, when the policy withdraws it and in `stop`. Every grant, end and refusal is a `SystemAudit` and a
  log record with codes and counts only.
- **No silent gaps.** What a platform cannot tell or do is missing from `capabilities` and logged once at the start,
  never left out. The detector runs on every platform; a change it sees that the system claims to tell and did not
  degrades the health, and what both report within `Limits.DEDUPE_WINDOW` is handed out once.
- **Never JVM globals.** A zone and a locale are read natively and handed out as values; `TimeZone.setDefault`,
  `Locale.setDefault` and every other global of the process stay untouched, which only `Process` may change.
- **Everything the system hands over is untrusted.** Names are bounded by `Limits`, a signal of D-Bus counts only from
  the current owner of its service, the zone, the locale and the network are re-read from their service rather than
  taken from a signal, and every native callback runs contained.
- **Bounded waits.** The tasks before a sleep end within their budget and the deadline of the system, the hold of a
  shutdown within `Limits.SHUTDOWN_HOLD`; the release of a delay always runs, also when the addon stops. The hold of a
  shutdown outlives the addon and ends with the shutdown of the application, so the sources close only after it.
- **The platforms are interfaces with fakes.** Its logic is tested against `FakeMacosSystem`, `FakeWindowsSystem`,
  `FakeLinuxSystem`, `DbusMock` as the system bus and a fake page, the natives against the real systems on the pipeline
  and with `KIRO_SYSTEM_TESTS=true`.

## Autostart

`Autostart` starts a desktop application at the login of the user and builds no scheduler or launcher of its own. These
rules keep it fit for critical infrastructure:

- **The policy wins and fails closed.** The autostart is `enabled` of `policy://autostart.yaml`, else the wish of the
  user that `enable` and `disable` keep as `wish` in `config://autostart.yaml` through `LiveConfig.update` with
  `ConfigScope.User`, else `isEnabledByDefault`. `locked` counts only in the policy. `value` of Config tells no change
  of the origin alone, so the connector asks `isEnforced` every two seconds and before every `enable` and `disable`. A
  change against the policy is refused with `AutostartRefusal.Policy` or `Locked` and changes nothing. Without
  `install(Config) { autostart() }` the start is refused, because no wish could be kept.
- **The entry follows the wish.** It is read at the start, once every addon started, and at every change of the
  settings, and written or removed when it differs (`AutostartEvent.Repaired`). An entry of the application that points
  elsewhere is replaced or removed and audited (`AutostartEvent.Tampered`). An entry the user turned off in the system
  stays off unless the policy enables the autostart; one an administrator manages is `Managed` and never touched.
- **Only a trusted launcher is written.** The entry starts the `launcher` of the application with
  `Limits.AUTOSTART_ARGUMENT` of `Instance`; the addon never guesses the launcher. A launcher that is missing, no file or
  `.app` bundle, or that lies, also through a link, below the temporary directory or the downloads of the user is never
  written and breaks the autostart. It is checked with `Disk` of `katalog-files` only.
- **Files through the FileSystem addon only.** Launch agents and desktop entries are read, compared, written to a
  temporary file and moved, and deleted through `autostart://` of `FileSystem`, which belongs to this addon alone; at most
  `Limits.MAX_ENTRY_BYTES` are read. Natives go through `kiro-platform-foreign` only: `LoginItems`, `Registry`,
  `PackageIdentity` and the session bus.
- **No silent gaps.** What a platform cannot do is `AutostartState.Unsupported` with its reason, a failure is
  `AutostartState.Broken` and degrades the health. Logs and events show states and codes only, never a path, a name or a
  command line.
- **The platforms are interfaces with fakes.** Its logic is tested against `FakeLoginItems`, `FakeRegistry`,
  `FakePackageIdentity`, `DbusMock` as the session bus and a file system in memory; a real login item or Run value is
  never touched by a test. On macOS `KIRO_SYSTEM_TESTS=true` writes a launch agent into a temporary mount only.

## Transfer and notifications

- **What comes from outside is untrusted.** The clipboard and a drop are asked only for the formats of `Flavors`, never
  for a serialized object, and held to `Limits` of `kiro-ui-transfer`. HTML is handed on as text and never shown. An
  image is read out of its file, which `EncodedImages` asks for, after its header said how many pixels it has; the image
  the JDK makes of it is the last resort, because it is decoded before anything can be checked and, on macOS, scaled.
- **An object of the application never becomes bytes.** A `TransferKey` finds it by its name and its class, and the
  flavor that carries it has a class that cannot be serialized, so no other program can forge one; a test guards that.
- **No failure is swallowed.** The clipboard answers with an `Outcome`, a drop target calls `onRefuse`, a notification
  is refused with a `NotificationRefusal`. Nothing claims a copy the clipboard did not take, and what it takes after the
  time was over is taken off again.
- **Data of a drop is read while it is dropped**, because it is gone afterwards, and only in the forms the target takes.
  In a browser it comes from the DOM event, since Compose hands out the data of an earlier drag that was cancelled.
- **Dragging is never the only way.** A component that takes a drop takes the clipboard and the keyboard as well.
- **A notification of the system goes through `NotificationHost`** of `kiro-ui-window`. Linux is reached through D-Bus
  over a socket of the JDK, macOS and Windows through `kiro-platform-foreign`, and only with `--enable-native-access`.
  An obstacle leads to the tray and is logged once, never to an exception. `NotificationCenter` reaches the host only
  through its `HostGate`, which a stop closes before the host, and it remembers what a click means once the system took
  the notification.
- **The tray of Linux is a `StatusNotifierItem`**, never the one of AWT, which Wayland does not show. It speaks D-Bus
  through `DbusConnection` and registers with its unique name, so that a sandbox needs no name of its own. A menu whose
  entries change or move gets fresh ids, so that a late click hits nothing else; only a text that changes in its place
  keeps them. An entry whose place another one can take needs a `key`, which alone tells the two apart. Whether a tray
  is there is observed, never assumed.
- **A D-Bus connection ends with the scope that listens.** Reading blocks and ignores a cancellation, so a listener
  that does not close its socket keeps its scope, and its icon in the tray, until the process ends.
- **On macOS the bundle is checked before the notification center is touched**, which ends the process without one. An
  id alone proves nothing, because the launcher of the JetBrains Runtime has one.
- **Every native callback is contained**, because an exception that leaves one ends the process. What becomes of a toast
  is decided by `ToastReactions`, which knows no Windows and has a test. A toast carries a number, so that a late click
  on one that was replaced does nothing.
- **Signals are believed only from the service that answered** the notification, by its unique name on the bus.
- **Sending waits for no person.** `send` opens the question for the permission at most once in the scope of the addon
  and refuses while it is open; only `requestPermission` waits for the answer.
- **Nothing leaks.** No text, name of a file or tag of a notification reaches a log, an event or a `toString`.

## Keyboard and focus

- **A key starts an action only when it is certain which.** Two descriptions with the same keys refuse the start,
  checked for every `KeyPlatform` at once. In a running keymap the weight decides: a policy, a protected action, a
  change, a default; two of equal weight start neither. A shortcut that begins a sequence conflicts with it like the
  same keys. A policy and a protected action also win over the actions of a context, and a protected action never ends
  without keys: `KeymapResolver` gives it its defaults back, a finding included.
- **An action with `isPreemptive` waits for nothing in the window.** It is asked before a sequence that has begun and
  before the focused element. A page on Windows gives its keys up through `LocalHostKeys`; only the frame of a page in a
  browser comes before it.
- **No conflict is silent.** Each one is a `KeymapFinding`, logged once as a warning, published, counted and shown in
  `Keymap.findings`; one without a winner degrades the health. A new way to lose a binding gets a `FindingKind`.
- **The focused element goes first.** Shortcuts are handled on the way out, never in front of the element, except for an
  action described with `isPreemptive`, whose keys type nothing. A key that types a character, also through AltGr,
  Option or an input method, never starts an action in a text input; every text field carries `Modifier.textInput()`.
  A component leaves every key that is held with Control, Alt or Meta to the shortcuts, `KeyEvent.isChord`, unless the
  combination is its own and documented.
- **An empty last line is held in a browser.** Chrome and Safari name the end of the line before as the place of the
  cursor there, and Compose writes where the browser says. `PageFields` therefore ends the hidden field of Compose with
  one more newline. No test of this build reaches it, so type behind a Return in Chrome after every update of Compose.
- **Keys are never recorded.** Log, events and meters name the action that was started, never a key that was pressed.
  Only `ShortcutCapture` keeps keys, while a person records them, and every shortcut rests meanwhile. The recording
  ends with the focus of its element, so that no shortcut rests longer than a person can see.
- **The letter counts, not its place.** In a browser Compose reports the place of a key; `characterOf` reads the letter,
  so that Y and Z are right on every keyboard.
- **Handlers run contained, once at a time and under the roles of their action**, and a held key starts an action once.
- **What lies over a window says so.** A dialog places a `ShortcutLayer` or a `KeyCover`, because the menu bar of macOS
  starts its actions past the focus and the layers.
- **A menu bar gives back what it takes.** A drawn `Menubar` moves the focus to itself on Alt, F10 or a press, and calls
  `onLeave` once the user is done, which the `MenuBar` of the navigation answers with `ShortcutRunner.requestFocus`. A
  shortcut wins over a letter of the bar: `reservedLetters` keeps the letters of every shortcut with Alt from the menus,
  and Alt opens the bar only when no other key and no button of the mouse was pressed meanwhile. What stands beside a
  `ShortcutHost` and still acts in its window lies in a `ShortcutHostContent`.
- **A text field answers for itself.** A menu cuts, copies, pastes and undoes through `FocusScopeState.edit`, which asks
  the field what it offers: a field that hides its text gives nothing away, one that is only read changes nothing, and
  every change stays in its undo history. No component sends keys to itself or reads the clipboard for that. A field
  passes its state to `Modifier.textInput(state)`, or a menu offers no undo in it. The menu bar of macOS shows no keys
  for the `EditActions`, because the field and the menu would both take them.
- **The focus never goes dead.** A window, a page, a dialog and a `ShortcutScope` are a `focusScope`, which takes the
  focus when its focused element disappears or is disabled. A focusable component carries `focusAnchor()` in front of
  the modifier that makes it focusable, so that a scope can return to it; no component requests the focus for itself
  where `initialFocus()` says the same.
- **What is typed belongs to the record it was typed for.** A field that reports later than it is typed in holds its
  text in a `BoundDraft`, which drops it as soon as the value becomes another one than the field reported or the field
  is locked. A control that shows another record when it is chosen takes the focus through a `FocusGate` before it
  calls its owner, so that the field with the text reports first.
- **What a field shows is what it reads.** `NumberInput` and `DateInput` read what the language of the theme writes, for
  every locale of CLDR, and refuse the rest visibly instead of guessing. `NumberTextLocalesTest` and `DateTypingTest`
  check it for all of them.
- **A finger that scrolls changes nothing.** A control that follows the pointer waits with `awaitGrip` until a finger
  taps, moves along the control or, on a plane, moves where nothing scrolls. A mouse and a pen are followed from the press on.
- **A press beside every element takes the focus away.** `releaseFocusOnPress` does it for every `ChromeWindow`, so that
  a field takes over what was typed. A press that an element handles stays with the element; only the title bar, whose
  buttons take no focus, releases it with every press.
- **A page that comes takes the focus, a page that goes takes none**, and a back returns to the element that had it. A
  scope without an element of its own to focus hands the focus to the scope inside it, such as a tab to its page.

- **An item of a list has a key, not a place.** What a component keeps for an item, such as its focus, its highlight, its
  press, its measured size and its content, belongs to its `ItemKey`: `itemKeysOf` makes the keys from the values of the
  application, `ItemPlace` finds the place again when items come and go, `rememberPerItem` keeps an object per item and
  `key(...)` keeps its content. A scope whose items have no value takes a `key` and goes by the label without one.
- **A press acts once.** A key that confirms acts when it is released, on the item it was pressed on (`KeyPress`), and a
  held key acts once. A layer, a bar and a toast that leave take no input any more (`inputGate`).
- **A key that a component inside needs comes to it first.** A group handles its keys in `onKeyEvent`, not in
  `onPreviewKeyEvent`, unless it takes them from a text field on purpose.

## Accessibility

Kiro keeps the level AA of WCAG 2.2. `ACCESSIBILITY.md` states what is covered; a change that alters it changes the file.

- **Every control has a name and a role.** A control of a form calls `fieldControl`, so that a `Field` can name it. A
  control whose text is its value, such as a select, hands that value over, because a name hides the text.
- **What appears by itself is said with `announced`**, never with `liveRegion`: Compose hands live regions to a browser
  only. What opens over the page registers its title through `PaneTitle`. A highlight that moves without the focus is
  said by `HighlightAnnouncement`, and only when the keys moved it.
- **The interface scale changes the density**, once at the root in `ThemeProvider`. What goes to the system, such as the
  height of a title bar or the size of a window, is multiplied by it, and what the system draws itself is divided.
- **A size that holds a text grows with it.** Heights are minimums, `heightIn(min = style.height.scaledWithText())`;
  boxes, icons and widths use `scaledWithText`, a limit of lines `linesScaledWithText`. What is drawn as one picture is
  wrapped in `ZoomedWithText`.
- **A size that follows from content has a limit.** A measurement of Compose ends at 262,142 pixels, and at 32,766 when
  the other side is long too. Constraints that are computed go through `fittingConstraints`, a width or height taken from
  the content through `naturalWidth` and `naturalHeight` instead of `IntrinsicSize`, a text of the application in a
  container that asks for its size through `boundedNaturalSize`.
- **A number of the application can be no number.** A fraction and a value within a range go through `within` and
  `fraction`, a value of a chart through `readingOf`: what is not finite is a gap that shows a dash, never a zero.
- **A color that carries a text or a mark has enough contrast**, 4.5 to 1 and 3 to 1. Styles take `ringColor`,
  `outlineColor`, `inputTint`, `disabledAlpha` and `tintedDestructive` from `ThemeStyles.kt`, which also follow a strong
  contrast, instead of fading a role themselves. No text is faded to look secondary; it takes `content.subtle`.
- **The focus is visible.** A control without a ring of its own uses `focusOutline`. Nothing takes the focus without
  saying so, which `FocusVisibilityTest` finds: a text that can be selected stands in `SelectableContent`, never in the
  `SelectionContainer` of Compose, at which the Tab key stops and nobody sees it.
- **What scrolls also scrolls by the keyboard.** A `ScrollArea` or `LazyScrollArea` whose content is only read gets a
  `label`, which makes it a stop of the Tab key while it overflows. A bare `horizontalScroll` or `verticalScroll` around
  such a content leaves the keyboard outside.
- **The wishes of the system come through a `PreferenceSource`.** It never fails and never blocks the start; `null` says
  that the system does not tell them.
- **The gallery guards all of this.** Every demo is checked in five settings by the tests in `gallery/accessibility`, so
  a new component needs a demo that names its controls. A finding is fixed, never left out.

## Markdown

- **The specifications are the tests.** `SpecificationTest` runs every example of CommonMark 0.31.2 and of the additions
  of GitHub from `src/jvmUnitTest/resources/spec`. A change of the parser keeps all of them; none is skipped.
- **A growing text gives the same tree.** `Reading.append` reads only the blocks that can still change, and a line that
  has no end yet can change every block it touches. `ReadingTest` compares every way to cut a text with the tree of the
  whole text; add a sample there for new syntax.
- **Time in proportion to the text.** No `Regex`, no search that starts over: a scanner remembers what it did not find.
  `HostileTextTest` holds the texts that break other parsers, every kind of delimiter alone and inside every other; add
  one for each new kind. A limit counts what a text turns into, such as the cells a short row leaves out, for the whole
  document and before the work. Labels, names and ids of a text are keys of a `NameMap`, never of a map of strings,
  because the hash code of a string can be chosen by whoever writes the text.
- **Nothing runs and nothing loads.** Raw HTML is shown as its text except for `<br>`, a link counts only when
  `LinkPolicy` allows it, a picture comes only from the `ImageSource` of the application.
- **Text from outside is laid out in pieces.** The time a paragraph takes can grow with the square of its length: marks
  on one letter, joined letters, two directions. `textPiecesOf` and `LongText` of `kiro-ui-code` divide it, and
  everything that shows a text of any length uses them instead of `Text`.
- **Extensions see the public API only.** `MarkdownExtension` adds block syntax, inline syntax, transforms and views.
  Code of an extension that reads or chooses runs `isolated`; a failure shows the source. A module of Kiro that adds
  syntax uses the same API and is never named in `kiro-ui-markdown`.
- **Finished blocks stay.** `Rendering` reads the state, so a text that grows composes only its last block again.
- **The editor changes text, not trees.** `Formatting` and `ListContinuation` turn a text and a selection into a
  `TextEdit`, without Compose, and every command undoes itself when it is given twice.

## Formulas

- **The font is the source.** `kiro.glyphs` reads outlines, measures and constants from
  `src/commonMain/font/STIXTwoMath-Regular.otf` while the build runs; nothing generated is committed. A new symbol needs
  its character in `characters.txt`, its command in `TexSymbols` and, when a name helps, a text in the bundle `math`.
  `GlyphBookTest` compares every outline with what Skia reads from the same font.
- **Layout knows no Compose.** `MathLayout` turns a tree into boxes measured in em; only `FormulaDrawing` draws them.
  Every distance is a constant of the font or a named one of TeX, never a guess.
- **What is not understood is shown.** `FormulaParser` returns a `FormulaFailure` with its place; `Formula` and the
  extension show the source instead. `Limits` holds length, depth and size before any work, and `isDrawable` decides
  whether a window can draw the result.
- **Every formula can be heard.** `FormulaSpeech` covers each `MathNode`; a new one needs its words in every language.

## Diagrams

- **Three steps that know nothing of each other.** `DiagramReader` turns a text into a `DiagramModel`, `FlowPicture`
  and `SequencePicture` turn a model into a `Picture` of marks, and `DiagramDrawing` draws it. The first two know no
  Compose but its geometry, so their tests need no window.
- **The layout is bounded and repeatable.** `LevelLayout` turns circles, ranks, orders and places in fixed numbers of
  rounds. The same text gives the same picture; nothing is random. The readers count links and the levels they span
  before they create them, and `isDrawable` decides whether a window can draw the result.
- **What is not understood is shown.** `DiagramParser` returns a `DiagramFailure` with its place; `Diagram` and the
  extension show the source instead. Looks, classes and clicks of a text are read and left out: the theme decides.
- **Every diagram can be heard.** `DiagramSpeech` covers each model; a new kind needs its words in every language.

## Native functions

`kiro-platform-foreign` is the only way of every module into native code. It has two of them: `Foreign` over
`java.lang.foreign`, and the library in `jni/kiro_platform_foreign` with the bindings that call it over JNI.

- **What has an interface is called from the language of the system.** COM, WinRT and WebView2 are called in C++20,
  whose compiler takes the slots and ids from the headers of Windows, and every message of Objective-C passes the guard
  in Objective-C. None of them is ever called from Kotlin with numbers written by hand. A flat function of C, such as
  one of Win32, CoreFoundation, GStreamer or PulseAudio, stays in Kotlin with `Foreign`.
- **The library decides nothing.** Its functions take and return numbers, texts and arrays. What a value means, what
  comes next and what the user hears about a failure is decided in Kotlin, beside the binding and with a test, such as
  `FoundationFormat`, `SpeakerPlaces`, `TransportCommands` and `ToastReactions`.
- **No exception crosses a boundary.** A failure of Windows arrives as an `IllegalStateException` that tells its code
  only, such as `Windows failed with 0x803e0105`. A listener that native code calls contains what it throws.
- **Kotlin holds the number of an object in C++, never its address.** `Shelf` finds the object behind the number, so a
  call after `close`, also one from another thread, fails and never touches memory that was given back.
- **An exception of Objective-C becomes a failure of the message.** `ObjectiveGuard` catches it, `ObjectiveC` throws an
  `IllegalStateException` with the names of the exception and of the message, never with its reason, and logs it once.
  The guard is the second line: check the class of a value and `respondsToSelector:` before a message that not
  everything understands. It holds what is raised on the thread that called, below the guard. An exception that a
  framework raises on a thread of its own or in a block that libdispatch runs, an assertion and a bad address still end
  the process.
- **A message can fail anywhere, so nothing is left half done.** What was opened halfway is closed again with `builtOn`,
  also when the coroutine that waits for it was cancelled. `releaseAll` runs every step of a `close`, although one
  fails. A field is emptied before what it held is released.
- **Without the library a feature is absent.** Ask `NativeLibrary.isPresent` before the first call and answer as on a
  system that does not have the feature. Nothing loads the library without `--enable-native-access`, and on Linux there
  is none, only the helper of the web engine.
- **The names native code calls** stand in C++ and in `META-INF/proguard/kiro-platform-foreign.pro`. A new method that
  only native code calls gets a rule there; `KeepRulesTest` compares the rules with the code.
- **The library is hardened** by the files in `cmake/`: warnings are errors, so are the findings of clang-tidy on
  Windows and Linux, and Windows is built with MSVC only. The runners decide which clang-tidy that is, and a newer one
  knows more; `HeaderFilterRegex` makes every version look into our own headers.
- **On macOS `probe` runs with every build** and proves on the processor it was built for how messages are called and
  that an exception passes libffi. The guard itself is proven by `ObjectiveGuardTest`.
- **A callback never throws.** `Foreign.callback` makes each one: it contains what the code throws and answers with its
  `refusal`, because an exception that leaves a callback ends the process.
- **Objective-C runs inside `ObjectiveC.pooled`.** A thread of the JVM has no pool of its own, so what the system hands
  over on it would never be given back.
- **A handler the system hands over is called exactly once**, also when the answer fails.
- **Native code reads through `NativeBytes.serve`**, on a thread that is kept for it. It cannot be cancelled but ends
  without bytes, so it gets none any more some seconds after its caller was cancelled, or after half a minute of work
  without a result.
- **A unit test calls no restricted method.** Real calls belong into tests that run with `KIRO_SYSTEM_TESTS=true` and on
  the runners of macOS and Windows, such as `MacosSystemTest`, `ObjectiveGuardTest` and `WindowsTransportTest`.

## Audio

- **The content decides, not the name.** A decoder reads the first bytes of a `MediaSource`. The decoders of Kiro come
  first, the codecs of the operating system only for what Kiro does not read, and not at all with
  `isAskingSystem = false`. There is no FFmpeg and no decoder in native code of our own.
- **The system only gets what `MediaKind` knows.** GStreamer takes a list of addresses for a sound and loads it, so
  `decodebin` is told the kind with `sink-caps` and never finds it out itself. A new kind needs its first bytes, its
  caps and a line in `MediaKindTest`; `SystemCodecTest` proves that a list loads nothing.
- **Every number of a file is foreign.** A decoder checks a length, a count and an index against `Limits` before it
  reserves or reads, and ends in an `AudioFailure`. A sample that is no number never reaches a filter, which would keep
  it for good. `AttackTest` changes, cuts and repeats bytes of every format; add a sound there for a new one, and one to
  `ReferenceTest`, which compares with a reference decoder.
- **A head is only a head when its frame is whole.** Samples and pictures hold the marks of frames by chance. A seek
  in FLAC checks the sum of the frame, MP3 wants a second head behind a gap, and a tag is passed over by its size.
- **An early end is a failure.** A decoder that finds less than the head promised, foreign bytes for too long or another
  shape ends in `Damaged` or `Unsupported`, never as if the sound was over; else a conversion is short and nobody knows.
- **What is written has an end.** A small file can hold hours of silence, so a conversion stops at its `limit`.
- **Sound comes only from a `MediaSource`.** It is memory, a file of Katalog or a source of the application. Kiro opens
  no address.
- **One coroutine owns the player.** Every function of `AudioPlayer` sends a request to `PlayerEngine` and returns.
  `PlayerState` tells what came of it, and its position is what is heard, not what was written. A line that the browser
  holds back is `isHeld`: nothing counts as heard then.
- **Long work shares its thread.** `Breath` lets others run after two milliseconds, since a browser has only one
  thread. A loop over a whole sound needs it.
- **A line is a thin shell.** The bindings in `output/internal` hold calls and no decisions, and are marked as
  `@DavilsPlatformBinding`. What can be decided without a device, such as `FrameClock`, lies beside them with a test.
- **Media controls are a display.** `SessionClock` decides what is worth telling, `DisplayControls` cleans what a
  foreign file says and keeps failures of the system away. A new system needs only a `SessionDisplay`, whose `awaitLoss`
  ends when the place is gone for good; `MprisSession` connects again before that.
- **Tests with a device** run with `KIRO_SYSTEM_TESTS=true`, those of codecs and media controls also on the runners of
  macOS and Windows. Sound itself is not measured there, since a runner has no device.
- **The user interface stays in `kiro-ui-audio`.** `AudioPlayback` binds a player to `AudioPlayerState`; no composable
  opens a file or a device itself.

## Video

- **The system decodes, Kiro decides.** There is no decoder of our own and no FFmpeg. AVFoundation, Media Foundation
  and GStreamer are called through `kiro-platform-foreign` behind `RawVideo`; `CheckedDecoder` checks what they return.
  In the browser `WebStage` steers its own player. The rules of Audio about `MediaKind` and `MediaSource` hold here too.
- **A frame belongs to someone.** The memory of a frame comes from `FramePool`, which holds at most four of them, and
  goes back with `release`. Its pixels are only touched inside `read` or `draw`, which hold the frame for that long and
  return `null` once it was released.
- **The sound is the clock.** `Timekeeper` follows what is heard and falls back to the clock of the system. A late
  frame is left out and counted, never shown afterwards. While the sound is on its way to another place, the clock
  stays at that place and ignores what the sound still tells of the old one.
- **What a system tells wrongly, the file tells.** `FilmFacts` reads the few numbers the systems get wrong out of the
  headers of MP4 and Matroska: where the sound begins, how long a film in fragments lasts and the size without the
  rows a codec adds. It decodes nothing and reads a limited number of parts.
- **One coroutine owns the player,** as in Audio. Seeks of a slider overtake each other: `VideoEngine` goes to the
  newest place only.
- **Native code reads in pieces.** `NativeBytes` hands the bytes of a `MediaSource` to the system, and `lostAt` says
  that the source failed, so that a broken disk is `Unreadable` and not `Damaged`. Whatever a constructor opens is
  closed again when it fails halfway.
- **The visible part stays in `kiro-ui-media`.** `VideoSurface` draws the frame as a picture of Skia, in Compose.
- `KIRO_SYSTEM_TESTS=true` runs the tests with the real codecs. `SystemVideoTest` needs GStreamer with the plugins
  `base`, `good` and `libav` on Linux.

## Terminals

- `kiro-platform-terminal` knows no Compose, and `kiro-ui-terminal` knows no program and no control sequence. Only an
  application brings them together; sessions, tabs, profiles and settings are its own.
- **Everything a program says is untrusted.** An answer to a program holds fixed signs and numbers only, never a text it
  sent before. Every sequence, text, picture and history has a bound in `TerminalSettings`. Nothing of the input, the
  output, a command or a path goes into a log or a `toString`.
- A JVM must not fork. `PosixStarter` lets `posix_spawn` start the shell of the system in a session of its own, which
  opens the terminal and replaces itself with the program. `ShellSearch` starts nothing.

## Web pages

- `kiro-platform-web` knows no Compose, and Markdown knows no web view. An engine is a `WebDriver` behind a
  `DriverHost`: it asks the host before every navigation, permission and message, and decides nothing itself.
- **Everything a page says is untrusted.** Lengths are cut in `PageHost`, addresses are read by `WebAddress`, never by a
  text comparison. Who speaks is what the engine says, never what the page says. What the engine does not say, such as
  the frame that asks on Linux, counts against the page: `RemoteGate` then asks for everybody in it, and names nobody as
  the source of a navigation while another origin is there.
- **`ContentSecurity` turns the policy into the rules of a page**, for the files of the application, for the frame of a
  browser and for foreign pages on Windows; `ContentFilter` turns it into the filter of WebKit. A new way out of a page
  needs a line in the `NAMING` of `HostilePageTest`, which counts the visits of a server nobody may reach.
- **Files go to pages of the application only.** `PageFiles` hands out four at a time and keeps a lane free for the next
  document, so a page whose files hang never holds up the one after it. A file the engine asks for while no page of the
  application is there is refused.
- **On macOS every press goes to Compose first.** `NativeSurface` gives it to the page with `NativeView.replay` when
  nothing lies over it, with the time of the press: `PressLog` finds the one that is meant, for a second press may be
  there already. Never let `hitTest:` hand a press to the page by a state that Compose set earlier.
- **What changes the view is never dropped.** `MainThread.insist` is for the view and for answers, `MainThread.post`
  only for messages to the page.
- **One page, several places.** `PagePlaces` knows where a page is shown. Only the place that came last moves it, reads
  its pictures and gives it the keyboard, and only the last one to go takes it out of the window.
- **Keys of a page come back through Compose.** The view of AWT hands keys with Command to nobody below it, so
  `NativeKeys` claims them for the page and calls `NativeView.edit` for the ones that edit.
- **In a browser the frame inherits its visibility.** Compose hides the element around a page that scrolled away, and a
  frame that says `visible` itself would stay on the screen.
- `WebKitTree` puts the page into the accessibility tree of the window, for AWT leaves native views out. Each class of a
  window gets a method of its own that knows its superclass.
- **Functions Apple does not document** are asked for before they are used, and their absence never opens anything.
  SECURITY.md names each of them; a new one is agreed on with a maintainer first. `WebKitDelegateTest` fails when WebKit
  learns a question for a permission that nobody answers.
- **Linux and Windows speak one protocol.** `RemoteDriver` sends a `RemoteCommand` and hears a `RemoteEvent`. On Linux
  the other side is a helper process with GTK and WebKitGTK, on Windows a library with WebView2 inside the JVM. A new
  command or event is added on both sides, with its limit. What the other side says is as foreign as the page:
  `RemoteReader` checks every length, and a message that does not fit ends the page.
- **The native code of the engines** lies in `src/linux` and `src/windows/web` of the native library, see Native
  functions. It holds no decisions: what is allowed, the policy in Kotlin says. An answer that does not come is a
  refusal, and every question of an engine is answered exactly once.
- **Every search and every menu has a number.** An answer that comes late belongs to the one it was asked for and to no
  other.
- **The helper of Linux** runs with GLib 2.70: `HardeningLinux.cmake` holds the calls to that version. It starts from
  sealed memory and never from a file, with the variables of `HelperEnvironment` only. Its pictures come through
  shared memory that is sealed against shrinking. It opens nothing when the sandbox of WebKit does not start.
- **On Windows the policy is written into the page.** WebView2 asks about requests, not about sockets, redirects and
  workers. `PolicyScript` therefore runs before every script and puts the rules into the document, with functions it
  kept before the page could change them. Its messages carry a secret of the view that no script of the page sees,
  because WebView2 does not tell a document its server shut off from one it did not. A `Browser` outlives the
  apartment of its thread, because WebView2 answers late.
- `KIRO_SYSTEM_TESTS=true` runs the tests against the real engine, as the runners of macOS and Windows always do. The
  view in a window needs a look by hand: the overlay, the first click without a move, Tab in and out.

## Translations

A text that is wrong or missing is an error of the build, never a surprise for a user.

- **The source language decides.** A bundle is a folder with one YAML file per language below `translations`, its texts
  are MessageFormat 2 of LDML 48.2. The file of the source language defines the keys, the variables and their types; a
  comment in it becomes KDoc. Every other language has the same keys, a dialect only those that differ.
- **A translation counts once it was reviewed.** `translations.lock` records the source text each translation was
  compared with. When that text changes, `kiroTranslationsCheck` fails until somebody compared the translation and ran
  `kiroTranslationsReview`, which is never run to silence the check. A language nobody reviewed yet is a `draft`.
- **The languages of Kiro** are English and German, and French, Spanish, Italian, Dutch, Polish, Turkish and Arabic as
  drafts. An application shows a draft only with `isDraftAllowed`. A draft loses that mark only when a person who
  speaks the language reviewed it.
- **Everything is code.** An application parses no text and loads no file while it runs, and every language lies in the
  program. The compiler has no network, limits the size and the depth of what it reads, refuses invisible and
  bidirectional characters and writes every text as an escaped literal. Equal input gives equal output.
- **A `Message` is a value** that becomes text where it is shown, so that titles, menus and trays follow the language. A
  log, an event and a `toString` show its id and never its arguments.
- **Values are isolated** from the direction of the text around them, only where the directions could mix.
- **The data is pinned.** CLDR comes as an archive with its checksum, the registry of IANA lies in
  `kiro-translation-data` and changes only through its task `updateLanguageData`, which refuses one that is older,
  incomplete or lacks a subtag. `kiro.language-standards` watches both, the RFCs and the test suite. A new edition is
  reported and breaks nothing; vendored cases that were changed fail the gate, which is why that module alone fails
  from HIGH on.
- **The browser calls nobody.** Compose loads missing fonts from Google unless it is told otherwise; `browser { }` turns
  that off, and `fallbackFonts` names another source. Only the gallery uses the one of Google.
- **The formats agree with ICU.** The tests compare them with ICU4J for every locale of CLDR. An exception is a list in
  the test with its reason, never a wider comparison.

## Controllers

Behind every page, window and splash screen stands a `Controller` of `kiro-application-core`. These rules are binding.

- **It has one life with two functions.** `onStart` begins its work, `onStop` ends it, and both are `suspend`. The work
  in between runs with `launch` and `observe`. Whoever shows a controller owns its life through `ControllerLifetime`:
  the navigation for pages and windows, the addon Desktop for the splash screen, `runController` in a test. Nothing
  else starts or stops one, and one that was used is refused.
- **No `init` block and no scope.** A controller gets what it works with through its constructor, which only keeps it.
  `launch` fails before the start, no context hands out a scope, and `ArchitectureCheck` reports both.
- **The start holds nobody up, the stop is complete.** `onStart` runs undispatched up to its first suspension, so what
  is there at once is on the first frame; the page never waits for the rest. `onStop` runs to its end within
  `Timeouts.close`, after the handlers of `onClose` and before the scope is cancelled.
- **State is a `ControllerState`.** A `StatefulController` alone changes its state, with `update`, `updateIf`, `reset`
  and `observe`, each in one atomic step. All of them are `protected`: a page reads `state` and calls functions.
  `NoController` says that there is neither.
- **No failure is silent.** `onStart`, `onStop` and launched work run contained. The owner reports their failures and
  the other work goes on; a foreign cancellation counts as a failure.
- **No Compose in a controller.** `kiro-application-core` has no Compose, and a controller runs in a test without a
  window.

## Layers

`core.domain` and `core.data` hold the types an application builds its layers from. The types make the compiler refuse
what is wrong, and `ArchitectureCheck` of `kiro-application-testing` refuses in a test what the compiler cannot see.
Both are binding for every application of Davils on Kiro.

| Package of the application | Type | May know |
|---|---|---|
| `data.dto` | `DataTransferObject` | nothing else |
| `data.source` | an interface that is a `DataSource` | `data.dto` |
| `data.service` | `Service`, with its helpers | `data.source`, `data.dto`, `infrastructure` |
| `data.mock` | `Mock`, used by tests and by `app.module` | `data.source`, `data.dto` |
| `data.mapper` | `Mapper`, `ToDomainMapper` or `ToDtoMapper` | `data.dto`, `domain.model` |
| `data.repository` | `Repository<S>`, with the interface of its source | `data.source`, `data.mapper`, `data.dto`, `domain.model` |
| `domain.model` | `DomainModel` | nothing else |
| `domain.usecase` | `UseCase` or `WatchUseCase`, one per action | `data.repository`, `domain.model` |
| `infrastructure` | code without a topic of its own | nothing else |
| `presentation` | pages, `Controller` and `ControllerState` | `domain`, `infrastructure` |
| `app` | the wiring, the only place that names a service | everything but `data.mock`, which only `app.module` knows |

- **The types stay small.** They hold no logic beyond the mapping of lists, know no format and no library, and gain a
  function only when every application needs it.
- **A value that changes is a `LiveValue`** from the repository to the controller: `current()` for the first state and
  `changes` for `observe`. It lives in `domain`, because use cases return it.
- **The table stands in three places**, here, in the KDoc of `ArchitectureCheck` and in its internal `Layer`. A change
  of one changes all three.

## Navigation

`Navigation` is one addon and one module. Its engine decides, its user interface only draws what the engine decided.

- **Routes and destinations are top-level values.** A `Route` is a class with `equals`, `hashCode` and a `toString`
  without its values, or an object. A `Destination` is a top-level value made with `destination`, with a unique id,
  an explicit path and its `presentation`, and it carries its `content { }`; window kinds and menu keys are
  top-level values as well. Other addons contribute through the extension points `Destinations`, `WindowKinds`,
  `MenuEntries` and `Themes` while they run.
- **A theme of a person is a `ColorScheme`**, which names colors and nothing else. `ThemeLists` alone decides which of
  them count and for which of the two appearances, and a high contrast of the system always wins over one.
- **A controller is a `Controller`**, as the section Controllers says. `Destination`, `WindowKind` and the splash screen
  are bounded to it. Never widen the bound to `Any`, and never pass a router, a context or a value as a controller. A
  factory runs contained, before the stack changes or the first page of the window is created.
- **Limits before work.** Every input that grows, from the depth of a stack to the windows, the pending operations,
  the guards, the length of a link and the size of a snapshot, is checked against `Limits` before anything is done
  with it, and a description that breaks one is refused with a code of `ViolationCodes`.
- **Guards run contained and fail closed.** A route guard, a leave guard, a close handler, an interceptor of the
  pipelines and the store run under the timeouts of `Timeouts`; one that throws, hangs or answers late denies, and its
  message never reaches a log.
- **No contained failure is silent.** What code of the application throws inside the navigation goes through
  `NavigationObserver.contained` or its neighbours to the log and to `context.failures`, with an origin of the kind
  `navigation`; a timeout is logged only, and a call that runs on every refresh, such as a title or a badge, is
  reported only, because the failure handler protects itself against storms.
- **One operation at a time.** The operations of a window run through a serial queue of at most `MAX_PENDING` entries,
  and a navigation is a transaction: the guards and the pipeline decide first, then the new stack is committed in one
  step, or nothing changes. A full stack is refused, or with `StackOverflow.DropOldest` its oldest entries above the
  first close by force.
- **The engine may close by force.** When the roles of the principal no longer allow an entry, when a condition of
  `redirectWhen` holds or when an addon withdraws its destinations, the affected entries close by force with
  `LeaveReason.Revoked`, `Condition` or `Withdrawn`, past their leave guards, and the window falls back to its start
  page or to the fallback.
- **The router enforces a hold, the widgets only show it.** While a condition with `isHolding` is true, `Admitted`,
  the redirects of the guards, the start pages, the links and `MenuTree` all ask the one `Holding` of the window, from
  the moment the condition changes and not from when its page is open. A new way to open a page or to start an action
  goes through `Transitions` or `MenuTree.run`, so that it cannot forget the hold.
- **What belonged to a person ends with that person.** A change of the principal clears the forward history and ends the
  running and the waiting requests.
- **A question holds back its window only.** Openings wait per window kind in `OpeningQueue`, bounded by
  `MAX_WAITING_OPENINGS`, and share one lane only where the platform has a single window. `closeAll` asks again until a
  round brings no new question, because the other windows stay usable meanwhile.
- **An action of a menu runs in the scope of the navigation**, through `MenuRuns`, whoever started it. What still runs a
  second after the stop is cancelled and logged.
- **A stop saves only what a start restored.** A start that failed keeps the snapshot of the store.
- **Nothing leaks.** `toString`, events, meters, spans and log records show ids, counts and states, never a route, a
  link, a title, a parameter or the message of an exception.
- **The shell sees interfaces only.** A `Shell` and the widgets get the `WindowHandle`, the `PageRouter` and the
  `MenuTree` of their window, never an implementation, and a test renders them with the doubles of
  `kiro-application-testing`.
- **The navigation reads and writes no file.** A snapshot is text of a versioned format that a `SnapshotStore` keeps,
  the one of `Config` or the application's own; a reader refuses what it does not understand and still reads the older
  versions. The geometry of a window is what the host reported, stored as it was and restored onto a screen that is
  still there.
- **Where a window opens and whether that is kept belongs to its kind.** `WindowOrigin` and `WindowMemory` are settings
  of a `windowKind`. By default a window of another kind than the main one, the first of `windows(...)`, opens in the
  middle of the window that had the focus, and `WindowRouterImpl` refuses its geometry, so that nothing records or
  restores it. `ChildPlaces` puts it there each time it opens. `WindowPlaces` holds the kept places by the id of the
  kind, beyond the life of a window. `WindowMemory.Size` keeps the size and whether the window fills the screen, never the
  place: `WindowOrigin` still decides that. A `store { }` of the kind is a `WindowStore` of the application for one
  window, chosen by its controller; `GeometryKeeper` asks it before the window opens and saves after half a second of
  rest and when the window closes, and never what the window merely opened with. `WindowRescue` and `isFitted` decide what becomes of a kept place on other screens;
  only the desktop renderer knows the screens, so the check happens there, each time a window opens.
- **Windows close together before the first one is gone.** `WindowClosing` of a kind names the windows that go with one;
  `Farewell` asks all of them and closes none when one refuses. Never close the others after a window has closed: the
  question would come from an application whose window is already gone.
- **A workspace owns its views, a window only draws them.** `workspace { }` of a window kind gives its windows a
  `Workspace`. Each view has pages of its own and lives in the window it belongs to, whatever draws it: a tab that moves
  to a window of its own keeps its controller, its history and its questions. A popped-out window is a `PartWindow`, a
  real `WindowHandle` that belongs to its owner, counts against `MAX_WINDOWS` and closes with it.
- **One window draws a view at a time.** The one that lets go saves what `rememberSaveable` holds, and only then the next
  one takes over. Compose never cleans up movable content that was removed from a window right before the window closed,
  so a `DockArea` whose window is gone from the layout keeps drawing what it last had until its host closes it, and an
  area that ends lets go of everything it still holds. Keep both, or a tab stays empty after its window comes back.
- **`DockLayout` is the only truth about where a view is.** `Workspace.change` takes a function from layout to layout and
  refuses one that would lose or invent a view. The menu, the links and the router open and focus tabs through
  `WorkspacePages`; no second place decides where a page goes.
- **`DockRules` say what a view may do, and the layout keeps them.** By default a tool window never becomes a tab, and a
  window of its own holds one view and shows no tabs. `move` returns the same layout when they forbid it, so the areas
  to drop on, the menus and the shortcuts follow by themselves: ask `allows`, never check a tool window by hand. The
  edges a tool window may lie at are the `limits` of the layout, which `settle` renews at every start and no text keeps.
  A layout that was kept under other rules is changed by `ruled` when it is loaded, without losing a view.
- **A tool window moves as a whole, its content stands still.** Opening and closing is one share per edge in `Reveal`,
  read while measuring, so nothing recomposes: the panel keeps its full size and is cut off at its edge. One that takes
  the place of another one or goes elsewhere changes at once, since a view is drawn only in one place. Never add a
  transition to the content for the same change.
- **A saved workspace never keeps a window from opening.** `WorkspaceStore` keeps a `WorkspaceRecord`, shortly after a
  change and before the window closes. The application writes it, such as with Konfig. The record is flat, so that
  no depth of splits reaches the limit of a text. One that says nonsense goes to `refused`, and the window opens with the
  default layout. `WorkspaceRecord.parse` still reads the text `kiro-workspace 1` of before. A view whose destination nobody declares yet keeps its place as `Missing` and is filled as
  soon as an addon brings it, and an addon that leaves turns its views into `Missing` and releases its classes.
- **A failure belongs to one view.** `Workspace.culpritOf` names the view that was composed, measured or drawn when the
  content of a window failed, `fail` closes only that one, and `WindowRecovery.Rebuild` brings the window back. Each view
  that fails takes one of the `rebuilds` of `failure`, so an application with views of others allows more of them. The
  others keep what `rememberSaveable` holds. What a plain `remember` holds is gone after a move to another window as
  well, so a page keeps its state in its controller or in `rememberSaveable`.
- **The history of the browser follows the window.** A new page is a new entry, a replaced page the same entry, the
  back and forward buttons go through the leave guards and an address that a guard keeps is restored. Every page gets
  an entry of its own, also when several open at once, and no entry is written while a step of the browser is still
  pending. A browser may refuse a change: `BrowserApi` says so, the position moves only after a success, and the address
  follows with a retry, so that the window never waits for it. A web application is served with a fallback of every path to `index.html`, `.wasm` as
  `application/wasm` and a `<base href>` that matches the `basePath` of `WebWindow` and `WebWindowPlatform`.

## Gallery

- Every component has a demo in `kiro-gallery/src/commonMain/kotlin/com/davils/kiro/gallery/demo`, named `<Name>Demo.kt`
  and listed in `Demos.kt`. A demo of `kiro-ui-window` lives in the same package under `src/jvmMain` and is listed in
  `PlatformDemos.jvm.kt`. The gallery shows the source of that file, so a demo is written to be read: short, with
  the values a user would write.
- **A page is what a thing does, not one component.** Components that do the same job share a page, such as the sheet
  and the drawer or the menus, and a page shows several examples: the variants, the sizes, the states and one
  composition. Each example is a `DemoSection` with a file of its own; its name starts with the component, is unique
  in the gallery and gives the file, such as `Button Sizes` and `ButtonSizesDemo.kt`, and its title is what the page
  shows, such as `Sizes`.
- Every example is shown as it looks and as code on two tabs, with its file, a button that copies the code and one that
  starts the example anew.
- The gallery runs with `./gradlew :kiro-gallery:run` on the desktop and is built for the browser with
  `./gradlew :kiro-gallery:wasmJsBrowserDistribution`. A program that is packed inside of this build, such as with
  `createDistributable`, comes without the native library, because only the published modules name its artifacts.

## Public API

As in Kore: the `api/*.api` dumps are the contract, recorded with `./gradlew kreateApiDump`, checked by
`kreateApiCheck` and `kreateApiSemverCheck`, with a `CHANGELOG.md` entry for every deliberate change.

## Releases and Git

As in Kore: the version lives in `gradle.properties` only, a release is a tag without a `v` on `main`, snapshots and
releases go to `repo.davils.com`. Work on `develop`, Conventional Commits in English with the module as scope, such as
`feat(components): ...`, small commits, commit only when asked, no `Co-Authored-By` trailer and no other attribution
to tools or AI assistants.
