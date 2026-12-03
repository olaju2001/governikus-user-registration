# User Registration with Self-Signed Certificates

Spring Boot 3 REST service — the Probearbeit task extended with the certificate
piece that time didn't allow during the session.

## Features

- `POST /api/users` — register a user, enforcing the unique-letter rule
  (a new name may not share any letter with any previously registered name).
- `GET  /api/users` — list all users, optionally filtered with
  `?registeredAfter=2026-12-01T00:00:00Z`.
- `GET  /api/users/{id}/certificate` — return the certificate metadata
  (`issuer`, `subject`, `validityDate`, `expirationDate`).
- `GET  /view/users` — simple Thymeleaf page serving the same thing as a form
  plus a table (not required, added for convenience).
- Certificates are **self-signed X.509 v3**, RSA 2048, SHA256withRSA,
  validity **3 years**, generated with **BouncyCastle**.

## Run

```bash
./mvnw spring-boot:run       # Linux/macOS
mvnw.cmd spring-boot:run     # Windows
```

- Swagger UI: http://localhost:8081/swagger
- HTML view : http://localhost:8081/view/users

## Try the flow

```bash
# register
curl -X POST http://localhost:8081/api/users \
     -H 'Content-Type: application/json' \
     -d '{"name":"otto"}'

# clashing letters -> 409
curl -X POST http://localhost:8081/api/users \
     -H 'Content-Type: application/json' \
     -d '{"name":"tom"}'

# list all
curl http://localhost:8081/api/users

# list after a given time
curl 'http://localhost:8081/api/users?registeredAfter=2026-01-01T00:00:00Z'

# certificate metadata
curl http://localhost:8081/api/users/1/certificate
```

## Tests

```bash
./mvnw test
```

Covers the registration rules and the certificate metadata extraction.

## Design notes

- **Unique-letter rule** modelled as a set intersection
  (`wanted.retainAll(used)`); O(N·M), fine for the exercise. For larger scale
  I'd keep a global 26-bit `BitSet` of letters-in-use for O(1) checks.
- **Storage** is in-memory (`ArrayList`) because the task says
  "in geeigneter Form"; a real database would be swapped in behind
  the service.
- **Task vs user state**: `User` holds everything (id, name, certificate,
  registeredAt), no separate persistence entity.
- **Single `UserController`** for both REST (`@ResponseBody`) and HTML
  (`return "users"`) — keeps the class count minimal.
