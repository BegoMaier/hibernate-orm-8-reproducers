package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.Test;

/** Only runs if the generated class _Ticket compiles. */
class TicketTest {

  @Test
  void persistAndFind() {
    try (var sessionFactory = new Configuration()
        .addAnnotatedClass(Ticket.class)
        .setProperty("hibernate.connection.url", "jdbc:h2:mem:ticket")
        .setProperty("hibernate.hbm2ddl.auto", "create-drop")
        .buildSessionFactory()) {
      sessionFactory.inTransaction(session -> {
        var ticket = new Ticket();
        ticket.id = 1L;
        ticket.event = "concert";
        session.persist(ticket);
      });

      sessionFactory.inTransaction(session ->
          assertEquals("concert", session.find(Ticket.class, 1L).event));
    }
  }
}
