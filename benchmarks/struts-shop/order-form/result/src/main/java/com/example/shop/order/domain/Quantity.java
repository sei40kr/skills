package com.example.shop.order.domain;

public record Quantity(int value) {
  public Quantity {
    if (value < 1 || value > 99) {
      throw new IllegalArgumentException("Quantity must be between 1 and 99");
    }
  }
}
