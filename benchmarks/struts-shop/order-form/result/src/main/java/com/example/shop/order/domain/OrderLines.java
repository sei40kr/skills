package com.example.shop.order.domain;

import java.util.List;

/**
 * The priced lines of an order, in the order the customer added them.
 *
 * <p>Open question Q3 (questions.md): whether a product may appear on two lines is undecided, so
 * duplicates are allowed.
 */
public record OrderLines(List<OrderLine> lines) {
  public static final int MAX_LINES = 20;

  public OrderLines {
    lines = List.copyOf(lines);
    checkCount(lines.size());
  }

  static void checkCount(int count) {
    if (count < 1 || count > MAX_LINES) {
      throw new IllegalArgumentException("An order needs 1 to " + MAX_LINES + " lines");
    }
  }

  public long subtotal() {
    return lines.stream().mapToLong(OrderLine::lineAmount).sum();
  }
}
