# CS 471 HW9 — Railway deployment

Student: Davis Garman

## Java application

`GET /database` inserts the current PostgreSQL timestamp and a securely generated
20-character alphanumeric string, then reads and displays all rows of
`table_timestamp_and_random_string`, newest first. The handler prints Davis
Garman's name to standard output. `GET /dbinput` displays a form; `POST /dbinput`
validates and inserts a string of up to 50 characters into the same table.
SQL parameters and HTML escaping preserve literal user input.

Build with a JDK (17 or newer):

```sh
./gradlew clean bootJar --no-daemon
```

Start with `JDBC_DATABASE_URL` set in the environment:

```sh
java -XX:MaxRAMPercentage=65 -jar build/libs/java-getting-started-gradle-1.0.0-SNAPSHOT.jar
```

The default local port is 5000; Railway supplies `PORT`. The Railway service
uses a JDBC URL referencing Postgres's private-network variables. Do not commit
database credentials. A local run against Railway requires an externally
accessible database connection; the private Railway hostname does not resolve
on a local machine.

## Python alternative

`python-version/` implements the same timestamp/random-string behavior in Python
with Flask and psycopg2, using a separate table in the same PostgreSQL database.
Set the Railway Python service root directory to `/python-version`, use its
Dockerfile, and reference `Postgres.DATABASE_URL` as `DATABASE_URL`.

```sh
cd python-version
pip install -r requirements.txt
gunicorn --bind 0.0.0.0:8000 app:app
```

Keep the deployed web services and database available until grading is complete.
