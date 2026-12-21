# Security Policy

## Supported Versions

Security fixes are released for the latest minor version of the current major release.

| Version | Supported |
|---------|-----------|
| 0.1.x   | Yes       |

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
- a weakness in the build that lets an artifact other than the pinned and verified ones reach a release.

For the addon `Secrets`, these are in scope as well:

- a file of the vault that was changed, mixed, cut off or put back and is accepted, unless the vault stands behind a
  passphrase or a key of the browser and the file is an old one,
- a value or a key that shows up in a file, a log, an event, the audit trail, an exception or a `toString`,
- a vault that takes a weaker protection than it had, or than `minimumProtection` allows,
- a change of the audit trail between two seals that `verifyAudit` does not find,
- text of a secure field that reaches an assistive program.

The following are **not** vulnerabilities in Kiro:

- a vulnerability in Compose Multiplatform, Skiko, the JDK or a library of JetBrains; report those to the respective
  project,
- text that the application shows through a component and that looks misleading; the application decides what it
  shows.

## The vault

The addon `Secrets` protects the secrets of an application against someone who has its files: a copied home directory, a
backup, a lost disk, another user of the computer, or a program that may write to the file of the vault.

**What protects them.** A root key of 256 random bits, or one PBKDF2 derives from a passphrase with 1,200,000
iterations, encrypts a key set of Krypt, which encrypts each secret and the directory of their names with AES-256-GCM.
Every ciphertext is bound to its vault, its entry and its version, the directory to the revision of the file. The
keychain remembers the last revision. Values cross the bus of a Linux desktop encrypted, by the algorithm the Secret
Service prescribes, Diffie-Hellman over the 1024-bit group of RFC 2409 with AES-128; it keeps the key out of a recording
of the bus and is not meant to withstand an attacker who computes that group.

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
  to guess than it could be. Behind a passphrase and in a browser an old file that is put back is not noticed.
- **A browser.** A script of the page cannot read the key but can use it while the page is open. Whoever clears the data
  of the site deletes the vault.
- **The end of the audit trail.** Someone with the rights of the user can cut off what came after the last seal, or
  delete the file. Only a sink on another machine prevents that.
- **A lost root key** means lost secrets. There is no recovery key.

**What was tried.** The contract of a keychain ran against the keychain of macOS and the GNOME Keyring in December 2026,
and the key of WebCrypto in a browser. The Credential Manager is covered by a test that runs on the pipeline. KWallet,
KeePassXC and the protected keychain of a signed application were not tried. The addon was not reviewed by an
independent party and is not certified; do that before you rely on it for critical infrastructure.

## Persistent jobs

The addon `Jobs` keeps a persistent job from running twice when the same application runs twice on one computer, or in
two tabs of one browser: only the instance that holds the lock `state://jobs/jobs.lock` runs it.

**What does not protect, and what to do about it:**

- **Other computers.** The lock is a lock of the file system of one computer, or of the Web Locks of one browser. Two
  servers that share a network drive may each believe they hold it. Run persistent jobs of a cluster through a scheduler
  with a lock of its own, such as one on etcd.
- **A run that is cut off.** An instance that loses the lock, or is ended by the system, cancels the run it ran; the
  instance that takes over sees a missed time as a misfire, runs it once or skips it as the job says, and never twice.
  Jobs whose action must not run halfway write their result so that it can be repeated.
- **The records.** Someone with the rights of the user can change a record in `state://jobs` and so move the next time
  of a job. A record that cannot be read is treated as absent and degrades the health; it is not signed.

## Single instance

The addon `Instance` lets a later start of an application hand its arguments, files and links to the running instance
over a local connection: a Unix domain socket in a directory of the user on Linux and macOS, a named pipe with a
protected DACL that rejects remote clients on Windows, and a `BroadcastChannel` of one origin in a browser.

- **Another user is kept out by construction.** The server checks the user of every peer and admits only the current
  user; a later start checks the user of the server before it sends a byte. A process of another user, also an elevated
  one, cannot hand anything over and is a separate instance.
- **Squatting is refused.** A socket or a pipe that another user opened under the same name is not trusted, so the later
  start never talks to it and fails closed.
- **The same user is the same trust boundary.** A process of the same user can do what the user can, so it can hand
  over what a start of the application could. That is why everything that comes over the connection is only an
  activation: bounded by `Limits` before it is read, only declared arguments, absolute normalized files and links of the
  allowed schemes without a user, at most four connections and ten handoffs a second. Whatever a handler of the
  application does with a link or a file, it must check like any input of the user.
- **Failing closed.** A later start that cannot reach the running instance fails rather than running twice. A running
  instance that cannot open its server keeps running without forwarding and degrades its health.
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
- **Policy lock.** `enabled` in `policy://autostart.yaml` decides the autostart, and `locked: true` refuses every change
  of the user; the policy comes only from the directory `FileSystem` refuses when the user can change it. An entry the
  user turned off in the system stays off unless the policy enables the autostart, and one an administrator manages is
  never touched.
- **Not covered:** login items of MDM on macOS cannot be told apart, `/etc/xdg/autostart` on Linux is not read, MSIX on
  Windows is unsupported, and the natives of Windows and Linux run only on the pipeline.

## Verifying a Release

Releases are published to `https://repo.davils.com/releases` and signed with the release key of Davils; its
fingerprint is published in this section with the first release, so a consumer can pin it as a `trusted-key` in its
own `gradle/verification-metadata.xml`. A release also carries a signed build provenance attestation made by the
GitHub Actions run that built it:

```bash
gh attestation verify kiro-ui-components-jvm-0.1.0.jar --repo davils-com/kiro --signer-repo davils-com/kotlin-workflow
```

Snapshots in `https://repo.davils.com/snapshots` are neither signed nor attested and are not meant for production.
