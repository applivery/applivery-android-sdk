import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    val androidCompileSdk: Int by rootProject.extra
    val androidMinSdk: Int by rootProject.extra
    val androidTargetSdk: Int by rootProject

    namespace = "com.applivery.sample"

    compileSdk = androidCompileSdk

    defaultConfig {
        applicationId = "com.applivery.sample"
        minSdk = androidMinSdk
        targetSdk = androidTargetSdk

        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "APPLIVERY_APP_TOKEN", "\"${appliveryAppToken()}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
    }
    lint {
        abortOnError = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":sdk:impl"))

    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.lifecycle.viewmodel)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons.core)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

/**
 * Reads the Applivery app token from `local.properties` (not versioned) or from the
 * `APPLIVERY_APP_TOKEN` environment variable (CI). Never hardcode it in this file.
 */
fun appliveryAppToken(): String {
    val localProperties = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
    val token = localProperties.getProperty("applivery.appToken")
        ?: System.getenv("APPLIVERY_APP_TOKEN")
    if (token.isNullOrBlank()) {
        logger.warn(
            "Applivery app token not found: add `applivery.appToken=<YOUR_APP_TOKEN>` to " +
                "local.properties or set the APPLIVERY_APP_TOKEN environment variable to run the sample app."
        )
    }
    return token.orEmpty()
}
