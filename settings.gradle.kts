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

// Shared core modules
include(":core:common")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":core:auth")

// Four independent Synnera ERP Android applications
include(":apps:party")
include(":apps:admin")
include(":apps:sales")
include(":apps:employee")

// AI Studio preview host module
include(":app")
