package cc.asylum.iridium.xml;

import cc.asylum.iridium.core.result.Result;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.SerializationTarget;
import cc.asylum.iridium.serialization.SerializationType;
import cc.asylum.iridium.serialization.xml.XMLMapper;
import tools.jackson.dataformat.xml.XmlMapper;

public final class JacksonXmlMapper implements XMLMapper {

  private final XmlMapper xmlMapper;

  public JacksonXmlMapper() {
    final var xmlMapper = XmlMapper.builder()
      .build();

    this(xmlMapper);
  }

  public JacksonXmlMapper(final XmlMapper xmlMapper) {
    this.xmlMapper = xmlMapper;
  }

  @Override
  public <T> Result<String, Exception> serialize(final SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.XML) {
      return Result.err(new IllegalArgumentException(
          "JacksonXmlMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> xmlMapper.writeValueAsString(target.value()));
  }

  @Override
  public <T> Result<byte[], Exception> serializeBytes(final SerializationTarget<T> target) {
    if (target.format() != Serializable.Format.XML) {
      return Result.err(new IllegalArgumentException(
          "JacksonXmlMapper cannot serialize format " + target.format()));
    }

    return Result.of(() -> xmlMapper.writeValueAsBytes(target.value()));
  }

  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserialize(
      final String content,
      final SerializationType<T> type
  ) {
    if (type.format() != Serializable.Format.XML) {
      return Result.err(new IllegalArgumentException(
          "JacksonXmlMapper cannot deserialize format " + type.format()));
    }

    return Result.of(() -> type.wrap(xmlMapper.readValue(content, type.type())));
  }

  @Override
  public <T> Result<SerializationTarget<T>, Exception> deserializeBytes(byte[] content, SerializationType<T> type) {
    if (type.format() != Serializable.Format.XML) {
      return Result.err(new IllegalArgumentException(
        "JacksonXmlMapper cannot deserialize format " + type.format()));
    }

    return Result.of(() -> type.wrap(xmlMapper.readValue(content, type.type())));
  }
}
