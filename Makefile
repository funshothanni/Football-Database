.PHONY: build run clean prepare

build:
	mvn compile

run: build
	mvn exec:java -Dexec.mainClass=ca.umanitoba.cs.thannio.Main

clean:
	mvn clean

prepare:
	test ! -e validation.db
	sqlite3 -bail validation.db < soccer_db_comp3380.db.sql
	sqlite3 -bail validation.db < prepare_data.sql