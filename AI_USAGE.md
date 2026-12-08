AI Usage

I used ChatGPT and Claude as a development assistant while working on this assignment. I did not treat generated suggestions as final implementation decisions; I reviewed the suggestions, integrated the parts that fit the project, and ran the application and tests to check the behaviour.
Where I used AI assistance
- Understanding and planning: Discussed the assignment requirements and possible ways to organise the code into API, application, domain, and infrastructure layers.
- Code assistance: Used generated examples and suggestions while implementing selected Java classes, request/response models, persistence code, PostgreSQL queries, and webhook handling.
- Test assistance: Used help to structure tests for the required cases: balanced-entry validation, journal-entry idempotency, tenant isolation, and duplicate webhook delivery.
- Troubleshooting: Used assistance to investigate compilation issues, Spring Boot/Jackson package differences, PostgreSQL migration and type issues, database connectivity, and runtime behaviour.
- Documentation: Used assistance to organise the README and explain the implementation decisions clearly.
Decisions and review
I made the final decisions about the scope and design of the solution, including:
- Keeping the implementation as a small, feature-oriented layered service rather than introducing microservices.
- Using PostgreSQL and Flyway for persistence and schema management.
- Enforcing tenant separation with PostgreSQL Row-Level Security, alongside tenant-scoped application queries.
- Using a tenant-scoped idempotency key, request hash, database constraint, and PostgreSQL advisory transaction lock to prevent duplicate journal entries.
- Using BigDecimal for monetary values.
- Keeping webhook event registration and journal processing durable so a failed event can be retried.
- Leaving Kafka, authentication, account management, and other out-of-scope features unimplemented.
I reviewed the generated code and explanations against the project requirements, adjusted suggestions where they did not match the libraries or database behaviour in the project, and verified the important flows by running the application and tests.

AI assistance was used for selected code-generation, problem-solving, and writing tasks. The final implementation choices, integration, review, and verification were my responsibility.