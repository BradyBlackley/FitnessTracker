plugins {
    id("java")
}

group = "org.example"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    val lombokVer = "1.18.48"
    compileOnly("org.projectlombok:lombok:$lombokVer")
    annotationProcessor("org.projectlombok:lombok:$lombokVer")
    implementation("org.apache.commons:commons-csv:1.14.1")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<ProcessResources>("processResources") {
    inputs.property("version", project.version)

    filesMatching("version.properties") {
        expand("version" to project.version)
    }
}