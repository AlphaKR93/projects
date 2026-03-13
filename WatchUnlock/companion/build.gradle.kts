plugins {
    alias(libs.plugins.android.application)
    kotlin("plugin.compose")
}

kotlin {
    jvmToolchain(11)
}

val minTarget = libs.versions.android.wear.min.get().split('.').map { it.toInt() }
val compileTarget = libs.versions.android.wear.compile.get().split('.').map { it.toInt() }
val versionData = ReleaseChannel.parseVersion(rootProject.version.toString())

android {
    namespace = rootProject.group.toString()
    compileSdk {
        version = release(compileTarget.first()) {
            minorApiLevel = compileTarget.getOrNull(1)
            sdkExtension = compileTarget.getOrNull(2)
        }
    }

    defaultConfig {
        applicationId = "kr.alpha93.watchunlock"
        versionCode = versionData.first
        versionName = versionData.second

        minSdk {
            version = release(minTarget.first())
        }
        targetSdk {
            version = release(compileTarget.first())
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    useLibrary("wear-sdk")

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isJniDebuggable = false
            isPseudoLocalesEnabled = false

            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.core)
    implementation(libs.androidx.core.splash)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.health)
    implementation(libs.androidx.wear.tooling.preview)

    implementation(platform(libs.compose))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)

    implementation(libs.compose.activity)

    implementation(libs.compose.wear.ui.tooling)
    implementation(libs.compose.wear.material3)
    implementation(libs.compose.wear.foundation)

    implementation(libs.gms.wearable)

    androidTestImplementation(platform(libs.compose))
    androidTestImplementation(libs.compose.ui.test.junit4)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}

enum class ReleaseChannel(val display: String) {
    SNAPSHOT("Snapshot"),
    NIGHTLY("Nightly"),
    CANARY("Canary"),
    DEV("Dev"),

    ALPHA("Alpha"),
    BETA("Beta"),
    PRE("Preview"),
    PROD("Production");

    companion object {

        const val METADATA_VERSION = 0 shl 27

        val PATTERN = "^(?<major>\\d+)\\.(?<minor>\\d+)\\.(?<patch>\\d+)(?:-(?<channel>[A-Z]+))?(?:\\+(?<build>[a-z0-9]+))?$".toRegex()

        @JvmStatic
        fun parseVersion(versionName: String): Pair<Int, String> {
            val groups = PATTERN.matchEntire(versionName)!!.groups

            val major = groups["major"]!!.value.toInt()
            val minor = groups["minor"]!!.value.toInt()
            val patch = groups["patch"]!!.value.toInt()
            val channel = valueOf(groups["channel"]?.value ?: "PROD")
            val build = groups["build"]?.value?.toInt() ?: 0

            val display = "$major.$minor.$patch ${channel.display}${if (build != 0) " (Build $build)" else ""}"

            val versionInt = METADATA_VERSION or
                    (major shl 22) or
                    (minor shl 16) or
                    (patch shl 9) or
                    (build shl 3) or
                    channel.ordinal
            return versionInt to display
        }

    }
}
