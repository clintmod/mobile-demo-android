plugins {
    id("com.android.application")
}

// The pipeline sets these. Passwords never go in a file.
fun pipeline(name: String) = providers.environmentVariable(name).orNull

android {
    namespace = "com.clintmod.mobiledemo.android"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.clintmod.mobiledemo.android"
        minSdk = 26 // Android 8. Older versions no longer get security fixes
        targetSdk = 37
        // The tag is the version, so there's no version to raise here.
        versionName = pipeline("VERSION") ?: "0.0.0"
        versionCode = pipeline("BUILD_NUMBER")?.toInt() ?: 1
        buildConfigField("String", "GIT_SHA", "\"${pipeline("GIT_SHA").orEmpty()}\"")
    }

    buildFeatures { buildConfig = true }

    val keystorePath = pipeline("KEYSTORE_PATH")
    if (keystorePath != null) {
        signingConfigs.create("upload") {
            storeFile = file(keystorePath)
            storePassword = pipeline("KEYSTORE_PASSWORD")
            keyAlias = pipeline("KEY_ALIAS")
            keyPassword = pipeline("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("upload") // unsigned on a laptop
        }
    }

    lint {
        warningsAsErrors = true
        // These start failing when Google ships something new. Dependabot reports that instead.
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }
}

kotlin { jvmToolchain(17) }

dependencies { testImplementation("junit:junit:4.13.2") }
