package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** A Japanese phone number: 10 or 11 ASCII digits starting with 0, no hyphens. */
public record PhoneNumber(String value) {
  private static final Pattern FORMAT = Pattern.compile("0\\d{9,10}");

  public PhoneNumber {
    Objects.requireNonNull(value, "value");
    if (!FORMAT.matcher(value).matches()) {
      throw new IllegalArgumentException("PhoneNumber must be 0 followed by 9 or 10 digits");
    }
  }
}
