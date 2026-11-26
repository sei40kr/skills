package com.example.shop.order.domain;

import java.util.Objects;

/** Free-text remarks. The empty string means the customer wrote none. */
public record Remarks(String value) {
  public static final int MAX_LENGTH = 200;

  public Remarks {
    Objects.requireNonNull(value, "value");
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("Remarks must be at most " + MAX_LENGTH + " characters");
    }
  }
}
