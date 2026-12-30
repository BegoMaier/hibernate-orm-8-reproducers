package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

/** The only @PreInsert callback is in the generated Jakarta Data metamodel class _Book. */
class GeneratedListenerTest {

  @Test
  void modifyAfterPersist() {
    try (var sessionFactory = new Configuration()
        .addAnnotatedClass(Book.class)
        .addAnnotatedClass(_Book.class)
        .setProperty("hibernate.connection.url", "jdbc:h2:mem:generated")
        .setProperty("hibernate.hbm2ddl.auto", "create-drop")
        .setProperty("hibernate.show_sql", "true")
        .buildSessionFactory()) {
      sessionFactory.inTransaction(session -> {
        var book = new Book();
        book.id = 1L;
        book.title = "before";
        session.persist(book);
        book.title = "after";
      });

      sessionFactory.inTransaction(session ->
          assertEquals("after", session.find(Book.class, 1L).title));
    }
  }
}
