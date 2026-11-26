package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** "O" followed by 9 digits from the order number sequence. */
public record OrderNo(String value) {
  private static final Pattern FORMAT = Pattern.compile("O\\d{9}");

  public OrderNo {
    Objects.requireNonNull(value, "value");
    if (!FORMAT.matcher(value).matches()) {
      throw new IllegalArgumentException("OrderNo must be O followed by 9 digits");
    }
  }
}
