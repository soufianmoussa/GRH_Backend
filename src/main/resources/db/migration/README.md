# Flyway migrations — naming convention

To avoid version collisions when several developers add migrations in parallel,
**every new migration MUST be named with a timestamp version**:

```
V<yyyyMMddHHmmss>__<short_snake_case_description>.sql
```

Example:

```
V20260422143015__add_index_on_agent_matricule.sql
```

## Rules

1. **Timestamp versions only for new migrations.** Short numeric versions
   (`V1`, `V2`, ..., `V23`) are legacy. Do not add new short-numbered files.
2. **One migration = one feature/fix.** Do not edit a migration after it has
   been merged to `develop`. If something is wrong, write a *new* migration
   that fixes it forward.
3. **ASCII-only, WIN1252-safe content** (no smart quotes, arrows, emoji).
4. **Stable ordering guarantee.** Flyway sorts versions numerically, so
   `V20260422143015` naturally comes after `V23` and before any future
   timestamped version.

## How to create a migration

On Linux/macOS or Git Bash:

```bash
NAME=add_index_on_agent_matricule
TS=$(date +%Y%m%d%H%M%S)
touch "backend/src/main/resources/db/migration/V${TS}__${NAME}.sql"
```

On PowerShell:

```powershell
$name = "add_index_on_agent_matricule"
$ts = Get-Date -Format "yyyyMMddHHmmss"
New-Item "backend/src/main/resources/db/migration/V${ts}__${name}.sql"
```

## Team workflow (why this works)

- Two developers making a migration in the same second is effectively
  impossible, so merges no longer produce duplicate versions.
- Pull `develop` **before** creating your migration file — that way your
  timestamp is strictly after everything already merged, and Flyway applies
  your change in the intended order on any environment.
- If you branched off earlier and your migration ends up with a timestamp
  that is older than something already on `develop`, Flyway will still apply
  it correctly as long as `spring.flyway.out-of-order=true`. Prefer to
  regenerate the timestamp (just rename the file) before merging — it keeps
  history linear and easier to read.

## What to do if your branch has a pending migration from the legacy scheme

If you have an unmerged branch that still uses a short number like
`V24__something.sql`:

1. Rename it to the timestamp scheme (use the timestamp of your first commit
   touching that file so the order is stable).
2. Commit the rename.
3. Before running your app again, drop and recreate your local dev DB, or
   run `./mvnw -pl backend flyway:repair` so the `flyway_schema_history`
   entry picks up the new filename/checksum.

## Never rename a migration that is already applied in a shared environment

Applied migrations are recorded in `flyway_schema_history` with their exact
filename. Renaming an already-applied file breaks validation on every
environment where it ran. If a rename is unavoidable (e.g. resolving a past
merge accident), coordinate with the team and run `flyway:repair` on every
affected database in the same deployment.
