plugins {
    id("com.android.application")
}

// The pipeline sets these. Passwords never go in a file.
fun pipeline(name: String) = providers.environmentVariable(name).orNull

// The copy of Android that the screen tests run on. Robolectric can download it by itself, but then
// it's outside Gradle's cache and our list of checksums.
val testAndroid = configurations.create("testAndroid")
val testAndroidFolder = layout.buildDirectory.dir("test-android")
val copyTestAndroid = tasks.register<Sync>("copyTestAndroid") {
    from(testAndroid)
    into(testAndroidFolder)
}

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

    testOptions {
        unitTests {
            isIncludeAndroidResources = true // the screen tests need the real manifest and theme
            all {
                it.dependsOn(copyTestAndroid)
                it.systemProperty("robolectric.offline", "true")
                it.systemProperty("robolectric.dependency.dir", testAndroidFolder.get().asFile.path)
            }
        }
    }

    lint {
        warningsAsErrors = true
        // These start failing when Google ships something new. Dependabot reports that instead.
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation("com.jakewharton.timber:timber:5.0.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    // Each Robolectric release wants one exact build of this. If they don't match, the screen tests
    // fail and name the file they're missing.
    testAndroid("org.robolectric:android-all-instrumented:15-robolectric-14663667-2-i7")
}
