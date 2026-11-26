package com.example.shop.order.domain;

import java.util.Objects;

/** A line as the customer submits it, before it is priced. */
public record OrderLineRequest(ProductCode productCode, Quantity quantity) {
  public OrderLineRequest {
    Objects.requireNonNull(productCode, "productCode");
    Objects.requireNonNull(quantity, "quantity");
  }
}
