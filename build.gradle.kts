plugins {
    `java-library`
    `maven-publish`
}

group = "cn.firco"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

dependencies {
    api("com.fasterxml.jackson.core:jackson-annotations:2.23")
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testImplementation("tools.jackson.core:jackson-databind:3.3.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("base") {
            from(components["java"])
        }
    }
}
