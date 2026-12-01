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
}

application {
    mainModule.set("toysocialnetwork");
    mainClass.set("application.StartApplication")
}