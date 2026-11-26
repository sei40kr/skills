package com.example.shop.order.domain;

import java.util.Objects;

/**
 * A priced line. {@code productName} and {@code unitPrice} (yen, tax excluded) are snapshots of the
 * product master taken at confirmation; they must not follow later master changes.
 */
public record OrderLine(ProductCode productCode, String productName, long unitPrice, Quantity quantity) {
  public OrderLine {
    Objects.requireNonNull(productCode, "productCode");
    Objects.requireNonNull(productName, "productName");
    Objects.requireNonNull(quantity, "quantity");
    if (unitPrice < 0) {
      throw new IllegalArgumentException("unitPrice must not be negative");
    }
  }

  public long lineAmount() {
    return unitPrice * quantity.value();
  }
}
