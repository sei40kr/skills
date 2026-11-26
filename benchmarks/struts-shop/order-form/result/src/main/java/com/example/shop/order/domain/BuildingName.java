package com.example.shop.order.domain;

import java.util.Objects;

public record BuildingName(String value) {
  public static final int MAX_LENGTH = 50;

  public BuildingName {
    Objects.requireNonNull(value, "value");
    if (value.isEmpty()) {
      throw new IllegalArgumentException("BuildingName must not be empty; use null for no building");
    }
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException("BuildingName must be at most " + MAX_LENGTH + " characters");
    }
  }
}
