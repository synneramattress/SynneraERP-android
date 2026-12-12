# :core:designsystem

Android library for Synnera Mattress LLP's shared visual design system and reusable UI components.

## What lives here
- **Theme (`theme/`):** `SynneraTheme` (`SYSTEM`, `LIGHT`, `DARK`), fixed brand colors (`#330066` purple, `#FFD700` gold), `SynneraExtendedColors` (success, warning, info, brandGold), `SynneraSpacing`, `SynneraShapes`, and system-font `SynneraTypography`.
- **Reusable components (`component/`):**
  - Buttons: `SynneraPrimaryButton`, `SynneraSecondaryButton`, `SynneraTextButton`, `SynneraDangerButton`
  - Inputs: `SynneraTextField`, `SynneraSearchField`
  - Cards & layout helpers: `SynneraCard`, `SynneraSectionHeader`, `SynneraKeyValueRow`
  - Status: `SynneraStatusBadge` (`Success`, `Warning`, `Info`, `Error`, `Neutral`, `Gold`)
  - State screens: `SynneraLoadingState`, `SynneraErrorState`, `SynneraEmptyState`, `SynneraResultContent`
  - Dialogs: `SynneraConfirmDialog`, `SynneraInfoDialog`
  - Screen wrapper: `SynneraScreen`
- **Test-only gallery (`gallery/`):** `SynneraComponentGallery`, accessible only from the placeholder screen in the Test environment.
- **Placeholder screen & strings:** `FoundationPlaceholderScreen` and EN / HI / GU string resources (keeping *"Let your Life Flow"* untranslated).

## Rules
- May depend only on `:core:domain` and `:core:common`.
- Must never depend on `:core:data`, any `:apps:*` module, or `:app`.
- No Android dynamic color, no bundled custom font files, and no `material-icons-extended`.
