plugins {
    `java-library`
}

group = "kr.alpha93"

repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    api("org.jspecify:jspecify:1.0.0")
    api("com.google.guava:guava:33.6.0-jre")

    compileOnly("org.jetbrains:annotations:26.1.0")
    compileOnlyApi("com.google.auto.value:auto-value-annotations:1.11.1")
    annotationProcessor("com.google.auto.value:auto-value:1.11.1")
}
