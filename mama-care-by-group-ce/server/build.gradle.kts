plugins {
    alias(libs.plugins.kotlin.jvm)
    application
    alias(libs.plugins.kotlin.serialization)
}

group = "com.example.mamacarebygroupce"
version = "1.0.0"

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.logging)
    
    // Database: Exposed Framework
    implementation("org.jetbrains.exposed:exposed-core:0.55.0")
    implementation("org.jetbrains.exposed:exposed-dao:0.55.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.55.0")
    
    // Database Driver: SQLite for local dev
    implementation("org.xerial:sqlite-jdbc:3.45.2.0")
    
    implementation(libs.logback.classic)
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.example.mamacarebygroupce.server.ApplicationKt")
}
