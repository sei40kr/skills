package com.example.shop.order.domain;

import java.util.Objects;

/** Key of the product master (M_PRODUCT). */
public record ProductCode(String value) {
  public static final int MAX_LENGTH = 8;

  public ProductCode {
    Objects.requireNonNull(value, "value");
    if (value.isBlank() || value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("ProductCode must be 1 to " + MAX_LENGTH + " characters");
    }
  }
}
