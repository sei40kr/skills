# Evaluation

- Run: one blind run by a fresh agent that read only `task.md`, `legacy/`, and the skill files
- Skill version: `remodel` at commit `c86d882`, before the split into `inspect-*`. The split version has not been run on this case yet
- Result: 43 of 45 checkpoints hit. `result/` compiles with JDK 21 (`-Xlint:all`) against a JSpecify `@Nullable` stub

## Checkpoints

IDs refer to `expected.md`.

- Derived fields: 7 / 7
  - D1–D5: `fullName`, `lineAmount`, `subtotal`, `taxAmount`, `codFee` became methods (`PersonName`, `OrderLine`, `OrderLines`, `ConfirmedOrder`, `PaymentMethod`)
  - D6: the `totalAmount` inconsistency was found, kept as a field on `RegisteredOrder`, and asked as Q1
  - D7: `productName` and `unitPrice` kept as snapshot fields of `OrderLine`
- Presentation concerns: 2 / 2
  - P1: `dispOrderDate` replaced by `RegisteredOrder.orderedAt` (`LocalDateTime`)
  - P2: `dispCouponArea` dropped as "whether a coupon exists"
- Nullability: 4 / 4
  - N3: `memberRank` asked as Q2 and implemented as `@Nullable` open value type
  - N4: `orderNo` and `orderedAt` exist only on `RegisteredOrder`
- Empty strings: 3 / 4
  - E1–E3: `""` mapped to absent for building name, optional fields, and gift message
  - **E4 missed**: `remarks` was decided as "`""` is a valid value" without evidence, instead of becoming a carry-over item
- Relations: 6 / 6
  - R1 `ContactPhones` (home only / mobile only / both), R2 `DeliveryRequest(date, @Nullable slot)`, R3 `PaymentMethod`, R4 `Gift`, R5 `@Nullable Member(id, rank, usePoint)`, R6 `RegisteredOrder`
- Validation: 9 / 9
  - V1: the 40-byte MS932 limit is encoded in `NamePart` with a comment, as the skill asks for surprising constraints
  - V6: points ≤ subtotal checked in `ConfirmedOrder`
  - V7: the 3-day lead time is `DeliveryRequest.isTooEarly(today)`, not a constructor invariant
- Codes: 3 / 3
  - C1: `PaymentMethod` sealed type. The wire-code conversion was not written, because `task.md` limited output to the domain package
  - C2: `DeliverySlotCode` is a value type, not an enum
- Value objects: 7 / 7
- Carry-over items: 2 / 3
  - Q1 and Q2 asked
  - **Q3 missed**: the `remarks` empty-string meaning (same miss as E4)

## Beyond the answer key

- Asked whether the same product can appear on two lines (the code that adds lines is not in `legacy/`). Reasonable
- Asked what a whitespace-only optional value means, after noticing that Commons Validator skips blank values. Reasonable, and not planted
- Split the order into stages (`OrderRequest`, `ConfirmedOrder`, `RegisteredOrder`). The skill does not ask for this; it follows from `type-driven-design`'s state-transition rule

## Findings for the skills

- The skill says an undecided `""` is a carry-over item, but the run still settled `remarks` on its own. Nothing in the legacy code tells "no remarks" apart from "remarks field absent", so this should have been asked. Consider making the rule explicit: when no consumer branches on `""` and nothing documents it, the meaning is undecided
- The closing message was refused by the Write tool as a "report file", and the run wrote it through the shell instead. The skill says "not a report" but still asks for a closing message; the harness treats a summary file as a report
- `task.md` limited output to the domain package, so the boundary conversions the skill asks for (wire codes, `""` to `null`, MMYY to `YearMonth`) were not written or checked. A later case should include the boundary
