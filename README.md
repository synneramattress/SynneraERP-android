# Synnera Native Android Foundation

Multi-module Kotlin + Jetpack Compose + Material 3 foundation for the four native Android applications of **Synnera Mattress LLP**.

## Project Structure

| Module | Application ID (Main) | Application ID (Test) | Purpose |
| :--- | :--- | :--- | :--- |
| `:core:common` | — (library) | — | Shared Kotlin utilities, placeholder Compose screen, and EN / HI / GU strings |
| `:apps:party` | `com.synnera.party` | `com.synnera.party.test` | Synnera Party app |
| `:apps:admin` | `com.synnera.admin` | `com.synnera.admin.test` | Synnera Admin app |
| `:apps:sales` | `com.synnera.sales` | `com.synnera.sales.test` | Synnera Sales app |
| `:apps:employee` | `com.synnera.employee` | `com.synnera.employee.test` | Synnera Employee app |
| `:app` | `com.aistudio.synnera.hubxqk` | — | AI Studio preview host module |

Every app module depends only on `:core:common`. Apps never depend on each other.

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

## Languages

All user-facing text is provided in:
- English (`values/strings.xml`)
- Hindi (`values-hi/strings.xml`)
- Gujarati (`values-gu/strings.xml`)

Run `./gradlew :core:common:testDebugUnitTest` to execute the unit tests and translation completeness check.
