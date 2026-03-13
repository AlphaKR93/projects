plugins {
    alias(libs.plugins.android.library)
}

kotlin {
    jvmToolchain(11)
}

val minTarget = libs.versions.android.min.get().split('.').map { it.toInt() }
val compileTarget = libs.versions.android.compile.get().split('.').map { it.toInt() }

android {
    namespace = "kr.alpha93.watchunlock.core"
    compileSdk {
        version = release(compileTarget.first()) {
            minorApiLevel = compileTarget.getOrNull(1)
            sdkExtension = compileTarget.getOrNull(2)
        }
    }

    defaultConfig {
        minSdk {
            version = release(minTarget.first())
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    api(libs.lyra)

    implementation(libs.androidx.core)
    implementation(libs.androidx.compat)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
