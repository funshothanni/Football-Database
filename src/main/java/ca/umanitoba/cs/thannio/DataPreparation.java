package ca.umanitoba.cs.thannio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DataPreparation {

    private static final Path DATABASE =
            Path.of("validation.db");

    private static final Path ORIGINAL_SCRIPT =
            Path.of("soccer_db_comp3380.db.sql");

    private static final Path CLEANING_SCRIPT =
            Path.of("prepare_data.sql");

    public static void main(String[] args) {

        if (Files.exists(DATABASE)) {
            System.err.println("validation.db already exists.");
            System.err.println("Move or rename it before preparing a new database.");
            System.exit(1);
        }

        if (!Files.isRegularFile(ORIGINAL_SCRIPT)
                || !Files.isRegularFile(CLEANING_SCRIPT)) {

            System.err.println("Required SQL scripts are missing.");
            System.exit(1);
        }

        try (Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + DATABASE)) {

            System.out.println("Creating SQLite database...");

            executeScript(connection, ORIGINAL_SCRIPT);

            System.out.println("Cleaning database...");

            executeScript(connection, CLEANING_SCRIPT);

        } catch (SQLException | IOException e) {

            System.err.println("Data preparation failed: "
                    + e.getMessage());

            try {
                Files.deleteIfExists(DATABASE);
            } catch (IOException cleanupError) {
                System.err.println("Could not remove incomplete database.");
            }

            System.exit(1);
        }

        System.out.println("Data preparation completed successfully.");
        System.out.println("Created: " + DATABASE);
    }

    private static void executeScript(Connection connection, Path script)
            throws IOException, SQLException {

        try (BufferedReader reader = Files.newBufferedReader(script);
             Statement statement = connection.createStatement()) {

            StringBuilder sql = new StringBuilder();

            char quote = 0;
            boolean blockComment = false;

            String line;
            int executed = 0;

            while ((line = reader.readLine()) != null) {

                for (int i = 0; i < line.length(); i++) {

                    char current = line.charAt(i);

                    char next = i + 1 < line.length()
                            ? line.charAt(i + 1) : 0;

                    if (blockComment) {

                        if (current == '*' && next == '/') {
                            blockComment = false;
                            sql.append(' ');
                            i++;
                        }

                        continue;
                    }

                    if (quote != 0) {

                        sql.append(current);

                        if (current == quote) {

                            if (next == quote) {
                                sql.append(next);
                                i++;
                            } else {
                                quote = 0;
                            }
                        }

                        continue;
                    }

                    if (current == '-' && next == '-') {
                        break;
                    }

                    if (current == '/' && next == '*') {
                        blockComment = true;
                        i++;
                        continue;
                    }

                    if (current == '\'' || current == '"'
                            || current == '`') {

                        quote = current;
                        sql.append(current);
                        continue;
                    }

                    if (current == '[') {
                        quote = ']';
                        sql.append(current);
                        continue;
                    }

                    if (current == ';') {

                        String command = sql.toString().trim();

                        if (!command.isEmpty()) {

                            statement.execute(command);
                            executed++;

                            if (executed % 50000 == 0) {
                                System.out.println(
                                        "Executed " + executed
                                                + " SQL statements...");
                            }
                        }

                        sql.setLength(0);

                    } else {
                        sql.append(current);
                    }
                }

                sql.append('\n');
            }

            if (quote != 0 || blockComment
                    || !sql.toString().trim().isEmpty()) {

                throw new SQLException(
                        "Incomplete SQL statement in " + script);
            }

            System.out.println(script + ": "
                    + executed + " statements executed.");
        }
    }
}