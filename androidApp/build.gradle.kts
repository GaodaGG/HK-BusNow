import java.io.FileInputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
keystoreProperties.load(FileInputStream(keystorePropertiesFile))

android {
    namespace = "com.gg.busStation"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.gg.busStation.compose"
        minSdk = 28
        targetSdk = 37
        versionCode = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")).toInt()
        versionName = "1.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    // TODO: Fix APK naming for Gradle 9 + AGP 8.9.2
    // applicationVariants.configureEach { variant ->
    //     variant.outputs.configureEach { output ->
    //         val appName = "HKBusNow"
    //         val versionCode = variant.versionCode
    //         val buildType = variant.buildType.name
    //         val arch = output.getFilter(com.android.build.VariantOutput.ABI) ?: "universal"
    //         output.outputFileName = "${appName}_${versionCode}_${buildType}_${arch}.apk"
    //     }
    // }

    signingConfigs {
        create("config") {
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
            storeFile =
                file(
                    System.getenv("CI_KEYSTORE_PATH")
                        ?: keystoreProperties.getProperty("storeFile"),
                )
            storePassword = keystoreProperties.getProperty("storePassword")
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("config")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = true
            signingConfig = signingConfigs.getByName("config")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        dataBinding = false
        viewBinding = false
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
