plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "jp.keiphoto.weather.modules.core.design_system"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
    buildFeatures {
        compose = true
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(project(":core:model"))
    implementation(project(":core:liquid-glass"))
    api(composeBom)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)
    api("androidx.compose.foundation:foundation")
    api(libs.haze)
    implementation(libs.haze.materials)
    implementation(libs.androidx.core.ktx)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:${libs.versions.coroutines.get()}")
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
