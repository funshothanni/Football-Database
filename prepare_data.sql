BEGIN TRANSACTION;

-- Remove duplicate team attribute records.
DELETE FROM Team_Attributes
WHERE rowid NOT IN (
    SELECT MIN(rowid)
    FROM Team_Attributes
    GROUP BY team_api_id, date
);

-- Normalize player birthdays.
UPDATE Player
SET birthday = SUBSTR(birthday, 1, 10) || ' 00:00:00'
WHERE SUBSTR(birthday, 12) = '0:00';

-- Normalize match dates.
UPDATE Match
SET date = SUBSTR(date, 1, 10) || ' 00:00:00'
WHERE SUBSTR(date, 12) = '0:00';

-- Normalize player attribute dates.
UPDATE Player_Attributes
SET date = SUBSTR(date, 1, 10) || ' 00:00:00'
WHERE SUBSTR(date, 12) = '0:00';

-- Normalize team attribute dates.
UPDATE Team_Attributes
SET date = SUBSTR(date, 1, 10) || ' 00:00:00'
WHERE SUBSTR(date, 12) = '0:00';

COMMIT;