# Security Policy

## Supported Versions

Security fixes are released for the latest minor version of the current major release. The build refuses a version this
table does not name.

| Version | Supported |
|---------|-----------|
| 1.0.x   | Yes       |

## Reporting a Vulnerability

**Do not open a public issue for a security problem.**

Report it privately through GitHub's
[private vulnerability reporting](https://github.com/davils-com/kiro/security/advisories/new),
or by email to development@davils.com.

Please include:

- the affected Kiro version, module and JDK,
- a description of the impact — what an attacker gains,
- the steps to reproduce it, ideally as a minimal Kotlin snippet or test,
- any mitigation you are already aware of.

We acknowledge a report within three working days and agree on a disclosure date with you.

## Scope

Kiro is a library: it runs with the privileges of the application that uses it. It shows what the application hands
it, so the application decides what is trusted.

The following are **in scope**:

- input to a component, such as text, a list or a date, that makes Kiro use unbounded memory or CPU or crash,
- a component that executes, opens or loads something the application did not ask for, such as a link or a file,
- a generated icon that differs from the SVG of the pinned Lucide release it was generated from,
- Markdown that runs, loads or opens something the application did not allow, gets a link past `LinkPolicy`, or takes
  more than time in proportion to its length,
- a sound that makes `kiro-platform-audio` use memory or time beyond its limits, or leave the memory of the process,
- a film or a file of captions that makes `kiro-platform-video` use memory or time beyond its limits, or lets it use
  memory of the system that was given back,
- a web page that opens an address, reaches the bridge or gets a permission the `WebPolicy` does not name, or reads a
  file of the device,
- a weakness in the build that lets an artifact other than the pinned and verified ones reach a release.

For the addon `Secrets`, these are in scope as well:

- a file of the vault that was changed, mixed, cut off or put back and is accepted, unless the vault stands behind a
  passphrase, a key of the browser or a key service without a ledger and the file is an old one,
- a value or a key that shows up in a file, a log, an event, the audit trail, an exception or a `toString`,
- a vault that takes a weaker protection than it had, or than `minimumProtection` allows,
- a change of the audit trail between two seals that `verifyAudit` does not find,
- text of a secure field that reaches an assistive program.

The following are **not** vulnerabilities in Kiro:

- a vulnerability in Compose Multiplatform, Skiko, the JDK or a library of JetBrains; report those to the respective
  project,
- text that the application shows through a component and that looks misleading; the application decides what it
  shows.

## Locking a window

`redirectWhen` of the addon `Navigation` holds every window while its condition is true, such as while an application is
locked or nobody is signed in. The router of the window enforces it, so that a link, a menu, a key, the history of the
browser and a page that calls the router meet the same decision.

**What it does.** From the moment the condition is true until it is false, only the page of the redirect and what
`allow` names open, the start pages and the target of a route guard included, and only the actions that `allowAction`
names run. The shells of Kiro show no title of the pages below. When another person signs in, the forward history and
the navigations that wait or run end, and a page opens only after its own guards allowed it.

**What it does not, and what to do about it:**

- **It holds pages, not data.** A controller of a page below goes on, and so does an action of a menu that already runs.
  Take the data away where it is kept, such as with the lock of `Secrets`.
- **Handlers of the application.** An action that `Shortcuts` handles with `handle`, an entry of the tray, a
  notification and an item of the application menu call code of the application. That code asks the condition itself;
  its navigation is held.
- **The pages that are open stay** when another person signs in, as far as the roles allow them. A redirect with
  `isForced` and `Launch.Reset`, or `setStack`, begins anew.
- **A shell of your own** shows what it reads. `PageRouter.hold` tells it which entries it may show.

## The vault

The addon `Secrets` protects the secrets of an application against someone who has its files: a copied home directory, a
backup, a lost disk, another user of the computer, or a program that may write to the file of the vault.

**What protects them.** A root key of 256 random bits, or one PBKDF2 derives from a passphrase with 1,200,000
iterations, encrypts a key set of Krypt, which encrypts each secret and the directory of their names with AES-256-GCM.
Every ciphertext is bound to its vault, its entry and its version, the directory to the revision of the file. The
keychain remembers the last revision and the last seal of the audit trail, for each vault on its own; behind a key
service, the ledger the application hands to `keyService` remembers the revision. Values cross the bus of a Linux
desktop encrypted, by the algorithm the Secret Service prescribes, Diffie-Hellman over the 1024-bit group of RFC 2409
with AES-128; it keeps the key out of a recording of the bus and is not meant to withstand an attacker who computes that
group.

**What does not, and what to do about it:**

- **A program that runs as the same user** can ask the Credential Manager of Windows and the Secret Service of Linux for
  the root key as Kiro does, and read the memory of the application. macOS asks the user only when the application is
  signed; a JVM that starts several applications is one program to it. Package and sign the application, and use an HSM
  through `keyService` where this matters.
- **The memory of the JVM.** Krypt overwrites the keys and values it holds, but the garbage collector, the JCA and the
  text field a person types into make copies. Run with `-XX:-HeapDumpOnOutOfMemoryError`, `-XX:+DisableAttachMechanism`
  and core dumps switched off, and read a secret where it is used instead of through a configuration, which holds it as
  a `String`.
- **A passphrase** is as strong as it is chosen. Neither the JDK nor WebCrypto offers Argon2, so a short one is easier
  to guess than it could be. Behind a passphrase, in a browser and behind a key service without a ledger an old file
  that is put back is not noticed, which the health tells as `Degraded`. `changePassphrase` replaces the keys of the
  secrets as well, so the old passphrase and an old file open nothing that is written later.
- **A browser.** A script of the page cannot read the key but can use it while the page is open. Whoever clears the data
  of the site deletes the vault.
- **The end of the audit trail.** Someone with the rights of the user can cut off what came after the last seal. The
  vault keeps that seal in its encrypted file, so `verifyAudit` finds a trail that was deleted, cut off before it or
  linked anew. Behind a keychain it keeps it there too; elsewhere an old file of the vault put back together with the
  trail of that time is not noticed. Only a sink on another machine keeps the end.
- **The mark of the vault.** `vault.mark` tells that there was a vault, so a deleted file is missed. Whoever deletes
  both gets a new, empty vault, and the log warns when the keychain knows another one. Nothing opens the old secrets
  that way. The mark also tells a file of another vault from the own one. It is a plain file: whoever may write to the
  directory can replace the file and the mark together by those of another installation with the same `service` under
  the same user, and the application opens that vault. Give installations that must not take the place of each other a
  `service` of their own.
- **The end of a vault.** `reset` deletes the keys in the keychain and closes the revision of the former vault in the
  ledger, so its old file opens nothing. When the keychain or the ledger does not answer at that moment, the vault
  remembers it and does it with the next start. The keys stay when the file and the mark name different vaults, because
  they may belong to another installation, and an application that got another name leaves the entries of its former
  name, because a copy may still use them. Delete them by hand when nothing does.
- **The lock.** `lock` waits five seconds at most for the file of the vault, then overwrites the keys, and tells the
  keychain afterwards. A keychain that waits for the user cannot keep them in memory.
- **A lost root key** means lost secrets. There is no recovery key.

**What was tried.** The contract of a keychain ran against the keychain of macOS and the GNOME Keyring in December 2026,
and the key of WebCrypto in a browser. The Credential Manager is covered by a test that runs on the pipeline. KWallet,
KeePassXC and the protected keychain of a signed application were not tried. The addon was not reviewed by an
independent party and is not certified; do that before you rely on it for critical infrastructure.

## Markdown

`kiro-ui-markdown` shows texts of people the application may not trust, such as answers of a model or comments.

- **No HTML.** Raw HTML is shown as its text. There is no switch for it.
- **No loading.** A picture appears only when the `ImageSource` of the application returns one; its destination is data
  until then. An address that is loaded tells its server that the text was read, so check it like any input.
- **Links are checked, not judged.** `LinkPolicy` allows `https`, `http` and `mailto` by default and neither relative
  links nor other schemes. The text of a link can name another address than its destination; an application that shows
  foreign texts asks before it opens one or shows the address.
- **An opened page learns nothing of the application.** In a browser a link opens a tab of its own without a way back
  to the page and without its address. An application that opens links itself passes `onLink`.
- **Bounded.** The length, the depth and the cells of the tables, of one and of all together, are held to `Limits`, the
  time grows with the length of the text. `load` reads long texts away from the user interface. A paragraph is laid out
  in pieces of at most 5,000 characters, since a letter with many marks costs the square of its length.
- **Extensions are code of the application.** One that throws while it reads or chooses shows the source of its block.
  One that throws while it draws, runs forever or loads something does what any composable of the application would.

## Formulas

`kiro-ui-math` reads formulas of people the application may not trust.

- **A notation, not a program.** There are no macros, no definitions, no files and no addresses, so a formula cannot
  expand, run or load anything.
- **Bounded.** The length, the depth and the size of tables are held to `Limits` before the work, and a sign that grows
  has a highest number of parts. What is beyond them shows its source, and so does a formula that is larger than a window
  can draw.

## Diagrams

`kiro-ui-diagram` reads diagrams of people the application may not trust.

- **A notation, not a program.** Links, scripts, looks and HTML in a text have no effect: `click` and `style` are left
  out, and a label is text. Nothing is loaded.
- **Bounded.** The length, the nodes, the links, their reach and the depth are held to `Limits` while the text is read
  and before the layout, which works in a fixed number of rounds. What is beyond them shows its source, and so does a
  picture that is larger than a window can draw. Names and sources are laid out in pieces like a paragraph of Markdown.

## Sound

`kiro-platform-audio` reads files of people the application may not trust.

- **Memory-safe decoders.** WAV, AIFF, MP3, FLAC and Ogg Vorbis are read in Kotlin. A damaged file ends in an
  `AudioFailure`; it cannot write past an array or run code.
- **Bounded.** Lengths, counts, channels, rates and tags are held to limits before memory is reserved. Files are read in
  pieces, so their size does not matter to the memory. A sample that is no number or louder than any sound is tamed
  before it reaches a filter or a device.
- **Except in a browser.** What Kiro does not read itself, the browser unpacks as a whole. Kiro measures such a file
  first and refuses one of more than 32 mebibytes, or of more than one gibibyte unpacked. A file that does not tell its
  length counts with the most it can hold.
- **A small file can hold hours.** Silence takes no space in FLAC or Ogg Vorbis, and a WAV file made from it does. A
  conversion ends at `AudioConversion.limit`, which is four gibibytes unless the application names less.
- **The codecs of the system are a risk of their own.** AAC, ALAC and Opus are read by native code of the operating
  system inside the process of the application. A flaw there reaches the application. Where foreign files are played in
  a sensitive environment, pass `AudioDecoders(isAskingSystem = false)`, which leaves only the decoders in Kotlin.
- **No network.** Sound comes from the `MediaSource` of the application and from nowhere else. The codecs of the system
  only get files whose kind Kiro knows by their first bytes, so a list of addresses never reaches them.
- **Names are bounded.** The players and the timeline show the first 2000 letters of a title, an artist and a clip.
- **Media controls show what plays.** With `AudioSessionEffect` or `MediaControls` every program of the same user, and
  on some systems the lock screen, can read the title, the artist, the cover and the position, and can send commands.
  Leave it out where that is confidential. Commands only play, hold, skip and seek; under Linux nobody can raise or end
  the application this way. Texts of a file are cut and cleaned before the system gets them. Under Linux a cover lies
  in a temporary directory of the user for as long as it is shown.

## Video

`kiro-platform-video` plays files of people the application may not trust.

- **The codecs of the system are the largest risk.** Kiro has no decoder for pictures of its own. AVFoundation, Media
  Foundation and GStreamer are native code inside the process of the application, and a flaw there reaches the
  application. Keep the system up to date, play foreign films only where they are needed, and pass
  `VideoDecoders(isAskingSystem = false)` where they are not. In a browser the film stays in its sandbox.
- **Bounded.** A picture has at most 16,384 pixels a side in the file and is decoded no larger than 1920 by 1920, from
  the first one on. At most four pictures wait at the same time, and a browser gets a film of at most one gibibyte.
- **No network.** The system gets the bytes from the `MediaSource` of the application piece by piece, never an address
  or a path. It only gets files whose kind Kiro knows by their first bytes, and is told which one it is, so that it
  takes a file for nothing else, such as a list of addresses. A film that refers to pictures elsewhere is not played.
- **Captions are text.** WebVTT and SubRip are read in Kotlin, at most eight mebibytes and 100,000 captions of 2000
  letters each, of which at most sixteen are shown at the same time. Styles, scripts and HTML in them have no effect.

## Web pages

`kiro-platform-web` runs pages of people the application may not trust, with their scripts.

- **Refused by default.** Without a policy a page can only be a text or a file the application brings along. Pages,
  resources, the bridge, downloads, the camera, the microphone and the location are allowed origin by origin. A policy
  without `resources` lets a page load from the origins of `pages` only.
- **What no policy changes.** A certificate that is not valid is never accepted, and no page reads files of the device
  by itself. Windows and downloads reach the application as events; nothing opens or is stored by itself. On macOS and
  Linux a person cannot give a page a file either: choosing one is cancelled, and what is dropped goes to the
  application. On Windows and in a browser a field for files works, and a page reads the file somebody chose in it.
  What is dropped on a page on Windows is not given to it.
- **The screen is nobody's.** On macOS and Linux no page gets a picture of the screen, whatever the policy says. On
  Windows it is refused as well where the WebView2 Runtime tells Kiro of the wish; an older one asks the person which
  part of the screen a page may see.
- **Every way out is held to the policy.** Redirects, sockets, workers, beacons, connections opened ahead and pages
  loaded ahead count like a picture. On macOS and Linux a filter of the engine holds them, and a test names a server in
  more than thirty ways and counts that nobody ever visits it, a script that clicks a link included. WebRTC and WebTransport, which no filter sees, are
  switched off unless `resources` allows any secure origin.
- **The bridge is narrow.** Only the main frame of an origin named in `bridge`, or of the application itself, is heard.
  A message is a text of at most one mebibyte, at most 32 of a document and 256 of a view are answered at the same time,
  and a page can only ask for names that have a handler. Check what a message says as you would a request from the network.
- **Pages of the application** run under a content security policy that follows `resources`. Their files are handed out
  only while such a page is shown. A foreign page in one of its frames can show a picture or run a script of the
  application whose path it knows, but never read it, so hand confidential things over through the bridge and not as a
  file. On Linux and Windows the engine does not say which frame follows a link. Beside a frame of another origin a link
  to a page of the application is therefore refused, and `WebEvent.Blocked` names nobody as the one who asked. Open such
  a page from the application.
- **A text is foreign.** `WebContent.Text` has no storage, no bridge and none of the files of the application.
- **Nothing is kept** unless the policy names a profile. Cookies and data go with the page. A named profile is kept by
  the engine in the data of the user, apart for each application, and is not encrypted: whoever has the files has the
  sessions in it. An application made with `jpackage` is known by its program, any other by where its jar or its main
  class lies. When that moves or gets another name, the application starts with an empty profile and the old one stays on
  the disk. An application that nothing tells apart from others gets no stored profile.
- **A press belongs to the application first.** Where content of the application lies over a page, it decides who gets a
  click, so a page never gets one meant for a dialog above it. The keyboard belongs to the application while the page
  asks something and while `isCovered` is set. On macOS a page keeps it under any other dialog or menu that opens without
  a click, so set `isCovered` while one is open over a page.
- **Dialogs name who asks.** The title holds the origin, or says that it is not known, so a page cannot pass its
  question off as one of the application. A page that asks again can be silenced, and stays so when it loads itself
  again, until the application opens a page.
- **The engine is a risk of its own.** WebKit, WebKitGTK and the WebView2 Runtime are native code and are mended by the
  updates of the operating system. They run pages in processes of their own, but keep the system up to date, and do not
  show foreign pages where that is not possible.
- **Addresses inside your network.** The policy names origins, not machines. Behind a proxy that resolves names itself,
  Kiro cannot see which machine an allowed name stands for.

**macOS.** Kiro calls five functions of WebKit that Apple does not document, each only where it exists: two switch
WebRTC, WebTransport and connections opened ahead of a click off, two say whether a person pressed and whether a server
redirected, and one writes the cookies of a profile before it closes. Without them a script takes WebRTC out of every
page, a press counts as one of a script, and a script that clicks a link can open a connection to any server, which
learns the name in the link, before Kiro refuses the page. Kiro also answers two questions Apple does not document:
AppKit asks with `_hitTest:dragTypes:` which view takes what is dragged and never hears of a page, and WebKit asks with
`_webView:requestDisplayCapturePermissionForOrigin:initiatedByFrame:withSystemAudio:decisionHandler:` for a picture of
the screen and is refused. On a system that asks in another way, a page could take a file somebody drops on it, and
WebKit would let the person choose what a page sees of the screen. The Mac App Store may refuse an application for these
functions.

**Linux.** GTK and WebKitGTK run in a helper beside the application, and WebKit locks up its pages with `bubblewrap` on
top; without it no page opens. The helper starts from memory that nobody can change afterwards, so no file of the user
can take its place, and it gets only the variables of the environment a desktop needs. What it sends is held to lengths
and checked like the page itself, and when it crashes the application shows a failure and goes on. WebKitGTK does not
say which frame asks something. A page with frames of other origins therefore asks in nobody's name, and gets the camera
or the microphone only when every origin in it may have them.

**Windows.** The browser process of WebView2 stands apart, its host runs in the application. Pages without a named
profile are private and leave no data. SmartScreen stays on. Certificates that are not valid, passwords for a site,
client certificates and addresses of other programs are refused without a question. WebView2 asks about requests but not
about sockets, redirects and what a worker loads, so Kiro writes the policy into every page before its first script, and
the engine holds the page to it. What is left:

- A worker whose script comes from a server the policy names can open a socket or a connection of WebTransport to one it
  does not name.
- Where the rules cannot be written, a server the policy names can send a request on to one it does not name: in a
  document or a frame in which its server or its `sandbox` lets no script run, and in a worker. The page cannot read the
  answer unless that other server allows it, but the request arrives there. Name only servers in `pages` and
  `resources` that send nobody on to an address a stranger chose.
- A rule with an IPv6 address or a `_` in its host cannot be spelled in the policy of a page. Sockets, redirects and
  workers are then held to the scheme of that rule only.
- The engine can look up the name of a machine, which tells its name server that a page mentioned it.
- The part for Windows is tested on the pipeline of Windows only.

Where that matters, let a firewall or a proxy decide which machines the engine reaches.

**Browser.** A foreign page stands in an `iframe`. The addresses it leads to are held to `pages`, its permissions and
its messages to theirs, but what it loads is not, and nothing can switch WebRTC off there. Set
`isScriptAllowed = false` for texts nobody checked. Its cookies and data belong to the browser; only Chromium keeps a
page without a named profile apart from them. When a server the policy names leads elsewhere, the page is refused, but
Chrome reports it as loaded. A file is shown as what its media type says, and only HTML gets the bridge. Where `pages`
covers the origin of the application itself, foreign pages stand there without cookies and storage. A foreign page can
still bring a page of that origin into a frame of its own, so let the server of the application forbid that with
`frame-ancestors`, and never serve files of others as pages of that origin.

## Native code

`kiro-platform-foreign` calls the operating system for every other module, on the desktop and only with
`--enable-native-access`.

- **The interfaces of Windows come from its headers.** COM, WinRT and WebView2 are called from C++ that is built with
  control flow guard, the mitigations for Spectre and the checks of `/sdl`. Kotlin holds numbers instead of addresses,
  so a call after `close` fails and touches no memory that was given back.
- **An exception of Objective-C is a failure and not the end.** Each message to a framework of macOS passes a guard that
  catches what is raised on the calling thread. Its name and the message are logged once, its reason never, because it
  can hold data of the user.
- **What the guard cannot hold** still ends the process: an exception that a framework raises on a thread of its own or
  in a block that libdispatch runs, an assertion, and a flaw in the memory of a framework.
- **The library travels in the artifact of its platform**, is unpacked into a new directory of the user and loaded from
  there. A library of the same name on the path never takes its place. It is loaded only where that artifact is left out
  and the application starts with `-Dkreate.jni.useLibraryPath=true`.
- **What the pipeline tests.** The library is tested on Windows with an x86-64 processor and on Macs with Apple silicon.
  For Macs with an Intel processor the pipeline builds it and proves with a probe how messages are called. For Windows
  and Linux on ARM64 it only builds, and the helper of the web engine for Linux is tested by hand with
  `KIRO_SYSTEM_TESTS=true`.

## Files and configuration

An administrator enforces values with a policy: files below the directory every user of the machine shares, which the
addon `Config` reads above the text of the user and the environment.

- **Where the policy lies.** `/etc/xdg/<name>/policy/` on Linux, `/Library/Application Support/<name>/config/policy/` on
  macOS and `C:\ProgramData\<name>\config\policy\` on Windows. No variable of the environment moves it, and a portable
  application and one in a browser have none. A configuration reads `policy/<id>.yaml`, or `policy/<id>/<id>.yaml` when
  the application declares profiles and the configuration takes them.
- **A policy at the wrong one of the two is enforced as well.** The health is degraded and the log names the right place
  as a warning. Two different policies at both places refuse the start.
- **It fails closed.** A policy that is not valid or has an unknown key refuses the start, whatever the application
  says about texts that are not valid. While the application runs, the last valid policy stays in force. A text of the
  user that is not valid never keeps a changed policy from applying.
- **Only an administrator may own it.** The directory of the machine, `policy` and everything in it, a link at the place
  it leads to, belong to `root`, or to `Administrators`, `SYSTEM` or `TrustedInstaller` on Windows, and nobody else may
  write to them but the groups `root`, `wheel` and `admin`. Withdrawn write permissions are not enough, because the
  owner of a file can grant them again. An application whose policy does not keep this rule, or cannot be read, does not start;
  `ChangeablePolicy.Warn` admits a changeable policy, never one that cannot be checked.
- **It is checked while the application runs**, every 30 seconds, also when the whole directory was exchanged. A policy
  that is there no longer in two checks in a row is withdrawn; one that became changeable or unreadable keeps its last
  values, and both degrade the health.
- **A storage in memory keeps the policy.** With `isVolatileAllowed` only the files of the user move to memory.

**What does not protect, and what to do about it:**

- **`system://` is not checked.** The defaults of the machine lie below the text of the user, so nothing is enforced by
  them, and their content is no more trusted than that text.
- **`C:\ProgramData` lets every user create a directory.** An installer creates `C:\ProgramData\<name>` itself, with
  `Administrators` as its owner and without the inherited right of `Users` to create files. Kiro checks the owner and
  whether the current user can write; it does not read the access lists for other accounts.
- **A browser may delete the storage of an origin**, vault and records of jobs included, unless it granted persistence.
  The application asks for it as it starts; a refusal is logged as a warning and degrades the health. Keep nothing there
  that exists nowhere else.

## Persistent jobs

The addon `Jobs` keeps a persistent job from running twice when the same application runs twice on one computer, or in
two tabs of one browser: only the instance that holds the lock `state://jobs/jobs.lock` runs it.

**What does not protect, and what to do about it:**

- **Other computers.** The lock is a lock of the file system of one computer, or of the Web Locks of one browser. Two
  servers that share a network drive may each believe they hold it. Run persistent jobs of a cluster through a scheduler
  with a lock of its own, such as one on etcd.
- **A run that is cut off.** An instance that loses the lock, is ended by the system or stops before a run ended leaves
  the mark `state://jobs/<id>.run`. The instance that takes over logs it, publishes `JobsEvent.CutOff` and treats the run
  as a misfire: with `Misfire.RunOnce`, the default, the job runs once more, whatever its trigger is, and with
  `Misfire.Skip` it does not. The action may so take effect twice, but a run that is cut off again is not repeated.
  Jobs whose action must not run halfway write their result so that it can be repeated; a job that must run at most once
  says `Misfire.Skip`.
- **An action that does not heed its cancellation.** A timeout, the loss of the lock and the end of the shutdown cancel
  a run, but nothing stops a thread that blocks. Such a run may go on beside the instance that took over. It is logged
  and degrades the health once it is two seconds over its timeout.
- **A lock file that is deleted or replaced.** The instance that holds the lock compares the file at its place with the
  one it locked every `standbyPoll`, 15 seconds, and gives the lock up when they differ. Until then two instances may
  run the same job.
- **The records.** Someone with the rights of the user can change a record in `state://jobs` and so move the next time
  of a job. A record that cannot be read or is not valid is treated as absent, so a one-time job that was done runs
  again; it is logged with the id of the job and degrades the health until the job ran. Records are not signed.
- **A clock that was wrong.** A job whose last run lies in the future is logged and degrades the health until it ran.
  A job with an interval keeps its pace at once; one with a cron expression waits until the time of that run, so that no
  time runs twice. `JobHandle.cancel` or deleting its record in `state://jobs` starts it anew.

## Single instance

The addon `Instance` lets a later start of an application hand its arguments, files and links to the running instance
over a local connection: a Unix domain socket in a directory of the user on Linux and macOS, a named pipe with a
protected DACL that rejects remote clients on Windows, and a `BroadcastChannel` of one origin in a browser.

- **Another user is kept out by construction.** The server checks the user of every peer and admits only the current
  user; a later start checks the user of the server before it sends a byte. A process of another user cannot hand
  anything over and is a separate instance.
- **Squatting is refused.** A socket or a pipe that another user opened under the same name is not trusted, so the later
  start never talks to it and fails closed.
- **The same user is the same trust boundary.** A process of the same user can do what the user can, so it can hand
  over what a start of the application could. That is why everything that comes over the connection is only an
  activation: bounded by `Limits` before it is read, only declared arguments, absolute normalized files and links of the
  allowed schemes without a user, at most four connections and ten handoffs a second. Whatever a handler of the
  application does with a link or a file, it must check like any input of the user.
- **Failing closed.** A later start that cannot reach the running instance fails rather than running twice. A running
  instance that cannot open its server keeps running without forwarding and degrades its health. An instance that shuts
  down refuses handoffs and keeps the lock until its files are written, so two instances never write at once.
- **A lock file that is deleted or replaced.** The lock belongs to the open file, not to its name. When something
  deletes or replaces `state://instance/instance.lock` while the application runs, the next start takes a lock of its
  own and runs beside it. Keep cleaners and synchronisation away from the state directory of the application.
- **Computers that share a home.** On Linux the lock is one per computer, told apart by a hash of `/etc/machine-id`, so
  two computers with one home over the network run one instance each and share its files. Computers cloned with the same
  machine id count as one, and the start on the second fails closed. A machine id that is there but cannot be read fails
  the start as well.
- **Not covered:** the named pipes of Windows run only on the pipeline of Windows, and the browser has no check of the
  user; any tab of the same origin can hand over.

## System events and inhibitors

The addon `System` can keep a computer from sleeping, from blanking its display and, on Windows and Linux, from shutting
down while an application drains. Misused, that drains batteries, keeps a locked machine awake or delays a shutdown an
administrator ordered.

- **Denied by default.** No kind of inhibitor is granted unless the application allows it with `allow` or the settings
  `inhibit.allowed` name it; the policy of an administrator replaces the kinds of the application and may only shorten
  `maxDuration`. A kind the settings withdraw ends at once.
- **Always bounded.** Every inhibitor has a timeout of at most `Limits.MAX_INHIBITION`, eight hours, and of at most the
  policy; at most 32 are held at once. The work before a sleep is cut at its budget and the deadline of the system, and
  the hold of a shutdown at 20 seconds. The system releases every inhibitor when the process ends.
- **Audited.** Every grant, end and refusal is published on `kiro.system.audit` and logged with the addon that held it,
  its kind, its duration and its reason code. A reason is a code by construction, never a text of a user.
- **Untrusted input.** A signal of D-Bus counts only from the current owner of its service, names and languages are
  bounded, and the detector reports what the system did not tell. The holder an addon names when it asks for an
  inhibitor is recorded as given; addons run in one process and are trusted as such.
- **Not covered:** the natives of Windows and Linux run only on the pipeline, the portal of Flatpak is tested against a
  fake bus, and in a browser a wake lock ends whenever the page is hidden.

## Autostart

The addon `Autostart` writes an entry that the system starts at the login of the user. Misused, that starts a program
the user never chose, every time they log in.

- **Entry tampering.** The entry of the application is read at every start and every change of the settings. One that
  points to another program or holds other values is replaced, or removed when the autostart is off, and audited as
  `AutostartEvent.Tampered` and in the log. Somebody with the rights of the user can still change the entry between two
  starts; the addon notices it at the next one and does not watch the file meanwhile.
- **Untrusted launcher.** The addon writes only the launcher the application names, never one it guesses, and only when
  it exists as a file or an `.app` bundle outside the temporary directory and the downloads of the user, also when a link
  leads there. Such a launcher breaks the autostart and degrades the health; a foreign entry is removed in that case.
- **Policy lock.** `enabled` in the policy `autostart` decides the autostart, and `locked: true` refuses `enable` and
  `disable`; both count at once, also when the user had set the same. The policy comes only from the directory
  `FileSystem` refuses when the user can change it. An entry the user turned off in the system stays off unless the
  policy enables the autostart, and one an administrator manages is never touched.
- **Not covered:** login items of MDM on macOS cannot be told apart, `/etc/xdg/autostart` on Linux is not read, MSIX on
  Windows is unsupported, and the natives of Windows and Linux run only on the pipeline.

## Verifying a Release

Releases are published to `https://repo.davils.com/releases` and signed with the release key of Davils; its
fingerprint is published in this section with the first release, so a consumer can pin it as a `trusted-key` in its
own `gradle/verification-metadata.xml`. A release also carries a signed build provenance attestation made by the
GitHub Actions run that built it:

```bash
gh attestation verify kiro-ui-components-jvm-1.0.0.jar --repo davils-com/kiro --signer-repo davils-com/kotlin-workflow
```

Snapshots in `https://repo.davils.com/snapshots` are neither signed nor attested and are not meant for production.
