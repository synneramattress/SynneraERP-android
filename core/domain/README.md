# :core:domain

Pure Kotlin/JVM library for Synnera's shared business layer.

## What goes here (in later parts)
- Business data models shared across apps
- Business rules and validation logic
- Repository **interfaces** (contracts only, not implementations)
- Use cases

## Rules
- **Pure Kotlin only:** Must never depend on Android, Jetpack Compose, Firebase, or any `:apps:*` module.
- **Allowed dependency:** Only `:core:common` (pure Kotlin types) when needed.
- Currently an empty skeleton in Phase 1, Part 1.2.
