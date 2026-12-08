# Football Database — COMP 3380

## Group 20

### Project Overview

The Football Database is a relational database application designed to store, explore and analyse European football data.

The application provides a Java-based command-line interface through which users can explore database structures, execute analytical queries, navigate paginated results and perform database management operations.

The project was originally developed using SQLite and subsequently migrated to Microsoft SQL Server, hosted on the University of Manitoba's Uranium database server.

## Technologies Used

- Java 17
- Microsoft SQL Server
- Transact-SQL (T-SQL)
- SQLite
- JDBC
- GNU Make
- Git
- Maven (optional development tool)

## Database Structure

The database consists of 12 relational tables:

| Table | Records |
|---|---:|
| Bookmaker | 10 |
| League | 11 |
| Season | 6 |
| Team | 299 |
| Player | 11,060 |
| Match | 19,423 |
| Team_Attributes | 1,457 |
| Player_Attributes | 183,142 |
| Match_Odds | 140,721 |
| Goal | 31,327 |
| Card | 48,944 |
| Shot | 150,168 |
| **Total** | **586,568** |

Primary and foreign key constraints maintain relationships and referential integrity between tables.

## Project Files

| File | Description |
|---|---|
| Main.java | Command-line interface and input validation |
| MyDatabase.java | Database connectivity, analytical queries and management |
| Paginator.java | Reusable result pagination and navigation |
| DataPreparation.java | Java-based SQLite database creation and cleaning |
| lib/ | Bundled Microsoft SQL Server and SQLite JDBC libraries |
| pom.xml | Optional Maven dependencies and development configuration |
| Makefile | Build, execution and preparation commands |
| new_schema.sql | SQL Server database schema |
| prepare_data.sql | Data cleaning script |
| soccer_db_comp3380.db.sql | Original SQL dataset |
| validation.db | Generated SQLite database used for population and verification |
| README.md | Project documentation and execution instructions |
| changes.md | Project implementation and migration history |

The generated SQLite database and compiled Java files are excluded from version control.

## Requirements

- Java Development Kit 17 or newer
- GNU Make
- Access to the University of Manitoba Uranium database server
- Valid database credentials with appropriate permissions

The required JDBC libraries are included in the `lib/` directory:

- Microsoft SQL Server JDBC 12.10.0.jre11
- SQLite JDBC 3.39.3.0

Apache Maven and the SQLite3 command-line utility are not required to build, prepare or run the application.

The application is compiled using Java 17 compatibility settings.

## Data Preparation

Before populating SQL Server, generate the cleaned local SQLite database by running the following command from the project root:

```bash
make prepare
```

This command compiles and executes `DataPreparation.java`, which:

1. Creates a local SQLite database.
2. Executes the original `soccer_db_comp3380.db.sql` dataset.
3. Executes `prepare_data.sql`.
4. Removes duplicate team attribute records.
5. Normalizes inconsistent date formats.
6. Produces the cleaned `validation.db` database.

The preparation process uses SQLite JDBC and does not require the SQLite3 command-line utility.

If `validation.db` already exists, the application refuses to overwrite it. If preparation fails, the application attempts to remove the incomplete database.

The generated database contains 586,568 records across the 12 relational tables.

Data preparation does not modify the remote SQL Server database.

### Data Cleaning

Duplicate records were removed from `Team_Attributes` to ensure that the combination of `team_api_id` and `date` uniquely identifies each record.

Inconsistent date formats were normalized in the following tables:

- Player
- Match
- Player_Attributes
- Team_Attributes

These cleaning operations are automated through `prepare_data.sql`, allowing the cleaned database to be reproduced from the supplied SQL dataset.

### Team Attribute Column Reduction

The supplied SQL dataset already excludes nine redundant categorical classification attributes from `Team_Attributes`.

The corresponding numerical attributes are retained.

| Excluded Attribute | Retained Attribute |
|---|---|
| buildUpPlaySpeedClass | buildUpPlaySpeed |
| buildUpPlayDribblingClass | buildUpPlayDribbling |
| buildUpPlayPassingClass | buildUpPlayPassing |
| chanceCreationPassingClass | chanceCreationPassing |
| chanceCreationCrossingClass | chanceCreationCrossing |
| chanceCreationShootingClass | chanceCreationShooting |
| defencePressureClass | defencePressure |
| defenceAggressionClass | defenceAggression |
| defenceTeamWidthClass | defenceTeamWidth |

The original SQL dataset, cleaned SQLite database, SQL Server schema definition and live SQL Server database were verified to contain the expected 14 columns in `Team_Attributes`.

No additional column-removal operations are required during automated data preparation.

## Database Connection

Database credentials are supplied through environment variables:

- `DB_USER`
- `DB_PASSWORD`

Credentials should not be hardcoded into the source code or committed to version control.

### Bash

Configure the database credentials using:

```bash
export DB_USER=your_username
read -r -s -p "Database password: " DB_PASSWORD
export DB_PASSWORD
echo
```

### Zsh

Configure the database credentials using:

```zsh
export DB_USER=your_username
read -s "DB_PASSWORD?Database password: "
export DB_PASSWORD
echo
```

The password is entered without being displayed in the terminal.

### Tcsh

Aviary may use Tcsh as its default shell.

Users can switch to Bash using:

```bash
bash
```

Then follow the Bash credential configuration instructions above.

The application connects to the `cs3380` database on Uranium.

The current implementation uses the `thannio` schema.

The connecting database account must have the appropriate permissions to access this schema. Database management operations additionally require permission to delete and insert records.

Independent grader access must be verified before final submission.

## Building and Running

All commands should be executed from the project root directory.

| Command | Description |
|---|---|
| `make build` | Compile the Java source files |
| `make prepare` | Generate the cleaned local SQLite database |
| `make run` | Compile and launch the application |
| `make clean` | Remove compiled Java build files |

### First-Time Setup

For a fresh copy of the repository, generate the cleaned local database:

```bash
make prepare
```

Configure the required database environment variables and launch the application:

```bash
make run
```

Enter `h` to display the available commands.

Enter `q` at the main application menu to exit the application.

The Makefile uses `javac` and `java` directly with the JDBC libraries bundled in `lib/`.

Maven is not required. The existing `pom.xml` is retained for optional Maven-based development.

The application can also be launched through IntelliJ IDEA by executing `Main.java` with the appropriate environment variables configured.

## Application Commands

### General Commands

| Command | Description |
|---|---|
| `h` | Display available commands |
| `q` | Exit the application |

### Database Exploration

| Command | Description |
|---|---|
| `tables` | List accessible database tables |
| `describe <table>` | Display table structure and attribute information |

Database exploration results support pagination, allowing users to navigate through table listings and table attributes without displaying all results simultaneously.

### Analytical Queries

| Command | Description |
|---|---|
| `dr` | Compare player height and dribbling ratings |
| `lg <minute> <limit>` | Identify players scoring late goals in close games |
| `eg <minute> <limit>` | Identify teams scoring early goals |
| `ud <limit>` | Identify players with the most cards |
| `age <minPlayers>` | Compare goal contributions across age groups |
| `sg` | Compare sprint speed and goals scored |
| `cc` | Compare team chance creation attributes and goals per match |
| `spg <minShots> <limit>` | Identify efficient goal scorers |
| `ba` | Calculate overall bookmaker prediction accuracy |
| `bl` | Calculate bookmaker prediction accuracy by league |

All 10 analytical queries support pagination.

Queries accepting configurable parameters use JDBC prepared statements.

### Database Management

| Command | Description |
|---|---|
| `verify` | Compare SQLite and SQL Server record counts |
| `clear` | Delete all records while preserving the database schema |
| `populate` | Populate SQL Server tables from the cleaned SQLite database |

#### Verify Database

The `verify` command compares record counts between the cleaned local SQLite database and the remote SQL Server database.

The command reports matching or mismatching record counts for all 12 tables.

#### Clear Database

The `clear` command removes all database records while preserving table definitions, primary keys and foreign key constraints.

Records are deleted in reverse foreign key dependency order.

The operation uses a transaction to ensure that changes can be rolled back if an error occurs.

Explicit confirmation is required before records are deleted.

#### Populate Database

The `populate` command transfers records from the cleaned local SQLite database to SQL Server.

The population process:

- Requires an existing `validation.db` file.
- Checks that the destination tables are empty.
- Prevents accidental duplicate population.
- Inserts records in foreign key dependency order.
- Uses JDBC prepared statements and batch insertion.
- Uses transactions and rollback handling.
- Reports the number of inserted records.

After population, the `verify` command can be used to compare record counts.

## Result Pagination

The application implements reusable Java-based pagination through `Paginator.java`.

Pagination is supported by all 10 analytical queries and both database exploration commands.

Results are displayed in pages containing a maximum of 10 logical records.

Each page displays:

- Column headings.
- Current page number.
- Total number of pages.
- Current record range.
- Total number of returned records.

### Navigation Commands

| Command | Description |
|---|---|
| `n` | Navigate to the next page |
| `p` | Navigate to the previous page |
| `f` | Navigate to the first page |
| `l` | Navigate to the last page |
| `g <page>` | Navigate directly to a specified page |
| `q` | Return to the main application menu |

### Pagination Features

- Validation of navigation commands.
- Validation of requested page numbers.
- Prevention of navigation beyond the first or last page.
- Automatic return to the main menu for single-page results.
- Appropriate messages when no records are returned.
- Preservation of user-specified query result limits.
- Preservation of multiline team-name formatting.
- Repeated column headings on every page.

Analytical queries are executed once, and their formatted results are stored in memory for navigation.

Moving between pages does not require executing the SQL query again.

JDBC statements and result sets are closed before users begin navigating through the results.

The paginator shares the application's existing Scanner instance to maintain consistent command-line input handling.

### Multiline Record Handling

The undisciplined players query (`ud`) may return players associated with multiple teams.

Long team-name lists are wrapped across multiple terminal lines without truncating the information.

Each player is treated as one logical record, regardless of the number of lines required to display their associated teams.

This prevents individual player records from being split across page boundaries.

### Query Limits and Page Sizes

User-specified query limits determine the maximum number of records returned by SQL Server.

The pagination page size determines how many of those records are displayed at a time.

For example:

```text
db > lg 50 25
```

If the query returns 25 records, they are displayed as follows:

| Page | Records Displayed |
|---|---|
| 1 | 1–10 |
| 2 | 11–20 |
| 3 | 21–25 |

Pagination does not change the analytical query's filtering, aggregation or ordering logic.

## Example Usage

### General Application Usage

```text
db > h
db > tables
Page > n
Page > q
db > describe Player
db > dr
db > lg 80 10
db > eg 15 10
db > ud 10
db > sg
db > spg 100 10
db > ba
db > bl
db > verify
```

### Pagination Example

```text
db > cc
Page > n
Page > p
Page > l
Page > f
Page > g 15
Page > q
```

The chance creation query returns 267 team records in the current dataset.

These records are displayed across 27 pages, with 10 records on each full page and seven records on the final page.

The `q` command returns to the main menu when entered inside the paginator and exits the application when entered at the main menu.

### Database Management Example

To clear and repopulate the database:

```text
db > clear
```

Enter `CONFIRM` when prompted.

Then execute:

```text
db > populate
db > verify
```

These operations should only be performed by authorized users.

Clearing the database removes all existing records from the project tables.

## Input Validation

The application validates command-line input before executing database operations.

Validation includes:

- Recognition of supported commands.
- Verification of the required number of arguments.
- Integer validation.
- Positive-number validation.
- Non-negative-number validation where appropriate.
- Handling of empty input.
- Handling of invalid commands.
- Handling of invalid pagination commands.
- Handling of invalid page numbers.
- Confirmation before destructive database operations.

Invalid input produces an appropriate error or usage message.

## Data Integrity and Testing

The following operations were successfully tested during development:

- Connection to Microsoft SQL Server.
- Creation of all 12 relational tables.
- Population of the SQL Server database.
- Execution of all 10 analytical queries.
- Parameterized query execution.
- Database exploration commands.
- Transactional deletion of database records.
- Database repopulation.
- Record count comparison between SQLite and SQL Server.
- Reproduction of the cleaned SQLite database from the original dataset.
- Pagination of analytical and database exploration results.
- Removal of obsolete table record browsing functionality.

All 12 SQL Server tables matched their corresponding SQLite record counts following repopulation.

### Record Count Verification

| Table | SQLite | SQL Server | Status |
|---|---:|---:|---|
| Bookmaker | 10 | 10 | Match |
| League | 11 | 11 | Match |
| Season | 6 | 6 | Match |
| Team | 299 | 299 | Match |
| Player | 11,060 | 11,060 | Match |
| Match | 19,423 | 19,423 | Match |
| Team_Attributes | 1,457 | 1,457 | Match |
| Player_Attributes | 183,142 | 183,142 | Match |
| Match_Odds | 140,721 | 140,721 | Match |
| Goal | 31,327 | 31,327 | Match |
| Card | 48,944 | 48,944 | Match |
| Shot | 150,168 | 150,168 | Match |
| **Total** | **586,568** | **586,568** | **Match** |

### Pagination and Command-Line Testing

| Test | Result |
|---|---|
| Pagination for all 10 analytical queries | Passed |
| Pagination of database table listings | Passed |
| Pagination of table descriptions | Passed |
| Next and previous page navigation | Passed |
| First and last page navigation | Passed |
| Direct page navigation | Passed |
| Invalid page number handling | Passed |
| Page boundary validation | Passed |
| Single-page result handling | Passed |
| Empty result handling | Passed |
| Preservation of multiline player records | Passed |
| Preservation of analytical query limits | Passed |
| Removal of obsolete browse functionality | Passed |
| Team_Attributes schema verification | Passed |
| Final local compilation and execution | Passed |
| Record count verification after pagination changes | Passed |
| Normal application termination | Passed |

Pagination modifies only the presentation of query results and does not modify stored database records or analytical SQL logic.

### Java-Based Data Preparation Verification

The Java-based preparation process was successfully tested on macOS.

| Test | Result |
|---|---|
| Compilation without Maven | Passed |
| Application execution without Maven | Passed |
| Original SQL statements executed | 586,585 |
| Cleaning SQL statements executed | 7 |
| SQLite integrity check | Passed |
| Comparison against the previously validated database | Identical SQL dumps |

The newly generated database was exported using SQLite's `.dump` command and compared against the previously validated database using `diff`.

No differences were detected.

This confirms that the Java-based preparation process reproduces the previously validated database.

The SQLite3 command-line utility was used only for independent verification on the development machine and is not required for normal application execution or data preparation.

### Aviary Compatibility

The University of Manitoba Aviary environment was inspected to determine whether the application could be compiled and executed without additional software installation.

| Component | Availability |
|---|---|
| Java | Available |
| Javac | Available |
| GNU Make | Available |
| Git | Available |
| Bash | Available |
| Tcsh | Available |
| Maven | Not available |
| SQLite3 CLI | Not available |

The application was adapted to eliminate dependencies on Maven and the SQLite3 command-line utility.

The following operations were successfully tested on Aviary before the pagination improvements:

| Operation | Result |
|---|---|
| Cloning the Git repository | Passed |
| Bundled JDBC dependency availability | Verified |
| Compilation using `make build` | Passed |
| Data preparation using `make prepare` | Passed |
| SQLite database generation | Passed |
| Application execution using `make run` | Passed |
| Connection to Uranium | Passed |
| Command-line argument validation | Passed |
| Database exploration | Passed |
| Analytical query execution | Tested |
| Record count verification | Passed |

The application successfully generated the cleaned SQLite database and connected to Microsoft SQL Server without requiring additional software installation.

All 12 database table record counts matched, representing a total of 586,568 records.

During analytical query testing on Aviary, a syntax error was identified in the chance creation query. The unintended SQL token was removed, and the corrected query successfully returned 267 team records.

Final regression testing of the updated pagination functionality on Aviary and independent grader access to the SQL Server schema remain pending.

## Limitations

- Age calculations use the difference between match year and birth year rather than exact age.
- Goal contribution averages exclude players without recorded goals or assists.
- Analytical results do not always account for differences in playing time or sample size.
- Statistical associations do not necessarily establish causation.
- Record count verification does not establish complete attribute-level equivalence between database systems.
- The current SQL Server implementation references the specific `thannio` database schema.
- Java-based pagination stores complete query results in memory rather than retrieving individual pages from SQL Server.
- The application supports table structure exploration but does not provide a general-purpose table record browsing command.
- The Java-based SQL script reader is designed for the supplied dataset and cleaning script rather than as a general-purpose SQL parser.

## Dataset

The project uses European football data from Kaggle, containing information about:

- Players
- Teams
- Leagues
- Seasons
- Matches
- Player attributes
- Team attributes
- Goals
- Shots
- Cards
- Bookmaker odds

The supplied original SQL dataset is preserved in `soccer_db_comp3380.db.sql`.

The cleaned SQLite database can be reproduced using the automated data preparation process.

## Development History

A detailed record of the project's implementation, database migration, compatibility improvements, data cleaning, pagination development and testing is available in `changes.md`.

---

Developed for COMP 3380 at the University of Manitoba.

Group 20 — Football Database.
