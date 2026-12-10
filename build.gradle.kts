plugins {
    alias(libs.plugins.iridium.component)
    alias(libs.plugins.iridium.test)
}

iridiumComponent {
    provides.set("xml")
    mirrorProcessor.set(true)
}

dependencies {
    api(libs.jackson.dataformat.xml)

    testImplementation("cc.asylum:iridium-codegen")
}

repositories {
    mavenCentral()
}

extensions.configure<PublishingExtension> {
    repositories.clear()
    repositories {
        maven {
            name = "releases"
            url = uri("https://maven.iridium4j.io/releases")
            credentials(PasswordCredentials::class.java)
        }
    }
}

tasks.withType(PublishToMavenRepository::class.java).configureEach {
    enabled = repository.name == "releases"
}
