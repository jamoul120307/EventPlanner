# EventPlanner - Assignment 2, Part D, Group 7

A Java Swing prototype with an OCSF server and a MySQL database. It lists six suppliers, lets the user select a supplier and edit contact details, sends the update to the server, and displays the updated list.

## Running the application

1. Open this folder in File Explorer and double-click `Start EventPlanner.cmd`.
2. Click **Sign in** to connect to the server. The default address is `127.0.0.1`, port `5555`.
3. Select a supplier, edit the contact name, phone, email or address, and click **save contact details**.
4. Click **Refresh** to reload the supplier list from the server.
5. Close the client and run `Stop EventPlanner.cmd` when finished.

Supplier data is fictional and remains saved between runs. Selecting another supplier or refreshing replaces the form contents, so save changes first. The Sign in button opens the server connection; the prototype has no account authentication.

## Requirements

JDK 17 or later. Maven is required to build the application if `target/EventPlanner.jar` is missing. The scripts also detect the JDK bundled with IntelliJ under the local Programs folder. On the first run, the official MySQL distribution is downloaded if it is not already in `tools`. The first build needs internet access to download Maven dependencies.

The local database uses port `3307`. Its files are in `.runtime/mysql-data`. Connection settings are generated in `config/database.properties` with random local passwords. Passwords and database files are excluded from Git by `.gitignore`.

## Source code

Open `pom.xml` in IntelliJ as a Maven project. The main Java source root has only three packages:

```text
src/main/java/
  client/
  server/
  ocsf/
```

- `client`: `ClientMain`, `EventPlannerClient`, `BaseView`, `SupplierView`, and the shared `Supplier`, `ContactUpdate`, `Request` and `Response` data classes.
- `server`: `ServerMain`, `EventPlannerServer`, `SupplierController`, `SupplierDAO` and `Database`.
- `ocsf`: the supplied `AbstractClient`, `AbstractServer` and `ConnectionToClient` framework classes.

The shared message classes live in `client` and are imported by the server. `ClientMain` starts the GUI; `ServerMain` starts the OCSF server. The GUI sends supplier requests through OCSF, and the server accesses MySQL using `SupplierDAO`. `database/schema.sql` creates the table and six sample records. The framework's original author and license notices are retained as line comments.

## Building and testing

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\test.ps1
```

To include the GUI test:

```powershell
mvn test -Deventplanner.integration=true -Deventplanner.gui=true
```

Integration tests use real MySQL, check saving and reading after a server restart, and restore the supplier's contact details afterward. Run them against the demonstration database only.

## Using an existing MySQL server

Run `database/schema.sql`, create a user with `SELECT, UPDATE` permissions on `eventplanner.suppliers`, and copy `config/database.properties.example` to `config/database.properties` with your connection settings. Then run `scripts/start-server.ps1` and `scripts/start-client.ps1` separately instead of the demo script.

Only Part D is implemented. Search, registration, bookings, payments and other EventPlanner use cases are outside this prototype. It is intended for a local demonstration.
