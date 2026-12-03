# Employee Leave Management System

A Spring Boot and PostgreSQL application for employee leave management.

## Modules

- Employee Module
- Manager Module
- Admin Module

## Technology

- Java 21
- Spring Boot
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Maven

## Admin module

The admin area is available at `/admin/login`. An existing account with the
`ADMIN` role is required; the admin module does not create default credentials.
Admin users can:

- View employee, manager, leave application, and status totals.
- Add and edit employee accounts, assign managers, and safely delete employees
  only when they have no leave history or direct reports.
- Manage departments and leave types, including activation/deactivation.
- Filter and inspect leave applications without approving or rejecting them.
- Review each manager's assigned employees.

Departments use a separate `departments` table for now. `Employee.department`
remains the existing text field; selecting a department in the admin form writes
its name to that field. No existing shared entity was changed.

## Run locally

Set `DB_PASSWORD` to the password for the PostgreSQL user configured in
`src/main/resources/application.properties`, then run:

```powershell
.\mvnw.cmd spring-boot:run
```

An administrator account must already exist in the shared database, linked to
an `Employee` record and assigned `Role.ADMIN`.

For a local-only UI preview, start with the test profile and test classpath:

```powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=test" "-Dspring-boot.run.useTestClasspath=true" spring-boot:run
```

Open `http://localhost:8080/admin/login` and use `admin` / `admin123`. This
preview uses an isolated in-memory H2 database and sample data from
`src/test/resources/data.sql`; these demo credentials must never be used with
the shared PostgreSQL database.

## Tests

Tests use an isolated in-memory H2 database and do not connect to the shared
PostgreSQL database:

```powershell
.\mvnw.cmd test
```

## Existing authentication note

The existing employee module currently compares passwords as plain text despite
the `password_hash` column name. The admin module follows that existing format
for compatibility. Coordinate a password-hashing migration with the team
before using real credentials in production.
