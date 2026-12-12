plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.synnera.core.common"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    minSdk = 26
    consumerProguardFiles("consumer-rules.pro")
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
}

dependencies {
  implementation(project(":core:domain"))
  implementation(libs.androidx.core.ktx)
  implementation(libs.kotlinx.coroutines.core)

  testImplementation(libs.junit)
}
