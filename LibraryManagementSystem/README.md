# Library Management System (Java Swing + MongoDB)

## Requirements
- JDK 17+, Maven
- MongoDB Community Server running on localhost:27017 (default)

## Quick start on this PC
Double-click `run.bat`. It starts the portable MongoDB in `%USERPROFILE%\tools` if it isn't running,
builds the jar if it's missing, and opens the app.

## Run
    mvn package
    java -jar target/library-management-system-1.0-jar-with-dependencies.jar

Or open the folder in IntelliJ / Eclipse as a Maven project and run `library.Main`.
The database `library_db` and its collections (books, members, transactions) are created automatically on first use.

To load sample data (25 books, 14 members, 27 transactions, some overdue), run:

    mongosh mongodb://localhost:27017/library_db sample-data.js

It is safe to run more than once; existing records are not changed.
