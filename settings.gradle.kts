pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "Synnera"

// Shared core modules (reusable across all four Synnera applications)
include(":core:utilities")
include(":core:designsystem")
include(":core:foundation")

// AI Studio streaming preview host module
include(":app")

// Four independent Synnera ERP Android application targets
include(":app-party")
include(":app-admin")
include(":app-sales")
include(":app-employee")
