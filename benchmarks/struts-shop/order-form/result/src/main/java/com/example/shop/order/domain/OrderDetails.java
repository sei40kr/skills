package com.example.shop.order.domain;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** What the customer entered on the order form, apart from the lines and the points to use. */
public record OrderDetails(
    Customer customer,
    ShippingAddress address,
    @Nullable DeliveryRequest delivery,
    PaymentMethod payment,
    Gift gift,
    @Nullable CouponCode coupon,
    Remarks remarks) {
  public OrderDetails {
    Objects.requireNonNull(customer, "customer");
    Objects.requireNonNull(address, "address");
    Objects.requireNonNull(payment, "payment");
    Objects.requireNonNull(gift, "gift");
    Objects.requireNonNull(remarks, "remarks");
  }
}
