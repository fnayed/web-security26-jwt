# Audit notes

Every row of `items` carries five audit fields. Spring Data JPA auditing fills
them, and the author is taken from the JWT that the request carried.

| field              | written when     | source                                  |
|--------------------|------------------|-----------------------------------------|
| `createdDate`      | insert           | clock                                   |
| `createdBy`        | insert           | `Authentication#getName()` from the JWT |
| `lastModifiedDate` | insert + update  | clock                                   |
| `lastModifiedBy`   | insert + update  | `Authentication#getName()` from the JWT |
| `version`          | insert + update  | JPA optimistic locking counter          |

## How it is wired

```
POST /api/v1/items             JwtAuthenticationFilter puts the user into the
Authorization: Bearer <jwt>    SecurityContext
        │
        ▼
JwtAuditorAware.getCurrentAuditor()   reads that user, or "system" when the
        │                             write happens outside a request
        ▼
AuditingEntityListener         fills createdBy / lastModifiedBy / the dates
        │
        ▼
items row                      audit notes are stored next to the data
```

* `model/Auditable` — the `@MappedSuperclass` holding the five fields.
* `config/JwtAuditorAware` — the auditor, resolved from the security context.
* `config/AuditingConfig` — `@EnableJpaAuditing(auditorAwareRef = "jwtAuditorAware")`.
* `model/AuditNote` — the read model returned by the audit endpoints.

The lecture version of `AuditorAwareImpl` returns a hardcoded `"Admin"`; here
the name comes from the token, so the notes actually say who did what.

## Endpoints

| method | route                        | required authority | returns                        |
|--------|------------------------------|--------------------|--------------------------------|
| GET    | `/api/v1/items/audit`        | `item:read`        | audit notes of every row       |
| GET    | `/api/v1/items/{id}/audit`   | `item:read`        | audit notes of one row         |
| POST   | `/api/v1/items`              | `item:write`       | the row, audit notes included  |
| PUT    | `/api/v1/items/{id}`         | `item:write`       | the row, audit notes included  |

Both audit routes are guarded exactly like the data they describe: no token
means 401, and a token without `item:read` means 403.

## What the notes look like

Rows inserted by the startup seed run outside any request, so they are
attributed to `system`:

```json
{ "id": 1, "name": "Laptop", "createdBy": "system", "lastModifiedBy": "system", "version": 0 }
```

A row created with the admin token and then edited with the superadmin token
keeps both authors:

```json
{
  "id": 4,
  "name": "Headset",
  "createdBy": "admin",
  "createdDate": "2026-12-04T16:43:03.595449",
  "lastModifiedBy": "superadmin",
  "lastModifiedDate": "2026-12-04T16:43:03.704311",
  "version": 1
}
```
