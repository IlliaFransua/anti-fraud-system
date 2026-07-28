# Anti-Fraud System

<p>
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Spring-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring" />
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle" />
  <img src="https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white" alt="Hibernate" />
  <img src="https://img.shields.io/badge/H2_Database-4183C4?style=for-the-badge&logo=databricks&logoColor=white" alt="H2 Database" />
  <img src="https://img.shields.io/badge/MapStruct-F58220?style=for-the-badge" alt="MapStruct" />
  <img src="https://img.shields.io/badge/Lombok-9B30FF?style=for-the-badge" alt="Lombok" />
</p>

A secure REST API for an anti-fraud service, built with Spring Boot and Spring Security. The
service registers users under a role model, guards each endpoint by role, and runs incoming
payment transactions through a layered fraud-detection pipeline that combines fixed heuristics,
blacklists, cross-transaction correlation, and an operator feedback loop that adapts its own
limits over time.

The project was built in six stages, from a single stateless validation endpoint to the full
role-secured service, and it passes the full Hyperskill test suite for every stage. The emphasis
is on the security and authorization model. The fraud-detection domain is summarized here at a
high level rather than reproduced in full, and its complete rule specification is out of scope
for this document.

## Tech stack

- Java, Spring Boot (Gradle build)
- Spring Web — REST endpoints
- Spring Security — HTTP Basic, stateless
- Spring Data JPA / Hibernate — persistence
- Bean Validation — request payload constraints
- H2 — file-based database
- MapStruct — entity/DTO mapping
- Lombok — boilerplate reduction

## Security

### Authentication

- HTTP Basic authentication with no sessions. The API is stateless, so every request carries
  its own credentials.
- User credentials are persisted in the database and resolved through a JDBC-backed
  `UserDetailsService`.
- The username is the login and is treated case-insensitively.
- Unauthenticated access to a protected resource returns **401 Unauthorized** through a custom
  `AuthenticationEntryPoint`.
- Registration is open to anonymous callers. Every other endpoint requires authentication, and
  any unmatched request is denied by default.
- CSRF is disabled to keep the stateless REST flow testable over tools like Postman. This is a
  deliberate training-project choice and not a recommendation for a real deployment.
- The Actuator shutdown endpoint is left open so the test harness can stop the running service.

### Authorization and role model

Access control follows least privilege and deny-by-default. A caller gains nothing until a role
is explicitly assigned, and access-control attributes cannot be manipulated by end users. A
single user holds exactly one role.

- **ADMINISTRATOR** — user management, role assignment, and account lock/unlock.
- **MERCHANT** — submits transactions for validation.
- **SUPPORT** — manages blacklists, reviews transaction history, and provides feedback.

The first user to register becomes the **ADMINISTRATOR**. Every subsequent user receives the
**MERCHANT** role, and **SUPPORT** is granted later by an administrator. Role assignment is
restricted to the business roles, so an attempt to hand out the administrator role through the
role endpoint is rejected.

Endpoint access by role:

| Endpoint                          | Method          | Anonymous | MERCHANT | ADMINISTRATOR | SUPPORT |
|-----------------------------------|-----------------|:---------:|:--------:|:-------------:|:-------:|
| `/api/auth/user`                  | POST            |     ✔     |    ✔     |       ✔       |    ✔    |
| `/api/auth/list`                  | GET             |     –     |    –     |       ✔       |    ✔    |
| `/api/auth/user/{username}`       | DELETE          |     –     |    –     |       ✔       |    –    |
| `/api/auth/role`                  | PUT             |     –     |    –     |       ✔       |    –    |
| `/api/auth/access`                | PUT             |     –     |    –     |       ✔       |    –    |
| `/api/antifraud/transaction`      | POST            |     –     |    ✔     |       –       |    –    |
| `/api/antifraud/transaction`      | PUT             |     –     |    –     |       –       |    ✔    |
| `/api/antifraud/suspicious-ip`    | POST/DELETE/GET |     –     |    –     |       –       |    ✔    |
| `/api/antifraud/stolencard`       | POST/DELETE/GET |     –     |    –     |       –       |    ✔    |
| `/api/antifraud/history`          | GET             |     –     |    –     |       –       |    ✔    |
| `/api/antifraud/history/{number}` | GET             |     –     |    –     |       –       |    ✔    |

### Account lifecycle guardrails

The administrator manages the user lifecycle through the auth endpoints, subject to protective
rules:

- Every user except the administrator is **locked on registration** and stays inaccessible
  until an administrator unlocks the account.
- The administrator account cannot be locked.
- Role changes accept only the business roles, and granting a user a role it already holds is
  rejected.
- Referencing an unknown user, or a role outside the allowed set, is rejected.

## Fraud-detection domain

The detection logic is the substance of the project, but the full rule set is not reproduced
here. At a high level the pipeline layers several independent checks over each transaction and
combines their verdicts into one of `ALLOWED`, `MANUAL_PROCESSING`, or `PROHIBITED`.

- **Heuristic amount bands** classify a transaction by value into the three verdicts.
- **Blacklists** for suspicious IP addresses and stolen card numbers force a prohibited verdict.
  Card numbers are validated with the Luhn algorithm and IP addresses against the IPv4 format,
  so malformed input is rejected before it reaches the rules.
- **Cross-transaction correlation** inspects a card's recent history within a time window and
  escalates the verdict when the card was used from several distinct regions or IP addresses.
- **Operator feedback** lets a SUPPORT specialist review a completed transaction. Feedback that
  disagrees with the original verdict shifts the relevant amount limits by a weighted formula,
  so the thresholds adapt over time. Each transaction accepts feedback at most once, and
  contradictory feedback is rejected.

When a transaction is not allowed, the response lists the contributing reasons as a sorted,
comma-separated string so the caller can see every rule that fired.

## API surface

Required roles are in the access-control table above.

**Accounts and authentication**

- `POST /api/auth/user` — register a new user. Open to anonymous callers. The first registrant
  becomes the administrator and everyone after becomes a merchant.
- `GET /api/auth/list` — list registered users, sorted by id.
- `DELETE /api/auth/user/{username}` — delete a user.
- `PUT /api/auth/role` — assign a business role to a user.
- `PUT /api/auth/access` — lock or unlock a user account.

**Transactions**

- `POST /api/antifraud/transaction` — submit a transaction and receive its verdict with the
  reasons behind it.
- `PUT /api/antifraud/transaction` — record SUPPORT feedback on a past transaction, which may
  adjust the detection limits.

**Blacklists**

- `POST/DELETE/GET /api/antifraud/suspicious-ip` — manage the suspicious IP list.
- `POST/DELETE/GET /api/antifraud/stolencard` — manage the stolen card list.

**History**

- `GET /api/antifraud/history` — read the full transaction history, sorted by id.
- `GET /api/antifraud/history/{number}` — read the history for one card number.

## Build and run

```
./gradlew bootRun
```

The service listens on port `28852`.

## Origin

Built as the multi-stage **Anti-Fraud System** project on the Hyperskill Java backend track.
