// Standalone build: a pure Java 17 library.
// Published through JitPack: com.github.Mr-Alireza82:MAC:<tag>
plugins {
    `java-library`
    `maven-publish`
}

group = "io.github.mr-alireza82.mac"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

dependencies {
    // DES (and through it XOR and Base Conversion): https://github.com/Mr-Alireza82/DES
    api("com.github.Mr-Alireza82:DES:v1.1.0")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 17
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
