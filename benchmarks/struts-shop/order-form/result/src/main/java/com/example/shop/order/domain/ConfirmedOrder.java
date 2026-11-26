package com.example.shop.order.domain;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** An order priced and shown on the confirm screen, not yet registered. */
public record ConfirmedOrder(OrderDetails details, OrderLines lines, @Nullable Member member) {
  public static final int TAX_RATE_PERCENT = 10;

  public ConfirmedOrder {
    Objects.requireNonNull(details, "details");
    Objects.requireNonNull(lines, "lines");
    if (usedPoints(member) > lines.subtotal()) {
      throw new IllegalArgumentException("Points used must not exceed the subtotal");
    }
  }

  private static long usedPoints(@Nullable Member member) {
    if (member == null || member.usePoint() == null) {
      return 0;
    }
    return member.usePoint().points();
  }

  public long subtotal() {
    return lines.subtotal();
  }

  /** Tax on the subtotal, rounded down. The COD fee already includes tax. */
  public long taxAmount() {
    return subtotal() * TAX_RATE_PERCENT / 100;
  }

  public long codFee() {
    return details.payment().codFee();
  }

  public long usedPoints() {
    return usedPoints(member);
  }

  /** The total shown on the confirm screen. See {@link RegisteredOrder#totalAmount()}. */
  public long totalAmount() {
    return subtotal() + taxAmount() + codFee() - usedPoints();
  }
}
