Multi-Tenant Accounting Ledger Service
A Spring Boot REST service for recording journal entries for multiple tenants. It supports balanced entries, idempotent creation, tenant isolation, reversals, account balances, and payment webhooks.

1. Technology
- Java 21
- Spring Boot 3.5.16
- Maven
- PostgreSQL
- Spring Data JPA / Hibernate
- Flyway database migrations
- JUnit 5 and Spring Boot test support

2. Architecture
The project uses a simple layered structure, organised by feature. The goal is to keep HTTP handling, business rules, and database code separate without adding unnecessary abstractions.
- API layer (api): REST controllers receive requests, read headers and query parameters, and return response objects.
- Application layer (application): use cases coordinate operations such as creating, reading, reversing, and querying journal entries. This layer also defines the ports used by the persistence code.
- Domain layer (domain): contains the journal-entry rules and core types. For example, a journal entry validates that it has at least two lines and that total debits equal total credits.
- Infrastructure layer (infrastructure): implements persistence using Spring Data JPA and PostgreSQL, and contains database-specific behaviour such as tenant session setup and advisory locks.
A request generally follows this path:

Controller -> Use case -> Domain validation -> Persistence adapter -> PostgreSQL

The domain model does not depend on Spring MVC or JPA. This keeps the accounting rules separate from transport and storage details.

3. Important design decisions
Journal-entry validation
A journal entry is validated in the domain model before it is persisted. Each line must have a valid account code, a positive amount, and no more than two decimal places. The sum of debit lines must equal the sum of credit lines.

Entries are not edited or deleted. A reversal creates a new entry with debit and credit directions swapped and a reference to the original entry. The original entry remains unchanged. A second reversal of the same entry is rejected.
Idempotency
The create-entry endpoint requires an Idempotency-Key.

The key is scoped to a tenant. The database stores the key and a hash of the request. PostgreSQL advisory transaction locking serialises requests using the same tenant/key, while a database uniqueness constraint provides an additional safeguard.
- Same tenant, same key, same request: return the previously created entry.
- Same tenant, same key, different request: return a conflict.
- Different tenants may use the same key independently.
This avoids relying only on an application-level “check then insert”, which can race when requests arrive together.
Tenant isolation
The API accepts X-Tenant-Id. Database operations set the tenant context for the current transaction using PostgreSQL set_config.

Row-Level Security (RLS) policies restrict access to rows whose tenant_id matches the transaction's tenant context. The application database role is configured as a non-superuser and does not have BYPASSRLS. Tenant-scoped repository queries are also used.

The tenant header is treated as trusted input from an upstream application or gateway. This assignment does not implement user authentication or establish whether a caller is entitled to a particular tenant. In a production deployment, the tenant ID should come from a trusted authenticated identity, not directly from an untrusted client.
Money representation
Amounts use Java BigDecimal and PostgreSQL NUMERIC(19,2). Floating-point types are not used for monetary values because they can introduce rounding errors.
Payment webhook
POST /api/v1/webhooks/payments verifies the HMAC-SHA256 signature against the original request bytes before parsing or processing the payload. Signature comparison uses a constant-time comparison.

A payment event is stored with a status before journal processing. Processing creates a balanced entry using the fixed BANK debit and REVENUE credit account codes. The event and journal entry are deduplicated using the tenant and event ID / journal idempotency key.

The endpoint responds after database processing has completed. If processing fails, the event is marked FAILED when possible; a redelivery of the same event can retry processing. A periodic worker to recover events that remain in RECEIVED or FAILED state is a production improvement listed below.

The shared webhook secret is supplied through configuration and is not committed to the repository.
Database schema
Flyway owns schema creation and updates. Hibernate is configured with ddl-auto=validate; it validates the schema rather than creating or changing tables automatically.

4. Run locally
Prerequisites
- Java 21
- PostgreSQL
- The included Maven wrapper
Create a PostgreSQL database named ledger_db and an application role with access to the schema and tables. The application role should not be a superuser and should not have BYPASSRLS.

Set the following environment variables in the terminal used to run the application:

PowerShell
$env:DB_PASSWORD = "<your-ledger_app-password>"
$env:PAYMENT_WEBHOOK_SECRET = "<your-local-webhook-secret>"
The application uses these values:
- Database URL: jdbc:postgresql://localhost:5432/ledger_db
- Database user: ledger_app
- Port: 8081
Start the service:
.\mvnw.cmd spring-boot:run
Flyway applies pending migrations on startup.

5. Run tests
Set the database and webhook environment variables as shown above, then run:
.\mvnw.cmd clean test
The tests focus on the required behaviours:
- An unbalanced journal entry is rejected.
- Repeating a journal-entry request with the same idempotency key returns the same entry.
- One tenant cannot read another tenant's journal entry.
- Delivering the same payment webhook twice creates only one journal entry.

6. API endpoints
All ledger endpoints require the X-Tenant-Id header.
Method	Endpoint	Purpose
POST	/api/v1/journal-entries	Create a balanced journal entry; requires Idempotency-Key
GET	/api/v1/journal-entries	List entries with optional date filters and pagination
GET	/api/v1/journal-entries/{id}	Fetch an entry
POST	/api/v1/journal-entries/{id}/reverse	Create a reversing entry
GET	/api/v1/accounts/{accountCode}/balance?asOf=YYYY-MM-DD	Get the account balance as of a date


Payment webhook:
Method	Endpoint	Required header
POST	/api/v1/webhooks/payments	X-Signature: sha256=<hex-hmac>


The webhook uses tenantId from its signed payload rather than X-Tenant-Id.

7. Assumptions and scope
- Account codes are plain strings; account creation and chart-of-accounts management are outside this service.
- The service assumes one currency per tenant and does not perform currency conversion.
- Payment webhook postings use the fixed account codes BANK and REVENUE.
- The tenant ID is supplied by a trusted caller. Authentication and user-to-tenant authorisation are outside the assignment scope.
- Kafka and a message publisher are not implemented because the optional messaging part was kept out of scope.

8. What I would improve next
1. Add a scheduled worker that scans durable RECEIVED and FAILED payment events and retries them with bounded attempts and backoff.
2. Add a transactional outbox if downstream systems need reliable journal-posted events. The outbox row would be written in the same database transaction as the journal entry; a separate publisher would deliver it and mark it as sent.
3. Add concurrent integration tests that send the same idempotency key and webhook event from multiple threads or application instances.
4. Integrate tenant identity with the production authentication layer so clients cannot choose another tenant by changing a request header.
5. Add operational monitoring for failed webhook processing and idempotency conflicts.