package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.hibernate.processor.HibernateProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Compiles an entity with hibernate-processor and expects the generated classes to compile. */
class EventNameCollisionTest {

  @TempDir
  Path output;

  /** Control: passes. */
  @Test
  void attributeWithOtherName() {
    assertEquals(List.of(), compileEntityWithAttribute("occasion"));
  }

  @Test
  void attributeNamedEvent() {
    assertEquals(List.of(), compileEntityWithAttribute("event"));
  }

  private List<String> compileEntityWithAttribute(String attribute) {
    var source = """
        package demo;

        import jakarta.persistence.Entity;
        import jakarta.persistence.Id;

        @Entity
        public class Ticket {
          @Id
          Long id;
          String %s;
        }
        """.formatted(attribute);
    var file = new SimpleJavaFileObject(URI.create("string:///demo/Ticket.java"), JavaFileObject.Kind.SOURCE) {
      @Override
      public CharSequence getCharContent(boolean ignoreEncodingErrors) {
        return source;
      }
    };
    var diagnostics = new DiagnosticCollector<JavaFileObject>();
    var options = List.of("-d", output.toString(), "-classpath", System.getProperty("java.class.path"));
    var task = ToolProvider.getSystemJavaCompiler().getTask(null, null, diagnostics, options, null, List.of(file));
    task.setProcessors(List.of(new HibernateProcessor()));
    task.call();
    return diagnostics.getDiagnostics().stream()
        .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
        .map(Object::toString)
        .toList();
  }
}
