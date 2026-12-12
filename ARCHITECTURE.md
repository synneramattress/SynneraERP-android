# Synnera Android Architecture & Conventions

This document defines the module structure, boundaries, and working rules for all four native Android apps of **Synnera Mattress LLP**. Every future part builds directly on these rules.

---

## 1. Modules and Responsibilities

| Module | Type | Responsibility |
| :--- | :--- | :--- |
| `:core:domain` | Pure Kotlin / JVM library | Shared pure-Kotlin types (`SynneraResult`, `SynneraAppInfo`, `SynneraAppType`, `SynneraEnvironment`, `SynneraVersionFormatter`, `SynneraBackendInfo`, `SynneraClock`, `AppLanguage`, `LanguagePreferenceStore`, `SynneraFormatters`, `TextSearchMatcher`, `AuthUser`, `AuthError`, `AuthEmailValidator`, `UserRole`, `AccountStatus`, `UserProfile`, `ProfileError`, `RoleGate`, `AccessGuard`, `VerifiedSessionAccess`, `SecurityProbe`, `SecurityProbeCatalog`, `SecurityProbeResult`) and repository **interfaces** (`AuthRepository`, `UserProfileRepository`, `SecurityProbeRepository`). Zero Android, Compose, or Firebase code. |
| `:core:common` | Android library | Shared Android-specific helpers (`SharedPreferencesLanguageStore`, `SynneraLocaleHelper`, `AppLanguageController`), base manifest theme (`Theme.Synnera`), and architecture/translation/hardcoded-string/Firebase-guard/domain tests. |
| `:core:data` | Android library | Firebase integration (`firebase-auth`, `firebase-firestore` via BoM), `SynneraFirebaseBackendReader`, `SynneraAuthRepository`, `FirebaseAuthErrorMapper`, `FirestoreUserProfileRepository` (server-first `Source.SERVER` read with 15s timeout), `FirestoreSecurityProbeRepository` (read-only `Source.SERVER` `limit(1)` probes), `UserProfileDocumentMapper`, `FirestoreProfileErrorMapper`, plus future repository **implementations** and local storage. All `com.google.firebase.*` imports live strictly here. |
| `:core:designsystem` | Android library | Official Synnera brand theme (`SynneraTheme`, Light/Dark/System modes, `#330066` purple, `#FFD700` gold, `SynneraExtendedColors`, spacing, shapes, Indic-safe system-font typography), reusable Compose UI component library (buttons, text/search fields + 300 ms debounce helper, cards, section headers, key-value rows, status badges, `SynneraCountBadge`, `SynneraFilterChipRow`, loading/error/empty/result state views, dialogs including `SynneraConfirmDialogStyle.Destructive`, `SynneraLocalizedContent`, `SynneraLanguagePickerDialog`, `SynneraScreen`, `SynneraTopBar` with bell-count overload, `SynneraBottomBar`, `SynneraPlaceholderDestination`), shared placeholder screen, and test-only `SynneraComponentGallery`. Zero navigation library dependency. |
| `:core:auth` | Android library | Reusable email/password login and session resolution (`LoginUiState`, `LoginViewModel`, `LoginScreen` with optional pre-login Language button, `SessionUiState` carrying `VerifiedSessionAccess` in `Ready`, `SessionViewModel` using `AccessGuard` with silent 10-minute foreground re-check, `SessionLoadingScreen`, `SessionBlockedScreen`, `SignedInAccountScreen`, `SignOutConfirmDialog` using destructive style, localized EN/HI/GU auth strings) shared across all four apps. Works only with `:core:domain` interfaces and `AccessGuard` — zero `:core:data`, Firebase, or navigation dependency. |
| `:apps:party` | Android app | Synnera Party app (`com.synnera.party` / `com.synnera.party.test`). Uses AndroidX Navigation Compose (`2.8.9`) behind `SessionUiState.Ready` (`PartyNavHost`, per-tab back stacks, top/bottom bars, placeholder destinations), live in-app language switching (Login + Profile, `SharedPreferences` + `SynneraLocalizedContent`), and top bar bell badge (count 0 until Phase 4). Includes the Test-only `SecurityCheckScreen` strictly inside `src/envTest` (opened from Profile; absent from `src/envMain`). |
| `:apps:admin` | Android app | Synnera Admin app (`com.synnera.admin` / `com.synnera.admin.test`). Owns its independent `AdminDestination` list and compile-ready `AdminNavHost` skeleton. |
| `:apps:sales` | Android app | Synnera Sales app (`com.synnera.sales` / `com.synnera.sales.test`). Owns its independent `SalesDestination` list and compile-ready `SalesNavHost` skeleton. |
| `:apps:employee` | Android app | Synnera Employee app (`com.synnera.employee` / `com.synnera.employee.test`). Owns its independent `EmployeeDestination` list and compile-ready `EmployeeNavHost` skeleton. |
| `:app` | Android app | Lightweight AI Studio preview host module (kept as-is for platform preview). |

---

## 2. Dependency Rules (Automatically Enforced)

1. **Apps depend on Core only:** `:apps:party`, `:apps:admin`, `:apps:sales`, and `:apps:employee` may depend only on `:core:*` modules. **Apps must never depend on each other.**
2. **Core never depends on Apps:** No `:core:*` module may depend on `:apps:*` or `:app`.
3. **One-way Core direction (updated in Part 2.2):**
   - `:core:domain` depends on **no** other project modules (and **nothing** from Android, Compose, or Firebase).
   - `:core:common` may depend **only** on `:core:domain`.
   - `:core:data` may depend **only** on `:core:domain` and `:core:common`.
   - `:core:designsystem` may depend **only** on `:core:domain` and `:core:common`.
   - `:core:auth` may depend **only** on `:core:domain`, `:core:common`, and `:core:designsystem` (never `:core:data`, Firebase, or any app).
4. **No circular dependencies:** Module A may never depend on Module B if B (directly or indirectly) depends on A.
5. **Write shared code once:** Brand colors, typography, shapes, spacing, login UI/ViewModel, and shared infrastructure live in `:core:*` and are never duplicated inside individual apps. No app may define its own `ColorScheme` or `Typography`.
6. **Firebase stays strictly inside `:core:data`:** No module outside `:core:data` may import `com.google.firebase.*`. Each app applies the Google Services plugin once its `src/envTest/google-services.json` and `src/envMain/google-services.json` files are added. For `:apps:party`, assemble/package/bundle tasks fail immediately with a clear error if either file is missing while unit tests and other modules still run. `FirebaseConfigGuardTest` enforces that Test and Main never share the same Firebase `project_id`.
7. **Navigation Compose stays strictly inside `:apps:*`:** AndroidX Navigation Compose (`androidx.navigation:navigation-compose`) is allowed **only** inside app modules (`:apps:*`), never in `:core:*`. Each app owns its own independent destination list and `NavHost` mounted exclusively behind `SessionUiState.Ready` (keyed by verified UID so sign-out, blocks, or switching users always discard the back stack).

These rules are verified automatically on every `./gradlew testDebugUnitTest` run by `ArchitectureBoundaryTest`.

---

## 3. App Architecture & Conventions

### MVVM with One-Way UI State
Every feature follows one strict direction:

```text
Compose Screen (UI) -> ViewModel -> UseCase / Repository Interface (:core:domain) -> Repository Implementation (:core:data)
```

- UI displays state from the ViewModel and sends user actions up to the ViewModel.
- Errors and loading states use the single shared `SynneraResult<T>` type in `:core:domain` (`Loading`, `Success`, `Error`).

### Design System & Theme Rule
- Every app wraps its UI in `SynneraTheme(mode = SynneraThemeMode.SYSTEM)`.
- Fixed Synnera brand colors (`#330066` purple and `#FFD700` gold) — no Android dynamic colors.
- System font only (no bundled custom font files).
- Contrast ratios are tested automatically by `SynneraContrastTest` (>= 4.5:1 for normal text, >= 3.0:1 for large text/UI chrome in both Light and Dark).

### Package Layout Inside Every App
Inside each `:apps:<app>` module:
- `com.synnera.<app>.feature.<featureName>.ui` — Jetpack Compose screens and screen-specific UI pieces
- `com.synnera.<app>.feature.<featureName>.viewmodel` — ViewModels and screen UI state classes
- `com.synnera.<app>.navigation` — App navigation routes and graph
- Shared business models always live in `:core:domain` (`com.synnera.core.domain`), **never** inside an app module.

### Naming & File Size
- Use clear, plain names (`OrderListScreen`, `OrderListViewModel`, `OrderRepository`).
- Keep **one main class per file**.
- Avoid giant files and giant ViewModels—split by feature and responsibility.

### Dependency Injection Recommendation (for Part 2.1)
No DI library is added in Phase 1. For **Part 2.1** (when Firebase and repositories are connected):
- **Recommended start:** Simple **constructor injection** with one lightweight `AppContainer` class per app that builds and holds shared repositories. It keeps build times fast, APK size tiny, and code easy to trace across four apps without adding code-generation overhead.
- **Alternative if complexity grows:** **Hilt** can be introduced later if multiple apps need deep scoped dependency graphs, since all constructors will already follow clean constructor injection.

---

## 4. How to Add a New Feature (Step by Step)

1. **Define models and contract in `:core:domain`:** Add pure Kotlin data models, business rules, repository interface, and use case using `SynneraResult`.
2. **Implement data access in `:core:data`:** Implement the repository interface (Firebase / local storage) and return `SynneraResult`.
3. **Add shared UI pieces in `:core:designsystem` (if reused across apps):** Keep app-specific layouts inside the app, styled with `SynneraTheme`.
4. **Build the feature inside `:apps:<app>`:**
   - Create `com.synnera.<app>.feature.<featureName>.viewmodel` (ViewModel exposing state using `SynneraResult`).
   - Create `com.synnera.<app>.feature.<featureName>.ui` (Compose screen reading state and string resources).
   - Register the screen route in `com.synnera.<app>.navigation`.
5. **Add all translations:** Put every visible string in `values/strings.xml` (English), `values-hi/strings.xml` (Hindi), and `values-gu/strings.xml` (Gujarati). Official brand names and the tagline *"Let your Life Flow"* stay untranslated English.
6. **Verify automatically:** Run `./gradlew testDebugUnitTest` (runs theme, contrast, unit, translation, and architecture boundary tests).

---

## 5. Non-Negotiable Project Rules

- **Access & Security Rule (mandatory for all future parts):** Every feature that reads data must get the signed-in profile from the session (`SessionUiState.Ready`, backed by `VerifiedSessionAccess` from `AccessGuard`); the Firestore security rules are the real protection; UI hiding is only convenience.
- **Test-only diagnostics stay strictly in `envTest`:** Diagnostic tools such as the Party Security check screen and its entry button live exclusively in `src/envTest` and must never appear in `src/main` or `src/envMain`.
- **Test and Main flavors:** Every app keeps `envTest` (`.test` application ID suffix) and `envMain` (plain application ID). Test builds must **never** point to Main Firebase projects, Main data, or Main settings.
- **Destructive Action Confirmation Rule (mandatory for all future parts):** Any delete, cancel-order, deactivate, or sign-out action MUST prompt the user through `SynneraConfirmDialog` with `style = SynneraConfirmDialogStyle.Destructive` (danger colours) before executing.
- **In-App Language & Formatting Rule:** All four apps share `AppLanguage`, `SharedPreferencesLanguageStore`, `SynneraLocaleHelper` (using `-u-nu-latn` for Latin digits `0-9` on API 26–36), `AppLanguageController`, `SynneraLocalizedContent`, `SynneraLanguagePickerDialog`, `SynneraFormatters` (Asia/Kolkata dates + custom Indian digit grouping), and `TextSearchMatcher`.
- **Translations & Zero Hardcoded UI Text:** Every user-visible word lives in XML string resources in **English**, **Hindi (`values-hi`)**, and **Gujarati (`values-gu`)**. Hardcoded UI string literals in non-test, non-gallery Compose code are strictly forbidden and enforced automatically by `TranslationCheckTest`. All keys are listed for proofreading in `docs/translations-review.md`.
- **Secrets:** Never store passwords, API keys, keystore passphrases, or private credentials in any project file. Pass signing passwords only through build-time properties or environment variables.
- **Project size limit (under 40 MB):** AI Studio enforces an ~51 MB project cap. Keep total project size under **40 MB**:
  - Keep **at most ONE APK** in the project (the target test APK inside `APK_DOWNLOAD/`). Delete any older APK before delivering a new one.
  - Delete all `build/`, `.gradle/`, `.build-outputs/`, and other apps' APKs after verifying builds.
  - Never save a `.zip` copy of the project inside the project folder.
- **Never reset the project:** Always continue building on the existing modules, files, application IDs, signing keystore (`signing/synnera-test.jks`), and git commit history. Never recreate the project from a blank template or rewrite git history.
