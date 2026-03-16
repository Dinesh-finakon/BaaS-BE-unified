# BaaS Unified Backend

## Overview

Unified backend consolidating **BaaS-Audit** and **BaaS-Superwise** into a single modular codebase. This project eliminates code duplication between the two legacy applications by extracting shared components into common modules while preserving module-specific functionality in dedicated sub-modules.

## Architecture

Maven multi-module project with the following structure:

- **common-core** -- Shared entities, DTOs, DAOs, repositories, utilities, constants
- **shared-security** -- JWT authentication, Spring Security configuration, RBAC
- **shared-config** -- DataSource, JPA, Email, Async, and OpenAPI configuration
- **audit-module** -- Audit-specific controllers, services, DAOs, entities
- **superwise-module** -- Superwise-specific controllers, services, DAOs, entities
- **application** -- Main Spring Boot application, shared controllers, profile-based module activation

```
baas-unified-backend/
|-- pom.xml                  (parent POM)
|-- common-core/             (shared entities, DTOs, DAOs, repos, utils)
|-- shared-security/         (JWT, Spring Security, RBAC)
|-- shared-config/           (DataSource, JPA, Email, Async, OpenAPI)
|-- audit-module/            (audit controllers, services, DAOs, entities)
|-- superwise-module/        (superwise controllers, services, DAOs, entities)
|-- application/             (Spring Boot main app, shared controllers, profiles)
```

## Technology Stack

| Technology      | Previous (Audit / Superwise) | Current (Unified)           |
|-----------------|------------------------------|-----------------------------|
| Java            | 17                           | 25                          |
| Spring Boot     | 2.4.4 / 2.7.18              | 3.4.4                       |
| Hibernate       | 5.3.x                       | 6.x (via Spring Boot)       |
| MySQL           | 8.0                          | 8.4                         |
| Spring Security | 5.x                          | 6.x                         |
| JWT (JJWT)      | 0.11.x                       | 0.12.x                      |
| API Docs        | SpringFox Swagger 2          | SpringDoc OpenAPI            |
| Jakarta EE      | javax.*                      | jakarta.*                    |

## Prerequisites

- Java 25 (JDK)
- Maven 3.9+
- MySQL 8.4

## Building

```bash
mvn clean install
```

To skip tests during build:

```bash
mvn clean install -DskipTests
```

## Running

### Both modules (default)

```bash
java -jar application/target/baas-application-1.0.0-SNAPSHOT.jar
```

### Audit mode only

```bash
java -jar application/target/baas-application-1.0.0-SNAPSHOT.jar --spring.profiles.active=audit
```

Or set the environment variable:

```bash
export APP_MODE=audit
java -jar application/target/baas-application-1.0.0-SNAPSHOT.jar
```

### Superwise mode only

```bash
java -jar application/target/baas-application-1.0.0-SNAPSHOT.jar --spring.profiles.active=superwise
```

Or set the environment variable:

```bash
export APP_MODE=superwise
java -jar application/target/baas-application-1.0.0-SNAPSHOT.jar
```

## Configuration

All configuration is externalized via environment variables or `application.yml` profiles.

### Key Environment Variables

| Variable       | Description                              | Default     |
|----------------|------------------------------------------|-------------|
| DB_URL         | JDBC database URL                        | --          |
| DB_USERNAME    | Database username                        | --          |
| DB_PASSWORD    | Database password                        | --          |
| SERVER_PORT    | Server port                              | 8080        |
| APP_MODE       | Application mode: audit, superwise, both | both        |
| SECURITY_MODE  | Security mode: jwt or permit-all         | jwt         |
| RBAC_ENABLED   | Enable role-based access control         | false       |
| EMAIL_HOST     | SMTP host                                | --          |
| EMAIL_PORT     | SMTP port                                | --          |
| EMAIL_USER     | SMTP username                            | --          |
| EMAIL_PASS     | SMTP password                            | --          |

## API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8080/v3/api-docs

## Running Tests

```bash
mvn test
```

To run tests for a specific module:

```bash
mvn test -pl common-core
mvn test -pl audit-module
mvn test -pl superwise-module
```

## Module Details

### common-core

Contains all shared code between audit and superwise modules:

- **Entities**: User, MaintEntity, MaintLegalEntity, and 170+ shared entity models
- **DTOs**: ServiceStatus, LoginRequest, DataTableResponse, and 50+ shared DTOs
- **DAOs**: Dao interface and AbstractDao base class providing CRUD operations
- **Repositories**: UserRepository, UserSessionRepository, MaintLegalEntityRepository
- **Constants**: BankAuditConstant, Constants
- **Utilities**: BankAuditUtil, FileValidationUtil, DateUtil
- **Exceptions**: CustomException, GlobalExceptionHandler
- **Security Utilities**: SHA256PasswordEncoder

### shared-security

Handles authentication and authorization:

- **JWT**: JwtTokenUtil for token generation/validation, JwtTokenFilter for request filtering
- **Spring Security**: SecurityConfig with SecurityFilterChain bean, CorsConfig
- **RBAC**: Role-based access control when RBAC_ENABLED=true

### shared-config

Centralized configuration beans:

- **DataSourceConfig**: Database connection pooling and configuration
- **JpaConfig**: JPA/Hibernate settings, entity manager factory
- **EmailConfig**: SMTP mail sender configuration
- **BankAuditConfig**: Application-specific configuration properties
- **OpenAPI Config**: SpringDoc/Swagger setup

### audit-module

Audit-specific business logic:

- Controllers, services, and DAOs for audit workflows
- Audit-specific entities and DTOs
- Activated when `APP_MODE=audit` or `APP_MODE=both`

### superwise-module

Superwise-specific business logic:

- Controllers, services, and DAOs for superwise workflows
- Superwise-specific entities and DTOs
- Activated when `APP_MODE=superwise` or `APP_MODE=both`

### application

The deployable Spring Boot application:

- Main class with `@SpringBootApplication`
- Shared controllers used by both modules
- Profile-based module activation via `AppModeConfig`
- Application property files for each profile
