plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "com.synnera.party"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.synnera.party"
    minSdk = 26
    targetSdk = 36
    versionCode = 5
    versionName = "0.1.5"
  }

  val testKeystoreFile = rootProject.file("signing/synnera-test.jks")
  val testStorePassword = providers.gradleProperty("SYNNERA_TEST_STORE_PASSWORD")
    .orElse(providers.environmentVariable("SYNNERA_TEST_STORE_PASSWORD"))
    .orNull
  val testKeyPassword = providers.gradleProperty("SYNNERA_TEST_KEY_PASSWORD")
    .orElse(providers.environmentVariable("SYNNERA_TEST_KEY_PASSWORD"))
    .orNull

  signingConfigs {
    if (testKeystoreFile.exists() && !testStorePassword.isNullOrBlank() && !testKeyPassword.isNullOrBlank()) {
      create("synneraTest") {
        storeFile = testKeystoreFile
        storePassword = testStorePassword
        keyAlias = "synnera-test"
        keyPassword = testKeyPassword
      }
    }
  }

  flavorDimensions += "environment"
  productFlavors {
    create("envTest") {
      dimension = "environment"
      applicationIdSuffix = ".test"
      buildConfigField("String", "SYNNERA_ENV", "\"test\"")
      signingConfigs.findByName("synneraTest")?.let { signingConfig = it }
    }
    create("envMain") {
      dimension = "environment"
      buildConfigField("String", "SYNNERA_ENV", "\"main\"")
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      ndk {
        abiFilters += "arm64-v8a"
      }
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
    debug {
      isMinifyEnabled = false
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }
}

dependencies {
  implementation(project(":core:domain"))
  implementation(project(":core:common"))
  implementation(project(":core:data"))
  implementation(project(":core:designsystem"))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
}

if (
  file("src/envTest/google-services.json").exists() &&
  file("src/envMain/google-services.json").exists()
) {
  apply(plugin = "com.google.gms.google-services")
}
