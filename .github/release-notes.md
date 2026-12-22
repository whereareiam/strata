---
version: 5.0.0
---

# Strata 5.0.0 - A Package Per Module

Every module's packages are now its own, so Strata loads where Java's module system is in force, such as NeoForge on
Minecraft 1.21.1. The migration contracts moved for it; nothing about how migrations run changed.

## Upgrading

- `Migration`, `MigrationAction`, `MigrationBaseline`, `MigrationSession`, `MigrationStream` and `MigrationTarget` are
  in `me.whereareiam.strata.migration` instead of `me.whereareiam.strata`. `Strata` itself stays where it was.
- `DatabaseConnection`, `DatabaseConnector`, `DatabaseContext` and `HistoryTable` are in
  `me.whereareiam.strata.adapter.database.connection` instead of `me.whereareiam.strata.adapter.database`.
  `DatabaseTarget` and `SqlMigration` stay where they were.
- Only imports change; what Strata recorded about an installation stays valid.
