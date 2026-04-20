plugins {
    kotlin("jvm")
}

private val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()
kotlin.jvmToolchain(libs.versions.kotlin.jvm.get().toInt())
java.toolchain.languageVersion.set(JavaLanguageVersion.of(libs.versions.kotlin.jvm.get().toInt()))
