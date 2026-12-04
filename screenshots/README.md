# Screenshots

Postman screenshots covering the access matrix. Each one shows the request
(method, URL, the `Authorization` header or the JSON body) together with the
response status code and body. All of them were taken against the application
running locally on `http://localhost:8080`.

The first ten are the ones required by the lab; the last two are an extra pair
showing the same route answering differently for two roles.

| # | request | expected result | screenshot |
|---|---------|-----------------|------------|
| 1 | `POST /auth/authenticate` as `user` | 200, token + authorities `item:read`, `ROLE_USER` | [01](01-authenticate-user.jpg) |
| 2 | `GET /api/v1/items` with no header | 401 Unauthorized | [02](02-items-no-token-401.jpg) |
| 3 | `GET /api/v1/items` with `Bearer broken.token.value` | 401, `Invalid JWT: Malformed protected header JSON` | [03](03-items-broken-token-401.jpg) |
| 4 | `GET /api/v1/items` with USER token | 200, list of items (`item:read`) | [04](04-items-user-token-200.jpg) |
| 5 | `GET /api/v1/items/hello/user` with USER token | 200, `Hello User!` (role `USER`) | [05](05-hello-user-200.jpg) |
| 6 | `GET /api/v1/items/hello/admin` with USER token | 403, principal `user`, authorities `item:read`, `ROLE_USER` | [06](06-hello-admin-user-token-403.jpg) |
| 7 | `POST /auth/authenticate` as `admin` | 200, authorities include `item:write` | [07](07-authenticate-admin.jpg) |
| 8 | `POST /api/v1/items` with ADMIN token | 201 Created, `"id": 4` (`item:write`) | [08](08-post-item-admin-201.jpg) |
| 9 | `DELETE /api/v1/items/4` with ADMIN token | 403, no `item:delete` | [09](09-delete-item-admin-403.jpg) |
| 10 | `DELETE /api/v1/items/4` with SUPERADMIN token | 204 No Content (`item:delete`) | [10](10-delete-item-superadmin-204.jpg) |
| 11 | `GET /api/v1/admin/users` with ADMIN token | 403, no `user:manage` | [11](11-admin-users-admin-token-403.jpg) |
| 12 | `GET /api/v1/admin/users` with SUPERADMIN token | 200, list of users with their authorities | [12](12-admin-users-superadmin-200.jpg) |

![01](01-authenticate-user.jpg)
![02](02-items-no-token-401.jpg)
![03](03-items-broken-token-401.jpg)
![04](04-items-user-token-200.jpg)
![05](05-hello-user-200.jpg)
![06](06-hello-admin-user-token-403.jpg)
![07](07-authenticate-admin.jpg)
![08](08-post-item-admin-201.jpg)
![09](09-delete-item-admin-403.jpg)
![10](10-delete-item-superadmin-204.jpg)
![11](11-admin-users-admin-token-403.jpg)
![12](12-admin-users-superadmin-200.jpg)
