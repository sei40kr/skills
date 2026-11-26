package com.example.shop.order.domain;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record ShippingAddress(
    PostalCode postalCode,
    AddressLine address1,
    AddressLine address2,
    @Nullable BuildingName buildingName) {
  public ShippingAddress {
    Objects.requireNonNull(postalCode, "postalCode");
    Objects.requireNonNull(address1, "address1");
    Objects.requireNonNull(address2, "address2");
  }
}
