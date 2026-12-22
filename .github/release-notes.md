---
version: 4.0.0
---

# Strata 4.0.0 - Installation Scripts

A stream's new installation can now be written down as a SQL script of any dialect: its tables, and the history
entry that tells Strata the stream is up to date, so a database filled from the script by its own client is one
Strata applies nothing to. Strata now builds on Dialectica 5 and Configura 3.

## Upgrading

- `strata-adapter-database-dialectica` needs Dialectica 5.0.0. Its schema side is unchanged; what changed for
  entities is in Dialectica's 5.0.0 notes.
- `strata-adapter-configura` needs Configura 3.0.0. A Configura feature's import moved to
  `me.whereareiam.configura.feature.ConfiguraFeature`; `StrataFeature` itself is used as before.
