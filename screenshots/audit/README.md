# Audit notes — screenshots

Five Postman requests, each carrying a signed JWT in the `Authorization`
header, run against the application on `http://localhost:8080`. Together they
show that the audit notes are written from the token of the request that
touched the row.

| # | request | what it proves | screenshot |
|---|---------|----------------|------------|
| 1 | `POST /api/v1/items` with the ADMIN token | 201 Created, `createdBy: "admin"` and `version: 0` — the author comes from the JWT, nothing is sent in the body | [1](1-create-item-admin-createdby.jpg) |
| 2 | `GET /api/v1/items/4/audit` with the ADMIN token | 200 OK, the stored audit notes of the new row: `createdBy`, `createdDate`, `lastModifiedBy`, `lastModifiedDate`, `version` | [2](2-audit-note-after-create.jpg) |
| 3 | `PUT /api/v1/items/4` with the SUPERADMIN token | 200 OK, `createdBy` stays `admin`, `lastModifiedBy` becomes `superadmin`, `version` goes to 1 | [3](3-update-superadmin-lastmodifiedby.jpg) |
| 4 | `GET /api/v1/items/4/audit` with the USER token | 200 OK, a third user reads the notes and sees both authors — the row remembers who created and who edited it | [4](4-audit-note-user-token.jpg) |
| 5 | `GET /api/v1/items/audit` with the SUPERADMIN token | 200 OK, audit notes of every row; the seeded rows are attributed to `system` because they were written outside any request | [5](5-audit-notes-all-rows.jpg) |

Every screenshot shows the method, the URL, the `Authorization` header with the
JWT, the status code and the response body. The green `Test Results` counter is
the collection's own assertions passing.

![1](1-create-item-admin-createdby.jpg)
![2](2-audit-note-after-create.jpg)
![3](3-update-superadmin-lastmodifiedby.jpg)
![4](4-audit-note-user-token.jpg)
![5](5-audit-notes-all-rows.jpg)
