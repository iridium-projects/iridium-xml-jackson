package cc.asylum.iridium.xml;

import cc.asylum.iridium.codegen.Processing;
import cc.asylum.iridium.codegen.Service;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.codegen.SerializationContributor;
import cc.asylum.iridium.serialization.codegen.SerializationTargetModel;

import java.util.Set;

@Service
public final class JacksonXmlSerializationContributor implements SerializationContributor {

  @Override
  public Set<Serializable.Format> formats() {
    return Set.of(Serializable.Format.XML);
  }

  @Override
  public void contribute(final Processing processing, final SerializationTargetModel target) {
  }
}
