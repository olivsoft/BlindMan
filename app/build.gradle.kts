plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ch.olivsoft.android.blindman"
    compileSdk = 37
    compileSdkMinor = 2
    defaultConfig {
        applicationId = "ch.olivsoft.android.blindman"
        minSdk = 24
        versionCode = 39
        versionName = "1.39"
    }
    buildTypes {
        debug {
            buildConfigField("boolean", "USE_COMPOSE", "true")
        }
        create("debug_xml") {
            initWith(getByName("debug"))
            buildConfigField("boolean", "USE_COMPOSE", "false")
            applicationIdSuffix = ".xml"
            isDebuggable = true
        }
        release {
            buildConfigField("boolean", "USE_COMPOSE", "true")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
    signingConfigs {
        create("release") {
        }
    }
    buildFeatures {
        viewBinding = true
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi"
        )
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.play.services.ads)
    implementation(libs.material)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.material3.window.size.class1)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.work.runtime.ktx)
    debugImplementation(libs.androidx.ui.tooling)
}
