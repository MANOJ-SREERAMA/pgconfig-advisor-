# Development Guide

## Requirements

- Java 11+
- Gradle wrapper

## Common commands

```bash
./gradlew compileJava
./gradlew test
./gradlew :pgconfig-advisor-cli:run --args='suggest --preset startup-example'
```

## Project layout

- `pgconfig-advisor-core/src/main/java` - recommendation and validation engine
- `pgconfig-advisor-jdbc/src/main/java` - JDBC inspection helpers
- `pgconfig-advisor-cli/src/main/java` - Picocli application and commands
- `profiles/` - sample YAML server profiles

## Extending advisors

Each advisor implements `com.pgadvisor.rules.Advisor` and returns a list of `Recommendation` objects. To add a new rule, create a new advisor class in `pgconfig-advisor-core` and register it in `PgConfigAdvisor`.

## Validation workflow

`PgConfigAdvisor` runs parameter, risk, and durability validation after assembling recommendations. Add constraints in `ParameterValidator` and localized cross-parameter logic in the specialized validators.
