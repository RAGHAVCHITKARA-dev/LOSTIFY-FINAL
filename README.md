# LOSTIFY V2 — Campus Lost & Found

Terminal Java 21 application extending the supplied Phase 1 source. Exactly 30 application `.java` files in `src/lostify`, plus one standalone test. Existing Git branches are not modified by this ZIP.

## Windows setup

1. Install MySQL Server and start its service. Run `setup.sql` in MySQL Workbench (or the MySQL CLI). This creates the `lostify` database; Java creates its tables on startup. Use an account with access to this database. Do not commit database credentials.
2. Download MySQL Connector/J from https://dev.mysql.com/downloads/connector/j/ (platform-independent ZIP). Extract the `mysql-connector-j-*.jar` into `lib/`. Alternatively, with Maven installed, run `mvn dependency:copy-dependencies -DoutputDirectory=lib`.
3. Open this folder in VS Code. In PowerShell run:

```powershell
$env:LOSTIFY_DB_USER = 'root'
$env:LOSTIFY_DB_PASSWORD = Read-Host 'MySQL password'
javac -d out (Get-ChildItem src/lostify/*.java).FullName
java -cp 'out;lib/*' lostify.Main --create-admin
java -cp 'out;lib/*' lostify.Main
```

Create an admin only once, as the trusted local operator. Student registration in the app cannot select admin. Use an 8+ character password. If MySQL is on another port, set `$env:LOSTIFY_DB_URL = 'jdbc:mysql://localhost:3307/lostify'`. Environment variables last for the terminal session. `run.ps1` is an optional equivalent launcher. The JDBC driver and MySQL server are not bundled. Do not use a privileged database account for an actual campus deployment.

## Demonstration

Register two student accounts. Log in as the first and report a lost black wallet. Logout and log in as the second; report a found black wallet with matching details. Return to the first account and select Find matches (option 5). A worker thread executes the existing scoring algorithm, and the result is saved. Copy the found ID and submit a claim with private proof. Log in as admin, inspect pending claims, verify proof and physical handover, then approve. The found item becomes RETURNED and competing pending claims are rejected. Mark the corresponding lost report returned separately after owner confirmation. Open analytics and export CSV. Restart to check persistence. IDs are UUID-based to avoid collisions after restart.

## Architecture / rubric

Main -> AuthService -> UserDAO -> JDBC; student MainMenu / AdminMenu -> ItemDAO, ClaimDAO, MatchDAO -> MySQL. ItemManager holds ArrayList of reports for search/filter; MatchingService and SimilarityCalculator calculate potential pairs; MatchHistoryManager uses HashSet to avoid duplicate pairs; AnalyticsService uses HashMap, lambdas and streams. ItemReport is abstract, LostItem and FoundItem extend it. ClaimDAO uses transactions and row locking to avoid double approvals. MatchingTask implements Runnable; main menu starts and joins the worker for predictable terminal output (not asynchronous notifications). ReportExporter writes CSV using try-with-resources. FileManager remains the legacy Phase 1 import/export utility, tested separately; old text data is not automatically migrated. PasswordUtil uses salted PBKDF2. InputValidator validates dates; custom ItemNotFoundException handles missing reports. JDBC uses prepared statements and try-with-resources.

## Tests

```powershell
javac -d out (Get-ChildItem src/lostify/*.java).FullName tests/lostify/SmokeTest.java
java -ea -cp out lostify.SmokeTest
```

Standalone assertions avoid another dependency. Verified on Java 21: compile, search, scoring, duplicate detection, exclusion of returned items, invalid dates, password hashing/verification, CSV and legacy file round trip. Startup without a JDBC driver produces an error message. Live MySQL integration has NOT been executed in the build environment; run these manual tests locally and record actual outcomes:

| Scenario | Expected |
|---|---|
| Duplicate registration / incorrect password | Error, menu remains active |
| Invalid menu choice or date | Error, retry possible |
| Student login | No admin menu |
| Matching same pair twice | One history entry |
| Claim missing, lost, own or returned item | Rejected |
| Duplicate claim | Rejected |
| Admin approval after handover | Claim approved, competing claims rejected, found item returned |
| Restart | Reports, users, claims and history retained |
| Export CSV | reports.csv created |
| Wrong DB password / missing driver | Clear startup error |

## Scope / limitations

Local trusted terminal app, no GUI, email, cloud or AI. Matching is heuristic, not ownership proof; worker is joined to keep the CLI simple. Public descriptions should not include sensitive identifiers. Admin confirms actual handover; no automatic lost-report closure because a match is not proof. Old Phase 1 files are not migrated automatically. A rejected claim cannot be resubmitted by the same student for that item. MySQL server, driver and live database tests are required before claiming full rubric completion.

## Git workflow

Copy source and support files into your existing clone (do not replace `.git`). Review changes with `git status` and `git diff`. Each teammate should review, implement/test their assigned work and commit actual contributions on their own existing branch; integrate once reviewed. Do not fabricate commit history. Keep screenshots of actual test runs and explain the modules in the viva.
