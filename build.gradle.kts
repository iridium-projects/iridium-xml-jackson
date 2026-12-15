plugins {
    alias(iridiumLibs.plugins.iridium.component)
    id("iridium.java")
    id("iridium.publish")
    id("iridium.test")
}

iridiumComponent {
    provides.set("xml")
    mirrorProcessor.set(true)
}

dependencies {
    api(iridiumLibs.jackson.dataformat.xml)

    testImplementation("cc.asylum:iridium-codegen")
}
