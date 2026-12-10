plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.thescene"
    compileSdk = 37

    defaultConfig {
        // Matches the Android app already registered on the shared Firebase project.
        applicationId = "com.thescene.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    implementation(libs.play.services.ads)
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}
