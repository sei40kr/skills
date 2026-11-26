package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** A Japanese postal code, stored as 7 digits without the hyphen. */
public record PostalCode(String value) {
  private static final Pattern CANONICAL = Pattern.compile("\\d{7}");
  private static final Pattern INPUT = Pattern.compile("(\\d{3})-?(\\d{4})");

  public PostalCode {
    Objects.requireNonNull(value, "value");
    if (!CANONICAL.matcher(value).matches()) {
      throw new IllegalArgumentException("PostalCode must be 7 digits");
    }
  }

  /** Parses customer input such as "100-0001" or "1000001". */
  public static PostalCode parse(String input) {
    var m = INPUT.matcher(input);
    if (!m.matches()) {
      throw new IllegalArgumentException("PostalCode input must be NNN-NNNN or NNNNNNN");
    }
    return new PostalCode(m.group(1) + m.group(2));
  }
}
