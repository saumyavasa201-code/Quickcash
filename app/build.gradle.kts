plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.group10"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.group10"
        minSdk = 30
        targetSdk = 34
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

    dependencies {

        implementation(libs.appcompat)
        implementation(libs.material)
        implementation(libs.activity)
        implementation(libs.constraintlayout)

        implementation(libs.firebase.database)

        testImplementation(libs.junit)
        testImplementation("org.mockito:mockito-core:4.5.1")
        testImplementation("org.mockito:mockito-inline:4.5.1")

        androidTestImplementation(libs.ext.junit)
        androidTestImplementation(libs.espresso.core)
        androidTestImplementation(libs.uiautomator)
        androidTestImplementation(libs.rules)

        androidTestImplementation("org.mockito:mockito-android:4.5.1")
    }
}