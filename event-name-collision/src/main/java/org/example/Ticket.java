package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** The attribute name "event" collides with the field "event" that hibernate-processor generates in _Ticket. */
@Entity
public class Ticket {
  @Id
  public Long id;
  public String event;
}
