
-- ==========================================
-- FOOTBALL DATABASE
-- COMP 3380 - Group 20
-- Microsoft SQL Server
-- ==========================================

-- Bookmaker
CREATE TABLE [thannio].[Bookmaker] (
    bookmaker_id INT PRIMARY KEY,
    code NVARCHAR(20),
    name NVARCHAR(100)
);

-- League
CREATE TABLE [thannio].[League] (
    league_id INT PRIMARY KEY,
    name NVARCHAR(100)
);

-- Season
CREATE TABLE [thannio].[Season] (
    season_id INT PRIMARY KEY,
    season_name NVARCHAR(20)
);

-- Team
CREATE TABLE [thannio].[Team] (
    team_api_id INT PRIMARY KEY,
    team_long_name NVARCHAR(150),
    team_short_name NVARCHAR(20)
);

-- Player
CREATE TABLE [thannio].[Player] (
    player_api_id INT PRIMARY KEY,
    player_name NVARCHAR(150),
    birthday DATE,
    height DECIMAL(6,2),
    weight DECIMAL(6,2)
);

-- Match
CREATE TABLE [thannio].[Match] (
    league_id INT,
    season_id INT,
    stage INT,
    date DATETIME2,
    match_api_id INT PRIMARY KEY,
    home_team_api_id INT,
    away_team_api_id INT,
    home_team_goal INT,
    away_team_goal INT,

    FOREIGN KEY (league_id)
        REFERENCES [thannio].[League](league_id),

    FOREIGN KEY (season_id)
        REFERENCES [thannio].[Season](season_id),

    FOREIGN KEY (home_team_api_id)
        REFERENCES [thannio].[Team](team_api_id),

    FOREIGN KEY (away_team_api_id)
        REFERENCES [thannio].[Team](team_api_id)
);

-- Match Odds
CREATE TABLE [thannio].[Match_Odds] (
    match_api_id INT,
    bookmaker_id INT,
    home_odds DECIMAL(10,4),
    draw_odds DECIMAL(10,4),
    away_odds DECIMAL(10,4),

    PRIMARY KEY (match_api_id, bookmaker_id),

    FOREIGN KEY (match_api_id)
        REFERENCES [thannio].[Match](match_api_id),

    FOREIGN KEY (bookmaker_id)
        REFERENCES [thannio].[Bookmaker](bookmaker_id)
);

-- Player Attributes
CREATE TABLE [thannio].[Player_Attributes] (
    player_api_id INT,
    date DATETIME2,
    overall_rating INT,
    potential INT,
    preferred_foot NVARCHAR(20),
    attacking_work_rate NVARCHAR(50),
    defensive_work_rate NVARCHAR(50),
    crossing INT,
    finishing INT,
    heading_accuracy INT,
    short_passing INT,
    volleys INT,
    dribbling INT,
    curve INT,
    free_kick_accuracy INT,
    long_passing INT,
    ball_control INT,
    acceleration INT,
    sprint_speed INT,
    agility INT,
    reactions INT,
    balance INT,
    shot_power INT,
    jumping INT,
    stamina INT,
    strength INT,
    long_shots INT,
    aggression INT,
    interceptions INT,
    positioning INT,
    vision INT,
    penalties INT,
    marking INT,
    standing_tackle INT,
    sliding_tackle INT,
    gk_diving INT,
    gk_handling INT,
    gk_kicking INT,
    gk_positioning INT,
    gk_reflexes INT,

    PRIMARY KEY (player_api_id, date),

    FOREIGN KEY (player_api_id)
        REFERENCES [thannio].[Player](player_api_id)
);

-- Team Attributes
CREATE TABLE [thannio].[Team_Attributes] (
    team_api_id INT,
    date DATETIME2,
    buildUpPlaySpeed INT,
    buildUpPlayDribbling INT,
    buildUpPlayPassing INT,
    buildUpPlayPositioningClass NVARCHAR(50),
    chanceCreationPassing INT,
    chanceCreationCrossing INT,
    chanceCreationShooting INT,
    chanceCreationPositioningClass NVARCHAR(50),
    defencePressure INT,
    defenceAggression INT,
    defenceTeamWidth INT,
    defenceDefenderLineClass NVARCHAR(50),

    PRIMARY KEY (team_api_id, date),

    FOREIGN KEY (team_api_id)
        REFERENCES [thannio].[Team](team_api_id)
);

-- Goal
CREATE TABLE [thannio].[Goal] (
    goal_id INT PRIMARY KEY,
    match_api_id INT,
    team_api_id INT,
    scorer_id INT,
    assist_id INT,
    elapsed INT,
    elapsed_plus INT,
    goal_type NVARCHAR(100),
    subtype NVARCHAR(100),

    FOREIGN KEY (match_api_id)
        REFERENCES [thannio].[Match](match_api_id),

    FOREIGN KEY (team_api_id)
        REFERENCES [thannio].[Team](team_api_id),

    FOREIGN KEY (scorer_id)
        REFERENCES [thannio].[Player](player_api_id),

    FOREIGN KEY (assist_id)
        REFERENCES [thannio].[Player](player_api_id)
);

-- Card
CREATE TABLE [thannio].[Card] (
    card_id INT PRIMARY KEY,
    match_api_id INT,
    team_api_id INT,
    player_api_id INT,
    elapsed INT,
    card_type NVARCHAR(50),

    FOREIGN KEY (match_api_id)
        REFERENCES [thannio].[Match](match_api_id),

    FOREIGN KEY (team_api_id)
        REFERENCES [thannio].[Team](team_api_id),

    FOREIGN KEY (player_api_id)
        REFERENCES [thannio].[Player](player_api_id)
);

-- Shot
CREATE TABLE [thannio].[Shot] (
    shot_id INT PRIMARY KEY,
    match_api_id INT,
    team_api_id INT,
    player_api_id INT,
    elapsed INT,
    on_target NVARCHAR(20),
    subtype NVARCHAR(100),

    FOREIGN KEY (match_api_id)
        REFERENCES [thannio].[Match](match_api_id),

    FOREIGN KEY (team_api_id)
        REFERENCES [thannio].[Team](team_api_id),

    FOREIGN KEY (player_api_id)
        REFERENCES [thannio].[Player](player_api_id)
);
