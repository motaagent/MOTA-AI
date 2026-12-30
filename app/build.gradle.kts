plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.motaagent.mota"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.motaagent.mota"
        minSdk = 26
        targetSdk = 35
        versionCode = 28
        versionName = "6.0"
        // The emulator in the automatic test is x86_64; phones get the two ARM builds.
        ndk { abiFilters += if (System.getenv("MOTA_EMULATOR") != null) listOf("x86_64") else listOf("armeabi-v7a", "arm64-v8a") }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        externalNativeBuild { cmake { targets += "motaspeak" } }
    }

    // A fixed signing key (from a GitHub secret) lets new APKs install over old ones.
    val motaKeystore = System.getenv("MOTA_KEYSTORE")
    if (motaKeystore != null) {
        signingConfigs.getByName("debug") {
            storeFile = file(motaKeystore)
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt") } }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.31.0")
    // Google sign-in, only to reach the app's own folder on the user's Drive.
    implementation("com.google.android.gms:play-services-auth:21.3.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
