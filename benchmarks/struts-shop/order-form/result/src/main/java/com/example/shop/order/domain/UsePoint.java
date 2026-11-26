package com.example.shop.order.domain;

/** Points the member spends on this order; one point is one yen off the total. */
public record UsePoint(int points) {
  public static final int MAX = 999_999;

  public UsePoint {
    if (points < 1 || points > MAX) {
      throw new IllegalArgumentException("UsePoint must be between 1 and " + MAX);
    }
  }
}
