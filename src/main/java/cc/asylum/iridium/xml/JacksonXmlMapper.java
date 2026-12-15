package cc.asylum.iridium.xml;

import cc.asylum.iridium.core.result.Result;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.SerializationTarget;
import cc.asylum.iridium.serialization.SerializationType;
import cc.asylum.iridium.serialization.xml.XMLMapper;
import tools.jackson.dataformat.xml.XmlMapper;

/**
 * {@link XMLMapper} backed by Jackson's XML data format.
 */
public final class JacksonXmlMapper implements XMLMapper {

  private final XmlMapper xmlMapper;

  /**
   * Creates a mapper using a default {@link XmlMapper}.
   */
  public JacksonXmlMapper() {
    final var xmlMapper = XmlMapper.builder()
      .build();

    this(xmlMapper);
  }

  /**
   * Creates a mapper using the given {@link XmlMapper}.
   *
   * @param xmlMapper the Jackson XML mapper to delegate to
   */
  public JacksonXmlMapper(final XmlMapper xmlMapper) {
    this.xmlMapper = xmlMapper;
  }

  /**
   * Serializes a value to an XML string.
   *
   * @param target the value and its declared type
   * @return the XML string, or an error if the format is not XML
   */
  @Override
  public <T> Result<String, Exception> serialize(final SerializationTarget<T> target) {
    return Result.of(() -> {
      if (target.format() != Serializable.Format.XML) {
        throw new IllegalArgumentException(
          "JacksonXmlMapper cannot serialize format " + target.format());
      }

      return xmlMapper.writeValueAsString(target.value());
    });
  }

  /**
   * Serializes a value to XML bytes.
   *
   * @param target the value and its declared type
   * @return the XML bytes, or an error if the format is not XML
   */
  @Override
  public <T> Result<byte[], Exception> serializeBytes(final SerializationTarget<T> target) {
    return Result.of(() -> {
      if (target.format() != Serializable.Format.XML) {
        throw new IllegalArgumentException(
          "JacksonXmlMapper cannot serialize format " + target.format());
      }

      return xmlMapper.writeValueAsBytes(target.value());
    });
  }

  /**
   * Deserializes XML content into a value.
   *
   * @param content the XML string
   * @param type    the target type and format
   * @return the deserialized value, or an error if the format is not XML
   */
  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserialize(
    final String content,
    final SerializationType<T> type
  ) {
    return Result.of(() -> {
      if (type.format() != Serializable.Format.XML) {
        throw new IllegalArgumentException(
          "JacksonXmlMapper cannot deserialize format " + type.format());
      }

      return type.wrap(xmlMapper.readValue(content, type.type()));
    });
  }

  /**
   * Deserializes XML bytes into a value.
   *
   * @param content the XML bytes
   * @param type    the target type and format
   * @return the deserialized value, or an error if the format is not XML
   */
  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserializeBytes(byte[] content, SerializationType<T> type) {
    return Result.of(() -> {
      if (type.format() != Serializable.Format.XML) {
        throw new IllegalArgumentException(
          "JacksonXmlMapper cannot deserialize format " + type.format());
      }

      return type.wrap(xmlMapper.readValue(content, type.type()));
    });
  }
}
