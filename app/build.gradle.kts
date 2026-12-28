plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

val key = file("zyx-release.jks")
val run = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1

android {
    namespace = "com.henrywizzrd.zyx.android"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig {
        applicationId = "com.henrywizzrd.zyx.android"
        minSdk = 26
        targetSdk = 36
        versionCode = run
        versionName = "0.1.$run"
        // the emulator is refused by YouTube: there every song plays one test sound served by scripts/try.sh
        val tryout = providers.gradleProperty("emulator").isPresent
        buildConfigField("String", "TRY_SOUND", if (tryout) "\"http://10.0.2.2:8123/sound.m4a\"" else "\"\"")
        // -Paside: a copy that installs next to the real app, with its own name and data, and never renews itself
        val aside = providers.gradleProperty("aside").isPresent
        if (aside) applicationId = "com.henrywizzrd.zyx.android.lab"
        manifestPlaceholders["appName"] = if (aside) "ZYX thử" else "ZYX Android"
        buildConfigField("Boolean", "ASIDE", aside.toString())
        manifestPlaceholders["cleartext"] = tryout.toString()
        buildConfigField("String", "COMMIT", "\"${(System.getenv("GITHUB_SHA") ?: "local").take(8)}\"")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        if (key.exists()) create("zyx") {
            storeFile = key
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("zyx") ?: signingConfigs.getByName("debug")
        }
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            if (providers.gradleProperty("emulator").isPresent || providers.gradleProperty("aside").isPresent) include("x86_64")
            isUniversalApk = false
        }
    }
    lint { checkReleaseBuilds = false }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.activity.compose)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    implementation(libs.quickjs)
    implementation(libs.zxing) // draws My QR code
}
