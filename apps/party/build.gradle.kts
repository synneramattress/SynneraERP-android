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
    versionCode = 11
    versionName = "0.2.1"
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

  testOptions {
    unitTests {
      isIncludeAndroidResources = true
    }
  }
}

dependencies {
  implementation(project(":core:domain"))
  implementation(project(":core:common"))
  implementation(project(":core:data"))
  implementation(project(":core:designsystem"))
  implementation(project(":core:auth"))
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.navigation.compose)

  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
}

val envTestGoogleServicesFile = file("src/envTest/google-services.json")
val envMainGoogleServicesFile = file("src/envMain/google-services.json")

if (envTestGoogleServicesFile.exists() && envMainGoogleServicesFile.exists()) {
  apply(plugin = "com.google.gms.google-services")
}

val verifyPartyFirebaseConfigs = tasks.register("verifyPartyFirebaseConfigs") {
  val testConfigFile = envTestGoogleServicesFile
  val mainConfigFile = envMainGoogleServicesFile
  doLast {
    val missingFiles = mutableListOf<String>()
    if (!testConfigFile.exists()) {
      missingFiles += "apps/party/src/envTest/google-services.json"
    }
    if (!mainConfigFile.exists()) {
      missingFiles += "apps/party/src/envMain/google-services.json"
    }
    if (missingFiles.isNotEmpty()) {
      throw GradleException(
        "Synnera Party build blocked: missing required Firebase configuration file(s): " +
          "${missingFiles.joinToString(", ")}. Both envTest and envMain google-services.json " +
          "files must be present before assembling or packaging Synnera Party.",
      )
    }
  }
}

tasks.configureEach {
  if (
    name.startsWith("assemble") ||
    name.startsWith("package") ||
    name.startsWith("bundle")
  ) {
    dependsOn(verifyPartyFirebaseConfigs)
  }
}
