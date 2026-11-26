package com.example.shop.order.domain;

import java.util.Objects;

/**
 * The member's rank as the member backend reports it.
 *
 * <p>Open question Q2 (questions.md): the set of ranks and whether it is fixed or data-driven are
 * unknown, so this is a value type, not an enum.
 */
public record MemberRank(String value) {
  public MemberRank {
    Objects.requireNonNull(value, "value");
  }
}
