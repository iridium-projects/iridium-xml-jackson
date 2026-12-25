package io.iridium4j.xml;

import io.iridium4j.codegen.Processing;
import io.iridium4j.codegen.ServiceProvider;
import io.iridium4j.serialization.Serializable;
import io.iridium4j.serialization.codegen.SerializationContributor;
import io.iridium4j.serialization.codegen.SerializationTargetModel;

import java.util.Set;

/**
 * {@link SerializationContributor} that declares support for the XML format.
 */
@ServiceProvider
public final class JacksonXmlSerializationContributor implements SerializationContributor {

  /**
   * Returns the serialization formats supported by this contributor.
   *
   * @return the singleton set containing {@link Serializable.Format#XML}
   */
  @Override
  public Set<Serializable.Format> formats() {
    return Set.of(Serializable.Format.XML);
  }

  /**
   * Performs no code generation for XML targets.
   *
   * @param processing the annotation processing context
   * @param target the serialization target model
   */
  @Override
  public void contribute(final Processing processing, final SerializationTargetModel target) {
  }
}
