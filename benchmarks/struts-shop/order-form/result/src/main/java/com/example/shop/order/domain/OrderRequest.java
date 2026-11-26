package com.example.shop.order.domain;

import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Input of the confirm step. {@code usePoint} is taken into the order only when the customer is
 * logged in.
 */
public record OrderRequest(OrderDetails details, List<OrderLineRequest> lines, @Nullable UsePoint usePoint) {
  public OrderRequest {
    Objects.requireNonNull(details, "details");
    lines = List.copyOf(lines);
    OrderLines.checkCount(lines.size());
  }
}
