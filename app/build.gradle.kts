import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)   // generates serializers for @Serializable routes
    alias(libs.plugins.ksp)                    // code generator for Room and Hilt; must come before room and hilt
    alias(libs.plugins.room)                   // exports the database schema as JSON
    alias(libs.plugins.hilt)                   // makes @AndroidEntryPoint work
}

// local.properties is not in Git. A fresh clone has no key (or no file): the build passes with an empty value.
val localProperties = Properties().apply {
    val soubor = rootProject.file("local.properties")
    if (soubor.exists()) soubor.inputStream().use { load(it) }
}
val meteoApiKlic: String = localProperties.getProperty("meteoApiKlic", "")

android {
    namespace = "cz.utb.meteodenik"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cz.utb.meteodenik"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Keeps the key out of Git, NOT out of the APK: there it stays readable, see AUDIT.md.
        buildConfigField("String", "METEO_API_KLIC", "\"$meteoApiKlic\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true   // R8: shrinks code and resources, optimizes, obfuscates
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true   // needed for BuildConfig.DEBUG and METEO_API_KLIC
    }

}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

// Database schema JSON (schemas/.../1.json) belongs in Git: migrations cannot be checked without it.
room { schemaDirectory("$projectDir/schemas") }

// Room generates Kotlin instead of Java.
ksp { arg("room.generateKotlin", "true") }

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)     // viewModel()
    implementation(libs.androidx.lifecycle.runtime.compose)       // collectAsStateWithLifecycle()
    implementation(libs.androidx.navigation.compose)              // NavHost, NavController
    implementation(libs.retrofit)                                 // HTTP client generated from an interface
    implementation(libs.retrofit.kotlinx.serialization)           // Retrofit <-> kotlinx.serialization bridge
    implementation(libs.kotlinx.serialization.json)               // JSON <-> objects
    implementation(platform(libs.okhttp.bom))                     // aligned OkHttp versions
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)               // request/response logging (debug only)
    implementation(libs.androidx.room.runtime)                    // Room incl. suspend and Flow support
    ksp(libs.androidx.room.compiler)                              // ksp(), NOT implementation()
    implementation(libs.androidx.datastore.preferences)           // settings as key-value pairs
    implementation(libs.hilt.android)                             // dependency injection
    ksp(libs.hilt.android.compiler)                               // ksp(), NOT implementation()
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose) // hiltViewModel()
    implementation(libs.androidx.work.runtime.ktx)                // WorkManager + CoroutineWorker
    implementation(libs.androidx.hilt.work)                       // @HiltWorker, HiltWorkerFactory
    ksp(libs.androidx.hilt.compiler)                              // generates worker factories; ksp(), NOT implementation()
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}