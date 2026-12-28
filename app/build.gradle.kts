plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.legend.mc"
    compileSdk = 36
    ndkVersion = "27.2.12479018"

    defaultConfig {
        applicationId = "com.legend.mc"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "2.1"

        ndk {
            abiFilters += "arm64-v8a"
        }
        externalNativeBuild {
            cmake {
                cppFlags += "-std=c++20"
                arguments += listOf(
                    "-DCMAKE_PREFIX_PATH=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android",
                    "-Dtl-expected_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/tl-expected",
                    "-DxxHash_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/xxhash",
                    "-Dspdlog_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/spdlog",
                    "-Dfmt_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/fmt",
                    "-Dlibdeflate_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/libdeflate",
                    "-Dminizip-ng_DIR=${projectDir}/src/main/cpp/vcpkg_installed/arm64-android/share/minizip-ng"
                )
            }
        }
}

    signingConfigs {
        create("release") {
            storeFile = file("release-key.jks")
            storePassword = System.getenv("MC_KEYSTORE_PASSWORD") ?: ""
            keyAlias = "mclegend2026"
            keyPassword = System.getenv("MC_KEYSTORE_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("com.google.android.filament:filament-android:1.56.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.15")
}
