package com.example.shop.order.domain;

import java.util.Objects;

public record PersonName(NamePart last, NamePart first) {
  public PersonName {
    Objects.requireNonNull(last, "last");
    Objects.requireNonNull(first, "first");
  }

  /** Family name, a full-width space, then the given name. */
  public String fullName() {
    return last.value() + "\u3000" + first.value();
  }
}
