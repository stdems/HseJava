plugins {
    java
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":orm"))
}

application {
    mainClass.set("Main")
}
