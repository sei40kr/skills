package com.example.shop.order.domain;

import org.jspecify.annotations.Nullable;

/** The customer's home phone, mobile phone, or both; never neither. */
public sealed interface ContactPhones {
  record HomeOnly(PhoneNumber home) implements ContactPhones {}

  record MobileOnly(PhoneNumber mobile) implements ContactPhones {}

  record Both(PhoneNumber home, PhoneNumber mobile) implements ContactPhones {}

  static ContactPhones of(@Nullable PhoneNumber home, @Nullable PhoneNumber mobile) {
    if (home != null && mobile != null) {
      return new Both(home, mobile);
    }
    if (home != null) {
      return new HomeOnly(home);
    }
    if (mobile != null) {
      return new MobileOnly(mobile);
    }
    throw new IllegalArgumentException("A home or a mobile phone number is required");
  }
}
