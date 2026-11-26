package com.example.shop.order.domain;

import org.jspecify.annotations.Nullable;

public sealed interface Gift {
  record NoGift() implements Gift {}

  /** Gift-wrapped. A null {@code message} means no message card. */
  record Wrapped(@Nullable GiftMessage message) implements Gift {}
}
