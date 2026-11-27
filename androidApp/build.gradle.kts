plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "app.anyweather"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        // Placeholder. Google Play rejects com.example.*; the final id must be
        // chosen before the first upload because it cannot change afterwards.
        applicationId = "com.example.anyweather"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        buildConfig = true
    }

    // The deployed Worker's https address goes in the anyweatherWarningsUrl Gradle property.
    // Debug builds default to a Worker on this computer, reached with `adb reverse tcp:8787 tcp:8787`.
    val warningsUrl = providers.gradleProperty("anyweatherWarningsUrl").orNull

    // The upload key and its passwords never enter the repository. They come from the user's own
    // ~/.gradle/gradle.properties or from ORG_GRADLE_PROJECT_* environment variables.
    // Without them the release bundle is built unsigned.
    val signingNames = listOf(
        "anyweatherKeystore", "anyweatherKeystorePassword", "anyweatherKeyAlias", "anyweatherKeyPassword",
    )
    val signing = signingNames.associateWith { providers.gradleProperty(it).orNull.orEmpty() }
    val missing = signing.filterValues { it.isEmpty() }.keys
    require(missing.isEmpty() || missing.size == signingNames.size) {
        "Incomplete release signing settings, missing: ${missing.joinToString()}"
    }
    if (missing.isEmpty()) {
        signingConfigs {
            create("upload") {
                storeFile = file(signing.getValue("anyweatherKeystore"))
                storePassword = signing.getValue("anyweatherKeystorePassword")
                keyAlias = signing.getValue("anyweatherKeyAlias")
                keyPassword = signing.getValue("anyweatherKeyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "WARNINGS_URL", "\"${warningsUrl ?: "http://127.0.0.1:8787"}\"")
        }
        release {
            signingConfig = signingConfigs.findByName("upload")
            buildConfigField("String", "WARNINGS_URL", "\"${warningsUrl.orEmpty()}\"")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.activity.compose)
    implementation(libs.core.ktx)
    implementation(libs.coroutines.core)
}
