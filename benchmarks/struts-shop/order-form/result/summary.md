I wrote the new model for `OrderForm` and `OrderLineForm` in `src/main/java/com/example/shop/order/domain/`.

## Types

- **One type per stage**: `OrderRequest` is the input to the confirm step. `ConfirmedOrder` is the priced order. `RegisteredOrder` adds `OrderNo` and `orderedAt`.
- **Customer**: `Customer` holds the following.
  - `PersonName`, built from two `NamePart`s (at most 40 bytes in MS932). `fullName()` replaces the old `fullName` field.
  - Two `KanaNamePart`s (katakana, at most 20 characters).
  - A `@Nullable EmailAddress`.
  - `ContactPhones`, a sealed type with three cases (home only, mobile only, both). "Neither" cannot be built.
- **Shipping address**: `ShippingAddress` holds a `PostalCode` (7 digits, normalized from `NNN-NNNN`), two `AddressLine`s, and a `@Nullable BuildingName`.
- **Delivery**: `@Nullable DeliveryRequest(date, @Nullable DeliverySlotCode)`. A slot cannot exist without a date. Slot codes come from a master table, so `DeliverySlotCode` is a value type, not an enum. `isTooEarly(today)` checks the 3-day lead time.
- **Payment**: `PaymentMethod` is a sealed type with three cases: `Card(CardNumber, YearMonth)`, `BankTransfer`, and `CashOnDelivery`. `codFee()` replaces the old `codFee` field.
- **Gift**: `Gift` is a sealed type with `NoGift` and `Wrapped(@Nullable GiftMessage)`.
- **Other order fields**: `@Nullable CouponCode` (the old `dispCouponArea` flag is just whether a coupon exists) and `Remarks` (`""` is a valid value).
- **Lines**:
  - `OrderLineRequest` is a product code and a quantity.
  - `OrderLine` adds the product name and unit price, copied from the master at confirm time. `lineAmount()` computes the line total.
  - `OrderLines` holds 1 to 20 lines. `subtotal()` computes the sum.
- **Member and points**: `@Nullable Member(MemberId, @Nullable MemberRank, @Nullable UsePoint)`. A guest cannot have a rank or points. `ConfirmedOrder` rejects points greater than the subtotal.
- **Amounts**: `subtotal`, `taxAmount`, `codFee`, `lineAmount`, `fullName`, and the confirm total are methods, not fields. The display-only fields `dispOrderDate` and `dispCouponArea` are gone.

## Still open (details in `questions.md`)

- **Q1**: the legacy register step saves and charges a total without the COD fee. `RegisteredOrder.totalAmount` stays a separate field until someone decides which total is right.
- **Q2**: `MemberRank` is nullable and an open value type, because the member backend's source was not available.
- **Q3**: `OrderLines` allows the same product on two lines.
- **Q4**: the boundary still has to decide whether a whitespace-only optional value counts as absent. The value types reject it.
