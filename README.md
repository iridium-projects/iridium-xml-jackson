# iridium-xml-jackson

XML serialization component for [iridium](https://iridium4j.io), backed by
[Jackson XML](https://github.com/FasterXML/jackson-dataformat-xml).

It provides the `cc.asylum.iridium.serialization.xml.XMLMapper` implementation
discovered through `ServiceLoader` and a `SerializationContributor` that enables
`Serializable.Format.XML`, so `@Serializable(Serializable.Format.XML)` types
gain a generated `*XmlSerializationTarget`.
