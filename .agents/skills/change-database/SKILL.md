---
name: change-database
description: Evolve the PostgreSQL schema or typed jOOQ queries.
---

Read docs/architecture/database-design.md. Add the next Flyway migration and run generateJooq on a disposable database. Inspect the generated diff and include it with the migration. Exercise query behavior in integrationTest, including the upgrade from the previous schema when data changes.
