import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// AI settings come from local.properties (not committed) or environment variables.
val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun setting(name: String, default: String): String =
    (localProps.getProperty(name) ?: System.getenv(name) ?: default).trim()

fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "sg.scamdrill"
    compileSdk = 35

    defaultConfig {
        applicationId = "sg.scamdrill"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"

        // Default: Google Gemini through its OpenAI-compatible endpoint.
        // Any OpenAI-compatible chat completions API works (OpenAI, Groq, OpenRouter, ...).
        buildConfigField(
            "String", "LLM_BASE_URL",
            quoted(setting("LLM_BASE_URL", "https://generativelanguage.googleapis.com/v1beta/openai")),
        )
        buildConfigField("String", "LLM_MODEL", quoted(setting("LLM_MODEL", "gemini-3.5-flash-lite")))
        buildConfigField("String", "LLM_API_KEY", quoted(setting("LLM_API_KEY", "")))
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
