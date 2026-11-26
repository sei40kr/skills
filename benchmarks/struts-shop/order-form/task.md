# struts-shop / order-form

A fictional Struts 1 shop. The order entry form is ported to a new Java code base.

- Skill under test: `remodel`
- Target model: `jp.example.shop.order.OrderForm`, including its lines (`OrderLineForm`)
- Legacy code: `legacy/` (read-only). Classes outside it (`DateUtil`, `LoginSession`, `MemberService`, `PaymentGateway`, `Db`) are not available
- New code: Java 21 with JSpecify, package `com.example.shop.order.domain`, under `result/src/main/java/`
- The user is not available. Write the questions the skill would ask to `result/questions.md`, treat them all as unanswered, and implement accordingly
- Write the closing message the skill asks for to `result/summary.md`

## Files

- `legacy/`: the legacy source
- `result/`: the output of one run of the skill
- `expected.md`: the answer key, written with the legacy code and hidden from the run
- `evaluation.md`: the run's output scored against the answer key
