<p align="center">
    <img alt="" src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Angular-DD0031?style=for-the-badge&logo=angular&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white">
    <img alt="" src="https://img.shields.io/badge/Keycloak-00b8e3?style=for-the-badge&logo=keycloak&logoColor=4D4D4D">
    <img alt="" src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white">
</p>

# FastProd

## Project Assumptions

Production management application.

## Link: <https://fastprod.vertyll.dev>

## Technology Stack

### Back-end

- Spring Boot.
- Java.
- Gradle Kotlin DSL.
- JDBC.
- JPA.
- Hibernate.
- PostgreSQL.
- Redis.
- JUnit.
- Mockito.
- Lombok.
- Spring Security.
- Spring Data.
- Spring Web.
- Spring Session (Redis).
- Keycloak.
- Flyway.
- OpenAPI (Swagger).

### Front-end

- Angular.
- TypeScript.
- Vertyll UI, a component library.
- Vitest.
- nginx.

### Authentication

- **Identity provider**: Keycloak (realm `fastprod`); the application never sees a password.
- **Pattern**: BFF with Spring Security's OAuth2 client; the browser holds only a session cookie.
- **Session store**: Redis (Spring Session).
- **JWT**: verified on every request, and its roles decide what the request may do.
- **Accounts**: mirrored into PostgreSQL; employees are created by an admin through Keycloak.
- **Details**: [Authentication](docs/authentication.md).

### Core back-end

- Gradle multi-module build system.
- The application has an exception handling mechanism.
- The application has a logging mechanism.
- The application has separate environments for local and prod.
- The application has a dedicated configuration file.
- The application has RBAC (Role Based Access Control).
- The application has an audit mechanism (who and when modified data).
- The application has Flyway database migration mechanism.
- And many other features that can be found in the application code.

### Core front-end

- nginx serves the application and passes the API and the sign-in endpoints on to the back-end.
- Lists are searched, filtered, sorted and paged by the back-end, and the address keeps the choice.
- Light and dark, for a phone and a desktop.
- Polish and English, with texts an administrator can change.
- And many other features that can be found in the application code.

### Other

- Docker for development environment.
- PMD for static code analysis.
- Spectral for linting the OpenAPI description.
- SpotBugs for static code analysis.
- JSpecify for null-safety annotations.
- NullAway for null-safety checks.
- Error Prone for static code analysis.
- Spotless for code formatting.
- ESLint and Prettier for the front-end.

## Documentation

- [Contents](CONTENTS.md) – every document in the repository, the module it belongs to, and what it covers.
- [Glossary](GLOSSARY.md) – every term the docs use, and where it is explained.
- [Standards](STANDARDS.md) – the RFCs and specifications the code implements or depends on.

## Preview Screenshots

### Web view

<img src="screenshots/web/dashboard.png" alt="The dashboard" width="800">

<img src="screenshots/web/employees.png" alt="The list of employees" width="800">

<img src="screenshots/web/employee-form.png" alt="The form of an employee" width="800">

<img src="screenshots/web/profile.png" alt="The profile, with the security settings" width="800">

<img src="screenshots/web/translations.png" alt="The translations" width="800">

### Mobile view

| Dashboard                                                                           | Employees                                                                           | Employee form                                                                               | Profile                                                                         |
|-------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|
| <img src="screenshots/mobile/dashboard.png" alt="Dashboard on a phone" width="170"> | <img src="screenshots/mobile/employees.png" alt="Employees on a phone" width="170"> | <img src="screenshots/mobile/employee-form.png" alt="Employee form on a phone" width="170"> | <img src="screenshots/mobile/profile.png" alt="Profile on a phone" width="170"> |
