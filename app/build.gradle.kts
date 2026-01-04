plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    id("kotlin-parcelize")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.example.eventhubkampus"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.eventhubkampus"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { viewBinding = true }

    // --- PENTING: CONFIG AGAR APLIKASI JALAN TANPA KABEL (RELEASE) ---
    buildTypes {
        release {
            // Kita matikan (false) agar Supabase tidak error membaca nama variabel
            isMinifyEnabled = false
            isShrinkResources = false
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
    kotlinOptions { jvmTarget = "11" }
}

dependencies {
    // --- UI CORE ---
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0") // Penting untuk Layout
    implementation("androidx.activity:activity-ktx:1.9.3")

    // --- NAVIGATION ---
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")

    // --- SUPABASE (Database Cloud) ---
    implementation("io.github.jan-tennert.supabase:postgrest-kt:2.5.0")
    implementation("io.github.jan-tennert.supabase:storage-kt:2.5.0")
    // Serializer JSON (Wajib)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    // --- KTOR ENGINE (JARINGAN) ---
    // Kita pakai OkHttp karena paling stabil untuk Android
    implementation("io.ktor:ktor-client-okhttp:2.3.12")
    // (Saya hapus ktor-client-android agar tidak bentrok)

    // --- ROOM DATABASE (Database Lokal) ---
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // --- GAMBAR (Glide) ---
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // --- LIFECYCLE (ViewModel & LiveData) ---
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    // TAMBAHAN WAJIB: Agar MutableLiveData di ViewModel tidak error
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")
}