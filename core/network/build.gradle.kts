plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "jp.keiphoto.weather.modules.core.network"
    compileSdk = 36
    defaultConfig { minSdk = 24 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}

kotlin { jvmToolchain(17) }

dependencies {
    api(libs.okhttp)
    implementation(libs.androidx.core.ktx)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:${libs.versions.coroutines.get()}")
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
