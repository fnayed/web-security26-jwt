# Access matrix

## Users seeded at startup

| username   | password   | role       | granted authorities                                   |
|------------|------------|------------|-------------------------------------------------------|
| user       | user       | USER       | `ROLE_USER`, `item:read`                              |
| admin      | admin      | ADMIN      | `ROLE_ADMIN`, `item:read`, `item:write`               |
| superadmin | superadmin | SUPERADMIN | `ROLE_SUPERADMIN`, `item:read`, `item:write`, `item:delete`, `user:manage` |

The authorities are not stored per user — they are derived from the role
(`chnu.edu.websecurity26.user.Role`) and written into the JWT as the
`authorities` claim when the token is issued.

## Routes

| method | route                             | required            | user | admin | superadmin | no token |
|--------|-----------------------------------|---------------------|------|-------|------------|----------|
| GET    | `/index.html`                     | public              | 200  | 200   | 200        | 200      |
| POST   | `/auth/register`                  | public              | 200  | 200   | 200        | 200      |
| POST   | `/auth/authenticate`              | public              | 200  | 200   | 200        | 200      |
| GET    | `/api/v1/items`                   | `item:read`         | 200  | 200   | 200        | 401      |
| GET    | `/api/v1/items/{id}`              | `item:read`         | 200  | 200   | 200        | 401      |
| GET    | `/api/v1/items/me`                | `item:read`         | 200  | 200   | 200        | 401      |
| GET    | `/api/v1/items/hello/user`        | role `USER`         | 200  | 403   | 403        | 401      |
| GET    | `/api/v1/items/hello/admin`       | role `ADMIN`        | 403  | 200   | 403        | 401      |
| GET    | `/api/v1/items/hello/superadmin`  | role `SUPERADMIN`   | 403  | 403   | 200        | 401      |
| POST   | `/api/v1/items`                   | `item:write`        | 403  | 201   | 201        | 401      |
| PUT    | `/api/v1/items/{id}`              | `item:write`        | 403  | 200   | 200        | 401      |
| DELETE | `/api/v1/items/{id}`              | `item:delete`       | 403  | 403   | 204        | 401      |
| GET    | `/api/v1/admin/stats`             | `ADMIN`/`SUPERADMIN`| 403  | 200   | 200        | 401      |
| GET    | `/api/v1/admin/users`             | `user:manage`       | 403  | 403   | 200        | 401      |

Role-based routes are intentionally exclusive: a `SUPERADMIN` is not an `ADMIN`,
because role hierarchy is not configured. Shared capabilities are expressed
through authorities (`item:read`, `item:write`, …) rather than through roles.

## Where the rules live

* HTTP-level rules — `config/SecurityConfig.java`, inside `authorizeHttpRequests`.
* Method-level rules — `@PreAuthorize` on `service/ItemService.java` and
  `controller/AdminController.java`, enabled by `@EnableMethodSecurity`.
* Token parsing and the `SecurityContext` population —
  `security/JwtAuthenticationFilter.java`, registered before
  `UsernamePasswordAuthenticationFilter`.
* 401 and 403 JSON bodies — `security/RestAuthenticationEntryPoint.java` and
  `security/RestAccessDeniedHandler.java`.
