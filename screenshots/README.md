# Screenshots

Ten Postman screenshots covering the access matrix. Each file shows the request
(method, URL, `Authorization` header or the JSON body) together with the
response status code and body.

| # | file | request | expected result |
|---|------|---------|-----------------|
| 1 | `01-authenticate-user.png` | `POST /auth/authenticate` as `user` | 200, token + authorities `item:read`, `ROLE_USER` |
| 2 | `02-items-no-token-401.png` | `GET /api/v1/items` with no header | 401 Unauthorized |
| 3 | `03-items-broken-token-401.png` | `GET /api/v1/items` with `Bearer broken.token.value` | 401, `Invalid JWT: ...` |
| 4 | `04-items-user-token-200.png` | `GET /api/v1/items` with USER token | 200, list of items (`item:read`) |
| 5 | `05-hello-user-200.png` | `GET /api/v1/items/hello/user` with USER token | 200, `Hello User!` (role `USER`) |
| 6 | `06-hello-admin-user-token-403.png` | `GET /api/v1/items/hello/admin` with USER token | 403 Forbidden |
| 7 | `07-authenticate-admin.png` | `POST /auth/authenticate` as `admin` | 200, authorities include `item:write` |
| 8 | `08-post-item-admin-201.png` | `POST /api/v1/items` with ADMIN token | 201 Created (`item:write`) |
| 9 | `09-delete-item-admin-403.png` | `DELETE /api/v1/items/4` with ADMIN token | 403, no `item:delete` |
| 10 | `10-delete-item-superadmin-204.png` | `DELETE /api/v1/items/4` with SUPERADMIN token | 204 No Content (`item:delete`) |

Optional extras, if more evidence is wanted: `GET /api/v1/admin/users` with an
ADMIN token (403) versus the same with a SUPERADMIN token (200), and
`POST /auth/authenticate` with a wrong password (401 `Bad credentials`).
