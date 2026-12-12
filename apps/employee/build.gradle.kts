plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

android {
  namespace = "com.synnera.employee"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.synnera.employee"
    minSdk = 26
    targetSdk = 36
    versionCode = 1
    versionName = "0.1.0"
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
  implementation(project(":core:designsystem"))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.navigation.compose)
  testImplementation(libs.junit)
}
