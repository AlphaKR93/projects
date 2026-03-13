plugins {
    alias(libs.plugins.android.application)
    kotlin("plugin.compose")

    alias(libs.plugins.wire)

    idea
}

kotlin {
    jvmToolchain(11)
    compilerOptions {
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
        )
    }
}

val minTarget = libs.versions.android.min.get().split('.').map { it.toInt() }
val compileTarget = libs.versions.android.compile.get().split('.').map { it.toInt() }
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

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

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

wire {
    kotlin {
        android = true
    }
}

idea {
    module {
        sourceDirs.add(file("src/main/proto"))
    }
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.core)
    implementation(libs.androidx.compat)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.constraint)

    implementation(libs.material)
    implementation(libs.wire)

    implementation(platform(libs.compose))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.activity)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)

    implementation(libs.gms.wearable)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}

tasks {
    val clearProtos by registering {
        buildFile.resolve("generated/source/wire").deleteRecursively()
    }

    withType<com.squareup.wire.gradle.WireTask> {
        dependsOn(clearProtos)
    }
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
