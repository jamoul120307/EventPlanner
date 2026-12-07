# EventPlanner - Assignment 2, Part D, Group 7

Java Swing client, OCSF server and MySQL database. The prototype lists six suppliers and lets you select a supplier, edit contact details, save them through the server, and refresh the list.

## Run

1. Double-click `Start EventPlanner.cmd`.
2. Click **Sign in** to connect to `127.0.0.1`, port `5555`.
3. Select a supplier, edit the contact fields, and click **save contact details**.
4. Click **Refresh** to reload the saved data.
5. Close the client and run `Stop EventPlanner.cmd` when finished.

The Sign in button connects to the server; it does not authenticate an account. Supplier data is fictional. Save changes before selecting another supplier or refreshing.

## Build

Requires JDK 17 or later. Maven is needed if the JAR has not been built. The first build downloads its dependencies; the first launch downloads official MySQL if it is missing.

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1
```

The runnable file is `target/EventPlanner.jar`.

## Files

- `src/main/java/client`: desktop interface, OCSF client and shared message objects.
- `src/main/java/server`: OCSF server, validation and database access.
- `src/main/java/ocsf`: supplied networking framework.
- `database/schema.sql`: supplier table and six sample suppliers.
- `scripts`: the build, startup, shutdown and local database scripts used by the launchers.
- `config/database.properties`: generated local connection settings, excluded from Git.
- `.runtime`: saved database files and service logs, excluded from Git.
- `tools`: local MySQL runtime, excluded from Git.

The local MySQL port is `3307`. Keep `.runtime/mysql-data` to preserve saved supplier details. Only the supplier-contact prototype is implemented.

## External code

The OCSF 2.12 classes retain their original author and license notices. Framework reference: https://www.site.uottawa.ca/school/research/lloseng/supportMaterial/ocsf/ocsf.html

MySQL Connector/J 9.1.0 supplies the JDBC driver. The local MySQL Community Server distribution retains its original license files under `tools`.
