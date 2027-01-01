# Accessibility of Kiro

Kiro follows the [Web Content Accessibility Guidelines 2.2](https://www.w3.org/TR/WCAG22/) at the level AA, which
EN 301 549 builds on as well. This is what the framework does by itself, what a platform limits and what stays with an
application. It is a statement of the maintainers, not a certificate.

## What Kiro follows

| Criterion | What Kiro does |
|---|---|
| 1.1.1 Non-text content | An icon without a description is decoration and stays silent. A chart describes itself, `description` says more, and `ChartTable` shows its values as a table, with a dash for a value that is not known |
| 1.3.1 Info and relationships | A `Field` ties its label, description, requirement and error to its control. Titles are headings, a cell says its column, a row its place |
| 1.4.1 Use of color | A status has an icon and a text; a strong contrast draws the lines of a chart with different dashes |
| 1.4.3 Contrast of texts | At least 4.5 to 1 in the light and the dark theme, 7 to 1 in `Theme.highContrast` |
| 1.4.4 Resize text | Texts can be scaled from half to three times their size. At twice the size nothing is cut |
| 1.4.11 Contrast of marks | At least 3 to 1 for the borders of fields, the focus ring, which is opaque, and the main color |
| 1.4.13 Content on hover or focus | A tooltip and a hover card open for the pointer and for the focus of the keyboard, stay while the pointer is on them and close with Escape |
| 2.1.1 Keyboard | Every control works with the keyboard, dragging is never the only way. A context menu opens with the menu key and Shift+F10, a group of radio buttons and tabs can be reached even when the chosen one is disabled. A long document and a table, a formula or a diagram that is wider than its place are a stop of the Tab key and follow the arrows |
| 2.3.3 Animation | Reduced motion stops movement in every component |
| 2.4.3 Focus order | Focus scopes keep the order and return the focus to where it was |
| 2.4.7 Focus visible | Every control shows its focus from the first key on |
| 2.5.2 Pointer cancellation | A finger that scrolls over a slider, a dial, a color area or a rating changes no value; a rating takes a click when the pointer is released on it |
| 2.5.7 Dragging movements | What can be dragged can also be clicked; the title of a `FloatingPanel` opens a menu that moves and resizes it, the handle of a `Drawer` changes its height with the arrow keys |
| 2.5.8 Target size | Small controls can be hit in an area of 24 by 24 dp; a click on a label uses its control |
| 3.3.1, 3.3.2 Errors and labels | A field says what is wrong, at once and with its name; `isRequired` marks and says that it must be filled in. A number or a date that cannot be read stays as it was typed and is marked as wrong |
| 4.1.2 Name, role, value | Every control has a role; a choice, a menu and an accordion say whether they are open |
| 4.1.3 Status messages | Toasts, alerts, errors, results of a search or a filter and the steps of a splash are said |

## What follows the system

| System | Contrast | Motion | Size of texts | Screen reader |
|---|---|---|---|---|
| macOS | Increase contrast | Reduce motion | Not offered to applications | VoiceOver |
| Windows | Contrast themes with their colors | Animation effects | Text size | NVDA and JAWS through the Java Access Bridge |
| Linux | Settings portal, GNOME | Settings portal, GNOME | GNOME | None, Compose has no bridge to AT-SPI |
| Browser | `prefers-contrast`, `forced-colors` with their colors | `prefers-reduced-motion` | Font size of the browser | Every screen reader of the browser |

The `Navigation` addon follows them while the application runs. The application lets a person or an administrator
override each of them through its `AppearanceState`. On the desktop announcements need the JetBrains Runtime, and macOS and the size of texts on Windows
need `--enable-native-access=ALL-UNNAMED`. An application packaged for Windows includes the module `jdk.accessibility`.

- **Media keys:** with `AudioSessionEffect` a playback follows the keys of the keyboard, a headset and the controls of
  the system, without the window in front.
- **Audio players:** a title that does not fit scrolls, and stands still with its end cut off when the person wants less
  motion. The needles of the meters jump then instead of swinging.

## What a platform limits

- **Desktop:** Compose hands on the role, the name, the value and whether something is open or selected, but not
  headings, live regions, dialogs or tables. Kiro says announcements through the runtime and puts the column, the place
  and the error into the names. Jumping from heading to heading and moving through a table by cells is not possible.
  Kiro sets the headings anyway, so they work once Compose hands them on.
- **Browser:** Compose has no roles for the rows and cells of a table and does not say whether a menu is open. Cells say
  their column instead.
- **Roles Compose lacks:** there is no role for a link, an option of a list or a slider in two directions. Links,
  such as `SkipNavLink`, `LinkOverlay`, the links of `Prose` and `Markdown` and the entries of `TableOfContents`, are
  said as buttons; the options of a `Listbox` as radio buttons or check boxes; the area of `ColorPicker` as one slider
  whose value names saturation and brightness.
- **Web pages:** the page of a `WebView` tells a screen reader about itself. On macOS and Windows it is a part of the
  window beside the content of Compose, so a screen reader reaches it after everything else in the window and not at its
  place. On Linux a screen reader gets only the label of the view, since Compose has no bridge to AT-SPI. Tab goes into
  the page, through it and out again at its place.
- **Terminals:** a screen reader reads the visible lines of a `TerminalView` as its text, without the looks of the cells.
  New output is not said by itself, since it would never end.
- **Colors of the system:** with a contrast theme of Windows or forced colors every series of a chart has the same
  color. Lines differ by their dashes, bars only by their tooltip and by `ChartTable`.

## What stays with the application

- Formulas: `Formula` says its content in words, such as "square root of x"; a derivation needs a text of its own that
  explains it.
- Diagrams: `Diagram` says every node, link and message in words; `accDescr` in the text replaces them where a sentence
  says more.
- Web pages: a page needs a title, or the `WebView` a `label`, and what the page shows has to be accessible itself.
- Terminals: an `announcement` on the `TerminalViewState` for what is worth saying, such as the end of a long command.
- Films: captions for everyone who does not hear them, a `label` for `VideoSurface` where nothing around it names the
  film, and a description of what only the pictures show. `VideoCaptions` grows with the video and never falls below the
  size of the texts of the theme.
- Texts written in Markdown: headings in their order, descriptions of pictures and links that say where they lead.
- Names for icon buttons, with `contentDescription` or `NamedControl`, and descriptions of its own pictures.
- A `label` for a `ScrollArea` or a `LazyScrollArea` whose content is only read, so that the keyboard reaches it.
- Colors of a theme of its own: `theme { }` gets the wishes of the person from `LocalAccessibilityPreferences`.
- `fieldControl` on controls of its own, `announced` on messages of its own, and language people understand.
- A check of its own screens with `accessibilityFindingsOf` in a test, and with a person who uses a screen reader.

A secure field tells a screen reader its name and how many characters it holds, never the characters, which Compose
would hand on.

## How it is checked

Tests run `accessibilityFindingsOf` over every demo of the gallery in both themes, in both themes of high contrast and
with texts of twice the size, measure the contrast of every text in the picture, and press Tab through every demo to see
that the focus shows. `ColorContrastTest` guards the colors of the themes.

With a person at a Mac, VoiceOver read a field with its error, the options of a select, a dialog when it opened and a
toast in December 2026, and the gallery followed Increase contrast and Reduce motion while it ran. Windows with NVDA and
its contrast themes, a Linux desktop and the screen readers of browsers are built but were not tried by a person yet.

In a browser the roles, names, headings and live regions of a field, a toast and a dialog were read from the page, and
the gallery followed more contrast, forced colors and a larger font size while it ran. These wishes were simulated in the
page, not set in a browser.
