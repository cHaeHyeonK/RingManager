import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}
// local.properties에서 API 키 읽기
val localProperties = Properties().apply {

    val propertiesFile =
        rootProject.file("local.properties")

    if (propertiesFile.exists()) {

        propertiesFile.inputStream().use {

            load(it)
        }
    }
}
android {
    namespace = "com.example.ringmanager"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }
    buildFeatures {
        buildConfig = true
        viewBinding = true;
    }

    defaultConfig {
        applicationId = "com.example.ringmanager"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        // 기존 NewsAPI Key
        buildConfigField(
            "String",
            "SERPAPI_KEY",
            "\"${localProperties.getProperty("SERPAPI_KEY", "")}\""
        )


        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SERPAPI_KEY", "\"${localProperties.getProperty("SERPAPI_KEY")}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("com.google.firebase:firebase-database")

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // Retrofit2
    implementation("com.squareup.retrofit2:retrofit:2.11.0")

    // 문자열 응답 처리
    implementation("com.squareup.retrofit2:converter-scalars:2.11.0")

// JSON 응답 처리
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.cardview:cardview:1.0.0")
    // ====================================
    // Firebase
    // ====================================

    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))

    // Firebase 로그인
    implementation("com.google.firebase:firebase-auth")

    // Firebase Firestore
    implementation("com.google.firebase:firebase-firestore")

    // Firebase Realtime Database
    implementation("com.google.firebase:firebase-database")

    // Firebase Storage
    implementation("com.google.firebase:firebase-storage")
    implementation("com.naver.maps:map-sdk:3.24.1")

}