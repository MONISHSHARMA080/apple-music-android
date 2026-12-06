import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val appleMusicDeveloperToken: String = (
    localProps.getProperty("APPLE_MUSIC_DEVELOPER_TOKEN")
        ?: System.getenv("APPLE_MUSIC_DEVELOPER_TOKEN")
        ?: ""
    ).replace("\"", "\\\"")

android {
    namespace = "com.applemusic.android"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.applemusic.android"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = System.getenv("APP_VERSION_NAME")
            ?.removePrefix("v")
            ?.takeIf { it.isNotBlank() }
            ?: "0.1.0-alpha"

        buildConfigField(
            "String",
            "APPLE_MUSIC_DEVELOPER_TOKEN",
            "\"$appleMusicDeveloperToken\"",
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystoreFile = System.getenv("KEYSTORE_FILE")
            val keystorePassword = System.getenv("KEYSTORE_PASSWORD")
            val releaseKeyAlias = System.getenv("KEY_ALIAS")
            val releaseKeyPassword = System.getenv("KEY_PASSWORD")
            if (
                !keystoreFile.isNullOrBlank() &&
                file(keystoreFile).exists() &&
                !keystorePassword.isNullOrBlank() &&
                !releaseKeyAlias.isNullOrBlank() &&
                !releaseKeyPassword.isNullOrBlank()
            ) {
                storeFile = file(keystoreFile)
                storePassword = keystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            val releaseConfig = signingConfigs.getByName("release")
            signingConfig = if (releaseConfig.storeFile != null) {
                releaseConfig
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":core:auth"))
    implementation(project(":core:playback"))
    implementation(project(":core:data"))

    implementation(project(":feature:home"))
    implementation(project(":feature:newtab"))
    implementation(project(":feature:radio"))
    implementation(project(":feature:library"))
    implementation(project(":feature:search"))
    implementation(project(":feature:nowplaying"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.bundles.navigation3)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.ktor3)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
