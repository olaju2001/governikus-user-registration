# User Registration — Probearbeit, nach dem Gespräch ergänzt

Hallo Imre,

in diesem Repo liegt der Code aus der Probearbeit am 03.12.2026 — mit den Teilen, die ich in den verbleibenden Minuten nicht mehr geschafft habe, am selben Abend ergänzt. **Die Live-Session-Fassung bestand nur aus der Registrierung mit der Buchstabenregel und dem Zeit-Filter.**

## Was im Live-Gespräch bereits lief

- `domain/User.java` — POJO mit Lombok
- `service/UserService.java` — Buchstaben-Regel (Mengenschnitt), In-Memory-Speicher
- `controller/UserController.java` — ein Controller für REST (`/api/users/**`) und HTML-View (`/view/users`)
- `templates/users.html` — einfache Thymeleaf-Seite

## Was ich danach ergänzt habe

- **`UserService.createSelfSigned(name)`** — selbstsigniertes X.509-Zertifikat mit BouncyCastle, RSA 2048, SHA256withRSA, **3 Jahre Laufzeit**.
- **`UserService.metadataOf(id)`** — liest `issuer`, `subject`, `validityDate`, `expirationDate` aus dem Zertifikat.
- **`User.certificate: byte[]`** — das DER-codierte Zertifikat gehört jetzt mit zum User.
- **`GET /api/users/{id}/certificate`** — neuer Endpoint, der die Metadaten liefert.
- **`UserServiceTest.java`** — 8 Tests für die Registrierung, die Regelverletzungen, das Zeit-Filter-Query und die Zertifikatsmetadaten.

## Starten

```bash
mvnw.cmd spring-boot:run
```

- Swagger: http://localhost:8081/swagger
- View:   http://localhost:8081/view/users

Viele Grüße
Ola
