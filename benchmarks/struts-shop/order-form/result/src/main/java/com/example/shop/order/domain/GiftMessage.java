package com.example.shop.order.domain;

import java.util.Objects;

/** The text of the message card. */
public record GiftMessage(String value) {
  public static final int MAX_LENGTH = 50;

  public GiftMessage {
    Objects.requireNonNull(value, "value");
    if (value.isEmpty()) {
      throw new IllegalArgumentException("GiftMessage must not be empty; use null for no message card");
    }
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("GiftMessage must be at most " + MAX_LENGTH + " characters");
    }
  }
}
