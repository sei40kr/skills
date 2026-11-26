package com.example.shop.order.domain;

import java.util.Objects;

/**
 * Key of the delivery slot master (M_DELIVERY_SLOT). Operators add and withdraw slots without a
 * release, so this is not an enum.
 */
public record DeliverySlotCode(String value) {
  public static final int MAX_LENGTH = 4;

  public DeliverySlotCode {
    Objects.requireNonNull(value, "value");
    if (value.isBlank() || value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("DeliverySlotCode must be 1 to " + MAX_LENGTH + " characters");
    }
  }
}
