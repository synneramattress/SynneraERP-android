# Synnera Native Android

Multi-module Kotlin + Jetpack Compose + Material 3 codebase for the four native Android applications of **Synnera Mattress LLP** (*"Let your Life Flow"*).

For detailed architecture rules, dependency boundaries, design tokens, package conventions, and step-by-step instructions for adding new features, see **[ARCHITECTURE.md](ARCHITECTURE.md)**.

## Project Structure

| Module | Application ID (Main) | Application ID (Test) | Purpose |
| :--- | :--- | :--- | :--- |
| `:core:domain` | — (Kotlin/JVM library) | — | Pure Kotlin shared types (`SynneraResult`, `SynneraAppInfo`), future business models, repository interfaces, and use cases (no Android/Firebase/Compose) |
| `:core:common` | — (Android library) | — | Android-specific shared helpers, base manifest theme, and automated boundary/translation tests |
| `:core:data` | — (Android library) | — | Future repository implementations and data access (Firebase/local storage in later parts) |
| `:core:designsystem` | — (Android library) | — | Synnera brand theme (`SynneraTheme`: Light/Dark/System, `#330066` purple, `#FFD700` gold), design tokens, placeholder screen, and EN / HI / GU strings |
| `:apps:party` | `com.synnera.party` | `com.synnera.party.test` | Synnera Party app |
| `:apps:admin` | `com.synnera.admin` | `com.synnera.admin.test` | Synnera Admin app |
| `:apps:sales` | `com.synnera.sales` | `com.synnera.sales.test` | Synnera Sales app |
| `:apps:employee` | `com.synnera.employee` | `com.synnera.employee.test` | Synnera Employee app |
| `:app` | `com.aistudio.synnera.hubxqk` | — | AI Studio preview host module |

Apps may depend only on `:core:*` modules and never on each other. Core modules never depend on apps. See [ARCHITECTURE.md](ARCHITECTURE.md) for the exact dependency rules.

## Test and Main Environments

Each of the four apps defines two product flavors in the `environment` dimension:

- **`envTest`** (Test): adds `.test` to the application ID, labels the app with `(Test)`, and reads Firebase configuration from `apps/<app>/src/envTest/google-services.json` (starting in Part 2.1).
- **`envMain`** (Main): uses the plain application ID, plain app name, and reads Firebase configuration from `apps/<app>/src/envMain/google-services.json` (starting in Part 2.1).

*(Android Gradle Plugin reserves the literal names `test` and `main` for unit tests and base source sets, so the flavors are named `envTest` and `envMain`.)*

Because the Test and Main flavors have different application IDs, both can be installed side by side on the same Android phone.

## Signing for Test Builds

Test builds are signed with the fixed keystore at `signing/synnera-test.jks` (alias `synnera-test`). Passwords are never stored in Gradle files; pass them via Gradle properties or environment variables:

```bash
./gradlew :apps:party:assembleEnvTestRelease \
  -PSYNNERA_TEST_STORE_PASSWORD="<store-password>" \
  -PSYNNERA_TEST_KEY_PASSWORD="<key-password>"
```

## Languages & Automatic Checks

All user-facing text is provided in:
- English (`values/strings.xml`)
- Hindi (`values-hi/strings.xml`)
- Gujarati (`values-gu/strings.xml`)

Run `./gradlew testDebugUnitTest` to execute all unit tests (theme, WCAG contrast, translation completeness, and module boundary checks).
