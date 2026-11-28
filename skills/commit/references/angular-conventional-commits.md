# Angular conventional commits

```
<type>(<scope>): <summary>

<body>

<footer>
```

Lint the message with commitlint before committing, and fix everything it reports. It enforces the type, casing, header length, and trailing period.

```
commitlint --extends @commitlint/config-angular <<'EOF'
<message>
EOF
```

## Header

- `scope` names the part of the codebase touched (package, module, skill name); omit it when the change is global.
- `summary` is imperative and lowercase. Proper nouns are lowercased too.

## Body

Explains what changed and why, in the imperative like the summary. Wrap at 72 columns.

## Footer

Carries issue references and, for a breaking change, a `BREAKING CHANGE:` paragraph describing the break and the migration.
