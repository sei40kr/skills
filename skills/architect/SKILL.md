---
name: architect
description: Review and design code against hexagonal / onion architecture rules. Use when reviewing a diff, or deciding where new code belongs and which way it may depend.
---

Rules for layers, bounded contexts (BCs), and dependency direction in an application built as onion (hexagonal) architecture with package-by-feature. The project's own CLAUDE.md or architecture docs override these rules where they differ.

# Mapping to hexagonal terms

The table assumes the package (module or directory) names below. If the project uses other names, map them first and say which name stands for which role.

| Hexagonal | This layout | Package |
|---|---|---|
| Driving adapter | Controller / Form | `presentation.<channel>.<screen>` |
| Driving port / application service | `XxxUseCase` + `XxxIn` / `XxxOut` | `<feature>.application.usecase.<usecase>` |
| Driven port (external system) | `XxxGateway` | `<feature>.application.gateway` |
| Driven port (aggregate persistence) | `XxxRepository` | `<feature>.domain` |
| Driven adapter | `XxxGateway<System>`, `XxxRepository<Mechanism>` | `<feature>.infrastructure` |
| Domain model | Value objects, entities, domain services | `<feature>.domain` |
| Anti-corruption layer (ACL) | Wire DTOs, code conversion | `<feature>.infrastructure`, `shared.infrastructure` |

Dependency direction:

```
presentation ──▶ application ──▶ domain ◀── infrastructure
     └──(constructing value objects, Form ⇄ domain conversion only)──▶ domain
```

# Review rules

Flag a finding when the diff shows a rule's warning sign.

## 1. Thin controllers

A controller converts HTTP to a UseCase call and the result back to HTTP.

- Warning signs:
  - business conditions in a controller. Examples:
    - member status
    - authentication state
    - card type
  - a controller that combines the results of several UseCases to make a business decision
- Fix: move the decision into a UseCase or a domain service. If it combines several BCs, make it an orchestration-BC UseCase (rule 3)
- Allowed: branching on the next screen, template, or message is presentation's concern. Switching on the variants of `XxxOut` to pick the next screen is correct

## 2. Leaf BC boundaries

A leaf BC owns one concern and references no other BC.

- Warning sign: a leaf-BC UseCase imports another BC's UseCase, Gateway, In, or Out
- Fix: move the combination to an orchestration BC, or redraw the BC boundary. Proposals to redraw boundaries are welcome while feature granularity is still settling

## 3. Orchestration BCs

A UseCase that combines several BCs lives in an orchestration BC and calls the leaf-BC UseCases (application service composition).

- Warning signs:
  - The orchestration BC imports a leaf BC's domain types
  - Business rules grow in the orchestration BC's domain. Essential logic belongs in a leaf BC. Examples:
    - decisions
    - calculations
    - invariants
  - A new orchestration BC for work one BC can finish alone. Create one only when cross-BC domain references are otherwise unavoidable, or when the same combination is about to be reused by several flows
- The orchestration UseCase owns cross-BC consistency: how far the steps must succeed before the result counts as committed

## 4. The application layer is framework-free

A UseCase depends on no framework: no DI annotations or framework types. Wire it in the composition root under infrastructure. Absorb environment differences in the Gateway implementations, never in the wiring.

- Warning signs: a UseCase that nothing wires, so it fails to resolve at startup. Branching logic inside the wiring

## 5. Gateway and Repository contracts speak domain vocabulary

Port parameters and return values are domain types or application types.

- Warning sign: wire representation in a Gateway signature. Examples:
  - the external system's code strings (`"1"`)
  - message DTOs
  - `Map<String, String>`
  - HTTP status codes
  - legacy transport types
- Warning sign: a Gateway named for how it talks instead of what it wants. Examples:
  - `sendRequest`
  - `callApi`
- Warning sign: normal outcomes returned as exceptions. Return a closed set or a sum type instead (see the `type-driven-design` skill). Examples:
  - not registered
  - locked
- External collaborators go in `application.gateway`; aggregate persistence goes in `domain.XxxRepository`. When unsure, ask whether the port saves and restores a domain model

## 6. Where wire-code conversion lives

By default the domain knows no wire codes, and the ACL owns the conversion. A domain type may carry `code()` / `fromCode()` only when **all** of these hold:

- A closed set of a few fixed values that the external system has no plans to renumber
- Domain and wire representations are nearly identical (an identity mapping)
- A single external system uses the code
- A scalar code, with no assembly of a whole message

- Warning signs: wire codes in a domain type that fails any condition above. The same mapping table in both the domain and the ACL

## 7. Infrastructure naming and placement

- An implementation class name carries the **target system** or the **mechanism**. Examples:
  - `XxxGatewayPayment`
  - `CaptchaIssuerKaptcha`
  - `XxxGatewayInMemory`
- Flag names that hide both. Examples:
  - `*Impl`
  - `*Default`
  - `*Service`
- When the project has a shared client for an external system, new code goes through it. Flag new direct calls to the legacy transport classes it replaced
- Keep references to legacy types inside the infrastructure package that adapts them

## 8. Presentation slicing

- Slice presentation by screen (`presentation.<channel>.<screen>`), not by feature: one screen often spans several features
- Forms live in presentation. The controller converts a Form to `XxxIn` or domain types; a UseCase never receives a Form
- A repository that keeps screen-flow state in the session may live in presentation

## 9. Misuse of `shared`

- `shared.domain` holds only general concepts that belong to no BC. Examples:
  - `Money`
  - `DateRange`
  - a customer number
- Warning sign: moving a type to `shared` only because two BCs want it. Question the BC boundary first

## 10. Declare what can be declared

Flag procedural code for cross-cutting concerns that the framework expresses declaratively. The application layer stays framework-free, so put the declarations in presentation or infrastructure. Examples:

- input validation
- environment profiles
- configuration binding
- security configuration
- middleware or AOP

# Answering design questions

When asked where something goes, decide in this order and give the reason:

1. Which BC's concern is it? One BC → a leaf BC. Several → consider an orchestration BC, and check rule 3's creation conditions
2. Which layer? HTTP or screen concerns → presentation. Business procedure → `application.usecase`. Business rules and invariants → domain. Talking to an external system → a port in `application.gateway` (or `domain.XxxRepository`) with the implementation in infrastructure
3. What name? Follow the mapping table and rule 7

# Review output

Order findings by severity. For each, give:

- `path/to/file:line` and the rule (example: rule 3, orchestration BCs)
- What breaks the rule, in one or two sentences
- The fix, down to the target package and class name

With no findings, write "No architect findings."
