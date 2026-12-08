---

## 24. Aviary Compilation and Execution Testing

Cloned the project repository into the University of Manitoba Aviary environment and tested the revised build, data preparation and execution process.

The application was compiled using the bundled JDBC libraries without requiring Maven or additional software installation.

| Operation | Result |
|---|---|
| Repository cloning | Passed |
| Bundled JDBC dependency availability | Verified |
| Compilation using `make build` | Passed |
| Data preparation using `make prepare` | Passed |
| Original SQL statements executed | 586,585 |
| Cleaning SQL statements executed | 7 |
| SQLite database generation | Passed |
| Application execution using `make run` | Passed |
| SQL Server connection | Passed |
| Command-line argument validation | Passed |
| Database exploration | Passed |
| Record count verification | Passed |

Additional testing included:

- Switching from the default Tcsh shell to Bash.
- Configuring database credentials using environment variables.
- Connecting to the Uranium database server.
- Executing analytical queries.
- Testing invalid commands and missing arguments.
- Testing database exploration commands.
- Comparing SQLite and SQL Server record counts.

Successfully verified that all 12 SQL Server tables matched their corresponding SQLite record counts.

The total verified record count remained 586,568.

These tests established that the application could be compiled, prepared and executed on Aviary without Maven or the SQLite3 command-line utility.

## 25. Chance Creation Query Correction

During analytical query testing on Aviary, Query 7 (`cc`) encountered a SQL syntax error near the `Team_Goals` Common Table Expression.

Investigation identified an accidental `git` token following the first Common Table Expression.

The issue was resolved by:

- Inspecting the SQL query in `MyDatabase.java`.
- Identifying the unintended token.
- Removing the token from the SQL text block.
- Preserving the original analytical query logic.
- Committing and pushing the corrected implementation.
- Retrieving the corrected implementation on Aviary.
- Re-executing the chance creation query.

The corrected query successfully returned 267 team records.

The large result set highlighted the need for improved result navigation rather than displaying every record simultaneously.

## 26. Reusable Pagination Implementation

Created `Paginator.java` to provide reusable pagination for command-line query results.

The implementation uses Java-based pagination with a fixed page size of 10 logical records.

Query results are retrieved from SQL Server, formatted and stored in a list before being passed to the paginator.

### Pagination Architecture

The pagination process consists of the following steps:

1. Execute the analytical SQL query.
2. Retrieve records using a JDBC ResultSet.
3. Format each record as a string.
4. Store the formatted records in an ArrayList.
5. Close the JDBC statement and result set.
6. Pass the formatted records to `Paginator.display()`.
7. Calculate the total number of pages.
8. Display the records belonging to the current page.
9. Process navigation commands.
10. Return to the main application menu when requested.

This approach separates database operations from result presentation and navigation.

Moving between pages does not require executing the SQL query again.

### Pagination Features

- Maximum of 10 logical records per page.
- Repeated column headings on every page.
- Current page number.
- Total number of pages.
- Displayed record range.
- Total result count.
- Handling of empty result sets.
- Automatic return to the main menu for single-page results.
- Shared Scanner instance for command-line input.
- Validation of navigation commands.
- Prevention of navigation beyond valid page boundaries.
- Preservation of user-specified query limits.
- Preservation of existing result formatting.

### Navigation Commands

| Command | Purpose |
|---|---|
| `n` | Navigate to the next page |
| `p` | Navigate to the previous page |
| `f` | Navigate to the first page |
| `l` | Navigate to the last page |
| `g <page>` | Navigate directly to a specified page |
| `q` | Return to the main application menu |

### Pagination Calculations

The total number of pages is calculated using integer arithmetic:

```java
int totalPages = (totalRows + PAGE_SIZE - 1) / PAGE_SIZE;
```

The starting and ending positions of the current page are calculated using:

```java
int start = (currentPage - 1) * PAGE_SIZE;
int end = Math.min(start + PAGE_SIZE, totalRows);
```

These calculations ensure that incomplete final pages are displayed correctly.

### Initial Pagination Testing

The paginator was initially integrated into Query 7 (`cc`) before being extended to the remaining analytical queries.

The chance creation query returned 267 records, resulting in 27 pages.

| Page | Record Range | Records Displayed |
|---|---|---:|
| 1 | 1–10 | 10 |
| 2 | 11–20 | 10 |
| 15 | 141–150 | 10 |
| 26 | 251–260 | 10 |
| 27 | 261–267 | 7 |

Successfully tested next-page, previous-page, first-page, last-page and direct-page navigation.

Invalid page requests were rejected without terminating the application.

## 27. Analytical Query Pagination Integration

Extended the reusable paginator to all 10 analytical queries.

| Query | Command | Pagination Status |
|---|---|---|
| Height and dribbling | `dr` | Passed |
| Late goals | `lg` | Passed |
| Early goals | `eg` | Passed |
| Undisciplined players | `ud` | Passed |
| Best performing age groups | `age` | Passed |
| Sprint speed and goals | `sg` | Passed |
| Chance creation | `cc` | Passed |
| Shots per goal | `spg` | Passed |
| Bookmaker accuracy | `ba` | Passed |
| Bookmaker accuracy by league | `bl` | Passed |

Updated the corresponding methods in `MyDatabase.java` to:

- Accept the shared Scanner instance.
- Construct reusable column headings.
- Construct table separators.
- Store formatted query records in lists.
- Pass formatted results to `Paginator.display()`.
- Close JDBC statement and result set resources before displaying paginated results.
- Preserve existing SQL queries.
- Preserve prepared statement parameters.
- Preserve configurable result limits.
- Preserve existing numeric formatting.
- Preserve existing null-value handling.

Updated the corresponding method calls in `Main.java` to pass the application's existing Scanner instance.

Removed duplicate Java import statements.

### Updated Analytical Method Signatures

```java
heightDribbling(Scanner scanner)

lateGoals(int minute, int limit, Scanner scanner)

earlyGoals(int minute, int limit, Scanner scanner)

undisciplinedPlayers(int limit, Scanner scanner)

bestPerformingAge(int minPlayers, Scanner scanner)

speedGoals(Scanner scanner)

chanceCreation(Scanner scanner)

shotsPerGoal(int minShots, int limit, Scanner scanner)

bookmakerAccuracy(Scanner scanner)

bookmakerLeagueAccuracy(Scanner scanner)
```

### Preservation of Query Limits

Pagination does not replace the existing SQL query limits.

The user-specified limit determines the maximum number of records returned by SQL Server, while the paginator determines how many records are displayed at a time.

For example:

```text
db > lg 50 25
```

If 25 records are returned, they are displayed across three pages.

| Page | Records Displayed |
|---|---|
| 1 | 1–10 |
| 2 | 11–20 |
| 3 | 21–25 |

Existing SQL filtering, aggregation, ordering and parameter handling were preserved.

### Multiline Record Handling

Query 4 (`ud`) required additional handling because players associated with multiple teams may occupy several lines of terminal output.

Used StringBuilder to combine all formatted lines associated with an individual player into a single logical record.

This ensures that:

- Each player counts as one record.
- Team names remain fully displayed.
- Individual player records are not split across page boundaries.
- Full pages contain 10 logical player records.
- Existing team-name wrapping functionality is preserved.

### Single-Page Results

Queries returning 10 or fewer records automatically return to the main application menu after displaying their results.

This prevents unnecessary navigation prompts for small result sets.

Examples include:

- Height and dribbling categories.
- Sprint speed categories.
- Overall bookmaker prediction accuracy.
- Bookmaker prediction accuracy by league.

## 28. Database Exploration Pagination

Extended the reusable paginator to the database exploration commands.

| Command | Purpose | Status |
|---|---|---|
| `tables` | Display accessible database tables | Passed |
| `describe <table>` | Display table attributes and data types | Passed |

Updated the corresponding methods in `MyDatabase.java`.

```java
listTables(Scanner scanner)

describeTable(String tableName, Scanner scanner)
```

Updated the corresponding method calls in `Main.java`.

The table listing displays the 12 project tables across two pages in the tested environment.

| Page | Tables Displayed |
|---|---:|
| 1 | 10 |
| 2 | 2 |

Table descriptions automatically use multiple pages when the number of attributes exceeds the page size.

Preserved existing messages for inaccessible tables and empty results.

The database exploration commands now use the same pagination implementation as the analytical queries.

## 29. Removal of Browse Functionality

Removed the general-purpose table record browsing functionality from the application.

SQL-side pagination was initially considered for browsing large database tables.

However, the decision was made to remove the browse functionality entirely rather than maintain a separate pagination implementation for unrestricted table record exploration.

The following components were removed:

- `browse <table> <limit>` command handling.
- Browse command help menu entry.
- `browseTable()` method in `MyDatabase.java`.
- Unused `findTable()` helper method.
- Browse command documentation in `README.md`.
- Browse command usage examples.

Verified that no references to `browse` or `findTable` remained in the Java source files using:

```bash
grep -inE 'browse|findTable' \
src/main/java/ca/umanitoba/cs/thannio/*.java
```

The command returned no results after the obsolete helper method was removed.

Performed a clean compilation and application execution.

Confirmed that the removed command is rejected as an invalid command.

The application retains both table listing and table structure exploration functionality.

Removing the browse functionality did not modify the database schema or stored records.

## 30. Team Attribute Schema Verification

Reviewed nine redundant categorical classification attributes previously excluded from the supplied football dataset.

These attributes describe categorical classifications of numerical team attributes.

The numerical attributes remain available for analytical queries.

| Excluded Attribute | Retained Numerical Attribute |
|---|---|
| `buildUpPlaySpeedClass` | `buildUpPlaySpeed` |
| `buildUpPlayDribblingClass` | `buildUpPlayDribbling` |
| `buildUpPlayPassingClass` | `buildUpPlayPassing` |
| `chanceCreationPassingClass` | `chanceCreationPassing` |
| `chanceCreationCrossingClass` | `chanceCreationCrossing` |
| `chanceCreationShootingClass` | `chanceCreationShooting` |
| `defencePressureClass` | `defencePressure` |
| `defenceAggressionClass` | `defenceAggression` |
| `defenceTeamWidthClass` | `defenceTeamWidth` |

These attributes belong to `Team_Attributes`, rather than `Player_Attributes`.

Verified the table structure across:

- The supplied original SQL dataset.
- The generated SQLite database.
- The SQL Server schema definition.
- The live SQL Server database.

Confirmed that the nine redundant attributes were already absent from the supplied dataset and database structures.

### Final Team Attributes Structure

| Column | SQL Server Data Type |
|---|---|
| `team_api_id` | INT |
| `date` | DATETIME2 |
| `buildUpPlaySpeed` | INT |
| `buildUpPlayDribbling` | INT |
| `buildUpPlayPassing` | INT |
| `buildUpPlayPositioningClass` | NVARCHAR(50) |
| `chanceCreationPassing` | INT |
| `chanceCreationCrossing` | INT |
| `chanceCreationShooting` | INT |
| `chanceCreationPositioningClass` | NVARCHAR(50) |
| `defencePressure` | INT |
| `defenceAggression` | INT |
| `defenceTeamWidth` | INT |
| `defenceDefenderLineClass` | NVARCHAR(50) |

The table retains its composite primary key:

```sql
PRIMARY KEY (team_api_id, date)
```

The foreign key relationship with the Team table is also preserved.

The final `Team_Attributes` table contains:

- 14 columns.
- 1,457 records.
- A composite primary key.
- A foreign key referencing the Team table.

The nine excluded attributes are not referenced by the application's analytical queries.

No additional column-removal statements were required in `prepare_data.sql`.

No modifications to `new_schema.sql`, the original SQL dataset or the existing database records were necessary during this verification.

## 31. Pagination and Local Regression Testing

Performed incremental testing while integrating pagination into the application.

The pagination implementation was tested in groups to simplify debugging and isolate potential issues.

### Navigation Testing

| Test | Result |
|---|---|
| Next page navigation | Passed |
| Previous page navigation | Passed |
| First page navigation | Passed |
| Last page navigation | Passed |
| Direct page navigation | Passed |
| Invalid page number handling | Passed |
| Non-integer page number handling | Passed |
| First page boundary handling | Passed |
| Last page boundary handling | Passed |
| Return to main application menu | Passed |

### Analytical Query Testing

| Command | Result |
|---|---|
| `dr` | Passed |
| `lg` | Passed |
| `eg` | Passed |
| `ud` | Passed |
| `age` | Passed |
| `sg` | Passed |
| `cc` | Passed |
| `spg` | Passed |
| `ba` | Passed |
| `bl` | Passed |

### Result Presentation Testing

| Test | Result |
|---|---|
| Maximum of 10 records per page | Passed |
| Incomplete final page | Passed |
| Repeated column headings | Passed |
| Current page indicator | Passed |
| Total page indicator | Passed |
| Displayed record range | Passed |
| Empty result handling | Passed |
| Single-page result handling | Passed |
| Multiline player record preservation | Passed |
| Preservation of analytical query limits | Passed |

### Final Local Regression Testing

Executed a clean build using:

```bash
make clean
make run
```

Successfully compiled all four Java source files:

- `Main.java`
- `MyDatabase.java`
- `DataPreparation.java`
- `Paginator.java`

Performed final application testing.

| Test | Result |
|---|---|
| Clean compilation | Passed |
| SQL Server connection | Passed |
| Application execution | Passed |
| Help menu verification | Passed |
| Browse command removal | Passed |
| Invalid command handling | Passed |
| Database table listing | Passed |
| Database table descriptions | Passed |
| Team attribute structure verification | Passed |
| Chance creation pagination | Passed |
| Record count verification | Passed |
| Normal application termination | Passed |

All 10 analytical queries and both database exploration commands support pagination.

The pagination changes did not modify the database contents.

## 32. Final Database Record Count Verification

Executed the `verify` command after completing the pagination improvements and removing the browse functionality.

Confirmed that all 12 SQL Server tables continued to match their corresponding SQLite record counts.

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

No additional database clearing or repopulation was necessary because the pagination improvements affected only application-level result presentation.

Record count verification confirms that the expected number of records remains present in each table.

It does not establish complete attribute-level equivalence between SQLite and SQL Server.

## 33. User Experience Improvements

Improved the usability of the command-line interface through consistent result presentation and navigation.

The updated application provides:

- Consistent formatting across analytical queries.
- Consistent formatting across database exploration commands.
- Controlled presentation of large result sets.
- Navigation between result pages.
- Direct access to specific pages.
- Immediate access to the first and last pages.
- Clear page and record count information.
- Appropriate handling of invalid navigation commands.
- Preservation of multiline records.
- Automatic handling of small result sets.
- Consistent use of the application's shared Scanner.
- A simplified command menu without obsolete browse functionality.

The application no longer displays all records from large analytical result sets simultaneously.

Users can explore results at their own pace without re-executing the analytical SQL queries.

## 34. Updated Project Structure

The application now consists of four Java source files.

```text
FootballDatabases/
├── lib/
│   ├── mssql-jdbc-12.10.0.jre11.jar
│   └── sqlite-jdbc-3.39.3.0.jar
├── src/
│   └── main/
│       └── java/
│           └── ca/
│               └── umanitoba/
│                   └── cs/
│                       └── thannio/
│                           ├── Main.java
│                           ├── MyDatabase.java
│                           ├── DataPreparation.java
│                           └── Paginator.java
├── .gitignore
├── Makefile
├── pom.xml
├── new_schema.sql
├── prepare_data.sql
├── soccer_db_comp3380.db.sql
├── README.md
└── changes.md
```

Generated files include:

- `validation.db`
- Compiled Java classes in `target/classes`
- Local database backups, where applicable.

Generated database files and compiled Java files are excluded from version control.

### Java Class Responsibilities

| Class | Responsibility |
|---|---|
| `Main.java` | Command-line interaction, command processing and input validation |
| `MyDatabase.java` | Database connectivity, analytical queries and database management |
| `DataPreparation.java` | Reproducible SQLite database generation and cleaning |
| `Paginator.java` | Result pagination, formatting and navigation |

This structure separates user interaction, database operations, data preparation and result presentation.

## 35. Documentation Updates

Updated `README.md` to reflect the current application implementation.

Documentation changes include:

- Addition of `Paginator.java` to the project file descriptions.
- Updated project overview.
- Detailed pagination functionality.
- Pagination navigation instructions.
- Updated application command descriptions.
- Updated application usage examples.
- Removal of obsolete browse command documentation.
- Team attribute column reduction documentation.
- Team attribute schema verification.
- Secure credential configuration instructions for Bash and Zsh.
- Previous Aviary compilation and execution testing.
- Pagination and local regression testing results.
- Updated database management instructions.
- Updated implementation limitations.

Preserved the cumulative implementation history in `changes.md`.

Earlier sections describing Maven-based execution and browse functionality have been retained as historical records of previous development stages.

The current implementation no longer requires Maven and no longer includes the browse command.

## 36. Updated Known Limitations

The current application has the following limitations:

- Age calculations use the difference between match year and birth year rather than exact age.
- Goal contribution averages exclude players without recorded goals or assists.
- Some analytical queries do not account for differences in playing time.
- Statistical associations do not necessarily establish causation.
- SQL Server table references depend on the specific `thannio` schema.
- Record count verification does not establish complete attribute-level equivalence between SQLite and SQL Server.
- Java-based pagination stores complete formatted query results in memory.
- Pagination does not retrieve individual result pages directly from SQL Server.
- The application supports table structure exploration but does not provide a general-purpose table record browsing command.
- Table descriptions are filtered by table name rather than explicitly restricting the schema.
- The Java-based SQL script reader is designed for the supplied dataset and cleaning script rather than as a general-purpose SQL parser.
- Final pagination regression testing on Aviary remains pending.
- Independent grader access to the SQL Server schema remains unverified.

## 37. Current Application Commands

### General Commands

| Command | Description |
|---|---|
| `h` | Display the help menu |
| `q` | Exit the application |

### Database Exploration

| Command | Description |
|---|---|
| `tables` | List accessible database tables |
| `describe <table>` | Display table structure |

### Analytical Queries

| Command | Description |
|---|---|
| `dr` | Compare player height and dribbling ratings |
| `lg <minute> <limit>` | Identify players scoring late goals in close games |
| `eg <minute> <limit>` | Identify teams scoring early goals |
| `ud <limit>` | Identify players with the most cards |
| `age <minPlayers>` | Compare goal contributions across age groups |
| `sg` | Compare sprint speed and goals scored |
| `cc` | Compare chance creation attributes and goals per match |
| `spg <minShots> <limit>` | Identify efficient goal scorers |
| `ba` | Calculate overall bookmaker prediction accuracy |
| `bl` | Calculate bookmaker prediction accuracy by league |

### Database Management

| Command | Description |
|---|---|
| `verify` | Compare SQLite and SQL Server record counts |
| `clear` | Delete records while preserving the database schema |
| `populate` | Populate SQL Server from the cleaned SQLite database |

### Pagination Navigation

| Command | Description |
|---|---|
| `n` | Next page |
| `p` | Previous page |
| `f` | First page |
| `l` | Last page |
| `g <page>` | Go to a specified page |
| `q` | Return to the main application menu |

## 38. Current Implementation Status

| Component | Status |
|---|---|
| Relational database tables | 12 |
| Total database records | 586,568 |
| Java source files | 4 |
| Analytical queries | 10 |
| Paginated analytical queries | 10 |
| Paginated database exploration commands | 2 |
| Total paginated commands | 12 |
| Records per page | 10 maximum |
| Pagination navigation commands | 6 |
| SQL Server migration | Completed |
| Database population | Completed |
| Transactional database clearing | Completed |
| Database repopulation | Completed |
| Record count verification | Passed |
| Reproducible data preparation | Verified |
| Maven-independent compilation | Passed |
| Maven-independent execution | Passed |
| Java-based data preparation | Passed |
| SQLite integrity verification | Passed |
| Identical SQLite database contents | Verified |
| Aviary environment investigation | Completed |
| Aviary compilation | Passed |
| Aviary data preparation | Passed |
| Aviary application execution before pagination | Passed |
| Chance creation SQL correction | Passed |
| Reusable pagination implementation | Completed |
| Analytical query pagination | Completed |
| Database exploration pagination | Completed |
| Browse functionality removal | Completed |
| Team attribute schema verification | Passed |
| Final local regression testing | Passed |
| Project documentation | Updated |
| Commit and push of pagination improvements | Pending |
| Final pagination testing on Aviary | Pending |
| Independent grader database access | Pending |

---

*Developed for COMP 3380 — University of Manitoba.*

*Group 20 — Football Database.*
