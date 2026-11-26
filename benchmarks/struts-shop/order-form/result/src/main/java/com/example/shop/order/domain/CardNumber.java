package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record CardNumber(String value) {
  private static final Pattern FORMAT = Pattern.compile("\\d{14,16}");

  public CardNumber {
    Objects.requireNonNull(value, "value");
    if (!FORMAT.matcher(value).matches()) {
      throw new IllegalArgumentException("CardNumber must be 14 to 16 digits");
    }
  }

  public String last4() {
    return value.substring(value.length() - 4);
  }

  @Override
  public String toString() {
    return "CardNumber[****" + last4() + "]";
  }
}
