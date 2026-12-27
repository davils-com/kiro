# Contributing to Kiro

Thank you for helping to build Kiro. This document explains how a change gets in. The binding rules for code,
tests and the build are in [AGENTS.md](AGENTS.md); read it before your first change.

## Code of Conduct

Everyone who takes part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## How to Contribute

1. Open an issue for anything larger than a small fix, so the approach can be agreed on first. Security problems
   are never reported as an issue; see [SECURITY.md](SECURITY.md).
2. Branch from `develop` and keep the change to one concern.
3. Run `./gradlew check` until it is green. It needs JDK 25, network access and the tools for the native library, which
   [AGENTS.md](AGENTS.md#verify) names for each system.
4. Open a pull request against `develop` and describe what changed and why.

## Development Standards

### One command before you push

```bash
./gradlew check
```

It compiles with warnings as errors, runs Detekt, the tests, coverage, the API check, the license header check,
the changelog check, Trivy and the Kreate assurance gate. A pull request is only merged when it is green.

### The theme decides every detail

A component never uses Material and never draws a value of its own: every color, length, text style, shadow and
duration comes from the theme or from its style, its parts are slots and its texts are parameters. A change ships
with a test that renders the component with a changed style. [AGENTS.md](AGENTS.md#theme-and-styles) has the rules.

### The public API is a gate

The `api/*.api` dumps of every module under `kiro-ui/` record the binary API. A deliberate change is recorded with
`./gradlew kreateApiDump`, gets an entry in [CHANGELOG.md](CHANGELOG.md) and, when it breaks compatibility, waits for
the next major version.

### Documentation

Every public declaration has KDoc with `@since`. Internal and private declarations have none, and there are no
other comments.

## Changing a Dependency

Every dependency, the classpath of `build-logic` included, is locked and verified. After changing
`gradle/libs.versions.toml`, refresh both and review what changed:

```bash
./gradlew kreateResolveAndLockAll :build-logic:dependencies --write-locks --no-configuration-cache
```

```bash
./gradlew --write-verification-metadata pgp,sha256 --export-keys --no-configuration-cache check
```

A new dependency other than a library of JetBrains needs the approval of a maintainer.

## Snapshots and Releases

`gradle.properties` holds the version in development. Every push to `develop` publishes it as a `-SNAPSHOT` to
`https://repo.davils.com/snapshots`. A release is the tag of that version without a `v`, such as `1.0.0`, pushed
on a commit of `main`; the pipeline signs it, publishes it to `https://repo.davils.com/releases` and attests it.
`kreateReleaseGuard` refuses a tag that does not equal the version, a tag on a commit outside `main` and a build with
snapshot tooling, such as a Kreate snapshot. Before the tag, the version gets its section in
[CHANGELOG.md](CHANGELOG.md) and its line in the table of [SECURITY.md](SECURITY.md); `check` compares that table with the
version.

### What GitHub has to enforce

The files of this repository cannot protect themselves: whoever can push a commit can change them. These settings are
part of a release, and an administrator checks them before every tag:

- **The secrets of a release live in environments.** The environment `release` holds `MAVEN_USERNAME`,
  `MAVEN_PASSWORD`, `SIGNING_KEY`, `SIGNING_KEY_ID` and `SIGNING_PASSWORD`, admits the tags `[0-9]*` only, needs the
  approval of a person other than the one who started the run and allows no administrator past its rules. The
  environment `snapshot` holds the two of Maven and admits `develop` only. No secret of the organization reaches this
  repository, because every workflow of every branch could read it.
- **Rulesets protect `main`, `develop` and the tags `[0-9]*`.** A change of `main` and `develop` needs a pull request, the
  status check `Pipeline / Pipeline` and the review of a code owner; only administrators push a tag, and nobody moves or
  deletes one.
- **The default branch carries `.github`.** GitHub reads the weekly schedule, `dependabot.yml`, the issue forms and the
  security policy from the default branch only. Until the first release has brought them to `main`, `develop` is the
  default branch.
- **The security features are on**: private vulnerability reporting, which SECURITY.md names first, Dependabot alerts,
  secret scanning and push protection.

## Commit Messages

Conventional Commits in English with the module as scope, such as `feat(components): add a stepper` or
`fix(icons): keep filled paths filled`. A breaking change is marked with `!` and a `BREAKING CHANGE:`
footer.
