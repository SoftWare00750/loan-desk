# Loan desk
Loan applications and decisions: Java 21, Spring Boot, MySQL, Redis, Kafka, Prometheus metrics.

Run: `docker compose up --build`, then open http://localhost:8080
Metrics: /actuator/prometheus

API: GET/POST /api/loans, PATCH /api/loans/{id}, GET /api/loans/summary

Accounts: customers register in the app. Set OFFICER_EMAIL and OFFICER_PASSWORD to create the loan officer.

Demo limits: simulated payments, no login rate limit, sessions end on restart, fixed 30% annual rate, no database migrations,
events are not guaranteed (needs an outbox), no AWS/EKS or Grafana setup.

After changing classes in index.html, rebuild the CSS:
`npx tailwindcss@3.4.17 -i ui/input.css -o src/main/resources/static/app.css --minify`
