# web-security26 — JWT access control

Lab: issue a JWT, then use it in Postman to reach routes protected by different
roles and authorities, and capture the results as screenshots.

Spring Boot 3.3 / Java 21 / Spring Security 6 / JJWT 0.12 / H2 (in-memory).

* [Access matrix](docs/access-matrix.md) — users, routes, expected status codes
* [Screenshots](screenshots/) — 12 Postman screenshots covering the matrix
* [Postman collection](postman/web-security26-jwt.postman_collection.json) — 17 ready requests
* [AccessTests.java](src/test/java/chnu/edu/websecurity26/AccessTests.java) — the same cases as JUnit tests

## How the security is wired

```
Request ──> JwtAuthenticationFilter ──> SecurityFilterChain rules ──> @PreAuthorize ──> controller
            reads "Authorization:        role / authority matchers     method-level
            Bearer <token>", loads       in SecurityConfig             checks
            the user, fills the
            SecurityContext
```

* `security/JwtService` — signs and parses HS384 tokens, puts the granted
  authorities into the `authorities` claim.
* `security/JwtAuthenticationFilter` — registered before
  `UsernamePasswordAuthenticationFilter`; a bad token leaves the context empty
  instead of throwing, so the entry point can answer with a JSON 401.
* `config/SecurityConfig` — stateless session policy, public `/auth/**`,
  role matchers for `/api/v1/items/hello/*`, authority matchers per HTTP method.
* `security/RestAuthenticationEntryPoint` / `RestAccessDeniedHandler` — JSON
  bodies for 401 and 403 instead of empty responses, which makes the
  screenshots readable.
* `user/Role` + `user/Permission` — the role-to-authorities mapping.

## Users

| username   | password   | role       | authorities                                                                |
|------------|------------|------------|----------------------------------------------------------------------------|
| user       | user       | USER       | `ROLE_USER`, `item:read`                                                   |
| admin      | admin      | ADMIN      | `ROLE_ADMIN`, `item:read`, `item:write`                                    |
| superadmin | superadmin | SUPERADMIN | `ROLE_SUPERADMIN`, `item:read`, `item:write`, `item:delete`, `user:manage` |

They are seeded by `config/DataInitializer` on every start (H2 is in-memory, so
the data is fresh each run).

## Run

With a local JDK 21:

```bash
./mvnw spring-boot:run
```

With Docker (no JDK needed):

```bash
docker compose up --build
```

If `docker compose up --build` fails on your machine with
`exec /bin/sh: exec format error` (a known Docker Desktop buildx glitch), build
the jar in a container and run it directly:

```bash
docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B clean package -DskipTests
```

```bash
docker run --rm -p 8080:8080 -v "${PWD}/target:/app" eclipse-temurin:21-jre java -jar /app/web-security26-1.0.0.jar
```

The app listens on <http://localhost:8080>, the H2 console is at
<http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:websecurity26`, user
`sa`, empty password).

## Get a token

```bash
curl -X POST http://localhost:8080/auth/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "admin",
  "role": "ADMIN",
  "authorities": ["item:read", "item:write", "ROLE_ADMIN"]
}
```

Then send it as a header on every protected route:

```
Authorization: Bearer <accessToken>
```

## Use the Postman collection

1. Postman → *Import* → `postman/web-security26-jwt.postman_collection.json`.
2. Run the requests top to bottom. Requests 01, 08 and 13 authenticate as
   `user`, `admin` and `superadmin` and store the tokens into the collection
   variables `userToken`, `adminToken`, `superToken`; the rest reuse them, so
   no copy-pasting of tokens is needed.
3. `baseUrl` defaults to `http://localhost:8080` and can be changed in the
   collection variables.

The collection ships 17 requests; the twelve that are captured as screenshots
are listed in [screenshots/README.md](screenshots/README.md).

## Tests

```bash
./mvnw test
```

`AccessTests` builds real tokens through `JwtService` and asserts the same
status codes as the access matrix — 13 tests, all green.

## Audit notes

Every item carries audit notes — `createdBy`, `createdDate`, `lastModifiedBy`,
`lastModifiedDate` and `version` — filled by Spring Data JPA auditing from the
JWT of the request that wrote the row.

* [How it works](docs/audit-notes.md)
* [Screenshots](screenshots/audit/) — five Postman requests covering the notes
* [Postman collection](postman/audit-notes.postman_collection.json)
* [AuditTests.java](src/test/java/chnu/edu/websecurity26/AuditTests.java)

```bash
curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/items/audit
```
