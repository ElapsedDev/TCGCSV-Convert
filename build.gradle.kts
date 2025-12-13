plugins {
    id("java")
    id("com.gradleup.shadow") version "9.3.0"
    id("maven-publish")
}

group = "dev.elapsed.tcg"
version = "1.0-0"

repositories {
    mavenCentral()
}

dependencies {

    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.1")


    compileOnly("org.projectlombok:lombok:1.18.24")
    annotationProcessor("org.projectlombok:lombok:1.18.24")

    testCompileOnly("org.projectlombok:lombok:1.18.24")
    testCompileOnly("org.projectlombok:lombok:1.18.24")
}

tasks {


    jar {
        manifest {
            attributes["Main-Class"] = "dev.elapsed.tcg.TCGConvert"
        }
    }

    shadowJar {
        archiveFileName.set("TCGCSV-Converter.jar")
        destinationDirectory.set(file("out"))
    }
}

//publishing {
//    publications.create<MavenPublication>("maven") {
//        from(components["java"])
//    }
//}
