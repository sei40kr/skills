---
name: remodel
description: Remodel an existing model into new model types by inspecting its fields' spec. Use when the user names a model to remodel or port.
arguments: [model]
argument-hint: "[model]"
---

Existing code often does not declare nullability, and its validation and enumerations are scattered across the system. This skill pins down the spec of an existing model's fields and implements model types that encode it. The deliverable is that implementation, not a report.

# Target model

The target model is `$model`: a class, record, form, or message whose fields you will pin down. If it is empty, ask the user. Find the location of its source code in the project's CLAUDE.md or docs; if it is not there or not readable, ask the user for the path and to add it with `/add-dir`. Treat the source code as read-only, and trust it over design docs, which are often drafts or stale. Pass `$model` and the location to `inspect-model`.

# Inspect

Run `inspect-model` on the target model: derived fields, nullability and the conditions for null and non-null, empty strings, and value constraints including enumerations and rules across fields.

# Settle the carry-over items

Before implementing, ask the user about every carry-over item the inspection left. For each, give what was checked (with source `path:line`), why the code could not decide it, and who or what could. Ask in the user's language.

Whatever stays open after that, implement with the weaker type: nullable rather than non-null, separate nullable fields rather than a grouped or sum type, a value type rather than a closed set. Mark each such spot with a comment that names the open question, so tightening it later is a local change.

# Implement the model

Write the model types the new model needs (UseCase In / Out, domain types, value types). Load the `type-driven-design` skill and its reference for the project's language first, and follow them. Name every type, field, and method with the `naming-convention` skill. Map each finding to a type:

- derived → a method computed from the source fields, not a field. When the sources form a value object, the method lives there
- non-null → a plain non-null field
- nullable → the language's nullable or optional marker
- `""`
  - a correct value → keep `""`
  - means absent → `null`, converted where data from the existing code enters the new model (and back to `""` where the new model writes to the existing side, if that side expects it)
- value objects → value types whose constructors check their constraints. When sources disagreed, encode the effective rule
- single-field validation rules outside a value object → constructor checks of a value type for that field
- enumerations
  - fixed → an enum without codes, converted to and from the codes at the boundary
  - data-driven → an open enum that keeps its code
- confirmed co-occurrence
  - between fields → the value object, nullable as a whole
  - with a discriminator value → a sum type with one case per value
- confirmed mutual exclusion → a sum type with one case per alternative

What the screen does with a value is not part of the model:

- For a field that exists for the screen, such as a flag that shows or hides something, find the condition that sets it, and make that condition the field's name and doc comment. If other fields determine the condition, it is a derived method named after the condition
- Replace a field that holds a display label with the field the label is built from; presentation builds the label. If the model lacks that field, trace the label to its source and add it

Leave a comment citing the source location only where a constraint would surprise a reader of the new code.

Then tell the user, in a few lines, which types you wrote and which spots still carry an open question.
