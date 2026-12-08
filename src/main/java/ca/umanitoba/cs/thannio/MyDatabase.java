package ca.umanitoba.cs.thannio;

import java.io.IOException;
import java.sql.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

public class MyDatabase {

    private Connection connection;
    private String[] tables = {
            "Bookmaker",
            "League",
            "Season",
            "Team",
            "Player",
            "Match",
            "Team_Attributes",
            "Player_Attributes",
            "Match_Odds",
            "Goal",
            "Card",
            "Shot"
    };

    public MyDatabase() {
        try {
            String url = "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
                    + "databaseName=cs3380;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;"
                    + "loginTimeout=10;";

            String username = System.getenv("DB_USER");
            String password = System.getenv("DB_PASSWORD");

            connection = DriverManager.getConnection(
                    url, username, password);

            System.out.println("Database connected successfully!");
            System.out.println("Current database: "
                    + connection.getCatalog());

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Database connection failed.", e);
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
    }

    public void createTables() {
        try {
            String sql = Files.readString(Path.of("new_schema.sql"));
            connection.setAutoCommit(false);

            try (Statement stmt = connection.createStatement()) {
                stmt.execute(sql);
                connection.commit();
                System.out.println("All tables created successfully.");
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Table creation failed.");
                e.printStackTrace(System.out);
            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException | IOException e) {
            e.printStackTrace(System.out);
        }
    }

    // Query 1
    public void heightDribbling(Scanner scanner) {
        String query = """
    WITH PlayerDribbling AS (
        SELECT player_api_id,
               ROUND(AVG(CAST(dribbling AS DECIMAL(10,2))), 2)
                   AS avg_dribbling
        FROM [thannio].[Player_Attributes]
        WHERE dribbling IS NOT NULL
        GROUP BY player_api_id
    ),
    HeightCategories AS (
        SELECT p.player_api_id,
            CASE
                WHEN p.height < 165 THEN 'Below 165 cm'
                WHEN p.height < 175 THEN '165-174 cm'
                WHEN p.height < 185 THEN '175-184 cm'
                WHEN p.height < 195 THEN '185-194 cm'
                ELSE '195 cm and above'
            END AS height_category,
            pd.avg_dribbling
        FROM [thannio].[Player] AS p
        JOIN PlayerDribbling AS pd
            ON p.player_api_id = pd.player_api_id
        WHERE p.height IS NOT NULL
    )
    SELECT height_category,
           COUNT(*) AS total_players,
           ROUND(AVG(avg_dribbling), 2) AS avg_dribbling_rating
    FROM HeightCategories
    GROUP BY height_category
    ORDER BY avg_dribbling_rating DESC;
    """;

        String header = String.format(
                "%-20s %-15s %s",
                "Height Category",
                "Total Players",
                "Avg Dribbling"
        );

        String separator = "-".repeat(50);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String height = rs.getString("height_category");
                int total = rs.getInt("total_players");
                double average = rs.getDouble("avg_dribbling_rating");

                rows.add(String.format(
                        "%-20s %-15d %.2f",
                        height, total, average
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }
        Paginator.display(header, separator, rows, scanner);
    }

    // Query 2
    public void lateGoals(int minute, int limit, Scanner scanner) {

        String query = """
    SELECT TOP (?) p.player_name,
           COUNT(*) AS late_close_game_goals
    FROM [thannio].[Goal] AS g
    JOIN [thannio].[Player] AS p ON g.scorer_id = p.player_api_id
    JOIN [thannio].[Match] AS m ON g.match_api_id = m.match_api_id
    WHERE g.elapsed >= ?
    AND (g.goal_type IS NULL OR g.goal_type != 'own goal')
    AND ABS(m.home_team_goal - m.away_team_goal) <= 1
    GROUP BY p.player_api_id, p.player_name
    ORDER BY late_close_game_goals DESC;
    """;

        String header = String.format(
                "%-35s %s",
                "Player Name",
                "Goals from " + minute + "th minute mark"
        );

        String separator = "-".repeat(63);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, minute);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String name = rs.getString("player_name");
                    int goals = rs.getInt("late_close_game_goals");

                    rows.add(String.format(
                            "%-35s %d",
                            name, goals
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }
        Paginator.display(header, separator, rows, scanner);
    }

    // Query 3
    public void earlyGoals(int minute, int limit, Scanner scanner) {
        String query = """
        SELECT TOP (?) team_long_name,
               COUNT(*) AS early_goals
        FROM [thannio].[Goal] AS g
        JOIN [thannio].[Team] AS t ON g.team_api_id = t.team_api_id
        WHERE elapsed <= ?
        GROUP BY team_long_name
        ORDER BY early_goals DESC;
        """;

        String header = String.format(
                "%-35s %s",
                "Team Long Name",
                "Goals before " + minute + "th minute mark"
        );

        String separator = "-".repeat(65);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, limit);
            stmt.setInt(2, minute);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("team_long_name");
                    int goals = rs.getInt("early_goals");

                    rows.add(String.format(
                            "%-35s %d",
                            name, goals
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 4
    public void undisciplinedPlayers(int limit, Scanner scanner) {
        String query = """
                WITH CardTotals AS (
                    SELECT p.player_api_id,
                           p.player_name,
                           COUNT(*) AS total_cards
                    FROM [thannio].[Card] AS c
                    JOIN [thannio].[Team] AS t ON c.team_api_id = t.team_api_id
                    JOIN [thannio].[Player] AS p ON c.player_api_id = p.player_api_id
                    GROUP BY p.player_api_id, p.player_name
                ),
                DistinctTeams AS (
                    SELECT DISTINCT c.player_api_id, t.team_long_name
                    FROM [thannio].[Card] AS c
                    JOIN [thannio].[Team] AS t ON c.team_api_id = t.team_api_id
                ),
                PlayerTeams AS (
                     SELECT dt.player_api_id,
                            STUFF((
                                SELECT ', ' + dt2.team_long_name
                                FROM DistinctTeams AS dt2
                                WHERE dt2.player_api_id = dt.player_api_id
                                ORDER BY dt2.team_long_name
                                FOR XML PATH(''), TYPE
                            ).value('.', 'NVARCHAR(MAX)'), 1, 2, '') AS teams
                     FROM DistinctTeams AS dt
                     GROUP BY dt.player_api_id
                 )
                SELECT TOP (?) ct.player_name, pt.teams, ct.total_cards
                FROM CardTotals AS ct
                JOIN PlayerTeams AS pt
                    ON ct.player_api_id = pt.player_api_id
                ORDER BY ct.total_cards DESC;
                """;

        String header = String.format(
                "%-30s %-60s %-12s",
                "Player Name", "Teams", "Total Cards"
        );

        String separator = "-".repeat(104);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String player = rs.getString("player_name");
                    String teams = rs.getString("teams");
                    int cards = rs.getInt("total_cards");

                    List<String> lines = wrapTeams(teams, 60);

                    StringBuilder row = new StringBuilder();

                    row.append(String.format(
                            "%-30s %-60s %-12d",
                            player, lines.get(0), cards
                    ));

                    for (int i = 1; i < lines.size(); i++) {
                        row.append(System.lineSeparator());

                        row.append(String.format(
                                "%-30s %-60s",
                                "", lines.get(i)
                        ));
                    }

                    rows.add(row.toString());
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 5
    public void bestPerformingAge(int minPlayers, Scanner scanner) {
        String query = """
        WITH Contributions AS (
            SELECT p.player_api_id,
                   m.date AS match_date,
                   YEAR(m.date) - YEAR(p.birthday) AS age,
                   1 AS goal,
                   0 AS assist
            FROM [thannio].[Match] AS m
            JOIN [thannio].[Goal] AS g ON m.match_api_id = g.match_api_id
            JOIN [thannio].[Player] AS p ON g.scorer_id = p.player_api_id

            UNION ALL

            SELECT p.player_api_id,
                   m.date AS match_date,
                   YEAR(m.date) - YEAR(p.birthday) AS age,
                   0 AS goal,
                   1 AS assist
            FROM [thannio].[Match] AS m
            JOIN [thannio].[Goal] AS g ON m.match_api_id = g.match_api_id
            JOIN [thannio].[Player] AS p ON g.assist_id = p.player_api_id
        ),
        PlayerTotals AS (
            SELECT player_api_id, age,
                   SUM(goal) AS goals,
                   SUM(assist) AS assists
            FROM Contributions
            GROUP BY player_api_id, age
        )
        SELECT age,
               SUM(goals) AS total_goals,
               SUM(assists) AS total_assists,
               SUM(goals + assists) AS total_contributions,
               COUNT(*) AS total_players,
               ROUND(AVG(CAST(goals + assists AS DECIMAL(10,2))), 2)
                   AS avg_contributions
        FROM PlayerTotals
        GROUP BY age
        HAVING COUNT(*) >= ?
        ORDER BY avg_contributions DESC;
        """;

        String header = String.format(
                "%-8s %-15s %-15s %-18s %-15s %s",
                "Age", "Total Goals", "Total Assists",
                "Contributions", "Total Players", "Average"
        );

        String separator = "-".repeat(90);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, minPlayers);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Integer age = rs.getObject("age", Integer.class);
                    int total_goals = rs.getInt("total_goals");
                    int total_assists = rs.getInt("total_assists");
                    int total_contributions = rs.getInt("total_contributions");
                    int total_players = rs.getInt("total_players");
                    double avg_contributions = rs.getDouble("avg_contributions");

                    rows.add(String.format(
                            "%-8s %-15d %-15d %-18d %-15d %.2f",
                            age == null ? "N/A" : age,
                            total_goals,
                            total_assists,
                            total_contributions,
                            total_players,
                            avg_contributions
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 6
    public void speedGoals(Scanner scanner) {
        String query = """
        WITH PlayerSpeed AS (
            SELECT player_api_id,
                   ROUND(AVG(CAST(sprint_speed AS DECIMAL(10,2))), 2)
                       AS avg_speed
            FROM [thannio].[Player_Attributes]
            WHERE sprint_speed IS NOT NULL
            GROUP BY player_api_id
        ),
        PlayerGoals AS (
            SELECT scorer_id AS player_api_id,
                   COUNT(*) AS total_goals
            FROM [thannio].[Goal]
            WHERE goal_type != 'own goal'
            GROUP BY scorer_id
        ),
        SpeedCategories AS (
            SELECT p.player_api_id,
                CASE
                    WHEN ps.avg_speed >= 90 THEN '90-99'
                    WHEN ps.avg_speed >= 80 THEN '80-89'
                    WHEN ps.avg_speed >= 70 THEN '70-79'
                    WHEN ps.avg_speed >= 60 THEN '60-69'
                    WHEN ps.avg_speed >= 50 THEN '50-59'
                    ELSE 'Below 50'
                END AS speed_category,
                COALESCE(pg.total_goals, 0) AS goals
            FROM [thannio].[Player] AS p
            JOIN PlayerSpeed AS ps
                ON p.player_api_id = ps.player_api_id
            LEFT JOIN PlayerGoals AS pg
                ON p.player_api_id = pg.player_api_id
        )
        SELECT speed_category,
               COUNT(*) AS total_players,
               SUM(goals) AS total_goals,
               ROUND(AVG(CAST(goals AS DECIMAL(10,2))), 2)
                   AS avg_goals_per_player
        FROM SpeedCategories
        GROUP BY speed_category
        ORDER BY
           CASE speed_category
                WHEN '90-99' THEN 90
                WHEN '80-89' THEN 80
                WHEN '70-79' THEN 70
                WHEN '60-69' THEN 60
                WHEN '50-59' THEN 50
                WHEN 'Below 50' THEN 0
           END DESC;
        """;

        String header = String.format(
                "%-20s %-15s %-15s %s",
                "Speed Category", "Total Players",
                "Total Goals", "Avg Goals"
        );

        String separator = "-".repeat(65);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String speed_category = rs.getString("speed_category");
                int total_players = rs.getInt("total_players");
                int total_goals = rs.getInt("total_goals");
                double avg_goals_per_player = rs.getDouble("avg_goals_per_player");

                rows.add(String.format(
                        "%-20s %-15d %-15d %.2f",
                        speed_category,
                        total_players,
                        total_goals,
                        avg_goals_per_player
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }
        Paginator.display(header, separator, rows, scanner);
    }

    // Query 7
    public void chanceCreation(Scanner scanner) {
        String query = """
        WITH Ratings AS (
            SELECT team_api_id,
                   AVG(CAST(chanceCreationPassing AS DECIMAL(10,2)))
                       AS avg_passing,
                   AVG(CAST(chanceCreationCrossing AS DECIMAL(10,2)))
                       AS avg_crossing,
                   AVG(CAST(chanceCreationShooting AS DECIMAL(10,2)))
                       AS avg_shooting
            FROM [thannio].[Team_Attributes]
            GROUP BY team_api_id
        ),
        Team_Goals AS (
            SELECT home_team_api_id AS team_api_id,
                   home_team_goal AS goals
            FROM [thannio].[Match]

            UNION ALL

            SELECT away_team_api_id AS team_api_id,
                   away_team_goal AS goals
            FROM [thannio].[Match]
        ),
        Scoring AS (
            SELECT team_api_id,
                   AVG(CAST(goals AS DECIMAL(10,2)))
                       AS avg_goals_per_match
            FROM Team_Goals
            GROUP BY team_api_id
        )
        SELECT t.team_long_name,
               r.avg_passing,
               r.avg_crossing,
               r.avg_shooting,
               s.avg_goals_per_match
        FROM [thannio].[Team] AS t
        JOIN Ratings AS r ON t.team_api_id = r.team_api_id
        JOIN Scoring AS s ON t.team_api_id = s.team_api_id
        ORDER BY s.avg_goals_per_match DESC;
        """;

        String header = String.format(
                "%-35s %-15s %-15s %-15s %s",
                "Team Name",
                "Avg Passing",
                "Avg Crossing",
                "Avg Shooting",
                "Avg Goals Per Match"
        );

        String separator = "-".repeat(100);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String teamName = rs.getString("team_long_name");

                Double avg_passing = rs.getObject("avg_passing", Double.class);
                Double avg_crossing = rs.getObject("avg_crossing", Double.class);
                Double avg_shooting = rs.getObject("avg_shooting", Double.class);
                Double avg_goals_per_match = rs.getObject("avg_goals_per_match", Double.class);

                rows.add(String.format(
                        "%-35s %-15s %-15s %-15s %s",
                        teamName,
                        formatDecimal(avg_passing),
                        formatDecimal(avg_crossing),
                        formatDecimal(avg_shooting),
                        formatDecimal(avg_goals_per_match)
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 8
    public void shotsPerGoal(int minShots, int limit, Scanner scanner) {
        String query = """
        WITH Overall_Shots_Taken AS (
            SELECT p.player_api_id,
                   p.player_name,
                   COUNT(*) AS shots_taken
            FROM [thannio].[Player] AS p
            JOIN (
                SELECT player_api_id AS pid
                FROM [thannio].[Shot]

                UNION ALL

                SELECT scorer_id AS pid
                FROM [thannio].[Goal]
                WHERE (goal_type IS NULL
                       OR goal_type != 'own goal')
                AND match_api_id IN (
                    SELECT match_api_id FROM [thannio].[Shot]
                )
            ) AS a ON a.pid = p.player_api_id
            GROUP BY p.player_api_id, p.player_name
        ),
        Goal_Scored AS (
            SELECT p.player_api_id,
                   p.player_name,
                   COUNT(g.goal_id) AS goals
            FROM [thannio].[Player] AS p
            JOIN [thannio].[Goal] AS g
                ON p.player_api_id = g.scorer_id
            WHERE (g.goal_type IS NULL
                   OR g.goal_type != 'own goal')
            AND g.match_api_id IN (
                SELECT match_api_id FROM [thannio].[Shot]
            )
            GROUP BY p.player_api_id, p.player_name
        )
        SELECT TOP (?) ovs.player_api_id,
               ovs.player_name,
               ovs.shots_taken,
               gs.goals,
               ROUND(((ovs.shots_taken * 1.0) /
                   gs.goals), 2) AS ratio
        FROM Overall_Shots_Taken AS ovs
        JOIN Goal_Scored AS gs
            ON ovs.player_api_id = gs.player_api_id
        WHERE ovs.shots_taken >= ?
        ORDER BY ratio ASC;
        """;

        String header = String.format(
                "%-12s %-35s %-15s %-10s %s",
                "Player ID", "Player Name", "Shots Taken",
                "Goals", "Shots Per Goal"
        );

        String separator = "-".repeat(90);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, minShots);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    int player_api_id = rs.getInt("player_api_id");
                    String player_name = rs.getString("player_name");
                    int shots_taken = rs.getInt("shots_taken");
                    int goals = rs.getInt("goals");
                    double shots_per_goal = rs.getDouble("ratio");

                    rows.add(String.format(
                            "%-12d %-35s %-15d %-10d %.2f",
                            player_api_id,
                            player_name,
                            shots_taken,
                            goals,
                            shots_per_goal
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 9
    public void bookmakerAccuracy(Scanner scanner) {
        String query = """
    WITH Match_Odds_Pred AS (
        SELECT match_api_id, bookmaker_id,
               CASE
                   WHEN home_odds <= draw_odds
                        AND home_odds <= away_odds
                       THEN 'home'
                   WHEN draw_odds <= home_odds
                        AND draw_odds <= away_odds
                       THEN 'draw'
                   ELSE 'away'
               END AS bet_pred
        FROM [thannio].[Match_Odds]
        WHERE home_odds IS NOT NULL
          AND draw_odds IS NOT NULL
          AND away_odds IS NOT NULL
    ),
    Match_Result AS (
        SELECT match_api_id,
               CASE
                   WHEN home_team_goal IS NULL
                        OR away_team_goal IS NULL
                       THEN NULL
                   WHEN home_team_goal > away_team_goal
                       THEN 'home'
                   WHEN home_team_goal = away_team_goal
                       THEN 'draw'
                   ELSE 'away'
               END AS result
        FROM [thannio].[Match]
    )
    SELECT COUNT(*) AS total_predictions,
           SUM(CASE
               WHEN o.bet_pred = m.result THEN 1
               ELSE 0
           END) AS correct_predictions,
           ROUND(100.0 * SUM(CASE
               WHEN o.bet_pred = m.result THEN 1
               ELSE 0
           END) / NULLIF(COUNT(*), 0), 2)
               AS overall_accuracy_pct
    FROM Match_Result AS m
    JOIN Match_Odds_Pred AS o
        ON m.match_api_id = o.match_api_id
    WHERE o.bet_pred IS NOT NULL
      AND m.result IS NOT NULL;
    """;

        String header = String.format(
                "%-20s %-22s %s",
                "Total Predictions",
                "Correct Predictions",
                "Accuracy (%)"
        );

        String separator = "-".repeat(60);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                int totalPredictions = rs.getInt("total_predictions");
                int correctPredictions = rs.getInt("correct_predictions");
                double accuracy = rs.getDouble("overall_accuracy_pct");

                if (totalPredictions == 0) {

                    rows.add(String.format(
                            "%-20d %-22d %s",
                            totalPredictions,
                            correctPredictions,
                            "N/A"
                    ));

                } else {

                    rows.add(String.format(
                            "%-20d %-22d %.2f",
                            totalPredictions,
                            correctPredictions,
                            accuracy
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Query 10
    public void bookmakerLeagueAccuracy(Scanner scanner) {
        String query = """
    WITH Match_Odds_Pred AS (
        SELECT match_api_id, bookmaker_id,
               CASE
                   WHEN home_odds <= draw_odds
                        AND home_odds <= away_odds
                       THEN 'home'
                   WHEN draw_odds <= home_odds
                        AND draw_odds <= away_odds
                       THEN 'draw'
                   ELSE 'away'
               END AS bet_pred
        FROM [thannio].[Match_Odds]
        WHERE home_odds IS NOT NULL
          AND draw_odds IS NOT NULL
          AND away_odds IS NOT NULL
    ),
    Match_Result AS (
        SELECT match_api_id, league_id,
               CASE
                   WHEN home_team_goal IS NULL
                        OR away_team_goal IS NULL
                       THEN NULL
                   WHEN home_team_goal > away_team_goal
                       THEN 'home'
                   WHEN home_team_goal = away_team_goal
                       THEN 'draw'
                   ELSE 'away'
               END AS result
        FROM [thannio].[Match]
    )
    SELECT l.name AS league_name,
           COUNT(*) AS total_predictions,
           SUM(CASE
               WHEN o.bet_pred = m.result THEN 1
               ELSE 0
           END) AS correct_predictions,
           ROUND(100.0 * SUM(CASE
               WHEN o.bet_pred = m.result THEN 1
               ELSE 0
           END) / NULLIF(COUNT(*), 0), 2)
               AS accuracy_pct
    FROM Match_Result AS m
    JOIN Match_Odds_Pred AS o
        ON m.match_api_id = o.match_api_id
    JOIN [thannio].[League] AS l
        ON m.league_id = l.league_id
    WHERE o.bet_pred IS NOT NULL
      AND m.result IS NOT NULL
    GROUP BY l.name
    ORDER BY accuracy_pct DESC;
    """;

        String header = String.format(
                "%-35s %-20s %-22s %s",
                "League Name",
                "Total Predictions",
                "Correct Predictions",
                "Accuracy (%)"
        );

        String separator = "-".repeat(95);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                String leagueName = rs.getString("league_name");
                int totalPredictions = rs.getInt("total_predictions");
                int correctPredictions = rs.getInt("correct_predictions");
                double accuracy = rs.getDouble("accuracy_pct");

                rows.add(String.format(
                        "%-35s %-20d %-22d %.2f",
                        leagueName,
                        totalPredictions,
                        correctPredictions,
                        accuracy
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    private String formatDecimal(Double value) {
        return value == null ? "N/A" : String.format("%.2f", value);
    }

    private List<String> wrapTeams(String teams, int width) {

        List<String> lines = new ArrayList<>();

        if (teams == null || teams.isBlank()) {
            lines.add("N/A");
            return lines;
        }

        StringBuilder line = new StringBuilder();

        for (String team : teams.split(", ")) {

            if (line.length() == 0) {
                line.append(team);

            } else if (line.length() + team.length() + 2 <= width) {
                line.append(", ").append(team);

            } else {
                lines.add(line.toString());
                line = new StringBuilder(team);
            }
        }

        if (line.length() > 0) {
            lines.add(line.toString());
        }

        return lines;
    }

    private void importTable(Connection source, String table) throws SQLException {
        String selectSQL = "SELECT * FROM [" + table + "]";
        try (Statement selectStmt = source.createStatement();

             ResultSet rs = selectStmt.executeQuery(selectSQL)) {
            ResultSetMetaData metadata = rs.getMetaData();
            int columnCount = metadata.getColumnCount();
            StringBuilder columns = new StringBuilder();
            StringBuilder placeholders = new StringBuilder();
            for (int i = 1; i <= columnCount; i++) {
                if (i > 1) {
                    columns.append(", ");
                    placeholders.append(", ");
                }
                columns.append("[").append(metadata.getColumnName(i)).append("]");
                placeholders.append("?");
            }

            String insertSQL = "INSERT INTO [thannio].[" + table
                    + "] (" + columns + ") VALUES ("
                    + placeholders + ")";
            try (PreparedStatement insertStmt =
                         connection.prepareStatement(insertSQL)) {

                int count = 0;
                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        Object value = rs.getObject(i);
                        String column = metadata.getColumnName(i);
                        if (value != null &&
                                column.equalsIgnoreCase("birthday")) {
                            value = java.sql.Date.valueOf(
                                    value.toString().substring(0, 10));
                        } else if (value != null &&
                                column.equalsIgnoreCase("date")) {
                            value = java.sql.Timestamp.valueOf(
                                    value.toString());
                        } else if (value != null &&
                                (column.equalsIgnoreCase("assist_id")
                                        || column.equalsIgnoreCase("elapsed_plus"))) {
                            value = Integer.parseInt(
                                    value.toString().trim());
                        }
                        insertStmt.setObject(i, value);
                    }

                    insertStmt.addBatch();
                    count++;

                    if (count % 1000 == 0) {
                        insertStmt.executeBatch();
                        insertStmt.clearBatch();
                    }
                }

                insertStmt.executeBatch();
                System.out.println(table + ": " + count + " records inserted.");
            }
        }
    }

    // List all available database tables
    public void listTables(Scanner scanner) {

        String query = """
        SELECT TABLE_SCHEMA, TABLE_NAME
        FROM INFORMATION_SCHEMA.TABLES
        WHERE TABLE_TYPE = 'BASE TABLE'
        ORDER BY TABLE_SCHEMA, TABLE_NAME;
        """;

        String header = String.format(
                "%-20s %-35s",
                "Schema", "Table Name"
        );

        String separator = "-".repeat(55);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                rows.add(String.format(
                        "%-20s %-35s",
                        rs.getString("TABLE_SCHEMA"),
                        rs.getString("TABLE_NAME")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        if (rows.isEmpty()) {
            System.out.println("No accessible user tables found.");
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Display the structure of a table
    public void describeTable(String tableName, Scanner scanner) {

        String query = """
        SELECT TABLE_SCHEMA,
               COLUMN_NAME,
               DATA_TYPE,
               CHARACTER_MAXIMUM_LENGTH,
               IS_NULLABLE
        FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_NAME = ?
        ORDER BY TABLE_SCHEMA, ORDINAL_POSITION;
        """;

        String header = String.format(
                "%-15s %-30s %-20s %-12s %s",
                "Schema", "Column Name", "Data Type",
                "Length", "Nullable"
        );

        String separator = "-".repeat(95);

        List<String> rows = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, tableName);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    String schema = rs.getString("TABLE_SCHEMA");
                    String column = rs.getString("COLUMN_NAME");
                    String type = rs.getString("DATA_TYPE");
                    String length = rs.getString("CHARACTER_MAXIMUM_LENGTH");
                    String nullable = rs.getString("IS_NULLABLE");

                    rows.add(String.format(
                            "%-15s %-30s %-20s %-12s %s",
                            schema,
                            column,
                            type,
                            length == null ? "N/A" : length,
                            nullable
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
            return;
        }

        if (rows.isEmpty()) {
            System.out.println("Table not found or inaccessible.");
            return;
        }

        Paginator.display(header, separator, rows, scanner);
    }

    // Delete all database records
    public void clearDatabase() {
        try {
            connection.setAutoCommit(false);
            try (Statement stmt = connection.createStatement()) {
                System.out.println("Clearing database records...");
                for (int i = tables.length - 1; i >= 0; i--) {
                    String table = tables[i];
                    String sql = "DELETE FROM [thannio].[" + table + "]";
                    int deleted = stmt.executeUpdate(sql);
                    System.out.println(table + ": "
                            + deleted + " records deleted.");
                }

                connection.commit();
                System.out.println("Database cleared successfully.");
            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Clear failed. Changes rolled back.");
                e.printStackTrace(System.out);
            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
    }

    // Repopulate the database
    public void populateDatabase() {
        if (!Files.isRegularFile(Path.of("validation.db"))) {
            System.out.println("Local database file not found.");
            return;
        }
        try (Connection source = DriverManager.getConnection(
                "jdbc:sqlite:validation.db")) {
            connection.setAutoCommit(false);
            try {

                // Prevent accidental duplicate imports.
                for (String table : tables) {
                    String query = "SELECT TOP (1) 1 FROM "
                            + "[thannio].[" + table + "]";
                    try (Statement stmt = connection.createStatement();
                         ResultSet rs = stmt.executeQuery(query)) {
                        if (rs.next()) {
                            throw new SQLException(
                                    table + " is not empty.");
                        }
                    }
                }

                System.out.println("Importing football data...");
                for (String table : tables) {
                    importTable(source, table);
                }

                connection.commit();
                System.out.println(
                        "Database populated successfully!");
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                System.out.println(
                        "Population failed. Changes rolled back.");
                e.printStackTrace(System.out);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
    }

    public void verifyRecordCounts() {

        if (!Files.isRegularFile(Path.of("validation.db"))) {
            System.out.println("Local database file not found.");
            return;
        }

        try (Connection source = DriverManager.getConnection(
                "jdbc:sqlite:validation.db");
             Statement sqliteStmt = source.createStatement();
             Statement serverStmt = connection.createStatement()) {

            boolean allMatch = true;

            System.out.printf("%-25s %12s %12s %10s%n",
                    "Table", "SQLite", "SQL Server", "Status");

            System.out.println("-".repeat(62));

            for (String table : tables) {

                long sqliteCount;
                long serverCount;

                try (ResultSet rs = sqliteStmt.executeQuery(
                        "SELECT COUNT(*) FROM [" + table + "]")) {

                    rs.next();
                    sqliteCount = rs.getLong(1);
                }

                try (ResultSet rs = serverStmt.executeQuery(
                        "SELECT COUNT(*) FROM [thannio].[" + table + "]")) {

                    rs.next();
                    serverCount = rs.getLong(1);
                }

                boolean matches = sqliteCount == serverCount;

                if (!matches) {
                    allMatch = false;
                }

                System.out.printf("%-25s %12d %12d %10s%n",
                        table, sqliteCount, serverCount,
                        matches ? "MATCH" : "MISMATCH");
            }

            System.out.println("-".repeat(62));

            if (allMatch) {
                System.out.println("All table record counts match.");
            } else {
                System.out.println("Record count discrepancies detected.");
            }

        } catch (SQLException e) {
            e.printStackTrace(System.out);
        }
    }
}