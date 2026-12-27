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
- **Continuous corners**: `ContinuousShape` rounds a surface with a superellipse instead of the arc of a circle;
  `Radii.smoothing` and `Radii.shape` are its tokens.
- **The sizes of controls as tokens**: `Theme.sizes` holds the height, padding, gap and icon size of four steps, scaled
  by a `ControlDensity` that is compact, regular or comfortable.
- **Motion tokens for press, indicator, morph and stagger** in `Motion`.
- **The Lucide icons in `kiro-ui-icons`.** Every icon of Lucide 1.94.0 that is not deprecated, generated from its SVG
  by the build, with the `Icon` composable and a catalog for search.
- **The components of Kiro in `kiro-ui-components`**, migrated from the user interface of Kide to Compose
  Multiplatform for the JVM and WebAssembly, without Material.
- **New components in `kiro-ui-components`**, each with a style, a `StyleKey`, translated texts and examples in the
  gallery:
  - `Status`, a dot in the tone of a state that can pulse.
  - `CircularProgress`, a ring that fills, or turns while the value is unknown, with `CircularProgressValue` in its
    centre.
  - `PasswordInput` with its `PasswordInputToggle` and a `PasswordVisibility` the caller can hold.
  - `SegmentGroup`, a segmented control with an indicator that slides to the chosen segment, as a filled segment or
    an underline.
  - `Rating`, stars that take a score by pointer and keyboard, in whole or half steps, and `RatingDisplay`, which
    shows one.
  - `NumberInput`, a field for a number with buttons and keys that step through a `NumberScale`.
  - `Hint`, a short note beside its trigger with the keys of a shortcut, drawn by `HintShortcut`.
  - `ToggleTooltip`, an information button whose note stays open until it is closed, so that it can hold a link or a
    button, with a `ToggleTooltipState`.
  - `FloatingPanel`, a window inside its container that is moved, resized, reduced to its header and enlarged by
    pointer and keyboard, with `FloatingPanelControls` and a `FloatingPanelState`.
  - `Tour`, a tour through a page step by step: `Modifier.tourTarget` marks the targets, `TourState` holds the
    `TourStep`s, the page is dimmed except for the target of the step.
  - `Announcement`, a pill that tells news in one line, with a tag, the variants `Default` and `Outline` and an
    optional action.
  - `Floating`, an element on one of nine places (`FloatPlacement`) at the edge of its content.
  - `SkipNavLink`, the link at the start of a page that shows while it has the focus and moves the focus to
    `Modifier.skipNavTarget`, joined by a `SkipNavState`.
  - `Prose`, long-form text in one style: `Heading`, `Paragraph`, `BulletList`, `NumberedList`, `Quote`, `Code` and
    `Rule`, with strong, stressed and code parts and links the keyboard reaches.
  - `LinkBox` and its `LinkOverlay`, which make a whole area activate one link while other controls in it keep their
    own clicks.
  - `CreditCard`, a payment card that turns between front and back by click, Enter or Space, with a
    `CreditCardState`.
  - `Guides`, the columns, rows, gutters and corner marks of a layout grid over its content, for documentation.
  - `Anatomy`, numbered labels with leader lines that name the parts of its content marked by `Modifier.anatomyPart`.
  - `TagsInput`, a field that turns typed text into removable tags, with a limit, a delimiter, a check and a clear
    button, and `TagsInputTag` on its own.
  - `Editable`, a text that becomes a field on a click or a double click and keeps or drops the change.
  - `CopyField`, a read-only value with a button that copies it, and `CopyButton` on its own, which says whether the
    copy succeeded.
  - `Autocomplete`, a field that suggests completions from a list while typing, filtered by `AutocompleteFilter`.
  - `DateInput` and `DateTimeInput`, a date or a date with a time typed segment by segment, within limits.
  - `Listbox`, a list of options to choose one or several from, in groups and columns, with type-ahead.
  - `SortableList`, rows that are reordered by dragging their handle or by picking them up and dropping them with a
    click or the keyboard, and `List.moved` to apply a move.
  - `PinList`, a list whose items are pinned to its top and unpinned again.
  - `Steps` and `StepsIndicator`, the steps of a process with their state, horizontal or vertical, that can be chosen.
  - `MiniCalendar`, a strip of a few days to pick a date from, with a `MiniCalendarState` that pages through them.
  - `ActionBar`, a bar that slides in with actions for a selection and says how many items are chosen.
  - `BottomNavigation`, `MenuDock` and `LimelightNav`, bars of destinations with an indicator that moves to the
    chosen one.
  - `Dock`, a row of tiles that grow under the pointer, with labels, separators and a mark of the active ones.
  - `TableOfContents`, the headings of a page that follow the scroll position and jump to a section, with a
    `TableOfContentsState` and `Modifier.tableOfContentsSection`.
  - `AngleSlider` and `CircularSlider`, round dials that take an angle or a value on an arc by pointer and keyboard,
    with their value in the centre.
  - `ColorPicker`, a colour chosen in a saturation and brightness area, a hue band, an optional opacity band, a hex
    field and swatches.
  - `Timer`, a stopwatch or a countdown in the units the caller names, driven by a `TimerState`.
  - `RelativeTime`, the time of several places at once, each with its offset from UTC.
- **The assistant views of Kiro in `kiro-ui-ai`**, around values the caller supplies, without a model or a network:
  - `Artifact`, a container for something an assistant generated: a header with its title as a heading, a description
    and a slot for actions, a hairline, and the content; `ArtifactAction` makes a quiet icon button with a tooltip, and
    `ArtifactCopyAction`, `ArtifactDownloadAction`, `ArtifactRegenerateAction` and `ArtifactCloseAction` are the common
    ones, named in the language of the theme.
  - `GeneratedImage`, a picture an assistant generated, given as a `Painter` or through a slot, with its alternative
    text, the proportions of the picture, a skeleton that says "Generating image…" while there is none yet, and a row
    of actions below.
  - `Context`, a meter of the context window: a trigger with a ring and a percentage that turns to the warning and the
    critical colour as the window fills, and on hover and keyboard focus a card with the tokens of a `ContextUsage`,
    its input, output, reasoning and cache tokens and its cost, written by `Theme.formats`.
  - `Transcription`, the `TranscriptSegment`s of a transcript with their times and speakers in a scroll area; the
    segment at the current time is marked, selected for a screen reader and scrolled into view, and a click or Enter on
    a segment asks to seek to its start.
  - `SpeechInput`, a round button with a microphone that asks to start and to stop listening to speech in the
    `SpeechInputState` the caller reports, with flat rings that pulse out while it listens and thin to nothing, a
    turning icon while the caller processes, both still when the motion is reduced and paused off the screen, and the
    state named and spoken; nothing is recorded or recognised.
  - `MicSelector`, a combobox of the `Microphone`s the caller found, with the default one marked in its name, a text
    when there is none, and a request for access with an "Allow access" button while the caller has no permission;
    Kiro looks for no device.
  - `Persona`, a flat figure for an assistant in the `PersonaState` the caller reports: a disc that breathes while it
    waits, a ring that beats while it listens, orbiting dots while it thinks, a beating disc while it speaks and a
    quiet disc while it sleeps, drawn in the draw phase, changing smoothly between states, still when the motion is
    reduced, paused off the screen, and named and spoken when its state changes.
  - `NodeCanvas`, a canvas of `CanvasNode`s at the positions the caller keeps, joined by `CanvasEdge`s that run as
    curves from the right side of one node to the left side of another, solid, dashed while temporary or with a
    travelling dot while animated; dragging or the arrow keys move a focused node and hand its position back, and the
    background pans and zooms by dragging, the mouse wheel and the keyboard through a `NodeCanvasState`, with
    `CanvasControls` to zoom, fit and reset and a `CanvasPanel` for the overlay; it lays nothing out.
  - `Suggestion` and `Suggestions`, pills in a row that scrolls sideways and hand their text back.
  - `MessageBranch` and `MessageBranchSelector`, which step through the versions of a message and show "2 of 3".
  - `Checkpoint`, a line in a conversation with a button that restores it and a tooltip that says what that does.
  - `OpenInChat`, a menu that opens a prompt in the chats the caller names, with an entry that copies it.
  - `Queue` with `QueueSection`, `QueueItem` and `QueueItemAction`: collapsible sections of queued messages and todos
    with counts, state marks and actions that appear on hover and focus.
  - `ModelSelector` with `ModelOption` and `ModelSelectorTrigger`: a searchable dialog of the models the caller offers,
    grouped, with optional logos and descriptions, arrow keys, Enter and spoken highlight.
  - `VoiceSelector` with `VoiceOption` and `VoicePreview`: the same dialog for voices, with attribute badges and sample
    buttons that the caller plays.
  - `PromptInput` with `PromptInputState`, `PromptAttachment`, `PromptInputHandlers` and `PromptStatus`: the composer of
    a chat. Enter sends, Shift+Enter breaks the line, an input method never sends; attachments arrive through callbacks
    for paste, drop and the attach button; the button sends, stops or tries again.
  - `Chat`: the layout of a conversation with an optional header, messages that follow the newest one, an empty state
    with a translated invitation and a composer, kept within a greatest width.
  - `Sources`, a header that names how many sources an answer used and folds out one link per `Source` with its title
    and address; a link calls back.
  - `Task`, a foldable task of an assistant with a title and `TaskItem`s along a line, each with badges for the
    files it names.
  - `Reasoning`, the thoughts of an assistant in a block that opens while it thinks and closes when it is done; its
    header says "Thinking…" in a flat shimmer that rests when the motion is reduced, then how long it thought.
  - `ChainOfThought`, the `ThoughtStep`s of an assistant in a block that folds: icons joined by a hairline, a label,
    a description, results as badges and a slot for a picture, with the `StepState` of each step spoken.
  - `Tool`, a call of a tool in a card that folds: its name, a badge of its `RunState` (pending, running, awaiting
    approval, completed, failed) that is spoken when it changes, and the input, output or error of its `ToolCall`
    as code; nothing is run.
  - `Confirmation`, a card that asks a person to approve a request of an assistant with Reject and Approve and then
    shows the `Decision`, spoken when it appears.
  - `Plan`, a card that folds with the title, description and numbered steps of a `PlanOutline` and a footer for an
    action; while it streams its texts turn between two flat colours, still when the motion is reduced.
  - `Subagent`, a card that folds with the name, task and `RunState` of a subagent and its work behind a line.
  - `Agent`, a card with the name and model of an `AgentProfile`, its instructions behind a heading that folds, its
    `AgentTool`s in an accordion with their schemas, and the schema of its answer.
  - `InlineCitation`, a pill after a passage that names the site of its first `Source` and the number of the others,
    with the tooltip of the theme as a card that pages through the sources by its buttons or the arrow keys, says the
    shown source and hands it to `onSourceClick`.
  - `RunState` (pending, running, awaiting approval, completed, failed), shared by `Tool` and `Subagent`, and
    `DisclosureStyle`, the look of the foldable header that `Sources`, `Task`, `Reasoning`, `ChainOfThought`, `Tool`,
    `Plan`, `Subagent` and `Agent` share through their `disclosure` style value.
- **The developer views of Kiro in `kiro-ui-code`**, which show what the caller supplies and run nothing:
  - `PackageInfo`, a package with its current and new version, the kind of change in a badge of its tone, a description
    and its dependencies.
  - `Commit`, one commit with its short hash and a copy button, message, author with initials, time and a collapsible
    list of changed files with their status and line counts.
  - `EnvironmentVariables`, a list of environment variables whose values are masked until shown, with a copy button per
    variable and a mark for required variables that are not set.
  - `StackTrace`, an error type and message with a collapsible list of frames (function, file, line, column); frames of
    libraries are folded into their own runs, a frame can be clicked and the whole trace copied.
  - `TestResults`, a summary of passed, failed and skipped tests with duration and a bar, and collapsible suites whose
    tests show their status, duration and, for failures, message and stack trace.
  - `SchemaDisplay`, one API endpoint: the method in a badge of its tone, the path with marked path parameters, a
    description, the parameters and the request and response bodies as collapsible trees of properties.
  - `Terminal`, lines of output with their ANSI colors and styles, a view that follows new output until the user scrolls
    away, keyboard scrolling, copy and clear buttons, a block while output streams and an input that reports typed
    commands.
  - `Sandbox`, a collapsible container of one run of code with its title, its state in a badge and tabs for the code,
    with line numbers and a copy button, and for its output.
  - `SandboxRun`, a button that starts or stops a run, its state, duration and exit code, and its messages with warnings
    and errors in their status colors.
  - `WebPreview`, a browser-like frame with back, forward and reload buttons, an address field, a content slot the
    caller fills and a collapsible console with messages by level.
  - `CodeEditor`, an editor in the frame of a code block with the language, a copy button, line numbers, highlighting as
    one types, indentation with Tab and Shift+Tab and a read-only mode.
  - `rememberCodeHighlighter` with `CodeLanguages`: colors for Kotlin, Java, JavaScript, TypeScript, Python, JSON, YAML,
    TOML, XML and HTML, CSS, SQL, shell, C and C++, Rust, Go, Markdown and diffs, across lines and while one types, and
    `codeLanguage { }` for languages of the application.
- **Markdown in `kiro-ui-markdown`**, which runs no HTML and loads nothing:
  - `MarkdownParser`, CommonMark 0.31.2 with the tables, tasks, strikethrough and bare links of GitHub, footnotes,
    callouts and front matter, into an immutable `MarkdownDocument` that knows where in the text each block stands.
  - `Markdown` for a text and `LazyMarkdown` for a long one, made of `Prose`, `CodeBlock` and `Table`, with
    `MarkdownStyle` for the look, `MarkdownActions` for links and tasks and `ImageSource` for pictures.
  - `MarkdownState`, which reads a text that arrives in pieces and draws only the last block again, and
    `MarkdownContents`, the table of contents of a document.
  - `markdownExtension { }` for block and inline syntax, changes of the document and views of the application.
  - `LinkPolicy`, which allows `https`, `http` and `mailto` unless the application says otherwise.
  - `MarkdownEditor` with `MarkdownToolbar`: the text in color, commands and keys that format it and undo themselves,
    lists that continue, and the document beside it, which follows every change and scrolls along.
- **Formulas in `kiro-ui-math`**, typeset without a web view:
  - `Formula`, which draws the mathematics of LaTeX in STIX Two Math: fractions, roots, scripts, sums, integrals,
    matrices, cases, aligned lines, accents, growing delimiters, alphabets and several hundred symbols.
  - `FormulaParser`, which reads a formula once and says what is wrong and where.
  - Spoken text in words, so a screen reader says a formula instead of its signs.
  - `markdownFormulas()`, the extension for `$`, `$$`, `\(`, `\[` and blocks of code in the language `math`.
- **Diagrams in `kiro-ui-diagram`**, in the notation of Mermaid and without a web view:
  - `Diagram`, which draws flowcharts with groups and fourteen shapes, state diagrams, sequence diagrams with frames,
    notes and activations, and pies, in the colors of the theme.
  - `DiagramParser`, which reads a diagram once and says what is wrong and where.
  - Spoken text in words, so a screen reader says the nodes, the links and the messages.
  - `markdownDiagrams()`, the extension for blocks of code in the language `mermaid`.
- **Sound in `kiro-platform-audio`**, without a user interface, on the desktop and in the browser:
  - `AudioDecoders` with decoders in Kotlin for WAV and RF64, AIFF, MP3, FLAC and Ogg Vorbis, and the codecs of the
    operating system for AAC, ALAC and, except on Windows, Opus, which `isAskingSystem = false` leaves out.
  - `MediaSource`, the one way a sound comes in: memory, a file of Katalog, its virtual file system or a source of the
    application.
  - `AudioConverter`, which writes any sound as WAV with 16, 24 or 32 bits or as floating point, with another rate or
    other channels, with its progress and up to the size the application names.
  - `AudioPlayer`, which plays a queue without gaps, seeks to the exact sample, changes the speed without the pitch, and
    has an equalizer, the loudness of ReplayGain and a choice of devices. It plays through Core Audio, WASAPI,
    PulseAudio, Web Audio or, as a last resort, Java Sound.
  - `AudioAnalyzer` and `outline` for levels, spectra and waveforms, and `AudioTags` from ID3, Vorbis comments, MP4 and
    WAV with their covers.
  - `MediaControls`, which shows what plays at Now Playing of macOS, the System Media Transport Controls of Windows,
    MPRIS of Linux and the Media Session of a browser, and passes on the media keys.
- **Video in `kiro-platform-video`**, without a user interface, on the desktop and in the browser:
  - `VideoDecoders`, which reads films with AVFoundation, Media Foundation, GStreamer or the browser, and takes still
    pictures out of them. `isAskingSystem = false` leaves the system out, and `VideoDecoderFactory` adds a format of the
    application.
  - `VideoPlayer`, which keeps the pictures with the sound, leaves out late ones, seeks to the exact picture, follows a
    slider, changes the speed without the pitch, and makes the pictures no larger than they are shown.
  - `captionsOf` for WebVTT and SubRip, with places, voices and emphasis.
- **Web pages in `kiro-platform-web`**, on the desktop and in the browser:
  - `WebEngine` and `WebPage` over WebKit of macOS, WebView2 of Windows, WebKitGTK of Linux in a process of its own, and
    an `iframe` with `sandbox`, with the history, the zoom, the search, printing and scripts where `WebCapabilities`
    says so.
  - `WebPolicy`, which refuses everything the application does not name: pages, resources, the bridge, downloads and
    permissions. Cookies and data go with the page unless it names a profile.
  - `WebResources` for pages the application brings along, and `WebBridge` for messages in both directions.
- **`WebView` in `kiro-ui-web`**, which shows a page in a window of Compose, with the keyboard, the content of the
  application over it, and its dialogs and failures in the look of the application.
- **Real sound for the players in `kiro-ui-audio`**: `rememberAudioPlayback` lets an `AudioPlayer` play what an
  `AudioPlayerState` shows, `rememberAudioLevels`, `rememberAudioSpectrum` and `rememberAudioScope` feed the
  visualizers, and `AudioSessionEffect` brings the media keys.
- **The data views of Kiro in `kiro-ui-data`**, around values the caller supplies:
  - `DataList`, the label and value pairs of one record, labels beside or above their values.
  - `KeyboardTable`, a table of shortcuts and what they do, with keys drawn as `Kbd`.
  - `TypeTable`, a reference table of properties with their types, defaults and expandable details.
  - `FileTree`, a tree of folders and files with icons, version control marks, lazy folders and keys.
  - `TreeView`, a general tree with single or multiple selection, check boxes (independent or cascading), renaming with
    F2 and type-ahead.
  - `Kanban`, a board of columns whose cards move by drag or with the keys (Space picks up and drops, arrows move,
    Escape cancels), with announcements and screen reader actions.
  - `Gantt`, a time line by day, month or quarter with zoom, a side bar, groups, markers and a today line; bars move and
    resize by drag, arrows move a bar by a day and Shift with an arrow moves its end.
- **The media views of Kiro in `kiro-ui-media`**, each with a style, a `StyleKey`, translated texts and examples in the
  gallery. They show what the caller supplies and load and record nothing themselves:
  - `Frame` with `FrameHeader`, `FramePanel` and `FrameFooter`, a bordered frame around media and panels in a default
    and a stacked variant.
  - `Safari`, a neutral browser window with an address and tabs around a content slot.
  - `IPhone` and `Android`, neutral phone frames drawn from flat shapes, without logos, around a content slot or a
    `Painter`, with `AndroidStatusBar` and the side buttons as `PhoneButton`.
  - `Comparison` with `ComparisonHandle`, a before and after view whose divider follows a drag, a click, the pointer
    in `ComparisonMode.Hover` and the arrow, page, home and end keys.
  - `QrCode`, a QR code of any text in byte mode at the four `QrErrorCorrection` levels, encoded in the module, with
    rounded modules and a slot for a mark in its centre.
  - `ImageZoom`, a picture that opens enlarged over the page from its place on a click or a key and closes on a click,
    a scroll or escape.
  - `SignaturePad`, a pad that takes smoothed strokes as a `Signature` in fractions of its size, with undo, clear and a
    typed name instead of drawing.
  - `ImageCropper`, a crop area over a picture in fractions of it, moved and resized by dragging, by the arrow, plus
    and minus keys and by the actions of a screen reader, in any or a fixed aspect ratio.
  - `VideoPlayer` with `VideoControls`, the frame, controls and captions around a video, driven by a
    `VideoPlayerState` and reporting `VideoAction`s, with seeking, volume, speeds, captions and a request for the full
    screen.
  - `rememberVideoPlayback`, which plays a `MediaSource` for a `VideoPlayer`, `VideoSurface`, which draws its pictures
    in Compose, `VideoCaptions`, which puts the captions where their file wants them and lets them grow with the video,
    and `toImageBitmap` for a still picture.
- **The effects of Kiro in `kiro-ui-effects`**: animated effects built from motion and geometry only:
  flat colours, no filter, blur or gradient. Every clock stops while the theme asks for reduced motion and while the
  effect is outside the window. Every effect animates in the draw or layer phase.
  - `Marquee`: endless horizontal or vertical scrolling, with hard clipped edges. It rests under the pointer or while
    the focus is inside. `EffectPlayback` stops it.
  - `Ticker`: symbol, price and change, formatted for the locale and coloured by the status role. The digits roll
    when the price changes, and a screen reader hears one sentence.
  - `MotionHighlight`: a highlight that moves and resizes between items on hover, focus or selection, with a keyboard
    focus ring.
  - `AnimatedBeam`: a short segment of flat colour that travels along a curve between two `BeamAnchor`s.
  - `AnimatedCursor`: a drawn pointer that follows scripted `CursorStop`s, clicks and shows labels, for product tours.
  - `Cursor`: a custom pointer inside an area, with an optional name tag and message. It hides the system pointer on
    the desktop.
  - `AnimatedTooltip`: overlapping avatars. The one under the pointer or focus shows a name tag that springs in and
    leans with the pointer.
  - `AnimatedTestimonials`: quotes that change by themselves and by previous/next buttons. The pictures form a stack
    and the words appear one after another. The change is announced only when a person presses a button.
  - `HelloEffect`: a `HelloDrawing` written stroke by stroke, with an `onFinish` callback. By default it draws a
    handwritten "hello".
  - `PixelImage`: a picture revealed block by block in a grid, in random (seeded), row or column `PixelOrder`.
  - `TiltCard`: a card that tilts towards the pointer. `TiltCardScope.lift` makes parts float above it.
  - `TiltPin`: content that tilts back while a pin with a line and a label rises, on hover or on focus inside.
  - `TiltMarquee`: tiles in a tilted plane whose columns scroll in alternating directions on one clock.
- **The map of Kiro in `kiro-ui-map`**, a surface without a network or a provider of its own:
  - `Map` with `MapState`/`rememberMapState`. People can pan by drag and arrow keys, and zoom by wheel, pinch, the
    +/- keys, the zoom buttons and screen-reader actions.
  - `MapScope.Marker` with popups and `MapScope.Route`.
  - An optional locate button and an attribution slot.
  - Tiles come from a `MapTileSource` that the application fills. By default the map shows a flat grid and loads
    nothing itself.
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
- **A native library in `kiro-platform-foreign`**, published for macOS, Windows and Linux on x86-64 and ARM64 and named
  by the module as a dependency at runtime. Notifications, media controls, sound, codecs and web pages of Windows are
  called from C++ with the interfaces of its headers. On macOS an exception of Objective-C, such as one of `WKWebView`,
  fails the call and is logged once, and no longer ends the process. Rules for ProGuard lie in the artifact.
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
  - `accessibilityFindingsOf` finds missing names, roles and labels, small targets, targets without a size and cut texts
    in a test.
  - A `ScrollArea` or a `LazyScrollArea` with a `label` is a stop of the Tab key while its content overflows. The arrows
    scroll it, and Page Up, Page Down, Home and End move it up and down. Wide tables, formulas and diagrams, long
    documents and the `ShortcutOverview` are such areas, and the arrows scroll the long lines of a code block.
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
- UI core: `Modifier.onOwnKeyEvent` takes keys only while the element itself has the focus, not an element inside it.
- UI core: `Modifier.layerInput` tells `LocalInputModality` about the input in a popup of the application, and
  `FocusScopeState.release` gives the focus of a scope away.
- UI components: `CollapsibleTrigger` shows a chevron that turns with the state, and takes another `indicator`.
- UI components: `ChartPoint.key` names the category of a slice apart from its label, so its color stays the same in
  every order and language.
- UI components: `ToggleGroupScope.item` takes a `modifier` and a `label`, and `InlineScope.Icon` a
  `contentDescription`, so a toggle with only an icon has a name.
- UI effects: `MotionHighlightStyle.border` draws a line around the highlight, on by default for a strong contrast.
- UI components: The title of a `FloatingPanel` opens a menu that moves it to a corner or the center and makes it larger
  or smaller, and `FloatingPanelState.moveTo` takes a `FloatPlacement` (#28).
- UI components: `RelativeTimeZone` takes a `TimeZone` and follows daylight saving time, `RelativeTimeZone.of` falls
  back to a fixed offset where the platform has no time zone database, and a row receives its offset (#31).
- UI media: `QrCodeStyles.Themed` draws a QR code in the colors of the theme (#34).
- UI core: `Colors.media`, the color behind a video that does not fill its frame (#35).
- UI components: The parts of a `Breadcrumb` follow its style, and `BreadcrumbSeparator` takes a separator of your own
  (#1).
- UI components: `size` of `Sheet` and `Drawer`, and their body parts `SheetBody` and `DrawerBody` (#2).
- UI components: `width` of `Popover`, `HoverCard` and the items of a `NavigationMenu`, whose panels have a width from
  the style, and `HoverCardStyle.placement` (#3).
- UI components: Checkboxes and radio items of a menu take an icon, radio items a shortcut and submenus a variant (#5).
- UI components: `enabled` of `Combobox` and `ComboboxOptions` with its texts and `isInvalid`; the trigger fills the
  width it is given, and `ComboboxStyles.resolve` and `comboboxStyle` take the size (#17).
- UI components: `enabled` and `isInvalid` of `DatePicker`, and `DateRangePicker` for the first and the last day (#18).
- UI components: `selected` of `NativeSelect` may be `null`, and `placeholder` in its content sets the text shown
  then (#19).
- UI components: An addon above or below the control of an `InputGroup` takes an `arrangement` (#20).
- UI components: `status` of `Avatar` shows a dot in the color of a `StatusTone` without an empty badge (#11).
- UI components: `CodeBlockStyle.areActionsAlwaysShown` keeps the floating actions of a `CodeBlock` in view, and its
  gaps `titleGap`, `actionGap` and `markerInset` belong to the style (#13).
- UI components: `ColorPickerStyle.channels` adds fields for the RGB or the HSL parts of the color (#30).
- `kiro-ui-transfer`: `LocalFilePicker` and `systemFilePicker` open the file dialog of the system, on Linux through the
  desktop portal and otherwise through the dialog of the toolkit, or the one of the browser, with `FilePickerMock` for
  tests; `DropZone.onBrowse` can open it in common code (#21).
- UI components: `isContentKept` of a tab of `Tabs` keeps its content that was shown, hidden from sight, from the focus
  and from a screen reader (#6).
- UI core: `Colors.scrimAlpha`, how dark every modal surface makes the page (#25).
- **Styles for alert dialogs and context menus.** `AlertDialogStyle` and `ContextMenuStyle` with their keys in the
  component styles of a theme hold what was fixed in the code before: the width of each size, the media, the gaps and
  the smallest width of a context menu. An alert dialog hands its style down to its parts.
- **Smaller radii, a faint fill and more durations.** `Radii` has `xs` and `xs2` below `sm`, `FillColors` has `faint`,
  and `Durations` has `caretBlink`, `refusal` and `confirmation`. The components take them in place of values of their
  own.

### Changed

- **The default styles of the components take their measures from the theme**: heights, paddings, gaps and icon sizes
  from `Theme.sizes`, other lengths from `Theme.spacing`, texts from the type scale and corners from `Theme.radii`, so
  that a density or a changed token reaches every component. Hover and pressed colors come from the roles `fill` and
  `accent` instead of transparency. A few values move with it: the small text of `Button`, `Toggle` and the weekdays of
  `Calendar` is 12 sp instead of 12.8 sp, the texts of a toast 14 sp instead of 13 sp, the shortcut of a questionnaire
  choice 12 sp instead of 10 sp.
- **The color roles have a vocabulary of their own**, grouped by what they are for: `surface` (`canvas`, `sunken`,
  `raised`, `overlay`), `content` (`strong`, `default`, `subtle`, `faint`), `accent` (`solid`, `onSolid`, `hover`,
  `pressed`, `soft`, `content`), `fill` (`soft`, `hover`, `pressed`), `stroke` (`hairline`, `default`, `strong`,
  `field`, `focus`) and `status` (`info`, `success`, `warning`, `critical`). They replace `background`, `card`,
  `popover`, `foreground`, `mutedForeground`, `primary`, `secondary`, `muted`, `accent`, `destructive`, `border`,
  `input` and `ring`; the colors of the sidebar are gone, which takes the common roles.
- **The neutral colors are cool and faintly violet** instead of grey, and the texts of a status are darker in the light
  theme.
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
- The tray of Linux is native: a `StatusNotifierItem` with its menu on the session bus instead of the tray of AWT, which
  no Wayland desktop shows. It registers again after its shell started again, and `unsupported { }` and `trayVisibility`
  follow whether a shell really shows it. macOS and Windows keep the tray of the JDK. `TrayState` takes the id of the
  tray and says with `isShown` whether it is there.
- UI components: `AlertStyle` has `actionGap` and `contentMinWidth` instead of `actionReserve`; `ProgressStyle` and
  `CollapsibleStyle` have new values for the sliding indicator and for the trigger.
- UI media: `QrCode` draws dark modules on a light ground in every theme, and the content of its center takes the color
  of the modules (#34).
- UI media: The bars around the video of a `VideoPlayer` are black in the light and the dark theme (#35).
- UI components: `ToasterState.task` returns an `Outcome` instead of throwing the exception of its block again (#4).
- UI components: `Dialog`, `Sheet`, `Drawer`, `Command` and `Tour` darken the page alike, by `Colors.scrimAlpha` (#25).
- UI components: `List.moved` of `SortableList` is no longer public (#33).
- **More values of the components are style fields**: the borders of bubbles, questionnaires and attachments, the
  lines of markers, menus and command lists, the parts of an attachment, the arrow of a tooltip and the close button,
  the turns and the swipe of a toast. The defaults look as before. The speed from which a swipe throws a toast out is
  now measured in dp, so that it feels the same on every density.
- **`AlertDialog` takes an `AlertDialogStyle` and `ContextMenu` a `ContextMenuStyle`** in place of the styles of a
  dialog and a menu; both follow those styles of the theme by default. `LeaveDialogStyle.dialog` changes with them.
- **The offsets of a `Placement` follow the spacing of the theme** unless they are given; they were fixed at 4 and
  5 dp before.
- **`AttachmentActions` needs its `Attachment`**, as the other parts do, and throws outside of one.
- **The modules share their helpers for text styles, animations and cursors** in `kiro-ui-core`, marked
  `@DavilsInternal`, in place of a copy in each module.

### Fixed

- **The Tab key no longer stops at a text that can be selected**, where nobody saw it, in code blocks, consoles,
  terminals and anatomies.
- **The outline of the focus lies over its element.** It was drawn behind it, so that the line a `Transcription` plays
  showed no focus at all, and a `Carousel`, a `CreditCard`, an `InlineCitation` and the nodes of a `Canvas` hardly any.
- **A `CodeEditor` takes the focus from a click anywhere in it**, also below its text, and shows the focus at the edge
  of its block instead of over the first column of the code.
- **Text on a new line stays there in a browser.** In Chrome and Safari what was typed after Return went to the end of
  the line before, Backspace took a letter instead of the line, and an input method ended the text field. This holds for
  every field with `Modifier.textInput()`.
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
- **The connection to D-Bus survives a message that nobody can read.** A signal without its values ended every
  notification and every system event on Linux. The connection also closes when a write blocks, releases its socket
  when its opening is cancelled, refuses a text with a null character, for which the bus ends the connection, and
  answers the calls of others, `UnknownMethod` when nobody knows the method.
- **Notifications on Linux open their service again** after the bus ended the connection, and hear a click that comes
  before the service answered.
- **An application no longer waits three seconds for each open notification when it ends**, two seconds for all of them
  at most.
- A notification is no longer reported as sent through a tray that is not there, and the route of `Notifications`
  follows the tray when it goes or comes back.
- The start screen no longer stands beside the first window or freezes in front of it: the windows are composed hidden
  behind it, also while its shortest time runs, and take its place in one step. A window that starts hidden no longer
  keeps the start screen for five seconds.
- The splash screen follows the size of the texts while it is open.
- Secrets: the keychain learns the revision of every change again. After the keys were created or replaced once, each
  later change failed to record it, so that an old vault file was no longer told from the current one.
- Secrets: a vault that another process changes while it is opened is read again instead of refused as a rollback, and
  replacing the keys twice no longer loses the only key when the disk fails in between.
- Secrets: on Linux a Secret Service that does not answer or does not start is `Unavailable` instead of absent, so that
  no vault with a weaker protection takes its place, and only the answer of the own prompt unlocks the collection.
- Secrets: in the browser a key takes its place only for the vault it was created for, and an aborted change of the key
  store is told instead of waiting forever.
- System: a shutdown of the operating system waits until the whole application ended, at most 20 seconds. The hold used
  to end with the addon, before the last tasks of the shutdown ran. On Windows the application shuts down only once the
  shutdown is certain, no longer when it may still be cancelled, and no longer waits for itself.
- System: on Linux the lock and the session are followed as well when a service of the user started the application, as
  current desktops do, and the bus of the system is connected again when it ends; until then the health is degraded.
- System: an inhibitor that a changed policy forbids while the system is asked is not granted, a sleep is always let go
  when the addon ends, and a page that the browser keeps for later no longer shuts the application down.
- Instance: a start while the running instance shuts down takes its place once it ended, instead of failing.
- Config: a configuration that is declared twice no longer closes that of its owner when the second one goes.
- FileSystem: a start that is cancelled while the storage is asked closes the file system it opened.
- A handler of activations that never returns is ended after `Limits.HANDLER_TIMEOUT`, 5 seconds, and reported, so that
  it no longer holds up the other handlers and every later activation.
- Autostart: in Flatpak the question of the portal no longer counts against the time of the start, the portal is not
  asked when the autostart is not wanted and was never set, and a desktop without the portal is unsupported with
  `UnsupportedReason.NoPortal` instead of broken.
- Autostart: an entry the user turned off stays off when the launcher of the application moved, on Windows and Linux.
  A downloads directory with a name in another language counts as untrusted as well.
- A held content leaves the clipboard as well when its coroutine is cancelled while it is written, or when the system
  takes it only after the time was over.
- A dropped or pasted file with a name that is no path is refused as unreadable instead of failing the drop.
- The key Enter on the cancel button of the passphrase dialog cancels instead of sending the passphrase, and a question
  that comes while the dialog leaves is cancelled instead of waiting without an end.
- Secrets: a start that gives up no longer waits for the passphrase at the console; what is entered later is wiped.
- `RunLoopThread` signals no source that was already released, and a message window of Windows that opened too late ends
  its thread.
- A window the operating system maximized is saved with the bounds it had before, not with those of the screen.
- Windows that need transparency open opaque with square corners on a screen without it instead of failing.
- The dock keeps its badge, progress, icon and menu while they change instead of clearing them in between.
- The accessibility preferences of a Linux desktop are asked for again when the portal answers late or goes away.
- The first notification on Windows is no longer refused because Windows does not know the application yet, and on macOS
  the question for the permission no longer holds up other notifications.
- **A web page that closes before its view no longer ends the process on macOS.** The view went on speaking to a page
  whose memory was given back.
- **A `WebProfile.Stored` before macOS 14 says that it needs macOS 14** instead of ending the process.
- **A sound in the fragments of an MP4 is heard to its end on Linux.** It stopped after the first of them, and nothing
  said so. A jump within AAC no longer lands 48 ms early there.
- **Closing every window asks each question once.** A second quit while a leave guard asked closed the window without
  its answer; it is refused as busy now. A cancelled quit no longer leaves a window that can be neither used nor closed,
  and the last windows that close at the same moment end the application.
- **Opening a window no longer blocks the others.** A guard that closed or opened a window waited for itself for ever. A
  window that opens another one of its router while it opens is refused as busy, and an opening that is cancelled leaves
  nothing behind.
- **A lock page always shows.** `redirectWhen` also reaches a window whose kind does not list the page, shows it again
  when a role that is taken away cut it from the stack, and leaves no way forward to it.
- **A window is never empty.** When the last page is taken away and there is no fallback, its start page opens.
- **A page that opens while its role is taken away closes again.** It stayed open until the principal changed next.
- **A leave guard also speaks for a page below others** when its window closes. Only the page on top was asked.
- **The second click on "Leave" no longer answers the next question** without anyone having read it.
- **A link of the application wins over the same link of an addon.**
- **`Launch.BringToFront` takes the dialogs and sheets of a page along** instead of leaving them on another page.
- **Two fast Escapes close one dialog**, not the page below it as well.
- **The address of the browser goes on working** after a step back that the browser never took.
- **A shortcut works again after its key was released in another window.**
- **A `MenuSidebar` selects nothing on a page that is not in its menu**, through the new `clearSelection` of
  `SidebarTreeState`. It kept the entry that was left.
- **A first window that a guard refuses is written to the log as an error.** The application ran without a window and
  said nothing.
- **The translation compiler refuses digits that no number can have**, such as more fraction digits at least than at
  most. They passed the build and threw an exception when the text was shown.
- **The translation compiler refuses two names that become one in Kotlin wherever they stand**, also a message and a
  group. A group named like a type of the messages, such as `message`, gets the object `MessageTexts`. Numbers such as
  `007` or the smallest `Long` compile.
- UI components: A chart no longer fails when its data gets shorter while the pointer is over a removed place, and a
  slider with several thumbs no longer fails when its values are in the wrong order or outside its range.
- UI components: `NumberInput` keeps the decimals of a very small step and of the start of its range.
- UI components: A toast keeps its close button while the focus is on that button.
- UI components: The arrow keys of a `Calendar` move past disabled days, a disabled day is never its stop of the Tab
  key while the month has another one, and week numbers follow the Thursday of the week, also when it starts on Sunday.
- UI components: `Carousel` and the shortcut of `SidebarProvider` leave keys to an element inside that uses them.
- UI components: `Carousel` and `MessageScroller` jump instead of scrolling under reduced motion.
- UI components: A `DataTable` keeps its order and its hidden columns when the application creates its columns anew.
  Columns are told apart by the new `DataTableColumn.key`, by default the header; `DataTableState.isHidden` asks by it.
- UI data: A `Kanban` board no longer fails when it changes while a card is picked up, and its cards and the rows of a
  tree leave keys to a field or a button in them.
- UI data: `Gantt` tells a drag to the callback of now instead of the one of its first drag.
- UI data: Renaming a node of a `TreeView` leaves the focus where the user moved it.
- UI media: `ImageCropper` no longer fails for a picture smaller than the least size of the selection.
- UI media: `SignaturePad` takes a tap as a dot, such as the one of an i.
- UI audio: Fading a clip no longer fails when another clip has fades longer than itself.
- UI audio: `AudioPlayerState.play` starts the last track again after its end, and going back from the first track goes
  to its start.
- UI audio: The arrow keys of `Waveform` stay within the clip, and the wheel over `VolumeControl` no longer scrolls the
  page around it.
- UI map: A route over the date line goes the short way and shows on every copy of the world.
- UI map: Zoom steps in quick succession add up instead of replacing each other.
- UI map: Escape closes the popup of a marker from an element inside it as well, and the marker takes the focus back.
- UI AI: The arrow and zoom keys of `NodeCanvas` leave the keys to a field inside a node.
- UI code: `Terminal` no longer shows window titles, links and character set codes as text.
- UI audio: A clip on a `ClipTrack` keeps its length on the screen when it is wider than its lane, so that its edges
  and its waveform stay where they belong, and a clip of any length no longer fails at a high zoom.
- UI audio: Time runs from left to right in a `ClipTimeline` in a layout from right to left as well, instead of the
  clips, the ruler and the playhead disagreeing.
- UI audio: The clips and the ruler of a `ClipTimeline` work by the keyboard. Arrow keys move, trim and fade a clip and
  change its gain, and move the playhead; `AudioClipStyle` and `TimeRulerStyle` got the sizes of their steps.
- UI components: The focus ring shows in dialogs, sheets, drawers, popovers, menus and the enlarged picture of an
  `ImageZoom` as soon as someone uses the keyboard there, also when the mouse opened them.
- UI components: The keyboard reaches the buttons of a toast. The stack of a `Toaster` is a focus region, by default
  behind F6, and Escape gives the focus back; the timers no longer stop because a button was clicked.
- UI components: A `CollapsibleTrigger` is at least as high as the smallest control, and its `contentPadding` enlarges
  the area to click.
- UI components: The content of an `Alert` no longer runs under a wide action; the action moves below the content when
  there is no room beside it.
- UI components: A clickable `Badge` takes up a target of 24 dp while its container keeps its height.
- UI components: `Progress` slides its indicator through the track while the progress is unknown, instead of looking
  like 0 %.
- UI components: Disabled labels, fields and input groups tell assistive technology that they are disabled.
- UI components: An invalid `Field` hands its state to the look of its control, the content of a popup no longer belongs
  to the field around it, and a `FieldSeparator` grows with the text.
- UI motion: A scene no longer paints outside its canvas, and a layer that is moved, scaled or turned gets the pointer
  in its own space.
- UI motion: The adaptive quality no longer falls on displays that run a little below 60 Hz, and tries a higher level
  again after a while; a frame rate cap that does not divide the rate of the display is met.
- UI motion: `TypewriterText` stops asking for frames when nothing changes any more or while it is out of sight, keeps
  its place when only its look changes, and calls `onFinished` once.
- UI motion: `TypewriterText` and `MatrixArt` treat emoji, flags and accents as one character, a pause may be infinite,
  and the caret stands beside text that runs against the layout.
- UI motion: The pointer of a scene goes away when a finger is lifted.
- UI motion: Arts whose periods are all infinite are static, and a `count` of 0 draws no meteor and no light.
- UI AI: `InlineCitation` names the host a browser really opens, mirrors its arrows from right to left and leaves arrow
  keys with a modifier to others.
- UI AI: The actions of a `QueueItem` and of a `CodeBlock` show on the first touch instead of being pressed unseen.
- UI AI: `Reasoning` stays closed when it scrolls back into view, the pickers keep the highlight on its entry when the
  entries change, `Transcription` finds the longer of two overlapping segments, the wheel over a scrolling node no
  longer zooms the canvas, and AltGr with V is no paste.
- UI code: Shift and Tab keep the lines and the direction of the selection, long names in a `SchemaDisplay` and a
  `Commit` wrap instead of squeezing what follows, and initials keep emoji whole.
- UI components, UI code: Code is highlighted again only where it changed.
- UI core: In a browser `announced` says its text even where the element does not show it.
- UI audio: An empty spectrum no longer crashes a `Spectrogram`, a cleared one forgets its picture, the reflection of
  `SpectrumBars` fades and stays inside, and `AudioVisualizer` runs smoothly after days without a restart.
- UI effects: `HelloEffect` and `PixelImage` draw a new drawing or picture from the start, stay complete when the motion
  is no longer reduced, and `onFinish` runs once.
- UI effects: `TiltCard`, `Cursor` and `SpectrumAnalyzer` let go when a finger is lifted; `MotionHighlight` and
  `AnimatedTooltip` forget an item that is removed.
- UI effects: `Cursor`, `AnimatedCursor`, `PixelImage` and `AnimatedTestimonials` follow the layout direction.
- UI window: A window inside another one keeps its own focus regions and tells its own keyboard from its own pointer,
  and the line of a splash panel is at its end from right to left.
- UI components: `Drawer`, `Sheet`, `ContextMenu`, `Trace` and the crossing grip of resizable panels lie on the right
  side from right to left, and a dragged `Drawer` comes back when it stays open.
- UI components: `NavigationMenu` and `Menubar` survive an entry that disappears, a click on the open trigger closes its
  panel, and the arrow keys of a `Menubar` go on from the focused trigger.
- UI components: `ColorPicker` commits the shown color after a text it cannot read, and `DateInput` keeps the edit of a
  value outside of its limits.
- UI components: A panel of `ResizablePanelGroup` that is collapsed twice remembers its size, and a dialog calls the
  callback of the last composition.
- UI components: `SegmentGroup` and the swatches of `ColorPicker` take the focus when the first choice is disabled, and
  a refused choice no longer takes the focus back later.
- UI components: `Combobox` and `Command` keep the highlight on its item when others arrive, and start at the first item
  that can be run.
- UI components: The shortcuts of a `Questionnaire` leave text fields and key chords alone, and a disabled `Editable`
  ends its editing.
- UI components: The arrow of a `Tooltip` points at its trigger on the side it had to change to, a tooltip closed under
  the pointer opens again, and only the inner one of two nested `ContextMenu`s opens.
- UI components: A target of a `Tour` stays when another element with the same key replaces it.
- UI components: The scrollbar of a `ScrollArea` no longer flickers where the content fits only beside it.
- **The indicator of a `SegmentGroup` covers the chosen segment.** It took the padding of the track into account twice
  and sat too far in and too low; it now shares the indicator of the tabs.
