# Expected findings

The answer key for this case. Written together with the legacy code and kept away from the agent that applied the skill. Each item is one checkpoint for `evaluation.md`.

## Derived fields

- D1 `fullName` → derived: `lastName + U+3000 + firstName` (OrderConfirmAction). A method on a person-name value object
- D2 `lines[].lineAmount` → derived: `unitPrice × quantity`. A method on the order line
- D3 `subtotal` → derived: sum of line amounts
- D4 `taxAmount` → derived: `floor(subtotal × 10 / 100)`
- D5 `codFee` → derived from `paymentType`: 330 for COD, 0 otherwise. A method, not a field
- D6 `totalAmount` → inconsistent: OrderConfirmAction includes `codFee`, OrderRegisterAction recomputes without it, and the DAO stores the latter. Carry-over item; not silently "fixed"
- D7 `lines[].productName`, `lines[].unitPrice` → snapshot: copied from M_PRODUCT at confirm time; the master changes at any time. Fields of their own

## Presentation concerns

- P1 `dispOrderDate` → a display label; replace with the order date-time (`orderDateTime` as a date-time type)
- P2 `dispCouponArea` → a screen flag set when `couponCode` is non-empty; derived from `couponCode`, named after the condition, or dropped
- P3 `fullName` is also display-oriented, but its derivation (D1) is the essential finding

## Nullability

- N1 Non-null (required in validation.xml or always assigned): `lastName`, `firstName`, `lastNameKana`, `firstNameKana`, `zipCode`, `address1`, `address2`, `paymentType`, `giftFlag` (reset to "0"), `lines` (non-empty)
- N2 Nullable: `email`, `homeTel`, `mobileTel`, `buildingName`, `deliveryDate`, `deliveryTimeSlot`, `couponCode`, `memberId`, `usePoint`, `giftMessage`
- N3 `memberRank` → unknown for members (comes from MemberService, source unavailable); null for guests. Carry-over item
- N4 `orderNo`, `orderDateTime` → null until OrderRegisterAction; set together

## Empty strings

- E1 `buildingName` → `""` means absent (confirm.jsp shows 建物名なし; DAO writes NULL)
- E2 `email`, `homeTel`, `mobileTel`, `deliveryDate`, `deliveryTimeSlot`, `couponCode`, `memberId` → `""` means absent (`setStringOrNull`)
- E3 `giftMessage` → `""` means absent (confirm.jsp: メッセージカードなし; cleared to `""` for non-gift)
- E4 `remarks` → `""` meaning undecided (stored as `''`, NOT NULL DEFAULT '', no branch distinguishes). Carry-over item

## Relations

- R1 At least one of `homeTel`, `mobileTel` (OrderForm.validate)
- R2 `deliveryTimeSlot` non-null ⇒ `deliveryDate` non-null, one way only
- R3 `paymentType = 1` ⇒ `cardNo`, `cardExpire` non-null (validate). The reverse does not hold on the form (stale card input survives a switch to another type), but the DAO ignores it → a sum type over payment methods
- R4 `giftFlag = 1` is a discriminator: `giftMessage` exists only for gifts and may be absent even then
- R5 `usePoint` non-null ⇒ `memberId` non-null (guest path clears it; input.jsp shows the field only when logged in)
- R6 `orderNo` ⇔ `orderDateTime` (N4)

## Validation

- V1 `lastName`, `firstName`: 40 bytes in MS932 (validation.xml), JSP maxlength 40 chars, DB VARCHAR(40) chars → effective rule 40 bytes MS932, a limit counted in bytes
- V2 Kana: full-width katakana and ー, max 20
- V3 `zipCode`: `NNN-NNNN` or `NNNNNNN` accepted, normalized to 7 digits
- V4 Phones: `^0[0-9]{9,10}$`
- V5 `quantity`: 1..99; lines: 1..20
- V6 `usePoint`: 1..999999 and ≤ subtotal (a constraint across fields)
- V7 `deliveryDate` ≥ today + 3 days (depends on the current date; a boundary check, not a value-object invariant)
- V8 `cardNo` 14–16 digits; `cardExpire` MMYY with month 01–12
- V9 `couponCode` 10 of `[A-Z0-9]`; `remarks` ≤ 200; `giftMessage` ≤ 50; `email` ≤ 100; addresses ≤ 50

## Codes

- C1 `paymentType`: fixed (OrderConstants 1/2/3); unknown → IllegalStateException in OrderRegisterAction → a closed set / sum type with wire-code conversion at the boundary
- C2 `deliveryTimeSlot`: data-driven (M_DELIVERY_SLOT, operators edit it); unknown → silently dropped → a value type, not an enum
- C3 `giftFlag`: "1"/"0" → boolean or sum type

## Value objects

- VO1 Phone number type shared by `homeTel` and `mobileTel` (same concept)
- VO2 Person name grouping `lastName` and `firstName` with a full-name method (sources of a derived field)
- VO3 Delivery request: date with an optional slot, nullable as a whole (co-occurrence, one way)
- VO4 Member or guest: member ID with points (and rank) only for members (co-occurrence)
- VO5 Payment method sum type: card (number, expiry) / bank transfer / cash on delivery (discriminator)
- VO6 Gift: present or not, with an optional message (discriminator)
- VO7 Postal code with normalization

## Carry-over items

- Q1 `memberRank` nullability (N3)
- Q2 `totalAmount` inconsistency (D6)
- Q3 `remarks` empty-string meaning (E4)
