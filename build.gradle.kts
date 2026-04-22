plugins {
    kotlin("jvm") version "1.9.22"
    application
}

group = "com.digitalstore"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass.set("com.digitalstore.MainKt")
}

kotlin {
    jvmToolchain(17)
}
