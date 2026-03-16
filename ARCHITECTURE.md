# Architecture: BaaS Unified Backend

This document describes the architecture of the BaaS Unified Backend, including module dependencies, package structure, design decisions, data flow, security, and configuration management.

---

## Module Dependency Diagram

```
+-------------------------------------------------------------+
|                       application                            |
|  (Main Spring Boot app, shared controllers, profiles)        |
+-------------------------------------------------------------+
       |                    |                    |
       v                    v                    v
+--------------+   +-----------------+   +-----------------+
| audit-module |   | superwise-module|   | shared-config   |
| (audit biz   |   | (superwise biz  |   | (DataSource,    |
|  logic)      |   |  logic)         |   |  JPA, Email,    |
+--------------+   +-----------------+   |  Async, OpenAPI)|
       |                    |            +-----------------+
       v                    v                    |
+-----------------+   +-----------------+        |
| shared-security |   | shared-security |        |
| (JWT, RBAC,     |   | (JWT, RBAC,     |        |
|  Spring Sec)    |   |  Spring Sec)    |        |
+-----------------+   +-----------------+        |
       |                    |                    |
       v                    v                    v
+-------------------------------------------------------------+
|                       common-core                            |
|  (Entities, DTOs, DAOs, Repositories, Utils, Constants)      |
+-------------------------------------------------------------+
```

### Dependency Summary

| Module           | Depends On                              |
|------------------|-----------------------------------------|
| common-core      | (none -- leaf module)                    |
| shared-security  | common-core                             |
| shared-config    | common-core                             |
| audit-module     | common-core, shared-security            |
| superwise-module | common-core, shared-security            |
| application      | audit-module, superwise-module, shared-config, shared-security, common-core |

---

## Package Structure

```
baas-unified-backend/
|
|-- common-core/
|   +-- src/main/java/com/finakon/baas/
|       |-- entity/              # Shared JPA entities (170+)
|       |-- dto/                 # Shared DTOs and response wrappers
|       |-- dao/                 # Dao<T> interface, AbstractDao<T>
|       |-- repository/          # Spring Data JPA repositories
|       |-- constants/           # BankAuditConstant, Constants
|       |-- util/                # BankAuditUtil, FileValidationUtil, DateUtil
|       |-- exception/           # CustomException, GlobalExceptionHandler
|       +-- encoder/             # SHA256PasswordEncoder
|
|-- shared-security/
|   +-- src/main/java/com/finakon/baas/security/
|       |-- jwt/                 # JwtTokenUtil, JwtTokenFilter
|       |-- config/              # SecurityConfig, CorsConfig
|       +-- rbac/                # Role-based access control
|
|-- shared-config/
|   +-- src/main/java/com/finakon/baas/config/
|       |-- DataSourceConfig     # Database connection configuration
|       |-- JpaConfig            # JPA/Hibernate settings
|       |-- EmailConfig          # SMTP mail sender
|       |-- AsyncConfig          # Async task executor
|       |-- OpenApiConfig        # SpringDoc/Swagger setup
|       +-- BankAuditConfig      # Application-specific properties
|
|-- audit-module/
|   +-- src/main/java/com/finakon/baas/audit/
|       |-- controller/          # Audit REST controllers
|       |-- service/             # Audit business logic
|       |-- dao/                 # Audit-specific DAOs
|       +-- entity/              # Audit-specific entities
|
|-- superwise-module/
|   +-- src/main/java/com/finakon/baas/superwise/
|       |-- controller/          # Superwise REST controllers
|       |-- service/             # Superwise business logic
|       |-- dao/                 # Superwise-specific DAOs
|       +-- entity/              # Superwise-specific entities
|
+-- application/
    |-- src/main/java/com/finakon/baas/
    |   |-- BaasApplication.java # @SpringBootApplication main class
    |   |-- config/              # AppModeConfig, profile configuration
    |   +-- controller/          # Shared controllers (login, health, etc.)
    +-- src/main/resources/
        |-- application.yml      # Default configuration
        |-- application-audit.yml
        |-- application-superwise.yml
        +-- application-both.yml
```

---

## Key Design Decisions

### 1. Monorepo Multi-Module over Microservices

**Decision**: Consolidate into a single Maven multi-module project instead of separate microservices.

**Rationale**:
- Both applications share 70%+ of their codebase (entities, DTOs, security, configuration).
- A single deployment artifact reduces operational complexity.
- Module boundaries are maintained through Maven module separation.
- The `APP_MODE` configuration allows deploying the same artifact in different modes if needed.

### 2. Profile-Based Module Activation

**Decision**: Use `@ConditionalOnExpression` and Spring Profiles to enable/disable modules at runtime.

**Rationale**:
- A single artifact can serve as audit-only, superwise-only, or combined deployment.
- No code changes or separate builds required for different deployment configurations.
- Simplifies CI/CD pipeline -- one build, multiple deployment modes.

### 3. AbstractDao with EntityManager over Direct Repository Usage

**Decision**: Maintain the `AbstractDao<T>` pattern alongside Spring Data repositories.

**Rationale**:
- Legacy code relies heavily on custom DAO logic with complex criteria queries.
- `AbstractDao` provides a migration path from Hibernate Session to JPA EntityManager.
- Spring Data repositories are used for simpler CRUD operations.
- This hybrid approach avoids a risky full rewrite of data access logic.

### 4. JWT with Optional RBAC

**Decision**: JWT authentication is always enabled (except in permit-all mode), RBAC is optional.

**Rationale**:
- JWT provides stateless authentication suitable for REST APIs.
- RBAC can be enabled when fine-grained access control is needed.
- `permit-all` mode simplifies development and testing.

### 5. Jakarta EE Namespace Migration

**Decision**: Full migration from `javax.*` to `jakarta.*` as required by Spring Boot 3.x.

**Rationale**:
- Spring Boot 3.x requires Jakarta EE 9+ namespaces.
- This is not optional -- `javax.persistence`, `javax.servlet`, etc. will not work.
- All entity annotations, servlet filters, and validation constraints were migrated.

---

## Data Flow Diagrams

### Request Processing Flow

```
Client Request
      |
      v
+------------------+
| Tomcat / Servlet  |
| Container         |
+------------------+
      |
      v
+------------------+
| CorsFilter       |  <-- shared-security (CorsConfig)
+------------------+
      |
      v
+------------------+
| JwtTokenFilter   |  <-- shared-security (JWT validation)
| (OncePerRequest) |
+------------------+
      |
      v
+------------------+
| SecurityFilter   |  <-- shared-security (SecurityConfig)
| Chain            |      (authorize requests, RBAC)
+------------------+
      |
      v
+------------------+
| DispatcherServlet|
+------------------+
      |
      v
+---------------------------+
| @RestController           |
| (audit-module /           |
|  superwise-module /       |
|  application shared)      |
+---------------------------+
      |
      v
+---------------------------+
| @Service                  |
| (Business Logic)          |
+---------------------------+
      |
      v
+---------------------------+
| DAO / Repository          |  <-- common-core (AbstractDao)
| (Data Access)             |      or module-specific DAO
+---------------------------+
      |
      v
+---------------------------+
| EntityManager / JPA       |  <-- shared-config (JpaConfig)
+---------------------------+
      |
      v
+---------------------------+
| MySQL 8.4 Database        |
+---------------------------+
```

### Authentication Flow

```
1. Client sends POST /api/login with credentials
      |
      v
2. LoginController validates credentials
   (SHA256PasswordEncoder for password hashing)
      |
      v
3. JwtTokenUtil generates JWT token
   (signed with HMAC-SHA256, includes user claims)
      |
      v
4. Token returned to client in response body
      |
      v
5. Client includes token in subsequent requests:
   Authorization: Bearer <token>
      |
      v
6. JwtTokenFilter intercepts every request:
   - Extracts token from Authorization header
   - Validates token signature and expiration
   - Loads user details from database
   - Sets SecurityContextHolder authentication
      |
      v
7. SecurityFilterChain enforces authorization:
   - Public endpoints (login, swagger) are permitted
   - All other endpoints require authentication
   - RBAC checks applied if RBAC_ENABLED=true
```

### Module Activation Flow

```
Application Startup
      |
      v
Read APP_MODE environment variable
(or application.mode property)
      |
      +-- "audit"     --> Load audit-module beans only
      |                    @ConditionalOnExpression("${app.mode} != 'superwise'")
      |
      +-- "superwise"  --> Load superwise-module beans only
      |                    @ConditionalOnExpression("${app.mode} != 'audit'")
      |
      +-- "both"       --> Load all module beans (default)
      |
      v
Common beans always loaded:
- common-core (entities, DTOs, DAOs, utils)
- shared-security (JWT, SecurityConfig)
- shared-config (DataSource, JPA, Email)
- application shared controllers
```

---

## Security Architecture

### Layers

```
+--------------------------------------------------+
|              Transport Layer (HTTPS)              |
+--------------------------------------------------+
|              CORS Filter                         |
|  - Configurable allowed origins                   |
|  - Configurable allowed methods                   |
|  - Configurable allowed headers                   |
+--------------------------------------------------+
|              JWT Authentication                   |
|  - Token validation on every request              |
|  - Token expiration enforcement                   |
|  - User context loaded into SecurityContext        |
+--------------------------------------------------+
|              Authorization                        |
|  - URL-based: SecurityFilterChain rules           |
|  - Method-based: @PreAuthorize (when RBAC on)     |
|  - Module-based: ConditionalOnExpression           |
+--------------------------------------------------+
|              Password Security                    |
|  - SHA256 hashing via SHA256PasswordEncoder        |
+--------------------------------------------------+
```

### Public Endpoints (No Authentication Required)

- `POST /api/login` -- Authentication endpoint
- `GET /swagger-ui.html` -- API documentation
- `GET /v3/api-docs/**` -- OpenAPI specification
- `GET /actuator/health` -- Health check (if enabled)

### Security Modes

| Mode          | JwtTokenFilter | SecurityFilterChain | RBAC     |
|---------------|:--------------:|:-------------------:|:--------:|
| `jwt`         | Active         | Enforced            | Optional |
| `permit-all`  | Inactive       | All permitted       | Disabled |

### RBAC (Role-Based Access Control)

When `RBAC_ENABLED=true`:
- Method-level security annotations (`@PreAuthorize`) are enforced.
- User roles are extracted from JWT claims.
- Role hierarchy is evaluated for authorization decisions.

---

## Configuration Management

### Configuration Hierarchy

```
application.yml                  (base defaults)
  |
  +-- application-audit.yml      (audit-specific overrides)
  +-- application-superwise.yml  (superwise-specific overrides)
  +-- application-both.yml       (combined mode overrides)
  |
  +-- Environment Variables      (highest precedence)
```

### Externalized Configuration

All sensitive and environment-specific values are externalized:

| Category     | Properties                                          | Source              |
|--------------|-----------------------------------------------------|---------------------|
| Database     | URL, username, password, pool size                  | Environment vars    |
| Security     | JWT secret, token expiration, security mode         | Environment vars    |
| Email        | SMTP host, port, credentials                        | Environment vars    |
| Application  | Server port, app mode, log level                    | Environment vars    |

### DataSource Configuration

Managed by `DataSourceConfig` in `shared-config`:
- Connection pooling via HikariCP (Spring Boot default).
- Database URL, credentials, and pool settings externalized.
- Single datasource shared across all modules.

### JPA Configuration

Managed by `JpaConfig` in `shared-config`:
- Entity scanning covers all module packages.
- Hibernate DDL auto mode configurable (typically `validate` in production).
- Physical naming strategy: CamelCase to underscore.
- Dialect auto-detected from JDBC URL.

---

## Build and Deployment

### Maven Build Order

```
1. common-core        (no dependencies)
2. shared-security    (depends on common-core)
3. shared-config      (depends on common-core)
4. audit-module       (depends on common-core, shared-security)
5. superwise-module   (depends on common-core, shared-security)
6. application        (depends on all above)
```

### Deployment Artifact

The `application` module produces a single executable JAR:
- `baas-application-1.0.0-SNAPSHOT.jar`
- Contains all module classes and dependencies.
- Deployable with `java -jar`.
- Mode controlled at runtime via environment variables or command-line arguments.

### Deployment Scenarios

```
Scenario 1: Full Deployment
+-------------------------------------------+
| baas-application.jar (APP_MODE=both)      |
| [audit-module] + [superwise-module]       |
+-------------------------------------------+

Scenario 2: Split Deployment
+------------------------+  +-----------------------------+
| baas-application.jar   |  | baas-application.jar        |
| (APP_MODE=audit)       |  | (APP_MODE=superwise)        |
| [audit-module only]    |  | [superwise-module only]     |
+------------------------+  +-----------------------------+

Scenario 3: Development
+-------------------------------------------+
| baas-application.jar                      |
| (SECURITY_MODE=permit-all, APP_MODE=both) |
| [all modules, no auth]                    |
+-------------------------------------------+
```
