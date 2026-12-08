# Football Database — Implementation Changelog

**Course:** COMP 3380  
**Group:** 20  
**Project:** Football Database

---

## 1. Java Project Structure

- Migrated the application to a Maven project.
- Organized Java source files into the standard Maven directory structure.
- Separated command-line interaction from database operations.
- Implemented `Main.java` for command handling and input validation.
- Implemented `MyDatabase.java` for database connectivity and operations.
- Configured Java 17.
- Added Microsoft SQL Server and SQLite JDBC dependencies.
- Updated the `Makefile` to use Maven.

## 2. Database Connection

- Migrated the primary database connection from SQLite to Microsoft SQL Server.
- Configured connectivity to the university's Uranium database server.
- Connected to the `cs3380` database.
- Used the `thannio` schema for database tables.
- Externalized database credentials using environment variables:
    - `DB_USER`
    - `DB_PASSWORD`
- Implemented proper database connection closing.
- Added connection success and failure handling.

## 3. Data Cleaning and Preparation

- Examined the original SQLite dataset.
- Investigated duplicate records and candidate key violations.
- Removed duplicate records from `Team_Attributes`.
- Normalized inconsistent date formats in:
    - `Player`
    - `Match`
    - `Player_Attributes`
    - `Team_Attributes`
- Investigated compatibility between SQLite and SQL Server data types.
- Created `validation.db` as the cleaned local SQLite database.
- Created `prepare_data.sql` to automate the cleaning process.
- Preserved the original dataset without modifying it.

## 4. SQL Server Schema

- Created `new_schema.sql`.
- Adapted SQLite table definitions to Microsoft SQL Server.
- Converted data types to SQL Server-compatible types.
- Defined primary and foreign key constraints.
- Established table creation and insertion order based on foreign key dependencies.
- Successfully created all 12 relational tables on Uranium.

## 5. Database Population

- Established a separate SQLite connection for reading source data.
- Implemented data transfer from SQLite to SQL Server.
- Used JDBC prepared statements for record insertion.
- Implemented batch insertion to improve population efficiency.
- Inserted parent records before dependent records.
- Implemented transactional population and rollback handling.
- Added population progress messages.
- Added duplicate population prevention.
- Successfully populated all 12 SQL Server tables.

## 6. SQL Query Migration

Migrated the analytical queries from SQLite SQL to Transact-SQL (T-SQL).

### Syntax and Compatibility Changes

| SQLite | Microsoft SQL Server |
|---|---|
| `LIMIT` | `TOP` |
| `strftime()` | SQL Server date functions |
| `GROUP_CONCAT()` | `STUFF()` and `FOR XML PATH` |
| Unqualified table names | Schema-qualified table names |
| SQLite numeric conversions | SQL Server numeric conversions |

Additional changes:

- Adapted aggregate functions and numeric calculations.
- Used prepared statements for configurable query parameters.
- Qualified physical table references using the `thannio` schema.
- Preserved the analytical objectives of the original queries.

## 7. Analytical Query Improvements

### Query 1 — Height and Dribbling

**Command:** `dr`

- Adapted player attribute aggregation to SQL Server.
- Preserved player height categories.
- Used decimal conversion for average calculations.
- Successfully tested the query.

### Query 2 — Late Goals

**Command:** `lg <minute> <limit>`

- Adapted the query to T-SQL.
- Preserved the configurable minimum minute.
- Preserved the configurable result limit.
- Implemented parameter validation.
- Successfully tested the query.

### Query 3 — Early Goals

**Command:** `eg <minute> <limit>`

- Adapted the query to T-SQL.
- Preserved the configurable minute threshold.
- Preserved the configurable result limit.
- Implemented parameter validation.
- Successfully tested the query.

### Query 4 — Undisciplined Players

**Command:** `ud <limit>`

- Adapted string aggregation to the installed SQL Server environment.
- Replaced unsupported `STRING_AGG()` functionality with `STUFF()` and `FOR XML PATH`.
- Implemented reusable team-name wrapping functionality.
- Improved output formatting for players associated with multiple teams.
- Preserved complete team names without truncating information.
- Successfully tested the query.

### Query 5 — Best Performing Age Groups

**Command:** `age <minPlayers>`

- Adapted age calculations to SQL Server.
- Introduced a configurable minimum player threshold.
- Used `HAVING` to filter age groups based on sample size.
- Reduced the influence of age groups containing very few players.
- Updated command-line argument validation.
- Successfully tested the query.

### Query 6 — Sprint Speed and Goals

**Command:** `sg`

- Adapted the query to T-SQL.
- Corrected speed category ordering using numeric sorting.
- Preserved sprint speed categories.
- Successfully tested the query.

### Query 7 — Chance Creation

**Command:** `cc`

- Adapted team attribute and match aggregations.
- Qualified SQL Server table references.
- Successfully tested the query.

### Query 8 — Shots per Goal

**Command:** `spg <minShots> <limit>`

- Adapted the query to T-SQL.
- Preserved the configurable minimum shots threshold.
- Added a configurable result limit.
- Corrected prepared statement parameter ordering.
- Updated command-line argument validation.
- Successfully tested the query.

### Query 9 — Bookmaker Accuracy

**Command:** `ba`

- Removed dependency on persistent database views.
- Replaced view-based calculations with Common Table Expressions (CTEs).
- Adapted the query to T-SQL.
- Successfully tested the query.

### Query 10 — Bookmaker Accuracy by League

**Command:** `bl`

- Removed dependency on persistent database views.
- Replaced view-based calculations with Common Table Expressions (CTEs).
- Preserved league-level prediction accuracy calculations.
- Successfully tested the query.

## 8. SQL Server Compatibility Issues

Several compatibility and permission issues were encountered during migration.

| Issue | Solution |
|---|---|
| SQLite-specific SQL syntax | Migrated queries to T-SQL |
| Unsupported `STRING_AGG()` | Used `STUFF()` and `FOR XML PATH` |
| `CREATE VIEW` permission denied | Replaced persistent views with CTEs |
| Invalid object names | Explicit schema qualification |
| Inconsistent date formats | Automated date normalization |
| Duplicate team attributes | Removed duplicate records |
| Foreign key deletion restrictions | Deleted records in reverse dependency order |
| Small analytical sample sizes | Introduced configurable minimum thresholds |
| Long team names | Implemented multiline output formatting |

## 9. Command-Line Interface

- Implemented interactive command processing.
- Added command-specific argument validation.
- Added integer validation.
- Added positive-number and non-negative-number validation where appropriate.
- Added usage messages for incorrect commands.
- Added handling for empty input.
- Added handling for end-of-input.
- Implemented an organized help menu.
- Improved analytical result formatting.
- Removed temporary diagnostic commands.
- Implemented proper application termination.

### Database Exploration Commands

| Command | Description |
|---|---|
| `h` | Display the help menu |
| `tables` | List database tables |
| `describe <table>` | Display table structure |
| `browse <table> <limit>` | Browse table records |
| `q` | Exit the application |

## 10. Database Management

### Clear Database

**Command:** `clear`

- Replaced table-dropping operations with `DELETE FROM`.
- Preserved table definitions and constraints.
- Implemented reverse foreign key dependency deletion order.
- Implemented transactional deletion.
- Added rollback handling.
- Required explicit `CONFIRM` input before deleting records.
- Removed obsolete deletion functionality.

### Populate Database

**Command:** `populate`

- Implemented population from the cleaned SQLite database.
- Preserved foreign key dependency order.
- Implemented batch insertion and transactions.
- Added duplicate population prevention.
- Added progress reporting.

### Verify Database

**Command:** `verify`

- Implemented record count comparisons between SQLite and SQL Server.
- Added verification for all 12 tables.
- Added reporting of matching and mismatching record counts.
- Used verification to confirm successful clearing and repopulation.

## 11. Database Testing and Verification

The following tests were successfully completed during development.

| Test | Status |
|---|---|
| SQL Server connection | Passed |
| Creation of all 12 tables | Passed |
| Initial database population | Passed |
| Execution of all 10 analytical queries | Passed |
| Record count verification | Passed |
| Database clearing | Passed |
| Preservation of table definitions | Passed |
| Verification of empty SQL Server tables | Passed |
| Database repopulation | Passed |
| Record count verification after repopulation | Passed |
| Analytical query execution after repopulation | Passed |
| Reproducible data preparation | Passed |

### Final Record Counts

| Table | SQLite Records | SQL Server Records | Status |
|---|---:|---:|---|
| `Bookmaker` | 10 | 10 | Matched |
| `League` | 11 | 11 | Matched |
| `Season` | 6 | 6 | Matched |
| `Team` | 299 | 299 | Matched |
| `Player` | 11,060 | 11,060 | Matched |
| `Match` | 19,423 | 19,423 | Matched |
| `Team_Attributes` | 1,457 | 1,457 | Matched |
| `Player_Attributes` | 183,142 | 183,142 | Matched |
| `Match_Odds` | 140,721 | 140,721 | Matched |
| `Goal` | 31,327 | 31,327 | Matched |
| `Card` | 48,944 | 48,944 | Matched |
| `Shot` | 150,168 | 150,168 | Matched |
| **Total** | **586,568** | **586,568** | **Matched** |

## 12. Reproducible Data Preparation

Verified that the cleaned SQLite database could be recreated from the original dataset.

The verification process involved:

1. Creating a fresh SQLite database from the original SQL dataset.
2. Executing `prepare_data.sql`.
3. Confirming that `Team_Attributes` contained 1,457 records.
4. Confirming that no invalid player attribute date formats remained.
5. Running SQLite integrity checks.
6. Exporting both cleaned SQLite databases using `.dump`.
7. Comparing the exported SQL files using `diff`.
8. Confirming that the exported SQL files were identical.

This established that the data preparation process was reproducible.

## 13. Build and Execution

Updated the `Makefile` to provide the following commands:

| Command | Purpose |
|---|---|
| `make build` | Compile the Java application using Maven |
| `make run` | Compile and execute the application |
| `make clean` | Remove Maven-generated build files |
| `make prepare` | Generate and clean the local SQLite database |

Removed the manually downloaded SQLite JDBC JAR in favour of Maven-managed dependencies.

## 14. Project Cleanup and Version Control

- Removed obsolete SQL view definitions.
- Removed obsolete database management methods.
- Removed temporary diagnostic commands.
- Removed temporary database comparison files.
- Removed manually managed JDBC libraries.
- Updated `.gitignore`.
- Excluded generated databases from version control.
- Excluded IntelliJ configuration files from version control.
- Excluded Maven-generated build files from version control.
- Preserved the original SQL dataset.
- Preserved a local backup of the cleaned SQLite database.
- Created `README.md`.
- Created `changes.md`.

## 15. Known Limitations

- Age calculations use the difference between match year and birth year rather than exact age.
- Goal contribution averages exclude players without recorded goals or assists.
- Some analytical queries do not account for playing time.
- Statistical associations do not necessarily establish causation.
- SQL Server table references currently depend on the `thannio` schema.
- Record count verification does not guarantee complete attribute-level equivalence between SQLite and SQL Server.
- Independent database access by other group members was not tested.
- Makefile execution has been verified on macOS but remains pending verification on Aviary.
- Independent grader access to the SQL Server schema remains unverified.

## 16. Final Implementation Status

| Component | Status |
|---|---|
| Relational database tables | 12 |
| Total database records | 586,568 |
| Analytical queries | 10 |
| SQL Server migration | Completed |
| Database population | Completed |
| Database clearing | Completed |
| Database repopulation | Completed |
| Record count verification | Completed |
| Reproducible data preparation | Completed |
| Command-line interface | Completed |
| Project documentation | Prepared |

---

## 17. Aviary Environment Investigation

Inspected the University of Manitoba Aviary environment to determine whether the application could be compiled and executed for grading.

| Component | Availability |
|---|---|
| Java | Available — version 25.0.5.1 |
| Javac | Available |
| GNU Make | Available — version 4.4.1 |
| Git | Available |
| Maven | Not available |
| SQLite3 CLI | Not available |
| Tcsh | Available |

The original build and data preparation process depended on Maven and the SQLite3 command-line utility.

To improve portability and eliminate the need for additional software installation, the application was adapted to use Java and GNU Make directly.

## 18. Bundled JDBC Dependencies

Created the `lib/` directory and included the following JDBC libraries:

| Library | Version |
|---|---|
| Microsoft SQL Server JDBC | 12.10.0.jre11 |
| SQLite JDBC | 3.39.3.0 |

- Reintroduced manually managed JDBC libraries to support execution without Maven.
- Preserved the existing Maven configuration for optional development use.
- Configured the Java classpath to include all JAR files in `lib/`.
- Included the required dependencies in version control.
- Eliminated the need to download Maven dependencies during application execution.

## 19. Makefile Portability Improvements

Replaced Maven-based build and execution commands with direct Java commands.

| Command | Updated Purpose |
|---|---|
| `make build` | Compile Java source files using Javac |
| `make run` | Compile and execute the Java application |
| `make prepare` | Compile and execute Java-based data preparation |
| `make clean` | Remove generated build files |

Additional changes:

- Configured compilation using `--release 17`.
- Configured compiled classes to be stored in `target/classes`.
- Configured the classpath to include bundled JDBC dependencies.
- Added `--enable-native-access=ALL-UNNAMED` to address native library access warnings on newer Java versions.
- Resolved Makefile indentation errors.
- Preserved traditional tab-based Makefile recipe syntax for compatibility with older GNU Make versions.
- Successfully compiled and executed the application on macOS without Maven.

## 20. Java-Based Data Preparation

Created `DataPreparation.java` to replace the SQLite3 command-line dependency.

The implementation:

- Uses SQLite JDBC to create the local database.
- Reads the original SQL dataset using a buffered reader.
- Processes multiline SQL statements.
- Handles quoted strings and SQL comments.
- Avoids incorrectly splitting statements at semicolons inside quoted strings.
- Preserves the transaction statements contained in the SQL scripts.
- Executes the original dataset and cleaning script sequentially.
- Reports preparation progress.
- Prevents accidental overwriting of an existing `validation.db`.
- Attempts to remove incomplete databases if preparation fails.
- Closes database connections and file resources.

Integrated the new implementation into the `make prepare` command.

The SQL script reader is designed for the supplied dataset and cleaning script rather than as a general-purpose SQL parser.

## 21. Java Data Preparation Testing

Successfully compiled all three Java source files:

- `Main.java`
- `MyDatabase.java`
- `DataPreparation.java`

Executed the complete Java-based preparation process.

| Operation | Result |
|---|---|
| Java compilation | Passed |
| Original dataset execution | Passed |
| Original SQL statements executed | 586,585 |
| Cleaning script execution | Passed |
| Cleaning SQL statements executed | 7 |
| SQLite database creation | Passed |
| SQLite integrity check | Passed |
| Comparison with previously validated database | Identical |

The verification process involved:

1. Preserving the previously validated database as `validation_original.db`.
2. Generating a new `validation.db` using `make prepare`.
3. Executing `PRAGMA integrity_check`.
4. Confirming that the integrity check returned `ok`.
5. Exporting both databases using SQLite's `.dump` command.
6. Comparing the exported SQL files using `diff`.
7. Confirming that no differences were detected.

This established that Java-based preparation reproduces the previously validated SQLite database without requiring the SQLite3 command-line utility.

The SQLite3 CLI was used only for independent verification on the development machine.

## 22. Additional Project Cleanup

- Simplified `.gitignore`.
- Excluded the entire IntelliJ configuration directory.
- Excluded generated SQLite databases and backups.
- Excluded temporary SQL comparison files.
- Removed temporary database comparison files after successful verification.
- Preserved the original SQL dataset.
- Preserved local database backups.
- Added the `verify` command to the application help menu.
- Updated project documentation to reflect the revised build and preparation process.

## 23. Updated Implementation Status

| Component | Status |
|---|---|
| Relational database tables | 12 |
| Total database records | 586,568 |
| Analytical queries | 10 |
| SQL Server migration | Completed |
| Database population | Completed |
| Database clearing | Completed |
| Database repopulation | Completed |
| Record count verification | Completed |
| Maven-independent compilation | Passed |
| Maven-independent execution | Passed |
| Java-based data preparation | Passed |
| SQLite integrity verification | Passed |
| Identical SQLite database contents | Verified |
| Aviary environment investigation | Completed |
| Full execution on Aviary | Pending |
| Independent grader database access | Pending |
| Final documentation | Pending final Aviary verification |

*Developed for COMP 3380 — University of Manitoba.*