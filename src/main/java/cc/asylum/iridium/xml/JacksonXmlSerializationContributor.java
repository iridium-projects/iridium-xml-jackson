package cc.asylum.iridium.xml;

import cc.asylum.iridium.codegen.Processing;
import cc.asylum.iridium.codegen.ServiceProvider;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.codegen.SerializationContributor;
import cc.asylum.iridium.serialization.codegen.SerializationTargetModel;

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
