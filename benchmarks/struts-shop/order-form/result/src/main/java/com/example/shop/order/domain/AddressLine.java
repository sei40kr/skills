package com.example.shop.order.domain;

import java.util.Objects;

/** A required line of the shipping address (address 1 or address 2). */
public record AddressLine(String value) {
  public static final int MAX_LENGTH = 50;

  public AddressLine {
    Objects.requireNonNull(value, "value");
    if (value.trim().isEmpty()) {
      throw new IllegalArgumentException("AddressLine must not be blank");
    }
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("AddressLine must be at most " + MAX_LENGTH + " characters");
    }
  }
}
