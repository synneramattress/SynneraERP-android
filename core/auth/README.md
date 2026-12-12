# :core:auth

Reusable email/password login feature shared across all four Synnera Android applications.

## What lives here
- `LoginUiState`, `LoginFieldError`, `LoginMessageKey` — immutable login state and typed message keys
- `LoginViewModel` — validates email/password, prevents double submission, calls `AuthRepository` (interface only)
- `LoginScreen` — themed Compose login UI with password show/hide, keyboard navigation, autofill hints, and forgot-password flow
- Localized English, Hindi, and Gujarati auth strings

## Rules
- Allowed project dependencies: `:core:domain`, `:core:common`, `:core:designsystem`.
- Must **never** depend on `:core:data`, import `com.google.firebase.*`, or depend on any `:apps:*` module (enforced automatically by `ArchitectureBoundaryTest`).
