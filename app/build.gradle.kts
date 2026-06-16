plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.google.ksp)
}

android {
    namespace = "com.example.autismdetectionapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.autismdetectionapp"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        mlModelBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // Important for 16KB compatibility
    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    ksp("com.github.bumptech.glide:ksp:4.16.0")

    // ============================================
    // ML Kit Face Detection - USE PLAY SERVICES VERSION (16KB Compatible)
    // ============================================
    // This downloads the model dynamically instead of bundling native libs
    implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")

    // Image Picker
    implementation("com.github.Dhaval2404:imagepicker:2.1")

    // Coroutines with Play Services
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // ExifInterface
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // MultiDex
    implementation("androidx.multidex:multidex:2.0.1")

    // ============================================
    // TensorFlow Lite - USE PLAY SERVICES VERSION (16KB Compatible)
    // ============================================
    // These use Google Play Services runtime - no native libs bundled in APK
    implementation("com.google.android.gms:play-services-tflite-java:16.4.0")
    implementation("com.google.android.gms:play-services-tflite-support:16.4.0")

    // Optional: GPU delegate via Play Services
    implementation("com.google.android.gms:play-services-tflite-gpu:16.4.0")
}