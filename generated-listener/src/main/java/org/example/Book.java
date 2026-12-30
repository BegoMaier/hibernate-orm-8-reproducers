package org.example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Version;

/** Declares no @PreInsert callback. hibernate-processor generates _Book with @PreInsert and other callbacks. */
@Entity
public class Book {
  @Id
  public Long id;
  @Version
  public int version;
  public String title;
  public boolean changed;

  @PreUpdate
  void preUpdate() {
    changed = true;
  }
}
