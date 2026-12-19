package cc.asylum.iridium.xml;

import cc.asylum.iridium.codegen.Generated;
import cc.asylum.iridium.codegen.Processing;
import cc.asylum.iridium.core.annotation.Internal;
import cc.asylum.iridium.core.result.Result;
import cc.asylum.iridium.serialization.Serializable;
import cc.asylum.iridium.serialization.SerializationTarget;
import cc.asylum.iridium.serialization.SerializationType;
import cc.asylum.iridium.serialization.processor.SerializationProcessor;
import cc.asylum.iridium.serialization.xml.XMLMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class JacksonXmlSerializationCodegenTest {

  @Test
  void resolvesXmlMapperFromServiceLoader() {
    final XMLMapper mapper = ServiceLoader.load(XMLMapper.class)
        .findFirst()
        .orElseThrow();

    assertTrue(mapper instanceof JacksonXmlMapper);
  }

  @Test
  void generatesXmlTargetAndRoundTrips(@TempDir final Path root) throws Exception {
    final Path source = Files.createDirectories(root.resolve("src/app"));
    Files.writeString(source.resolve("Foo.java"), """
        package app;

        import cc.asylum.iridium.serialization.Serializable;

        @Serializable(Serializable.Format.XML)
        public record Foo(String name) {
        }
        """);

    final Path classes = Files.createDirectories(root.resolve("classes"));
    compile(source, classes);

    assertTrue(Files.exists(classes.resolve("app/gen/serialization/xml/FooXmlSerializationTarget.class")));

    final ClassLoader previous = Thread.currentThread().getContextClassLoader();
    try (URLClassLoader loader = new URLClassLoader(new URL[]{classes.toUri().toURL()}, getClass().getClassLoader())) {
      Thread.currentThread().setContextClassLoader(loader);
      final JacksonXmlMapper mapper = new JacksonXmlMapper();

      final Class<?> fooType = loader.loadClass("app.Foo");
      final Class<?> targetType = loader.loadClass("app.gen.serialization.xml.FooXmlSerializationTarget");
      final Object foo = fooType.getConstructor(String.class).newInstance("bar");

      @SuppressWarnings("unchecked")
      final SerializationTarget<Object> target = (SerializationTarget<Object>) targetType
          .getConstructor(fooType)
          .newInstance(foo);

      final Result<String, Exception> serialized = mapper.serialize(target);
      assertTrue(serialized.isOk(), () -> serialized.unwrapErr().toString());
      assertEquals("<Foo><name>bar</name></Foo>", serialized.unwrap());

      final Result<byte[], Exception> bytes = mapper.serializeBytes(target);
      assertTrue(bytes.isOk(), () -> bytes.unwrapErr().toString());
      assertEquals("<Foo><name>bar</name></Foo>", new String(bytes.unwrap(), StandardCharsets.UTF_8));

      @SuppressWarnings("unchecked")
      final SerializationType<Object> type = (SerializationType<Object>) targetType.getField("TYPE").get(null);
      final Result<SerializationTarget<Object>, Exception> deserialized = mapper.deserialize(serialized.unwrap(), type);
      assertTrue(deserialized.isOk(), () -> deserialized.unwrapErr().toString());
      assertEquals(foo, deserialized.unwrap().value());
    } finally {
      Thread.currentThread().setContextClassLoader(previous);
    }
  }

  private static void compile(final Path source, final Path classes) throws Exception {
    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    final List<String> options = List.of(
        "-classpath", classpath(),
        "-d", classes.toString());

    try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
      final Iterable<? extends JavaFileObject> units = files.getJavaFileObjects(
          source.resolve("Foo.java").toFile());

      final JavaCompiler.CompilationTask task = compiler.getTask(null, files, diagnostics, options, null, units);
      task.setProcessors(List.of(new SerializationProcessor()));
      final boolean ok = task.call();
      assertTrue(ok, () -> diagnostics.getDiagnostics().toString());
    }
  }

  private static String classpath() throws Exception {
    final String separator = System.getProperty("path.separator");
    return String.join(separator,
        location(Serializable.class),
        location(SerializationTarget.class),
        location(SerializationType.class),
        location(SerializationProcessor.class),
        location(Internal.class),
        location(Processing.class),
        location(Generated.class));
  }

  private static String location(final Class<?> type) throws Exception {
    return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
  }
}
