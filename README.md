# Football Database — COMP 3380

## Group 20

### Project Overview

The Football Database is a relational database application designed to store, explore and analyse European football data.

The application provides a Java-based command-line interface through which users can explore database tables, execute analytical queries and perform database management operations.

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

## Database Connection

Database credentials are supplied through environment variables:

- `DB_USER`
- `DB_PASSWORD`

Credentials should not be hardcoded into the source code or committed to version control.

For Bash or Zsh, configure the credentials using:

```bash
export DB_USER=your_username
```

For Tcsh, configure the username using:

```tcsh
setenv DB_USER your_username
```

The `DB_PASSWORD` environment variable must also be configured securely before launching the application.

The application connects to the `cs3380` database on Uranium. The current implementation uses the `thannio` schema.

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

For a fresh copy of the repository, prepare the local database:

```bash
make prepare
```

Configure the required database environment variables and launch the application:

```bash
make run
```

Enter `h` to display the available commands.

Enter `q` to exit the application.

The Makefile uses `javac` and `java` directly with the JDBC libraries bundled in `lib/`.

Maven is not required. The existing `pom.xml` is retained for optional Maven-based development.

The application can also be launched through IntelliJ IDEA by executing `Main.java` with the appropriate environment variables configured.

## Application Commands

### General Commands

| Command | Description |
|---|---|
| h | Display available commands |
| q | Exit the application |

### Database Exploration

| Command | Description |
|---|---|
| tables | List database tables |
| describe <table> | Display table structure |
| browse <table> <limit> | Display table records |

### Analytical Queries

| Command | Description |
|---|---|
| dr | Compare player height and dribbling ratings |
| lg <minute> <limit> | Identify players scoring late goals in close games |
| eg <minute> <limit> | Identify teams scoring early goals |
| ud <limit> | Identify players with the most cards |
| age <minPlayers> | Compare goal contributions across age groups |
| sg | Compare sprint speed and goals scored |
| cc | Compare team chance creation attributes and goals per match |
| spg <minShots> <limit> | Identify efficient goal scorers |
| ba | Calculate overall bookmaker prediction accuracy |
| bl | Calculate bookmaker prediction accuracy by league |

### Database Management

| Command | Description |
|---|---|
| verify | Compare SQLite and SQL Server record counts |
| clear | Delete all records while preserving the database schema |
| populate | Populate SQL Server tables from the cleaned SQLite database |

The clear command requires explicit confirmation before deleting records.

## Example Usage

```text
db > tables
db > describe Player
db > browse Player 5
db > dr
db > lg 80 10
db > ud 10
db > age 100
db > spg 100 10
db > ba
db > verify
```

## Data Integrity and Testing

The following operations were successfully tested:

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

All 12 SQL Server tables matched their corresponding SQLite record counts following repopulation.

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

### Aviary Compatibility

The Aviary environment was inspected and found to provide Java, Javac, GNU Make and Git.

Maven and the SQLite3 command-line utility were unavailable.

The application was therefore adapted to eliminate these requirements.

Full application execution and independent database access on Aviary remain pending verification.

## Limitations

- Age calculations use the difference between match year and birth year rather than exact age.
- Goal contribution averages exclude players without recorded goals or assists.
- Analytical results do not always account for differences in playing time or sample size.
- Record count verification does not establish complete attribute-level equivalence between database systems.
- The current SQL Server implementation references a specific database schema.

## Dataset

The project uses European football data from Kaggle, containing information about players, teams, matches, player attributes, team attributes, goals, shots, cards and bookmaker odds.

Developed for COMP 3380 at the University of Manitoba.