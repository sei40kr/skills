# Open questions: OrderForm / OrderLineForm

The legacy code could not settle the items below. None has been answered yet, so the model uses the weaker type in each case. Paths are relative to `legacy/`.

## Q1. Should the saved total include the COD fee? (inconsistent derived field `totalAmount`)

- **Checked**: two places compute `totalAmount`, and they disagree.
  - The confirm step uses `subtotal + tax + codFee - point` (`src/jp/example/shop/order/OrderConfirmAction.java:79-91`). The confirm screen shows this value (`jsp/order/confirm.jsp:53`).
  - The register step recomputes it as `subtotal + tax - point`, with no COD fee, and overwrites the form value (`src/jp/example/shop/order/OrderRegisterAction.java:27-34`). This is the value that goes to `T_ORDER.TOTAL_AMOUNT` (`src/jp/example/shop/order/OrderDao.java:77`), to the complete screen (`jsp/order/complete.jsp:6`), and to the card authorization (`OrderRegisterAction.java:44`).
  - So a cash-on-delivery order is saved with a total 330 yen lower than the confirm screen showed, while `COD_FEE` is still saved as 330 (`OrderDao.java:76`).
- **Why the code cannot decide**: nothing says whether leaving out the fee is a bug or deliberate (for example, because the carrier collects the fee separately).
- **Who can decide**: the order or accounting owner, or whoever reads `T_ORDER.TOTAL_AMOUNT` downstream.
- **Implemented**: `ConfirmedOrder.totalAmount()` is a method that uses the confirm formula. `RegisteredOrder.totalAmount` is kept as a separate field. If the saved total must equal the confirm total, delete that field.

## Q2. `memberRank`: nullability and value set (unknown)

- **Checked**: `memberRank` is set only from `MemberService.getRank(memberId)` for a logged-in customer, and to `null` for a guest (`OrderConfirmAction.java:31-40`). `MemberService` is not in `legacy/`. No legacy code reads `memberRank`: no JSP shows it, the DAO does not save it, and no calculation uses it.
- **Why the code cannot decide**: whether `getRank` can return `null` or `""`, what values it returns, and whether those values are fixed in code or come from data all live in the member backend, which is not available.
- **Who can decide**: the member backend team. Also, the port's owner should say whether the new model needs this field at all, since nothing uses it.
- **Implemented**: `Member.rank` is `@Nullable MemberRank`, and `MemberRank` is an open value type, not an enum. The guest case is confirmed (no member means no rank), so the rank lives inside `@Nullable Member`.

## Q3. Can the same product appear on two lines? (undetermined)

- **Checked**: `confirm` checks only the line count, 1 to 20 (`OrderConfirmAction.java:42-47`). `input.jsp:52-55` only renders lines that already exist. The code that adds lines to `OrderForm.lines` (a cart action) is not in `legacy/`. `T_ORDER_LINE` has no unique key on `PRODUCT_CODE` (`db/schema.sql:49-58`).
- **Why the code cannot decide**: the code that adds lines is not available.
- **Who can decide**: the owner of the cart or "add to order" action.
- **Implemented**: `OrderLines` is a `List` that allows duplicate products.

## Q4. What does a whitespace-only value in an optional field mean? (meaning of blank strings undecided)

- **Checked**: the legacy code treats both `null` and `""` as absent (`isEmpty`), and the DAO writes both as NULL (`OrderDao.java:97-104`). So `""` means absent, and the new model maps it to `null`. A whitespace-only value such as `"   "` is different:
  - Commons Validator runs the `mask`, `email`, `date`, and `integer` rules only on non-blank values, so `"   "` passes them. This is library behavior, and the library source is not in `legacy/`.
  - `isEmpty("   ")` is false, so the legacy code treats the value as present. A home phone of `"   "` satisfies the "home or mobile phone required" rule (`OrderForm.java:66`) and is saved as is. A use-point value of `"   "` would make `Long.parseLong` throw (`OrderConfirmAction.java:85`).
- **Why the code cannot decide**: the legacy behavior looks accidental, and the library code that decides it cannot be read here.
- **Who can decide**: the port's owner. The options are to treat blank as absent at the boundary, or to reject it as a form error.
- **Implemented**: the value types (`PhoneNumber`, `EmailAddress`, `CardNumber`, `CouponCode`, `DeliverySlotCode`, `BuildingName`, `GiftMessage`) reject whitespace-only values. The boundary maps `""` to `null`. Whether blank should also map to `null` is left to the boundary, so the answer changes no model type.
