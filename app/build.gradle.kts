plugins {
    alias(libs.plugins.android.application)
    id("org.jlleitschuh.gradle.ktlint") version "13.1.0"
}

android {
    namespace = "com.example.taskmanager"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.taskmanager"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isDebuggable = true

            resValue("string", "variant_name", "TaskManager DEV")

            buildConfigField(
                "String",
                "API_URL",
                "\"https://dev.example.com/\"",
            )
        }

        create("staging") {
            initWith(getByName("debug"))

            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            isDebuggable = true

            matchingFallbacks += listOf("debug")

            resValue("string", "variant_name", "TaskManager TEST")

            buildConfigField(
                "String",
                "API_URL",
                "\"https://staging.example.com/\"",
            )
        }

        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true

            resValue("string", "variant_name", "TaskManager")

            buildConfigField(
                "String",
                "API_URL",
                "\"https://api.example.com/\"",
            )

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    buildFeatures {
        buildConfig = true
        resValues = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
