plugins {
    kotlin("jvm")

     id("dev.detekt")
}

private val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()
kotlin.jvmToolchain(libs.versions.kotlin.jvm.get().toInt())
java.toolchain.languageVersion.set(JavaLanguageVersion.of(libs.versions.kotlin.jvm.get().toInt()))

detekt {
    config.setFrom(rootProject.file("gradle/detekt.yaml"))
    buildUponDefaultConfig = true
}

dependencies {
    constraints {
    }
}

tasks {
    withType<dev.detekt.gradle.Detekt>().configureEach {
        reports {
            checkstyle.required.set(true)
            html.required.set(true)
            sarif.required.set(true)
            markdown.required.set(true)
        }
    }
}
