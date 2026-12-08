plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

javafx{
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml");
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.mockito:mockito-core:5.15.2")
    testImplementation("org.mockito:mockito-junit-jupiter:5.15.2")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainModule.set("toysocialnetwork");
    mainClass.set("application.StartApplication")
}

tasks.test{
    useJUnitPlatform()
}