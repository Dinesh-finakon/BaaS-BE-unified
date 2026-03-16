# Migration Notes: BaaS Unified Backend

This document details every significant change made while consolidating BaaS-Audit and BaaS-Superwise into the unified backend, including all framework and library upgrades.

---

## 1. Java 17 to Java 25

- Updated Maven compiler source/target to 25.
- No code changes required for core functionality.
- The following modern Java features are now available for use:
  - Text blocks (Java 13+)
  - Records (Java 16+)
  - Sealed classes (Java 17+)
  - Pattern matching for instanceof (Java 16+)
  - Pattern matching for switch (Java 21+)
  - Virtual threads (Java 21+)
  - String templates (Java 21+ preview)
  - Scoped values (Java 21+)

---

## 2. Spring Boot 2.x to 3.4.4

### Jakarta EE Migration

All `javax` namespace imports have been replaced with their `jakarta` equivalents:

| Previous                      | Current                        |
|-------------------------------|--------------------------------|
| `javax.persistence.*`         | `jakarta.persistence.*`        |
| `javax.annotation.*`          | `jakarta.annotation.*`         |
| `javax.servlet.*`             | `jakarta.servlet.*`            |
| `javax.validation.*`          | `jakarta.validation.*`         |
| `javax.transaction.*`         | `jakarta.transaction.*`        |
| `javax.mail.*`                | `jakarta.mail.*`               |

### Spring Security 6.x

The Spring Security configuration has been fully rewritten to use the new component-based API:

| Previous (Spring Security 5.x)                   | Current (Spring Security 6.x)                          |
|---------------------------------------------------|--------------------------------------------------------|
| `antMatchers()`                                   | `requestMatchers()`                                    |
| `authorizeRequests()`                             | `authorizeHttpRequests()`                              |
| `@EnableGlobalMethodSecurity`                     | `@EnableMethodSecurity`                                |
| Extends `WebSecurityConfigurerAdapter`            | `@Bean SecurityFilterChain` method                     |
| `.cors()`                                         | `.cors(Customizer.withDefaults())`                     |
| `.csrf().disable()`                               | `.csrf(AbstractHttpConfigurer::disable)`               |
| `.sessionManagement().sessionCreationPolicy(...)` | `.sessionManagement(sm -> sm.sessionCreationPolicy())` |

### Spring Data JPA

- `CrudRepository.findById()` continues to return `Optional<T>` -- no change.
- Custom query methods remain unchanged.
- `@Query` annotations remain unchanged.
- The `spring.jpa.properties.*` namespace is preserved.

---

## 3. Hibernate 5.3 to 6.x

### Deprecated Criteria API

The legacy Hibernate `Criteria` API has been replaced with the JPA CriteriaBuilder API:

| Previous (Hibernate 5.3)                          | Current (Hibernate 6.x / JPA)                          |
|----------------------------------------------------|---------------------------------------------------------|
| `session.createCriteria(Entity.class)`             | `cb = em.getCriteriaBuilder()`                          |
| `criteria.add(Restrictions.eq("field", value))`    | `cq.where(cb.equal(root.get("field"), value))`          |
| `criteria.add(Restrictions.like(...))`             | `cq.where(cb.like(root.get("field"), pattern))`         |
| `criteria.add(Restrictions.in(...))`               | `cq.where(root.get("field").in(values))`                |
| `criteria.addOrder(Order.asc("field"))`            | `cq.orderBy(cb.asc(root.get("field")))`                 |
| `criteria.setFirstResult(n)`                       | `query.setFirstResult(n)`                               |
| `criteria.setMaxResults(n)`                        | `query.setMaxResults(n)`                                |
| `CriteriaSpecification.DISTINCT_ROOT_ENTITY`       | `cq.distinct(true)`                                     |
| `criteria.setResultTransformer(...)`               | Constructor expressions or tuple queries                 |

### Naming Strategy

- `ImplicitNamingStrategy` and `PhysicalNamingStrategy` updated for Hibernate 6.
- Spring Boot auto-configures CamelCase to underscore mapping via `SpringPhysicalNamingStrategy`.

### Session to EntityManager

All direct Hibernate `Session` usage has been migrated to JPA `EntityManager`:

| Previous (Session)             | Current (EntityManager)            |
|--------------------------------|------------------------------------|
| `SessionFactory.getCurrentSession()` | `@PersistenceContext EntityManager em` |
| `session.save(entity)`         | `em.persist(entity)`               |
| `session.update(entity)`       | `em.merge(entity)`                 |
| `session.delete(entity)`       | `em.remove(entity)`                |
| `session.get(Clazz, id)`      | `em.find(Clazz.class, id)`        |
| `session.saveOrUpdate(entity)` | `em.merge(entity)`                 |
| `session.flush()`             | `em.flush()`                       |
| `session.createQuery(hql)`    | `em.createQuery(jpql)`             |
| `session.createSQLQuery(sql)` | `em.createNativeQuery(sql)`        |

### Dialect

- Hibernate 6 auto-detects the dialect from the JDBC URL -- explicit dialect configuration is no longer required.
- If explicit configuration is needed, use `org.hibernate.dialect.MySQLDialect` (no version suffix).
- The `hibernate.dialect` property can be removed from configuration files.

---

## 4. MySQL 8.0 to 8.4

### Connector Change

| Previous                                 | Current                               |
|------------------------------------------|---------------------------------------|
| `mysql:mysql-connector-java`             | `com.mysql:mysql-connector-j`         |
| GroupId: `mysql`                         | GroupId: `com.mysql`                  |
| ArtifactId: `mysql-connector-java`       | ArtifactId: `mysql-connector-j`       |

### Driver and Compatibility

- Driver class: `com.mysql.cj.jdbc.Driver` (unchanged).
- No SQL dialect changes required.
- UTF8MB4 remains the default charset.
- JDBC URL format unchanged: `jdbc:mysql://host:port/database`.

---

## 5. JWT Library (JJWT 0.11.x to 0.12.x)

### Token Creation

| Previous (0.11.x)                                      | Current (0.12.x)                                        |
|---------------------------------------------------------|---------------------------------------------------------|
| `Jwts.builder().signWith(SignatureAlgorithm.HS256, secret)` | `Jwts.builder().signWith(secretKey, Jwts.SIG.HS256)` |
| `signWith(algorithm, secretString)`                     | `signWith(secretKey, algorithm)`                        |
| Secret as raw String                                    | `Keys.hmacShaKeyFor(secret.getBytes())`                 |

### Token Parsing

| Previous (0.11.x)                                       | Current (0.12.x)                                        |
|----------------------------------------------------------|---------------------------------------------------------|
| `Jwts.parser().setSigningKey(secret)`                    | `Jwts.parser().verifyWith(key).build()`                 |
| `.parseClaimsJws(token)`                                 | `.parseSignedClaims(token)`                              |
| `.getBody()`                                             | `.getPayload()`                                          |

### Key Management

- Secret keys must now be created using `Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))`.
- The key object is of type `javax.crypto.SecretKey` (unchanged namespace -- this is from the JCA, not Jakarta).

---

## 6. API Documentation (SpringFox to SpringDoc)

### Dependency Change

| Previous                              | Current                                      |
|---------------------------------------|----------------------------------------------|
| `springfox-swagger2`                  | `springdoc-openapi-starter-webmvc-ui`        |
| `springfox-swagger-ui`                | (included in starter)                        |

### Annotation Migration

| Previous (SpringFox)       | Current (SpringDoc)          |
|----------------------------|------------------------------|
| `@Api`                     | `@Tag`                       |
| `@ApiOperation`            | `@Operation`                 |
| `@ApiParam`                | `@Parameter`                 |
| `@ApiResponse`             | `@ApiResponse` (from `io.swagger.v3`) |
| `@ApiModel`                | `@Schema`                    |
| `@ApiModelProperty`        | `@Schema`                    |

### Configuration

- Swagger UI remains accessible at `/swagger-ui.html`.
- API docs endpoint: `/v3/api-docs`.
- Docket configuration class replaced with `GroupedOpenApi` beans or application properties.

---

## 7. Eliminated Duplicate Code

The following shared code was extracted from both BaaS-Audit and BaaS-Superwise into `common-core`:

### Entities (170+ shared models)

- User, MaintEntity, MaintLegalEntity
- All shared entity models that were duplicated across both projects

### DTOs (50+ shared DTOs)

- ServiceStatus (unified API response wrapper)
- LoginRequest, LoginResponse
- DataTableResponse
- All shared request/response DTOs

### DAOs

- `Dao<T>` interface defining standard CRUD contract
- `AbstractDao<T>` base class implementing common persistence operations
- Migrated from Hibernate Session to JPA EntityManager

### Repositories

- UserRepository
- UserSessionRepository
- MaintLegalEntityRepository
- All shared Spring Data JPA repositories

### Constants

- BankAuditConstant
- Constants

### Utilities

- BankAuditUtil
- FileValidationUtil
- DateUtil

### Exception Handling

- CustomException
- GlobalExceptionHandler (`@ControllerAdvice`)

### Security

- SHA256PasswordEncoder
- JwtTokenUtil (token generation, validation, claim extraction)
- JwtTokenFilter (OncePerRequestFilter for JWT authentication)
- SecurityConfig (SecurityFilterChain bean)
- CorsConfig

### Configuration

- BankAuditConfig
- DataSourceConfig
- JpaConfig
- EmailConfig
- AsyncConfig
- OpenAPI/Swagger Config

---

## 8. Configuration Strategy

The unified application uses **Spring Profiles** combined with `AppModeConfig` to control which modules are active:

### Application Modes

| Mode        | Audit Module | Superwise Module | Use Case                    |
|-------------|:------------:|:----------------:|-----------------------------|
| `both`      | Active       | Active           | Default -- full application  |
| `audit`     | Active       | Inactive         | Audit-only deployment        |
| `superwise` | Inactive     | Active           | Superwise-only deployment    |

### How It Works

- Controllers use `@ConditionalOnExpression` for module-specific activation.
- The `application.mode` property (or `APP_MODE` env var) determines which modules load.
- Spring component scanning is filtered based on the active mode.
- Shared controllers in the `application` module are always active.

### Security Modes

| Mode          | Behavior                                    |
|---------------|---------------------------------------------|
| `jwt`         | Full JWT authentication (default)           |
| `permit-all`  | All endpoints open -- for development only   |

---

## 9. Design Patterns Applied

### Strategy Pattern

`AppModeConfig` enables or disables modules based on the `application.mode` configuration property. This allows the same deployable artifact to run in different modes without code changes.

### Factory Pattern

Spring Dependency Injection with `@ConditionalOnExpression` annotations acts as a factory, creating module-specific service beans only when the corresponding module is active.

### Template Method Pattern

`AbstractDao<T>` provides base CRUD operations (`findAll`, `findById`, `save`, `update`, `delete`). Module-specific DAOs extend this class and add specialized query methods while inheriting the standard operations.

### Adapter Pattern

`JwtTokenFilter` adapts between raw HTTP requests and Spring Security's authentication context. It extracts the JWT from the `Authorization` header, validates it, and sets the `SecurityContextHolder` authentication.

### Facade Pattern

`ServiceStatus` wraps all API responses in a uniform structure containing status code, message, and data. This provides a consistent API contract regardless of the underlying service implementation.

---

## 10. Known Issues and Considerations

- **Lazy Loading**: Hibernate 6 is stricter about lazy loading outside of transaction boundaries. Ensure all entity access happens within `@Transactional` methods.
- **Native Queries**: Some native SQL queries may need review if they use MySQL 8.0-specific syntax that changed in 8.4 (rare).
- **Session Serialization**: If using HTTP session serialization, ensure all session-stored objects are `Serializable` with updated `serialVersionUID`.
- **Property Binding**: Spring Boot 3.x is stricter about configuration property binding. Kebab-case is preferred over camelCase in property files.
