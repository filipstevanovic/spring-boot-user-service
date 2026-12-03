# spring-boot-user-service

A small REST service for managing users: Spring Boot 4, Spring Data JPA, Spring Security
(HTTP Basic, BCrypt), Bean Validation, Liquibase migrations, MapStruct mappers, and a custom AOP
annotation. Java 25.

It is deliberately small. The point is the shape of the code (layering, mapping, schema
migrations, validation, error handling, authorization, tests that mean something) rather than the
amount of it.

## Run it

```bash
./mvnw spring-boot:run
```

Starts on `http://localhost:8080` with an in-memory H2 database. Liquibase creates the schema and
loads ten sample users on startup. All of them have the password `changeme` (demo data only):

| Username | Role |
|---|---|
| `filip` | `admin` |
| `john` and the rest | `user` |

```bash
# any authenticated user can read
curl -u john:changeme localhost:8080/users

# only an admin can create, update or delete
curl -u filip:changeme -X POST localhost:8080/users -H 'Content-Type: application/json' \
  -d '{"name":"Ada Lovelace","username":"ada","password":"secret123","email":"ada@example.com","gender":"female"}'
```

## API

Every endpoint requires HTTP Basic credentials (`401` otherwise).

| Method and path | Who | Result |
|---|---|---|
| `POST /users` | admin | `201` with the created user; `409` if the username is taken |
| `GET /users` | any user | `200` with all users |
| `GET /users/{id}` | any user | `200`, or `404` |
| `PUT /users/{id}` | admin | `200`; only the fields present in the body are changed, and `updatedAt` moves only if something actually changed |
| `DELETE /users/{id}` | admin | `200` with the id, or `404` |

Non-admins get `403` on the write endpoints. Errors share one small body, for example
`{"code": 12400, "message": "Validation failed", "details": ["email: must be a well-formed email address"]}`:

| Code | HTTP | Meaning |
|---|---|---|
| `12400` | 400 | Invalid or malformed request body (field-level `details` for validation) |
| `12403` | 403 | Authenticated but not allowed |
| `12404` | 404 | User not found |
| `12409` | 409 | Username already exists |
| `12500` | 500 | Anything unexpected (logged, details not leaked) |

The password is never returned.

## Design notes

- **Validation** lives on `UserRequest` (`@NotBlank`, `@Size`, `@Email`, a pattern for the role).
  Required-field checks apply only to the `OnCreate` group, so `PUT` can send a partial body.
- **One exception handler**: `GlobalExceptionHandler` (`@RestControllerAdvice`) maps domain
  exceptions, validation failures, unreadable JSON and access denial to the error body above.
  Controllers contain no try/catch.
- **Authorization**: `@IsAdmin` is a custom annotation implemented with an `@Around` aspect. It is
  applied on the service methods that create, update and delete users, so it holds regardless of
  who calls the service. The aspect checks a `User` argument by name when there is one and falls
  back to the authenticated principal's `ROLE_ADMIN` authority.
- **Authentication** is stateless HTTP Basic against the users table; passwords are BCrypt hashes.
  On update the new value is compared through the encoder, because a stored hash can never be
  compared to the raw string. An earlier version stored the raw password on update; a test now
  fails if that comes back.
- **Schema is owned by Liquibase**, not by Hibernate: changesets for the table, the sequence, the
  sample data and a unique constraint on `username` live under `src/main/resources/db/changelog`.
- **DTOs are separate from the entity**: `UserRequest` and `UserResponse` are records, and
  MapStruct generates the mapping at compile time.

## Tests

```bash
./mvnw verify
```

59 tests: service logic with Mockito, controllers with MockMvc (validation and error mapping), the
`@IsAdmin` aspect in a real Spring context, an end-to-end security test (401/403/201 with real
credentials), and a context-load test that runs the Liquibase changelog. `verify` also runs a
JaCoCo check and **fails the build below 80% line coverage** (the HTML report is in
`target/site/jacoco/`). CI runs the same command on every push.

**Testcontainers.** `UserApiPostgresTest` starts a real PostgreSQL 17 container and runs the same
API flows against it (Liquibase migrations and seed data, login, admin-only writes, the unique
username constraint). The app itself runs on H2 for zero-setup demos, so this test is what proves
the schema is not H2-only. Writing it caught exactly that: the changelog used `ordered` on a
sequence, the type `long` and `NEXT VALUE FOR`, which H2 accepts and PostgreSQL rejects. It needs a
running Docker daemon locally; GitHub's `ubuntu-latest` runners have one.

## Known limitations

This is a demo, and it says so rather than pretending:

- **H2 in memory** for the running app, so data disappears on restart. The changelog is verified
  against PostgreSQL in the tests, but there is no Postgres profile or compose file for running it.
- **Basic auth with shared demo credentials** is fine for a showcase, not for production. There is
  no registration, token issuing, password change endpoint or rate limiting.
- **Users cannot edit themselves**: write operations are admin-only.

## License

MIT, see [LICENSE](LICENSE).
