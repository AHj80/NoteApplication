import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dagger)
    alias(libs.plugins.kotlinserialization)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.ahj.noteapplication"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ahj.noteapplication"
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "2.5"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val properties = Properties()
        val localPropertiesFile = project.rootProject.file("local.properties")
        if (localPropertiesFile.exists())
            properties.load(localPropertiesFile.inputStream())
        val supabaseUrl = properties.getProperty("SUPABASE_URL") ?: ""
        val supabaseApikey = properties.getProperty("SUPABASE_APIKEY") ?: ""

        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_APIKEY", "\"$supabaseApikey\"")

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // ktor
    implementation(libs.ktor.client.okhttp)

    // responsive
    implementation(libs.responsive)

    // room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // kotlin serialization
    implementation(libs.kotlinserialization.retrofit)

    // dagger hillt
    implementation(libs.daggerhillt.android)
    ksp(libs.daggerhillt.compiler)

    // retrofit
    implementation(libs.retrofit2)
    implementation(libs.httplogging)

    // coroutine
    implementation(libs.coroutine.android)
    implementation(libs.coroutine.core)

    //navigation
    implementation(libs.navigation.compose)
    implementation(libs.hillt.navigation.compose)

    //dataStore
    implementation(libs.datastore)

    // lottie
    implementation(libs.lottie.compose)

    // Icons
    implementation(libs.androidx.compose.material.icons.extended)


    // Foundation
    implementation(libs.foundation)

    //security
    implementation(libs.tink.android)

    //supabase
    implementation(platform(libs.bom))
    implementation(libs.auth.kt)


    // TextRichEditor
    implementation(libs.richtexteditor)

    //worker
    implementation(libs.workmanager)
    implementation(libs.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    //proguard
    implementation(libs.concurrent.ktx)
    implementation(libs.concurrent.features)
    implementation(libs.errorprone.annotations)

    //biometric
    implementation(libs.biometric)

    // crashlytics
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)


    //Unit test
    testImplementation(libs.test.junit4)
    testImplementation(libs.test.coroutine)
    testImplementation(libs.test.mockk)
    testImplementation(libs.test.truth)
    testImplementation(libs.test.turbine)
}