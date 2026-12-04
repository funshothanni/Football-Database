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
- Maven
- Git
- Make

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
| pom.xml | Maven dependencies and configuration |
| Makefile | Build, execution and preparation commands |
| new_schema.sql | SQL Server database schema |
| prepare_data.sql | Data cleaning script |
| soccer_db_comp3380.db.sql | Original SQL dataset |
| validation.db | Generated SQLite database used for population and verification |
| changes.txt | Project implementation and migration history |

## Requirements

- Java Development Kit 17
- Apache Maven
- SQLite 3
- Access to the University of Manitoba Uranium database server
- Valid database credentials

## Data Preparation

Generate the cleaned local SQLite database using:

```bash
make prepare
```

Alternatively, execute the following commands if validation.db does not already exist:

```bash
sqlite3 -bail validation.db < soccer_db_comp3380.db.sql
sqlite3 -bail validation.db < prepare_data.sql
```

The preparation script removes duplicate team attribute records and normalizes date formats.

## Database Connection

Database credentials are supplied through environment variables:

- DB_USER
- DB_PASSWORD

Credentials should not be hardcoded into the source code or committed to version control.

The application connects to the cs3380 database on Uranium. The current implementation uses the thannio schema.

## Building and Running

Compile the application:

```bash
make build
```

Run the application:

```bash
make run
```

Alternatively, the application can be launched through IntelliJ IDEA by executing Main.java with the appropriate environment variables configured.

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

## Limitations

- Age calculations use the difference between match year and birth year rather than exact age.
- Goal contribution averages exclude players without recorded goals or assists.
- Analytical results do not always account for differences in playing time or sample size.
- Record count verification does not establish complete attribute-level equivalence between database systems.
- The current SQL Server implementation references a specific database schema.

## Dataset

The project uses European football data from Kaggle, containing information about players, teams, matches, player attributes, team attributes, goals, shots, cards and bookmaker odds.

Developed for COMP 3380 at the University of Manitoba.