# Java Employee Management System

A Java Swing desktop application for managing employees, departments and attendance with a relational MySQL database. The project demonstrates object-oriented programming, JDBC, data access objects (DAOs), Swing forms and report generation.

## Features

- Create, search, update and delete employee records.
- Manage departments and department assignments.
- Record attendance by employee and date, including check-in/check-out times and remarks.
- Generate employee, attendance and salary reports; export records and reports in CSV or text format.

## Architecture

```mermaid
flowchart LR
    GUI[Swing GUI] --> DAO[Data access objects]
    DAO --> JDBC[JDBC / Connector/J]
    JDBC --> DB[(MySQL)]
    GUI --> Reports[CSV and text reports]
    Reports --> DAO
```

| Layer | Source package |
| --- | --- |
| Entry point | `com.employee.main` |
| Desktop interface | `com.employee.gui` |
| Models | `com.employee.model` |
| Persistence | `com.employee.database` |
| Report generation | `com.employee.filehandling` |

## Setup

Requirements: JDK 17 or later, Maven 3.9+, MySQL 8+, and a desktop display for Swing.

1. Clone the repository.

   ```bash
   git clone https://github.com/Pankaj0717/Java-Employee-Management-System.git
   cd Java-Employee-Management-System
   ```

2. In MySQL, run [database/schema.sql](database/schema.sql) as a database administrator to create the tables. For example:

   ```bash
   mysql -u root -p < database/schema.sql
   ```

   Create a local application user with SELECT, INSERT, UPDATE and DELETE privileges on `employee_db` only. Choose your own password; never commit credentials.

3. Configure environment variables before starting the application:

   | Variable | Value |
   | --- | --- |
   | EMPLOYEE_DB_URL | `jdbc:mysql://localhost:3306/employee_db` (default) |
   | EMPLOYEE_DB_USER | `employee_app` (default; change if needed) |
   | EMPLOYEE_DB_PASSWORD | Your actual local database password (required) |

   In Windows PowerShell, use `$env:EMPLOYEE_DB_PASSWORD = Read-Host -Prompt "MySQL password" -MaskInput` (PowerShell 7+). Set the URL and username using `$env:EMPLOYEE_DB_URL = "jdbc:mysql://localhost:3306/employee_db"` and `$env:EMPLOYEE_DB_USER = "employee_app"` if needed. In Bash, use `read -rsp "MySQL password: " EMPLOYEE_DB_PASSWORD; export EMPLOYEE_DB_PASSWORD; echo`.

4. Build and launch from the repo root:

   ```bash
   mvn clean compile
   mvn exec:java
   ```

   To check the database connection without opening Swing, run `mvn exec:java -Dexec.mainClass=com.employee.database.DatabaseConnection`.

   For Eclipse, import this repository as an **Existing Maven Project** instead of using machine-specific library paths.

## Try the application

Create a department first, then add an employee, mark attendance and generate a report. The database schema includes a unique constraint on employee/date so repeated attendance entries update the same record.

## Scope

This is an educational, single-user desktop application. It is not a production HR product and does not implement production access control, encrypted storage or enterprise payroll. Use synthetic local data for demonstrations.

## Technology

Java · Swing · JDBC · MySQL · Maven · DAO pattern
