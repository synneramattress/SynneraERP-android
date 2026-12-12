# :core:data

Android library for Synnera's shared data access and Firebase layer.

## What lives here
- Firebase SDK dependencies (`firebase-bom`, `firebase-auth`, `firebase-firestore` only)
- `SynneraFirebaseBackendReader` — reads the connected Firebase project ID and returns pure-Kotlin `SynneraBackendInfo`
- `res/raw/keep.xml` — preserves Google Services generated string resources during R8 resource shrinking
- Future repository **implementations**, Firestore data sources, and local storage

## Rules
- May depend only on `:core:domain` and `:core:common`.
- Must never depend on `:core:designsystem`, any `:apps:*` module, or `:app`.
- **All `com.google.firebase.*` imports stay strictly inside `:core:data`** (enforced automatically by `ArchitectureBoundaryTest`).
