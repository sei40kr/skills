package com.example.shop.order.domain;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * The logged-in member placing the order. A guest order has no Member, and so neither a rank nor
 * points.
 *
 * <p>Open question Q2 (questions.md): whether {@code rank} can be null for a logged-in member is
 * unknown, so it is nullable.
 */
public record Member(MemberId id, @Nullable MemberRank rank, @Nullable UsePoint usePoint) {
  public Member {
    Objects.requireNonNull(id, "id");
  }
}
