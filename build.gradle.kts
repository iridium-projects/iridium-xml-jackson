import io.iridium4j.gradle.model.Slots

plugins {
    alias(iridiumLibs.plugins.iridium.component)
    id("iridium.java")
    id("iridium.publish")
    id("iridium.test")
}

iridiumComponent {
    provides.set(Slots.XML)
    mirrorProcessor.set(true)
}

dependencies {
    api(iridiumLibs.jackson.dataformat.xml)

    testImplementation("io.iridium4j:iridium-codegen")
}
