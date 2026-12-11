# :core:domain

Pure Kotlin/JVM library for Synnera's shared business layer and pure-Kotlin core types.

## What lives here
- Shared pure-Kotlin types: `SynneraResult`, `SynneraAppInfo`, `SynneraEnvironment`, `SynneraVersionFormatter`
- Future business data models shared across apps
- Future business rules, validation logic, repository **interfaces**, and use cases

## Rules
- **Pure Kotlin only:** Must never depend on Android, Jetpack Compose, Firebase, or any other project module.
- Other `:core:*` modules and all `:apps:*` modules may depend on `:core:domain`.
