package com.example.shop.order.domain;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public record Customer(
    PersonName name,
    KanaNamePart lastNameKana,
    KanaNamePart firstNameKana,
    @Nullable EmailAddress email,
    ContactPhones phones) {
  public Customer {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(lastNameKana, "lastNameKana");
    Objects.requireNonNull(firstNameKana, "firstNameKana");
    Objects.requireNonNull(phones, "phones");
  }
}
