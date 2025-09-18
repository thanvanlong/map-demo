plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.longtv.imagegrid"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.longtv.imagegrid"
        minSdk = 24
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        viewBinding = true
    }

    packaging {
        resources {
            excludes += "META-INF/NOTICE.md"
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/LICENSE.txt"
            excludes += "META-INF/DEPENDENCIES"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("org.maplibre.gl:android-sdk:11.5.0")
    implementation("org.maplibre.gl:android-sdk-geojson:5.9.0")
    implementation("io.coil-kt:coil:2.5.0")
    implementation("org.maplibre.gl:android-plugin-annotation-v9:1.0.0")
    implementation("io.noties.markwon:core:4.6.2")
    implementation("com.graphhopper:graphhopper-core:6.2")
    val media3_version = "1.8.0"
    implementation("androidx.media3:media3-exoplayer:$media3_version")
    implementation("androidx.media3:media3-exoplayer-rtsp:$media3_version")

    implementation("androidx.media3:media3-ui:$media3_version")
    implementation ("com.github.pedroSG94:RTSP-Server:1.3.6")
    implementation("com.github.pedroSG94.RootEncoder:library:2.6.1")
}