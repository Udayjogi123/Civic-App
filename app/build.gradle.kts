plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.ws.e_samadhan"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ws.e_samadhan"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
}

dependencies {
    // Core Android libraries
    implementation ("androidx.core:core-ktx:1.10.1")
    implementation ("androidx.appcompat:appcompat:1.6.1")

    // Material Design for modern UI components
    implementation ("com.google.android.material:material:1.9.0")

    // Constraint Layout for flexible UI design
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")

    // Google Services for Firebase and Maps integration
    implementation ("com.google.gms:google-services:4.3.15")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Firebase SDKs
    implementation("com.google.firebase:firebase-bom:32.2.2")
    implementation ("com.google.firebase:firebase-storage")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // Google Maps and Location services
    implementation ("com.google.android.gms:play-services-maps:18.1.0")
    implementation ("com.google.android.gms:play-services-location:21.0.1")

    // Testing dependencies
    testImplementation ("junit:junit:4.13.2")
    androidTestImplementation ("androidx.test.ext:junit:1.1.5")
    androidTestImplementation ("androidx.test.espresso:espresso-core:3.5.1")
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.navigation.fragment)
    implementation(libs.cronet.embedded)
    implementation(libs.play.services.location)
    implementation(libs.firebase.storage)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}