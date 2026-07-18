import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// ── Release signing ────────────────────────────────────────────────────────
// Reads credentials from keystore.properties (gitignored). The file is NOT
// committed — create it locally with:
//
//   storePassword=••••••••
//   keyPassword=••••••••
//   keyAlias=openagent-upload
//   storeFile=../openagent-upload.jks
//
// See RELEASE.md §3 for how to generate the keystore.
val keystoreProperties = Properties()
val keystoreFile = rootProject.file("keystore.properties")
if (keystoreFile.exists()) {
    keystoreProperties.load(FileInputStream(keystoreFile))
}

android {
    namespace = "com.tanvirts.turja.openagent"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tanvirts.turja.openagent"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (keystoreProperties.isNotEmpty()) {
                keyAlias = keystoreProperties["keyAlias"] as String?
                keyPassword = keystoreProperties["keyPassword"] as String?
                storeFile = (keystoreProperties["storeFile"] as String?)?.let { file(it) }
                storePassword = keystoreProperties["storePassword"] as String?
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.splashscreen)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)

    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:network"))
    implementation(project(":core:security"))
    implementation(project(":core:files"))
    implementation(project(":core:tools"))
    implementation(project(":core:mcp"))

    implementation(project(":provider:api"))
    implementation(project(":provider:openai"))
    implementation(project(":provider:anthropic"))
    implementation(project(":provider:gemini"))
    implementation(project(":provider:ollama"))
    implementation(project(":provider:custom"))

    implementation(project(":search:api"))
    implementation(project(":search:tavily"))
    implementation(project(":search:brave"))
    implementation(project(":search:serpapi"))
    implementation(project(":search:searxng"))
    implementation(project(":search:custom"))
    implementation(project(":search:duckduckgo"))
    implementation(project(":search:ranking"))

    implementation(project(":speech:api"))
    implementation(project(":speech:local"))
    implementation(project(":speech:whisper"))
    implementation(project(":speech:deepgram"))
    implementation(project(":speech:tts_local"))
    implementation(project(":speech:tts_cloud"))

    implementation(project(":feature:onboarding"))
    implementation(project(":feature:home"))
    implementation(project(":feature:chat"))
    implementation(project(":feature:voice"))
    implementation(project(":feature:research"))
    implementation(project(":feature:workspace"))
    implementation(project(":feature:scheduler"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:files"))

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext)
    androidTestImplementation(libs.espresso)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
}
