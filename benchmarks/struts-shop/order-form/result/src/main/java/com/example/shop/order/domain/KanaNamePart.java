package com.example.shop.order.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** A family name or a given name in full-width katakana. */
public record KanaNamePart(String value) {
  public static final int MAX_LENGTH = 20;
  // ァ..ヶ and the long-vowel mark ー; no spaces or middle dots.
  private static final Pattern KATAKANA = Pattern.compile("[\\u30A1-\\u30F6\\u30FC]+");

  public KanaNamePart {
    Objects.requireNonNull(value, "value");
    if (!KATAKANA.matcher(value).matches()) {
      throw new IllegalArgumentException("KanaNamePart must be non-empty full-width katakana");
    }
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("KanaNamePart must be at most " + MAX_LENGTH + " characters");
    }
  }
}
