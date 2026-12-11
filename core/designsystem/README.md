# :core:designsystem

Android library for Synnera Mattress LLP's shared visual design system.

## What lives here
- Official brand theme (`SynneraTheme`) supporting `SYSTEM`, `LIGHT`, and `DARK` modes
- Fixed Synnera brand colors (`#330066` purple primary, `#FFD700` gold accent) + `SynneraExtendedColors` (success, warning, info, brandGold)
- Shared spacing tokens (`4, 8, 12, 16, 24, 32 dp`), Material 3 shapes, and system-font typography scale
- Shared `FoundationPlaceholderScreen` and EN / HI / GU strings (with official untranslated tagline *"Let your Life Flow"*)
- Future reusable Compose component library (starting in Part 1.4)

## Rules
- May depend only on `:core:domain` and `:core:common`.
- Must never depend on `:core:data`, any `:apps:*` module, or `:app`.
- No Android dynamic color and no bundled custom font files.
