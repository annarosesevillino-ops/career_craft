plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

// 🔑 Read API keys from local.properties
val geminiApiKey: String =
    project.findProperty("GEMINI_API_KEY") as String? ?: ""

val openRouterApiKey: String =
    project.findProperty("OPENROUTER_API_KEY") as String? ?: ""

android {
    namespace = "com.example.careercraft"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.careercraft"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        // 🔐 BuildConfig API Keys
        buildConfigField(
            "String",
            "GEMINI_API_KEY",
            "\"$geminiApiKey\""
        )

        buildConfigField(
            "String",
            "OPENROUTER_API_KEY",
            "\"$openRouterApiKey\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    // Keep Java 11
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Enable BuildConfig generation
    buildFeatures {
        buildConfig = true
    }
}

dependencies {

    // --------------------------
    // UI + AndroidX Libraries
    // --------------------------
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    implementation(
        "androidx.recyclerview:recyclerview:1.3.1"
    )

    implementation(
        "androidx.cardview:cardview:1.0.0"
    )

    implementation(
        "androidx.fragment:fragment:1.5.7"
    )

    implementation(
        "androidx.navigation:navigation-fragment:2.6.0"
    )

    implementation(
        "androidx.navigation:navigation-ui:2.6.0"
    )

    // --------------------------
    // Networking
    // --------------------------
    implementation(
        "com.squareup.okhttp3:okhttp:4.10.0"
    )

    implementation(
        "com.squareup.okio:okio:3.0.0"
    )

    // --------------------------
    // Firebase
    // --------------------------
    implementation(
        platform("com.google.firebase:firebase-bom:34.5.0")
    )

    implementation(
        "com.google.firebase:firebase-auth:23.0.0"
    )

    implementation(
        "com.google.firebase:firebase-analytics"
    )

    implementation(
        "com.google.firebase:firebase-firestore:25.0.0"
    )

    implementation(
        "com.google.firebase:firebase-storage:21.0.0"
    )

    // --------------------------
    // Testing
    // --------------------------
    testImplementation(libs.junit)

    androidTestImplementation(libs.ext.junit)

    androidTestImplementation(libs.espresso.core)
}