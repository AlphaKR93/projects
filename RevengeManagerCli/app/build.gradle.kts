plugins {
    id("build-logic.kotlin.application")
}

application {
    mainClass = "kr.alpha93.revenge.patcher.RevengePatcher"
}

dependencies {
    implementation("com.github.ajalt.clikt:clikt:5.0.1")
    implementation("org.apache.commons:commons-compress:1.28.0")

    implementation("org.bouncycastle:bcprov-jdk18on:1.84")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.84")
    implementation("com.android.tools.build:apksig:9.2.1")
    implementation(project(":bin-res"))
}

tasks {
    run.configure {
        workingDir = file("run").apply { mkdirs() }
    }
}
