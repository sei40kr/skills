package com.example.shop.order.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An order saved with its order number.
 *
 * <p>{@code totalAmount} is a field, not {@code order.totalAmount()}: open question Q1
 * (questions.md). The legacy register step recomputes the total without the COD fee, then saves
 * and charges that value. Once Q1 is answered, drop the field if it must equal the confirm total.
 */
public record RegisteredOrder(OrderNo orderNo, LocalDateTime orderedAt, ConfirmedOrder order, long totalAmount) {
  public RegisteredOrder {
    Objects.requireNonNull(orderNo, "orderNo");
    Objects.requireNonNull(orderedAt, "orderedAt");
    Objects.requireNonNull(order, "order");
  }
}
