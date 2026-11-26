package com.example.shop.order.domain;

import java.nio.charset.Charset;
import java.util.Objects;

/** A family name or a given name. */
public record NamePart(String value) {
  public static final int MAX_BYTES = 40;
  private static final Charset MS932 = Charset.forName("MS932");

  public NamePart {
    Objects.requireNonNull(value, "value");
    // Same test as the legacy "required" rule: String.trim(), so a full-width-space-only name passes.
    if (value.trim().isEmpty()) {
      throw new IllegalArgumentException("NamePart must not be blank");
    }
    // Counted in MS932 bytes, not characters (legacy validation.xml maxbytelength); an unmappable
    // character encodes as '?' and counts as one byte, as in the legacy check.
    if (value.getBytes(MS932).length > MAX_BYTES) {
      throw new IllegalArgumentException("NamePart must be at most " + MAX_BYTES + " bytes in MS932");
    }
  }
}
