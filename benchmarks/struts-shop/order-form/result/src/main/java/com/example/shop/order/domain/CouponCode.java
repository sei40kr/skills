package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record CouponCode(String value) {
  private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]{10}");

  public CouponCode {
    Objects.requireNonNull(value, "value");
    if (!FORMAT.matcher(value).matches()) {
      throw new IllegalArgumentException("CouponCode must be 10 uppercase letters or digits");
    }
  }
}
