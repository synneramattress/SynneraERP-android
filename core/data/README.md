# :core:data

Android library for Synnera's shared data access layer.

## What goes here (in later parts)
- Repository **implementations** for the interfaces defined in `:core:domain`
- Firebase / Firestore data sources (starting in Phase 2)
- Local storage and caching helpers

## Rules
- May depend only on `:core:domain` and `:core:common`.
- Must never depend on `:core:designsystem`, any `:apps:*` module, or `:app`.
- Currently an empty skeleton in Phase 1, Part 1.2 (no Firebase or business code yet).
