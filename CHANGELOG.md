# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Unreleased

### Added

- **The `Autostart` addon in `kiro-application-addon-autostart`**, on the JVM only, which starts a desktop application
  at the login of the user. `AutostartControl` tells the `state` and keeps the wish of the user with `enable` and
  `disable` in `config://autostart.yaml`; the policy `policy://autostart.yaml` of `autostart()` in `Config` wins with
  `enabled` and `locked`. The entry, a login item through `SMAppService` or a launch agent on macOS, the Run key of the
  user on Windows, an XDG autostart entry or the background portal of Flatpak on Linux, is reconciled at every start and
  every change of the settings, repaired, replaced when it points elsewhere and audited, written only for a trusted
  launcher with `--kiro-autostart`, and published as `AutostartEvent` on `kiro.autostart` with codes only.
- **Login items, package identity and the convention `kiro.jvm-serialization-library`.** `kiro-platform-foreign` adds
  `LoginItems` with `ServiceManagement` and `FakeLoginItems`, `PackageIdentity` with `WindowsPackageIdentity` and
  `FakePackageIdentity`, and `ObjectiveC.flag` for messages that answer with a `BOOL`; `build-logic` adds
  `kiro.jvm-serialization-library` for a plain JVM module with settings.
- **The theme of Kiro in `kiro-ui-core`.** Color roles with light and dark schemes, typography with the bundled
  variable fonts Inter, Archivo and Geist Mono, radii, spacing, border widths, elevation, motion, the focus ring, icon
  tokens and the `ComponentStyles` registry, through which a theme replaces or changes the style of every component.
- **The Lucide icons in `kiro-ui-icons`.** Every icon of Lucide 1.94.0 that is not deprecated, generated from its SVG
  by the build, with the `Icon` composable and a catalog for search.
- **The components of Kiro in `kiro-ui-components`**, migrated from the user interface of Kide to Compose
  Multiplatform for the JVM and WebAssembly, without Material.
- **The audio players of Kiro in `kiro-ui-audio`**, migrated from the media components of Kide: `AudioPlayerBar`,
  `AudioPlayerCard`, `AudioPlayerFull` and `AudioPlayerMini` as separate components with a style each, sharing the
  `AudioPlayerState`, the controls and their `AudioControlsStyle`, tinted by the cover of the track.
- **The audio visualizers of Kiro in `kiro-ui-audio`**, modeled on the panels of editing programs and on the
  visualizers of desktops. They only show values: the caller measures, smooths and holds them, and Kiro decodes, plays
  and analyzes nothing. The values arrive as `AudioLevels`, `AudioSpectrum`, `AudioScope` and `WaveformPeaks` over
  `Samples`, `Decibels`, `DecibelRange` and `FrequencyRange`.
  - Meters: `LevelMeter` with zones, peak hold, clip indicators, a scale and readouts, upright or lying, continuous or
    segmented, and `CorrelationMeter`.
  - Scopes: `Goniometer` with dots or lines on a round or square grid, and `Oscilloscope`, overlaid or split.
  - Analyzers: `SpectrumAnalyzer` with a logarithmic grid, smooth, linear or stepped curves, held peaks and a
    crosshair, and `Spectrogram`, a scrolling heat map over a `SpectrogramState`.
  - Desktop visualizers: `SpectrumBars` with peak caps, blocks, a reflection and a centered baseline,
    `RadialSpectrum` around a content of its own that pulses with the lowest band, and `SpectrumWave` in layers.
  - Timeline: `Waveform` that seeks, and the clips of an editing program, `AudioClip`, `ClipTrack`, `TimeRuler` and
    `ClipTimeline`, which ask through `TimelineAction` to select, move, trim, fade, change the gain of a clip, seek,
    scroll, zoom and switch mute, solo and record of a track, carried out by `TimelineState`.
- **The clipboard and drag and drop in `kiro-ui-transfer`**, on the JVM and on WebAssembly:
  - `TransferContent` holds one content as text, HTML, links, an image, files and objects of the application under a
    typed `TransferKey`, which never leave the application.
  - `TransferClipboard` reads, writes and empties the clipboard and says why it could not, with `hold` for secrets that
    the history of the clipboard is asked to leave out and that are taken off after their time.
  - `Modifier.dragSource` and `Modifier.dropTarget` within a window, between windows and with other programs, with the
    action the person chose and a `DropTargetState` to show it.
  - What comes from outside is held to `Limits` and never deserialized.
- **The addon `Secrets` in `kiro-application-addon-secret`.** Passwords, tokens and keys in one file that Krypt
  encrypts, with the root key in the keychain of macOS, the Credential Manager of Windows, the Secret Service of a Linux
  desktop, behind a passphrase, in WebCrypto or in a key service of the application.
  - `SecretVault` writes, lends and deletes secrets and destroys what it lent; `VaultMaintenance` replaces the keys and
    the passphrase, accepts a restored file, resets the vault and checks the audit trail.
  - A file that was changed or is older than the keychain remembers is refused. The keys leave the memory after a time
    without an access, and every access is recorded in a chained and sealed audit trail.
  - `secretVault()` in the block of `Config` resolves `${secret:database/password}`.
  - `ApplicationPassphrases` in `kiro-application-core` lets an addon ask for a passphrase; `Desktop` shows a window for
    it, also while the application starts, through the new `ApplicationDialogs` of `Navigation`.
  - `KeychainMock` and `PassphrasePromptMock` in `kiro-application-testing`.
- **The addon `Jobs` in `kiro-application-addon-job`.** Recurring, delayed and one-time jobs of an application with
  kron 2.0.1, on the JVM and on WebAssembly.
  - `jobDefinition` and `job(…)` of `JobsBuilder` describe a job with the options of kron and an action that sees its
    `JobScope`; `JobDefinitions` lets other addons contribute jobs while they run.
  - Every run has a timeout, `defaultTimeout` unless the job names one; an infinite one is refused.
  - Persistent jobs keep their records in `state://jobs` and run in one instance of the application at a time behind a
    lock of the file system; another instance waits in standby and takes over.
  - `jobs()` in the block of `Config` lets an administrator enable, disable and reschedule a job and change its timeout,
    with the policy above everything.
  - `JobBoard` and `JobHandle` show and steer the jobs and answer a refusal as a `JobResult`; `JobsEvent` on
    `kiro.jobs`, the meters and spans of kron and the health tell what happens.
- **The addon `Instance` in `kiro-application-addon-instance`.** One instance of an application per user, host and
  installation, elected by the lock `state://instance/instance.lock`:
  - The running instance hands the declared arguments, absolute files and links of allowed schemes of its own start to
    the activations, as `Launch` or with `--kiro-autostart` as `Autostart`, and opens a local server with konnect that
    only the same user reaches.
  - A later start hands its arguments, files, links and the activation token of the desktop over a length-prefixed
    binary protocol and ends with the conclusion `instance.handoff`; when the running instance does not answer within
    `handoffTimeout`, refuses or speaks another protocol, its start fails closed with a `HandoffException`.
  - Everything that comes over the connection is bounded by `Limits` and checked; a refusal is a `ForwardRejection`.
  - `install(Config) { instance() }` lets an administrator switch the mode, disable the forwarding, allow fewer schemes
    and make every limit stricter.
  - In the browser a Web Lock elects the leading tab and a `BroadcastChannel` carries the address of a later one.
  - `InstanceEvent` on `kiro.instance`, two meters and the health tell what happens.
- **The addon `System` in `kiro-application-addon-system`.** What the operating system or the browser does, as
  `SystemEvent` through `SystemSession.events` and on `kiro.system`: `Suspending` with its deadline, `Resumed`,
  `ScreenLocked`, `ScreenUnlocked`, `SessionActive`, `SessionInactive`, `ConnectivityChanged`, `ClockJumped`,
  `TimeZoneChanged`, `LocaleChanged` and `ShutdownPending`, each with its `EventSource` and the instant it was observed.
  - macOS through IOKit, the notification centers and `nw_path_monitor`; Windows through a top-level message window,
    the changes of the session, suspend and resume and the hints about the network; Linux through logind,
    NetworkManager, timedated and localed on the system bus and `timerfd`; the browser through the Page Lifecycle,
    `online`, `navigator.connection`, `languagechange`, `visibilitychange` and `pagehide`.
  - `SystemSession.capabilities` names exactly what the platform tells and does; what is missing is logged once.
  - A detector compares the clock of the application with its monotonic time source on every platform, reports a jump
    or a sleep the system did not tell, suppresses what the system told within ten seconds and degrades the health when
    the system claims an event and stays silent.
  - A zone and a locale are read from the system itself; the defaults of the JVM are never changed.
  - Inhibitors of the kinds `Sleep`, `Idle`, `Shutdown` and `Display` with a reason code and a mandatory timeout, denied
    unless the application or the settings allow them, ended on close, on timeout, when the settings withdraw them and
    when the addon stops; `SystemAudit` on `kiro.system.audit` and the log record every grant, end and refusal.
  - `SuspendTasks` lets addons run bounded work before the system sleeps, within the deadline of macOS and the delay
    inhibitor of logind; an overrun is cancelled and audited.
  - `ShutdownPending` starts the shutdown of the application; Windows and logind are asked to wait for it at most
    `Limits.SHUTDOWN_HOLD`.
  - `install(Config) { system() }` lets an administrator allow kinds of inhibitors, shorten their longest duration, tune
    the detector and switch kinds of events off.
- **`Jobs` follows the clock of the system.** With the addon `System` installed, a sleep and a jump of the clock
  reconcile every scheduler through `Scheduler.reconcile` of kron 2.1.0, and a new time zone does as well while neither
  the application nor the settings name a zone. `keepsAwake` of `JobDefinitionBuilder` holds an inhibitor of the kind
  `Sleep` while a run runs, as far as the policy allows; a refusal is logged and the job still runs.
- **`Translation` follows the languages of the system.** With the addon `System` installed, a change of the languages or
  the region of the system renegotiates the language while the application follows the system.
- **The readings of the system in `kiro-platform-foreign`.** `MacosSystem` and `WindowsSystem` read the time zone and
  the languages of the system anew, `SystemLocale`, and macOS follows the path of the network with `NetworkPath` and
  `PathStatus`; Windows names its zone as IANA does through the ICU it ships.
- **Activations in `Navigation`.** On the desktop the navigation opens the links and files of every activation through
  its links and `openFiles`, and brings a window to the front on a handoff with `Handoff.Show`; a link that macOS opens
  with a scheme that `Instance` does not allow is refused with the new `LinkRefusal.DisallowedScheme`.
- **`kiro-platform-foreign`** holds the native calls and the session bus that the windows and the secrets share. It is
  internal to Kiro. It is also the native foundation of the coming addons for a single instance, the events of the
  system and the start with the session:
  - On macOS `ObjectiveC` and `CoreFoundation`, moved here from the windows and the secrets, a `DispatchQueue`, a
    `RunLoopThread` that runs `CFRunLoopRun` apart from AWT, and `CocoaSystem` for the power management of IOKit,
    assertions that keep the system awake and observers of the workspace, local and distributed notifications.
  - On Windows `WindowsRegistry`, which reads, writes and deletes texts, numbers and bytes below `HKEY_CURRENT_USER` and
    only reads `HKEY_LOCAL_MACHINE`; a `MessageWindow` with a thread and a message loop of its own; and `Win32System`
    for the changes of the session, suspend and resume, power requests with a reason, the reason that holds up the
    shutdown, the hints about the network and the foreground of another process.
  - On Linux the system bus, `DbusAddress.system`, the name of an error, the types `o`, `x`, `t`, `h`, structures and
    `a{sv}` in any nesting, file descriptors that travel through a socket of the C library and are closed by whoever
    holds them, the jumps of the wall clock through `timerfd`, and `Flatpak`, which tells whether the process runs in
    a sandbox.
  - Each system sits behind an interface with a fake for tests, `MacosSystem`, `WindowsSystem`, `LinuxSystem` and
    `Registry`, and `DbusMock` also acts as the system bus and passes descriptors.
- **Activations in `kiro-application-core`.** `kiro(arguments = args) { }` keeps the arguments of `main` as
  `Application.arguments`; more or longer ones than `Limits` allows refuse the description with
  `ViolationCodes.UNBOUNDED_ARGUMENTS`, and they never appear in a report or a log.
  - `Activation` is a reason for the application to act, from its own start, a later start that handed over, the
    operating system or the autostart, with arguments, files and links bounded by `Limits` when it is made; its
    `toString` shows only counts.
  - Handlers extend `ApplicationActivations` and see every activation in the order it came. `Activations`, the
    application addon, holds the `launch` and hands a new activation to them with `activate`, holds up to 16 while no
    handler is there and refuses more or after the stop; a handler that throws reaches the failure handler and not the
    others.
- **The scheme `autostart` in `FileSystem`** on macOS and Linux: the launch agents of the user, or the autostart
  directory of XDG, created and written owner-only, for the coming addon Autostart and for no other module.
- **Accessibility**, as [ACCESSIBILITY.md](ACCESSIBILITY.md) describes it:
  - The contrast, the motion, the size of texts and the colors a person chose in macOS, Windows, Linux or a browser,
    followed while the application runs, as `LocalAccessibilityPreferences` and `PreferenceSource` in `kiro-ui-core` and
    `SystemPreferences` in `kiro-ui-window`. `Appearance` overrides them with `contrast` and `motion`.
  - `Theme.highContrast` and `Theme.of(palette)`, with texts of at least 7 to 1.
  - `announced`, `pane` and `LocalAnnouncer` for screen readers, also on the desktop, where Compose hands on no live
    region. Dialogs, alerts, toasts, menus, results and the points of a chart are said.
  - `Field` ties its label, its description, its requirement and its error to the control; `LabelledControl`,
    `NamedControl` and `fieldControl` do so for single controls and for controls of an application. `ChartTable` shows a
    chart as a table.
  - Every component grows with the size of texts, with `scaledWithText`, `linesScaledWithText` and `ZoomedWithText` for
    components of an application.
  - `accessibilityFindingsOf` finds missing names, roles and labels, small targets and cut texts in a test.
  - `DesktopEnvironment.prepare` switches on the Java Access Bridge on Windows.
- **`DropZone` in `kiro-ui-components`**, an area to drop and paste into that the keyboard and a screen reader reach.
  `CodeBlockCopyButton` claims a copy only when the clipboard took it.
- **The gallery of Kiro in `kiro-gallery`**, which shows every component in the light and the dark theme with the
  source of its demo, as a desktop application and in the browser. A demo can show several sections, each with its own
  box and its own code, as the Audio Player page does for the four players. The Audio Visualizer and Audio Timeline
  pages feed the visualizers with a song the gallery synthesizes and analyzes itself. The gallery runs on Kaddon with
  the navigation addon: every demo has a deep link, several windows on the desktop, an address in the browser, a
  sidebar of `MenuSidebar` with a search, demos of the navigation and a log on standard error.
- **The motion engine of Kiro in `kiro-ui-motion`**, generative art for the JVM and WebAssembly:
  - Scenes of layers with opacity, blend mode, transform, parallax, mask and their own time, drawn by `MotionCanvas`,
    which records the still parts of every art once, pauses while the window is unfocused or hidden, caps its frame
    rate, steps its quality down when frames run late and shows a still frame under reduced motion.
  - Twenty-four arts, every value of them themeable: Truchet, Bauhaus, hex flip, Kumiko weave and checker morph;
    isometric city, orbits and wireframe solids; ridge lines, contours, halftone, Voronoi and low poly; flow field,
    particles, starfield, meteors and bokeh; gradients; grid pattern, flickering grid, retro grid and digital rain;
    and beams.
  - A shader art for film grain with typed uniforms and a canvas fallback.
  - Palettes derived from the theme (`Refined` by default, `Expressive`, `Monochrome`, `Vivid`, `Pastel`, `Duotone`,
    `Night`), scene presets, playback with seeking and keyframes, pointer, progress and signal inputs, masks, export of
    frames and diagnostics.
  - The typewriter, which announces the whole phrase once to screen readers.
- **The desktop shell of Kiro in `kiro-ui-window`**, a plain JVM module migrated from the window chrome of Kide:
  - `ChromeWindow` keeps the frame of Windows and macOS through the window decorations of the JetBrains Runtime, with
    the native shadow, resizing, window buttons and snap layouts, reaches under the transparent title bar of macOS
    without them, and draws the whole frame on Linux. Its title stays in the middle of the window whatever the slots of
    the title bar hold, and `WindowLayout` remembers where a window was, moved back onto a screen that is still there.
  - `TitleBar`, `TitleBarButton` and `NotificationBell` with the window buttons of each system as `WindowsControls`,
    `LinuxControls` and `MacOsControls`.
  - `Tray` on every system that has one, with a template icon on macOS, notifications and a callback where the desktop
    offers no tray.
  - `ApplicationMenu` and `Dock` for the native application menu of macOS, with a `QuitRequest` an application can
    cancel, and `applicationMenu` for the same entries in the menubar of a window on Windows and Linux.
    `DesktopEnvironment.prepare` names the application before AWT starts.
  - Five splash screens on scenes of `kiro-ui-motion`, `SplitSplash` (an isometric city), `CenteredSplash` (orbits
    around the logo with a progress ring), `ChecklistSplash` (ridge lines beside the steps), `MinimalSplash` (a card
    over contour lines) and `HeroSplash` (Bauhaus tiles), over a shared `Splash` with steps, progress and failure,
    shown in a `SplashWindow` that closes the native splash of the JVM once it draws.
- **A convention for plain JVM modules.** `kiro.desktop-library` applies the conventions of `kiro.ui-library` without
  Kotlin Multiplatform; `kiro.platform`, `kiro.api-validation` and `kiro.compose` configure their multiplatform parts
  only where the multiplatform plugin is applied.
- **Native menus from the menu DSL in `kiro-ui-components`.** The internal opt-in `nativeEntriesOf`, the
  `NativeMenuEntry` entries and `NativeEntries` translate a `MenuScope` into a menu that the operating system draws,
  so that the tray and the dock of `kiro-ui-window` reuse the entries of a Kiro menu.
- **The entry point `kiro { }` in `kiro-application-core`**, for desktop and web applications on the JVM and on
  WebAssembly. It describes a host of Kaddon 1.0.0 and returns an `Application` with `start`, `run` and `stop`:
  - The coordinated shutdown and the failure handler of Knot are always there. `shutdown { }` and `failure { }` tune
    them, and a block that replaces what the application sets itself is refused with `kiro.application.reserved`.
  - Every problem of every block is reported at once, and a refused description leaves nothing behind.
- **The `Logging` addon in `kiro-application-addon-logging`**, `com.davils.kiro.logging`: runs kheck 3.0.0 behind every
  logger of the application, from the first record on and until the host stopped. Its instance is the logging of kheck,
  its health that of kheck.
- **The `Process` addon in `kiro-application-addon-process`**, `com.davils.kiro.process`: ties the application to what
  it runs in. Without it an application touches nothing outside of itself.
  - On the JVM: a shutdown hook, a watchdog, the report of every exception that no thread handled, an exit after the
    report of a fatal failure, and `Application.exit`, which ends the process with the exit code of the shutdown.
  - In the browser: the errors and the unhandled rejections of the window reach the failure handler.
- **The extension points `ApplicationLoggings` and `ApplicationProcesses` in `kiro-application-core`**, through which an
  addon brings another logging or another tie. The application opens what they hold before anything starts and follows
  them while the host runs.
- **The extension point `ApplicationInterfaces` in `kiro-application-core`**, through which an addon shows the
  application: `Application.run` hands itself to its `ApplicationInterface`. One that fails is reported and shuts the
  application down.
- **The `FileSystem` addon in `kiro-application-addon-filesystem`**, `com.davils.kiro.filesystem`: the file system of
  Katalog 2.0.1 over the directories of the operating system or the private file system of the browser, with the shared
  defaults and the policy of an administrator mounted read-only. It refuses the start when the storage cannot be reached
  or the user can change the policy, and closes after the logging.
- **The `Config` addon in `kiro-application-addon-config`**, `com.davils.kiro.config`: the configurations of an
  application through konfig 2.1.0.
  - Layers from the defaults to an enforced policy, declared profiles the environment picks from, live changes that keep
    the last good value, and a refused start or the defaults for a text that is not valid.
  - One text lies at the root, several in a directory of their own, and a text moves when that changes.
  - `logging()`, `appearance()`, `windows()` and `crashReports { }` make the parts of Kiro configurable, each on its
    own; `ConfigConnector` adds further ones and `Configurations` takes those of other addons.
- **The extension points `ApplicationFailureSinks` in `kiro-application-core`**, for addons that keep crash reports, and
  **`LoggingOverlays` in `kiro-application-addon-logging`**, for settings that are laid over those of the code.
- **The appearance of an application in `kiro-application-addon-navigation`**: `Router.appearance` with `ColorMode`, the
  scale of the texts and reduced motion, which `theme { }` gets, and the extension points `Appearances` and
  `SnapshotStores`.
- **The `Shortcuts` addon in `kiro-application-addon-shortcut`**, `com.davils.kiro.shortcuts`, on the JVM and on
  WebAssembly:
  - Actions with a stable id, a title that can be translated, default bindings, roles and options, for the whole
    application or for a context, and key sequences of up to three shortcuts with a time limit that can be switched
    off.
  - `ShortcutHost`, `ShortcutScope`, `ShortcutLayer` and `ShortcutHandler` carry them out: the focused element first,
    then from the inside to the outside, never while a text field takes the key, and resting while a dialog is open.
  - The `Keymap` with `bindingsOf`, `check`, `rebind` and `reset`, for a settings page of the application, and
    `ShortcutCapture`, which records keys.
  - Conflicts that refuse the start when they are described, and otherwise are decided by weight and told in the log, as
    an event, in a meter, in `Keymap.findings` and in the health; also keys the system keeps or a browser lacks.
  - `shortcuts()` of `Config` keeps the changed bindings in `shortcuts.yaml`, live and under a policy.
  - `ShortcutOverview`, `PendingShortcut` and `shortcutTextOf` show what works, what has begun and the keys of an
    action.
- **The focus of the keyboard in `kiro-ui-core`**: `focusScope`, which returns to the last element and takes the focus
  when the focused one disappears or is disabled, `focusAnchor`, `initialFocus`, `FocusRegions` with `focusRegion`, and
  `textInput`. The components, dialogs, sheets, drawers and popovers use them.
- **The `Desktop` addon in `kiro-application-addon-desktop`**, `com.davils.kiro.desktop`, on the JVM only:
  - `splash { }` shows the start of the application from before its first addon starts until its first window drew
    itself, with the addons that have a `step` by name and every addon in the progress, for a `minimumDuration`, with
    any content, and stays with a text when the start fails.
  - `tray { }` shows the icon, the menu with `show`, `quit` and every entry of a Kiro menu; other addons add entries
    through `TrayEntries`. What its callbacks throw is contained and reported.
  - `notifications { }` sends the notifications of the operating system, through D-Bus on Linux, the notification center
    on macOS and the toasts of Windows, with actions, tags that replace, a permission, a limit per minute and the tray
    where the system cannot be used. `Notifications.send` says what became of one.
- **The `Kontext` addon in `kiro-application-core`**, without a user interface of its own, installed in the `kaddon { }`
  of an application next to its own addons.
  - The `Kontext` addon, `com.davils.kiro.kontext`, a container of Kontext with the tracer, the meters, the event bus,
    the time source and the logger of its host and a profile that picks the live or the mock variants of a module.
  - `bind` declares the instance of another addon in the container, by the value of the addon or by its id and the
    class of its instance; Kontext starts after the addons it binds, and the host refuses a description without them.
  - The container closes again when a declaration fails or the start is cancelled, closes once when Kontext stops,
    whether the host stops or Kontext is unloaded or reloaded, and reports its health from its state.
  - It logs the profile and the size of its container, a bound addon it could not declare and instances that failed to
    close.
  - A named Java module, `com.davils.kiro.application.core`, which exports no internal package.
- **The `Navigation` addon in `kiro-application-addon-navigation`**, `com.davils.kiro.navigation`, on the JVM and on
  WebAssembly:
  - Typed routes and destinations as top-level values, each with an explicit path template, typed path and query
    parameters, a title, a controller and its `content { }`, shown as a page, a dialog or a sheet, with sections and
    results.
  - A stack of pages per window behind a serial queue, with forward history, `PopUpTo`, `Launch` modes and a
    transactional commit; `NavigationBuilder.overflow` refuses a full stack or, with `StackOverflow.DropOldest`, closes
    its oldest entries above the first with `LeaveReason.Overflow`.
  - Route guards, leave guards with a confirmation, required roles of a principal and reactive conditional redirects,
    all contained under the `Timeouts` of the navigation and failing closed; revoked roles, conditions and withdrawn
    destinations close entries by force.
  - A window router with window kinds, instance policies, focus, a `LastWindowPolicy` and the window platform of the
    application; the pipelines `NAVIGATION` and `WINDOW` of `NavigationPipelines` for other addons, and the extension
    points `Destinations`, `WindowKinds` and `MenuEntries`.
  - Menus with items, actions, groups, separators, badges and shortcuts, as a live `MenuTree` per window.
  - Strict deep links through `RouteLink` and `Links`, and snapshots of the open windows in a versioned text format,
    kept by the `SnapshotStore` of the application, with the `WindowGeometry` of each window since format 2.
  - On screen: `Outlet` with the `LeaveDialog`, the shells `PlainShell`, `SidebarShell` and `TabbedShell`, the widgets
    `MenuSidebar` (with a filter, collapsible groups, group badges and an empty slot), `MenuBar`, `SectionTabs`,
    `HistoryButtons` and `HistoryBreadcrumb`, and `NavigationInput` for the back keys, mouse buttons and shortcuts.
  - The keys of `NavigationActions` and of every menu entry belong to the keymap of `Shortcuts`, where they can be
    changed; menus and the menu bar of macOS show the keys that work now. A new page takes the focus, a back returns it,
    F6 moves between the regions of a window, and in a browser the window takes the focus without a click.
  - On the desktop, `Windows` shows every window as a `ChromeWindow`, reports and restores its place, size and mode,
    and `ApplicationMenu` connects the router to the native menu; in the browser, `WebWindow` and `WebWindowPlatform`
    follow the history of the browser with one entry per page and a base path.
  - `ui { }` describes the theme, the shell, the titles and the leave dialog of the application, with `desktop { }` for
    the windows and the application menu and `browser { }` for the base path, and `run()` of the application shows it
    from its start to the end of its shutdown. On the desktop, addons show the start through `StartScreens` and parts
    next to the windows through `ApplicationParts`.
  - Events, meters, spans and log records that never show a route, a link or a title.
  - Guards, controllers, close handlers, menu actions, titles, badges, conditions and stores that fail are contained and
    reported to the failure handler of the host; a failure classified as fatal shuts it down.
- **Translations**, from YAML files to typed Kotlin:
  - `kiro-translation-core`, for the JVM and WebAssembly: `LanguageTag` of BCP 47, the negotiation of a language after
    RFC 4647 and CLDR, `Message`, and `Formats` for numbers, percentages, compact numbers, currencies, units, dates,
    times, offsets, relative times, lists and the names of languages, with plural and ordinal rules, digits, week days
    and the direction of every language of CLDR 49.
  - `kiro-translation-compiler` and `kiro-translation-data`: MessageFormat 2 of LDML 48.2, checked against its official
    test suite, language tags checked against the registry of IANA, and reports as JSON and SARIF.
  - The Gradle plugin `com.davils.kiro.application` in `kiro-application-gradle` with `translations { }` and the tasks
    `kiroTranslationsGenerate`, `kiroTranslationsCheck` and `kiroTranslationsReview`, for Kotlin on the JVM and Kotlin
    Multiplatform, with the build cache and the configuration cache.
  - The `Translation` addon in `kiro-application-addon-translation`, `com.davils.kiro.translation`, with `Translator`,
    `LanguageChoice` and the block `language()` of `Config`.
  - The extension point `ApplicationTranslations` and `Application.formats` in `kiro-application-core`,
    `FormatsProvider`, `LocalFormats`, `Message.text()` and `Theme.formats` in `kiro-ui-core`, and `LocalApplication` in
    `kiro-application-addon-navigation`.
  - Titles, menus, the tray and the steps, the line and the failure of the splash screen take a `Message` as well.
  - `browser { }` loads no font from another server by itself; `fallbackFonts` names where the fonts of further scripts
    come from.
  - Kiro speaks German, and French, Spanish, Italian, Dutch, Polish, Turkish and Arabic as drafts. The calendar follows
    the names, the digits and the first day of the week of the language.
- **Test support in `kiro-application-testing`**: `testApplication`, a test host with the navigation,
  `RecordingPageRouter` and `RecordingWindowRouter`, `ScriptedRouteGuard` and `ScriptedLeaveGuard`,
  `FakeWindowPlatform`, `FakeWindowHandle`, which renders a shell without a router, and `MemorySnapshotStore`.
- **Focus of a chrome window in `kiro-ui-window`.** `ChromeWindowState.requestFocus()` brings a window to the front,
  restores it and asks for the keyboard focus, and `isFocused` follows the focus of the window.
- **Disabled items and separators in the sidebar tree of `kiro-ui-components`.** A disabled item keeps the focus of
  the keyboard, is drawn with the new `disabledAlpha` of `SidebarStyle` and is neither selected nor clicked;
  `separator()` draws a line between the nodes of a tree, of a branch and of the flyouts of the icon tree.

### Changed

- **The colors of the light and the dark theme are stronger**, so that fields, the focus ring, errors and destructive
  actions reach the level AA of WCAG. The main color of the dark theme is lighter, and dark fields have a darker fill.
- **`AppearanceState.enforcement` replaces `modeEnforcement`** and tells every value an administrator enforces;
  `Appearance.motion` replaces `isMotionReduced`, and `motion` replaces `reducedMotion` in `appearance.yaml`.
- **An error toast stays until it is dismissed**, and the toasts wait while the focus is in them.
- **The shuffle of the audio player draws from `SecureEntropy` of Kore**, by Fisher and Yates, instead of
  sorting by random UUIDs.
- **`DesktopPlatform.current()` asks Knot** for the operating system; the platforms it reports are unchanged.
- **Built with Kreate 5.12.0 and Gradle 9.9.4 on Kotlin 2.5.0, Kore 3.4.1, Knot 4.0.0 and Compose Multiplatform
  1.13.0**, in the pipeline of kotlin-workflow 2.2.0 on Linux, Windows and macOS.
- **kotlinx-datetime 0.9.0**, which kron needs; `LocalTimeZone` reads the zone of the system through `TimeZoneContext`.

### Fixed

- **A secure field no longer hands its text to assistive programs.** Compose gives them the plain text of a password;
  `Input` with `isSecure` gives them bullets.
- **A session bus that never answers no longer holds up the start** of an application on Linux.
- **The focus shows from the first Tab on**, on the buttons of the audio players, links of a breadcrumb, window buttons,
  the waveform, the carousel and the grips between panels as well.
- **A tooltip stays open while the pointer is on it** and closes with Escape.
- **The assurance gate aggregates every published module.** `kiro-ui-audio` was missing from it.
- **The `Spectrogram` draws its frequency marks when it is lower than a label.** Placing a label threw an
  `IllegalArgumentException`, which broke the gallery.
- **The scopes of the components carry their public names.** The public interfaces of the scopes, such as
  `MenubarScope` and `CardScope`, had been named after their internal implementations.
