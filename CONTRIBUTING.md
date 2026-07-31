# Contributing to pgconfig-advisor

Thank you for your interest in contributing! This document provides guidelines for developers working on the project.

## Development Setup

**Requirements**: Java 11+, Gradle (wrapper included).

```bash
# Clone and build
git clone https://github.com/MANOJ-SREERAMA/pgconfig-advisor-.git
cd pgconfig-advisor-
./gradlew build
```

## Project Structure

| Module | Purpose |
| --- | --- |
| `pgconfig-advisor-core` | Advisors, validators, renderers, models |
| `pgconfig-advisor-jdbc` | Live PostgreSQL inspection via JDBC |
| `pgconfig-advisor-cli` | Command-line interface (fat JAR) |

## Running Tests

```bash
./gradlew test              # all modules
./gradlew :pgconfig-advisor-core:test   # core only
```

Test results are written to `build/reports/tests/test/index.html` in each module.

## Adding an Advisor

1. Create `MyAdvisor.java` in `pgconfig-advisor-core/src/main/java/com/pgadvisor/rules/` implementing `Advisor`.
2. Register it in `PgConfigAdvisor` constructor.
3. Add a corresponding `MyAdvisorTest.java` under the matching test package.

## Adding a Renderer

1. Create `MyRenderer.java` implementing `ReportRenderer`.
2. Register it in `CliSupport.renderer()`.
3. Add tests in `output/MyRendererTest.java`.

## Code Style

- Java 11 — no records, sealed classes, or text blocks required.
- Keep advisors stateless; receive `ServerProfile` and `CurrentPgConfig` only.
- Prefer immutable return types (`List.of`, `Map.of`).
- Write unit tests for every new public method.

## Pull Request Checklist

- [ ] `./gradlew test` passes
- [ ] New advisor/feature has at least 2 test cases
- [ ] No secrets or credentials committed
- [ ] `CHANGELOG.md` updated with a brief description of the change
