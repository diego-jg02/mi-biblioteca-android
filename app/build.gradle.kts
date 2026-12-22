plugins {
    alias(libs.plugins.android.application)
}

// La clave es opcional: puede definirse en ~/.gradle/gradle.properties o como
// variable de entorno. El repositorio nunca necesita contener la credencial.
val googleBooksApiKey = providers.gradleProperty("GOOGLE_BOOKS_API_KEY")
    .orElse(providers.environmentVariable("GOOGLE_BOOKS_API_KEY"))
    .orElse("")

android {
    namespace = "com.example.bibliotecproyecto"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.bibliotecproyecto"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField(
            "String",
            "GOOGLE_BOOKS_API_KEY",
            "\"${googleBooksApiKey.get()}\""
        )
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.recyclerview)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
