package com.example.shop.order.domain;

import java.time.YearMonth;
import java.util.Objects;

public sealed interface PaymentMethod {
  /** Cash-on-delivery fee in yen, tax included. */
  long COD_FEE = 330;

  /** {@code expiry} is MMYY on the wire; the boundary reads YY as 20YY. */
  record Card(CardNumber number, YearMonth expiry) implements PaymentMethod {
    public Card {
      Objects.requireNonNull(number, "number");
      Objects.requireNonNull(expiry, "expiry");
    }
  }

  /** The customer transfers after receiving the confirmation mail. */
  record BankTransfer() implements PaymentMethod {}

  /** The carrier collects the payment. */
  record CashOnDelivery() implements PaymentMethod {}

  default long codFee() {
    return switch (this) {
      case CashOnDelivery cod -> COD_FEE;
      case Card card -> 0;
      case BankTransfer bank -> 0;
    };
  }
}
