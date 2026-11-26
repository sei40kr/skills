package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record EmailAddress(String value) {
  public static final int MAX_LENGTH = 100;
  // shortcut: approximates the Commons Validator "email" rule the legacy form uses, replace with
  // the exact rule if addresses it accepted start failing here.
  private static final Pattern FORMAT = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

  public EmailAddress {
    Objects.requireNonNull(value, "value");
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("EmailAddress must be at most " + MAX_LENGTH + " characters");
    }
    if (!FORMAT.matcher(value).matches()) {
      throw new IllegalArgumentException("EmailAddress has an invalid format");
    }
  }
}
