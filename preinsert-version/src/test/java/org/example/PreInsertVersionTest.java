package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.PreInsert;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * A versioned entity is persisted and then modified before the first flush. Both entities have a
 * @PreUpdate callback that changes a persistent attribute.
 */
class PreInsertVersionTest {

  private SessionFactory sessionFactory;

  @BeforeEach
  void setUp() {
    sessionFactory = new Configuration()
        .addAnnotatedClass(PlainBook.class)
        .addAnnotatedClass(ListenedBook.class)
        .setProperty("hibernate.connection.url", "jdbc:h2:mem:preinsert")
        .setProperty("hibernate.hbm2ddl.auto", "create-drop")
        .setProperty("hibernate.show_sql", "true")
        .buildSessionFactory();
  }

  @AfterEach
  void tearDown() {
    sessionFactory.close();
  }

  /** Control: passes. */
  @Test
  void withoutPreInsertCallback() {
    sessionFactory.inTransaction(session -> {
      var book = new PlainBook();
      book.id = 1L;
      book.title = "before";
      session.persist(book);
      book.title = "after";
    });

    sessionFactory.inTransaction(session ->
        assertEquals("after", session.find(PlainBook.class, 1L).title));
  }

  /** Same steps, but the entity has a listener with an empty @PreInsert callback. */
  @Test
  void withPreInsertCallback() {
    sessionFactory.inTransaction(session -> {
      var book = new ListenedBook();
      book.id = 1L;
      book.title = "before";
      session.persist(book);
      book.title = "after";
    });

    sessionFactory.inTransaction(session ->
        assertEquals("after", session.find(ListenedBook.class, 1L).title));
  }

  @Entity(name = "PlainBook")
  static class PlainBook {
    @Id
    Long id;
    @Version
    int version;
    String title;
    boolean changed;

    @PreUpdate
    void preUpdate() {
      changed = true;
    }
  }

  @Entity(name = "ListenedBook")
  @EntityListeners(NoOpListener.class)
  static class ListenedBook {
    @Id
    Long id;
    @Version
    int version;
    String title;
    boolean changed;

    @PreUpdate
    void preUpdate() {
      changed = true;
    }
  }

  public static class NoOpListener {
    @PreInsert
    public void preInsert(ListenedBook book) {
      // intentionally empty
    }
  }
}
