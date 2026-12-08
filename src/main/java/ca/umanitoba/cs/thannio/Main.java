
package ca.umanitoba.cs.thannio;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        MyDatabase db = new MyDatabase();

        try {
            runConsole(db);
        } finally {
            db.closeConnection();
        }

        System.out.println("Exiting...");
    }

    public static void runConsole(MyDatabase db) {

        Scanner console = new Scanner(System.in);

        System.out.println("Welcome to the Football Database!");
        System.out.println("Type h for help.");

        while (true) {

            System.out.print("db > ");

            // Handle end-of-input
            if (!console.hasNextLine()) {
                break;
            }

            String line = console.nextLine().trim();

            // Exit command
            if (line.equals("q")) {
                break;
            }

            // Ignore empty input
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0];

            // Validate commands that do not require arguments
            if (parts.length > 1 &&
                    (command.equals("h") ||
                            command.equals("dr") ||
                            command.equals("sg") ||
                            command.equals("cc") ||
                            command.equals("ba") ||
                            command.equals("bl") ||
                            command.equals("tables") ||
                            command.equals("clear") ||
                            command.equals("populate") ||
                            command.equals("verify") ||
                            command.equals("q"))) {

                System.out.println(command + " does not require any other arguments.");
            }

            // Help
            else if (command.equals("h")) {
                printHelp();
            }

            // Query 1
            else if (command.equals("dr")) {
                db.heightDribbling();
            }

            // Queries 2 and 3
            else if (command.equals("lg") || command.equals("eg")) {

                if (parts.length != 3) {
                    System.out.println("Usage: " + command +
                            " <minute> <limit>");
                } else {
                    try {
                        int minute = Integer.parseInt(parts[1]);
                        int limit = Integer.parseInt(parts[2]);

                        if (minute < 0 || limit <= 0) {
                            System.out.println("Invalid minute or limit.");
                        } else {
                            if (command.equals("lg")) {
                                db.lateGoals(minute, limit);
                            } else {
                                db.earlyGoals(minute, limit);
                            }
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Arguments must be integers.");
                    }
                }
            }

            // Query 4
            else if (command.equals("ud")) {

                if (parts.length != 2) {
                    System.out.println("Usage: ud <limit>");
                } else {
                    try {
                        int limit = Integer.parseInt(parts[1]);

                        if (limit <= 0) {
                            System.out.println("Limit must be positive.");
                        } else {
                            db.undisciplinedPlayers(limit);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Argument must be an integer.");
                    }
                }
            }

            // Query 8
            else if (command.equals("spg")) {

                if (parts.length != 3) {
                    System.out.println("Usage: spg <minShots> <limit>");
                } else {
                    try {
                        int minShots = Integer.parseInt(parts[1]);
                        int limit = Integer.parseInt(parts[2]);

                        if (minShots <= 0 || limit <= 0) {
                            System.out.println("Arguments must be positive.");
                        } else {
                            db.shotsPerGoal(minShots, limit);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Arguments must be integers.");
                    }
                }
            }

            // Query 5
            else if (command.equals("age")) {

                if (parts.length != 2) {
                    System.out.println("Usage: age <minPlayers>");
                } else {
                    try {
                        int minPlayers = Integer.parseInt(parts[1]);

                        if (minPlayers <= 0) {
                            System.out.println("Minimum players must be positive.");
                        } else {
                            db.bestPerformingAge(minPlayers);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Minimum players must be an integer.");
                    }
                }
            }

            // Query 6
            else if (command.equals("sg")) {
                db.speedGoals();
            }

            // Query 7
            else if (command.equals("cc")) {
                db.chanceCreation();
            }

            // Query 9
            else if (command.equals("ba")) {
                db.bookmakerAccuracy();
            }

            // Query 10
            else if (command.equals("bl")) {
                db.bookmakerLeagueAccuracy();
            }

            // List database tables
            else if (command.equals("tables")) {
                db.listTables();
            }

            // Describe table structure
            else if (command.equals("describe")) {

                if (parts.length != 2) {
                    System.out.println("Usage: describe <table>");
                } else {
                    db.describeTable(parts[1]);
                }
            }

            // Browse table records
            else if (command.equals("browse")) {

                if (parts.length != 3) {
                    System.out.println("Usage: browse <table> <limit>");
                } else {
                    try {
                        int limit = Integer.parseInt(parts[2]);

                        if (limit <= 0) {
                            System.out.println("Limit must be positive.");
                        } else {
                            db.browseTable(parts[1], limit);
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Limit must be an integer.");
                    }
                }
            }

            // Delete database records
            else if (command.equals("clear")) {

                System.out.println(
                        "WARNING: This will delete all database records.");
                System.out.print("Type CONFIRM to proceed: ");

                if (!console.hasNextLine()) {
                    break;
                }

                String confirmation = console.nextLine().trim();

                if (confirmation.equals("CONFIRM")) {
                    db.clearDatabase();
                } else {
                    System.out.println("Deletion cancelled.");
                }
            }

            // Repopulate database
            else if (command.equals("populate")) {
                db.populateDatabase();
            }

            // Verifying database integrity
            else if (command.equals("verify")) {
                db.verifyRecordCounts();
            }

            // Invalid command
            else {
                System.out.println(
                        "Invalid command. Type h for help.");
            }
        }

        console.close();
    }

    private static void printHelp() {

        System.out.println();
        System.out.println("========== FOOTBALL DATABASE ==========");

        System.out.println();
        System.out.println("General Commands:");
        System.out.println("h - Get help");
        System.out.println("q - Exit the program");

        System.out.println();
        System.out.println("Database Exploration:");
        System.out.println("tables - List all database tables");
        System.out.println("describe <table> - Display table structure");
        System.out.println("browse <table> <limit> - Display table records");

        System.out.println();
        System.out.println("Analytical Queries:");

        // Query 1
        System.out.println("dr -> Compare height and dribbling ratings");

        // Query 2
        System.out.println("lg <minute> <limit> -> Scorer of <minute> late goals in close games");

        // Query 3
        System.out.println("eg <minute> <limit> -> Teams scoring <minute> early goals");

        // Query 4
        System.out.println("ud <limit> -> Most undisciplined players");

        // Query 5
        System.out.println("age <minPlayers> -> Best performing age groups, with at least <minPlayers> of that age");

        // Query 6
        System.out.println("sg -> Compare sprint speed and goals scored");

        // Query 7
        System.out.println("cc -> Compare chance creation and goals converted per match");

        // Query 8
        System.out.println("spg <minShots> <limit> -> Players and shots taken per goal, with <minShots> per player");

        // Query 9
        System.out.println("ba -> Overall bookmaker prediction accuracy");

        // Query 10
        System.out.println("bl -> Bookmaker prediction accuracy by league");

        System.out.println();
        System.out.println("Database Management:");

        System.out.println("clear - Delete all database records");
        System.out.println("populate - Repopulate the database");
        System.out.println("verify - Compare SQLite and SQL Server record counts");

        System.out.println();
        System.out.println("=======================================");
        System.out.println();
    }
}
