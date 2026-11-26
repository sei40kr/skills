package com.example.shop.order.domain;

import java.time.LocalDate;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** The customer's requested delivery date, and optionally a time slot on that date. */
public record DeliveryRequest(LocalDate date, @Nullable DeliverySlotCode slot) {
  /** The earliest date a customer may request, in days after today. */
  public static final int MIN_LEAD_DAYS = 3;

  public DeliveryRequest {
    Objects.requireNonNull(date, "date");
  }

  /** The lead-time rule depends on today, so the confirm step checks it rather than the constructor. */
  public boolean isTooEarly(LocalDate today) {
    return date.isBefore(today.plusDays(MIN_LEAD_DAYS));
  }
}
