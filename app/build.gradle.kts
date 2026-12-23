import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val sazumi_build = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
val sazumi_keystore = rootProject.file("sazumi.jks")

android {
    namespace = "com.sazumi.mewora"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sazumi.mewora"
        minSdk = 30
        targetSdk = 35
        versionCode = sazumi_build
        versionName = "1.0.$sazumi_build"
    }

    signingConfigs {
        if (sazumi_keystore.exists()) {
            create("sazumi") {
                storeFile = sazumi_keystore
                storePassword = System.getenv("SAZUMI_KEY_PASSWORD")
                keyAlias = System.getenv("SAZUMI_KEY_ALIAS")
                keyPassword = System.getenv("SAZUMI_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("sazumi") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.ui.text.ExperimentalTextApi",
            "kotlinx.coroutines.ExperimentalCoroutinesApi"
        )
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
}
