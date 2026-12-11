# Synnera Android Architecture & Conventions

This document defines the module structure, boundaries, and working rules for all four native Android apps of **Synnera Mattress LLP**. Every future part builds directly on these rules.

---

## 1. Modules and Responsibilities

| Module | Type | Responsibility |
| :--- | :--- | :--- |
| `:core:common` | Android library | Shared small utilities (`SynneraAppInfo`, `SynneraEnvironment`, `SynneraVersionFormatter`), shared loading/error/success type (`SynneraResult`), and shared base strings. |
| `:core:domain` | Pure Kotlin / JVM library | Future business models, business rules, repository **interfaces**, and use cases. Zero Android, Compose, or Firebase code. |
| `:core:data` | Android library | Future repository **implementations**, Firebase / Firestore data access, and local storage. |
| `:core:designsystem` | Android library | Future Synnera brand theme (colors, typography, shapes) and reusable Compose UI components (built in Part 1.3). |
| `:apps:party` | Android app | Synnera Party app (`com.synnera.party` / `com.synnera.party.test`). |
| `:apps:admin` | Android app | Synnera Admin app (`com.synnera.admin` / `com.synnera.admin.test`). |
| `:apps:sales` | Android app | Synnera Sales app (`com.synnera.sales` / `com.synnera.sales.test`). |
| `:apps:employee` | Android app | Synnera Employee app (`com.synnera.employee` / `com.synnera.employee.test`). |
| `:app` | Android app | Lightweight AI Studio preview host module (kept as-is for platform preview). |

---

## 2. Dependency Rules (Automatically Enforced)

1. **Apps depend on Core only:** `:apps:party`, `:apps:admin`, `:apps:sales`, and `:apps:employee` may depend only on `:core:*` modules. **Apps must never depend on each other.**
2. **Core never depends on Apps:** No `:core:*` module may depend on `:apps:*` or `:app`.
3. **One-way Core direction:**
   - `:core:common` depends on **no** other project modules.
   - `:core:domain` may depend **only** on `:core:common` (and **nothing** from Android, Compose, or Firebase).*
   - `:core:data` may depend **only** on `:core:domain` and `:core:common`.
   - `:core:designsystem` may depend **only** on `:core:common`.
4. **No circular dependencies:** Module A may never depend on Module B if B (directly or indirectly) depends on A.
5. **Write shared code once:** Shared infrastructure lives in `:core:*` and is never copy-pasted into individual apps. Each app wires only the pieces it needs inside its own module.

*\*Note on `:core:domain` -> `:core:common`: `:core:domain` is a pure Kotlin/JVM module with zero dependencies in Part 1.2. Because `:core:common` currently still holds Part 1.1's placeholder Compose screen and Android resources, `:core:domain` will link to pure Kotlin common types once the UI/resources move to `:core:designsystem` in Part 1.3.*

These rules are verified automatically on every `./gradlew testDebugUnitTest` run by `ArchitectureBoundaryTest`.

---

## 3. App Architecture & Conventions

### MVVM with One-Way UI State
Every feature follows one strict direction:

```text
Compose Screen (UI) -> ViewModel -> UseCase / Repository Interface (:core:domain) -> Repository Implementation (:core:data)
```

- UI displays state from the ViewModel and sends user actions up to the ViewModel.
- Errors and loading states use the single shared `SynneraResult<T>` type in `:core:common` (`Loading`, `Success`, `Error`).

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

1. **Define models and contract in `:core:domain`:** Add pure Kotlin data models, business rules, repository interface, and use case.
2. **Implement data access in `:core:data`:** Implement the repository interface (Firebase / local storage) and return `SynneraResult`.
3. **Add shared UI pieces in `:core:designsystem` (if reused across apps):** Keep app-specific layouts inside the app.
4. **Build the feature inside `:apps:<app>`:**
   - Create `com.synnera.<app>.feature.<featureName>.viewmodel` (ViewModel exposing state using `SynneraResult`).
   - Create `com.synnera.<app>.feature.<featureName>.ui` (Compose screen reading state and string resources).
   - Register the screen route in `com.synnera.<app>.navigation`.
5. **Add all translations:** Put every visible string in `values/strings.xml` (English), `values-hi/strings.xml` (Hindi), and `values-gu/strings.xml` (Gujarati).
6. **Verify automatically:** Run `./gradlew testDebugUnitTest` (runs unit tests, translation checks, and architecture boundary checks).

---

## 5. Non-Negotiable Project Rules

- **Test and Main flavors:** Every app keeps `envTest` (`.test` application ID suffix) and `envMain` (plain application ID). Test builds must **never** point to Main Firebase projects, Main data, or Main settings.
- **Translations:** Every user-visible word lives in XML string resources in **English**, **Hindi (`values-hi`)**, and **Gujarati (`values-gu`)**. Hardcoded UI text in Kotlin is not allowed. Checked automatically by `TranslationCheckTest`.
- **Secrets:** Never store passwords, API keys, keystore passphrases, or private credentials in any project file. Pass signing passwords only through build-time properties or environment variables.
- **Project size limit (under 40 MB):** AI Studio enforces an ~51 MB project cap. Keep total project size under **40 MB**:
  - Keep **at most ONE APK** in the project (the target test APK inside `APK_DOWNLOAD/`). Delete any older APK before delivering a new one.
  - Delete all `build/`, `.gradle/`, `.build-outputs/`, and other apps' APKs after verifying builds.
  - Never save a `.zip` copy of the project inside the project folder.
- **Never reset the project:** Always continue building on the existing modules, files, application IDs, signing keystore (`signing/synnera-test.jks`), and git commit history. Never recreate the project from a blank template or rewrite git history.
