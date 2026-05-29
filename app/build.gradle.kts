plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.torhristis.astacopter"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.torhristis.astacopter"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.02"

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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        viewBinding = true
    }
    buildToolsVersion = "36.0.0"
    packaging {
        resources {
            excludes += "/lib/arm64-v8a/libc++_shared.so"
            excludes += "/lib/armeabi-v7a/libc++_shared.so"
            excludes += "/lib/x86/libc++_shared.so"
            excludes += "/lib/x86_64/libc++_shared.so"
            excludes += "**/libc++_shared.so"
        }
    }
    packagingOptions {
        pickFirst("lib/arm64-v8a/libc++_shared.so")
        pickFirst("lib/armeabi-v7a/libc++_shared.so")
        pickFirst("lib/x86/libc++_shared.so")
        pickFirst("lib/x86_64/libc++_shared.so")
    }


}

dependencies {
    //noinspection UseTomlInstead
    implementation(platform("com.google.firebase:firebase-bom:34.8.0"))
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("com.google.android.flexbox:flexbox:3.0.0")
    // Основной Maps SDK
    implementation("com.mapbox.maps:android:11.16.6")
    implementation("com.mapbox.extension:maps-compose-ndk27:11.17.1")
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("com.mapbox.extension:maps-style:11.16.6")
    implementation("io.github.beyka:Android-TiffBitmapFactory:0.9.9.1")
    implementation("org.locationtech.proj4j:proj4j:1.4.1")
  //  implementation("com.github.johnjohndoe:TIFF:1.0.6")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
 //   implementation("com.github.beyka:android-tiff-bitmap-factory:1.0.2")
    implementation("org.locationtech.proj4j:proj4j:1.3.0")
    implementation("org.locationtech.proj4j:proj4j-epsg:1.2.2")
    implementation("com.github.mik3y:usb-serial-for-android:3.10.0")
    implementation("androidx.media3:media3-exoplayer:1.9.2")
    implementation("androidx.media3:media3-exoplayer-rtsp:1.9.2")
    implementation("androidx.media3:media3-ui:1.9.2")
    implementation("com.github.jai-imageio:jai-imageio-core:1.4.0")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("org.apmem.tools:layouts:1.10@aar")
    //noinspection Aligned16KB
    implementation("org.videolan.android:libvlc-all:3.6.5")
    implementation("androidx.core:core:1.17.0")
    implementation(libs.firebase.crashlytics.buildtools)
    implementation(libs.firebase.firestore)
    implementation(libs.recyclerview)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    implementation(libs.gridlayout)
    implementation(libs.gms.play.services.maps)
    implementation(libs.core.ktx)
 //   implementation(libs.cardview.v7)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}