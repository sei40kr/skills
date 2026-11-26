package com.example.shop.order.domain;

import java.util.Objects;

public record MemberId(String value) {
  public static final int MAX_LENGTH = 12;

  public MemberId {
    Objects.requireNonNull(value, "value");
    if (value.isBlank() || value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("MemberId must be 1 to " + MAX_LENGTH + " characters");
    }
  }
}
