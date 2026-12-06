plugins {
    kotlin("jvm") version "2.4.20"
}

group = "kk.com"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("com.google.code.gson:gson:2.13.2")
}

kotlin {
    jvmToolchain(26)
}

tasks.test {
    useJUnitPlatform()
}