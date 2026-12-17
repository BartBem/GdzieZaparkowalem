
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.legacy.kapt)

    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.gdziezaparkowalem"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.gdziezaparkowalem"
        minSdk = 26 //najnizszy oslugiwany poziom
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf(
                    "androidx.**",
                    "kotlin.**",
                    "kotlinx.**"
                )
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Natywna mapa Android
    implementation("org.maplibre.gl:android-sdk:13.5.4")

    // Nawigacja
    implementation(
        "androidx.navigation:navigation-compose:2.10.2"
    )

    // Lokalizacja GPS
    implementation(
        "com.google.android.gms:play-services-location:21.4.0"
    )

    // Room - lokalna baza danych
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    kapt("androidx.room:room-compiler:2.8.5")

    // Globalny stan aplikacji
    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4"
    )


    // Firebase Authentication
    implementation(
        platform("com.google.firebase:firebase-bom:34.19.0")
    )
    implementation("com.google.firebase:firebase-auth")

    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")

    // Testy
    testImplementation(libs.junit)

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )
    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )
    androidTestImplementation(
        libs.androidx.espresso.core
    )
    androidTestImplementation(
        libs.androidx.junit
    )

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )
    debugImplementation(
        libs.androidx.compose.ui.tooling
    )


}
