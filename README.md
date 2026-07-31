# pgconfig-advisor

`pgconfig-advisor` is a multi-module Java 11 utility that recommends PostgreSQL configuration settings based on server hardware, workload shape, durability requirements, and optional live JDBC inspection.

## Modules

- `pgconfig-advisor-core` - recommendation engine, validators, renderers, utilities
- `pgconfig-advisor-jdbc` - JDBC inspection and diagnostics helpers
- `pgconfig-advisor-cli` - Picocli-based command line interface

## Build

```bash
./gradlew build
```

## Test

```bash
./gradlew test
```

## CLI usage

### Generate recommendations

```bash
./gradlew :pgconfig-advisor-cli:run --args='suggest --preset saas-example --format markdown'
```

### Inspect a running PostgreSQL server

```bash
./gradlew :pgconfig-advisor-cli:run --args='inspect --jdbc-url jdbc:postgresql://db.example.com:5432/app --username app --password secret --preset saas-example'
```

### Validate a configuration

```bash
./gradlew :pgconfig-advisor-cli:run --args='validate -Dshared_buffers=1024MB -Dfsync=on -Dmax_connections=200'
```

### Export configuration fragments

```bash
./gradlew :pgconfig-advisor-cli:run --args='export --preset ecommerce-example --format conf --output /tmp/postgresql.conf'
```

### List sample profiles

```bash
./gradlew :pgconfig-advisor-cli:run --args='profile'
```

## Output formats

- Markdown report
- `postgresql.conf` snippet
- JSON
- `ALTER SYSTEM` statements
- Ansible variables
- Docker `ENV` lines

## Sample profiles

See the `profiles/` directory for ready-to-run examples covering SaaS, ecommerce, analytics, startup, and minimal deployments.
