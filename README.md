# GCB-WMP — Global Core Banking & Wealth Management Platform

A local-development banking application with one Spring Boot backend, one MySQL database, and one React frontend. It supports customer registration and login, customer and banker dashboards, account management, atomic fund transfers, and transaction history.

## Stack and architecture

- Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, Hibernate, Jakarta Validation, Maven
- React, Vite, JavaScript, React Router, Axios, custom CSS
- MySQL 8
- Modular monolith: controller → service → repository → MySQL
- JWT authentication in an HttpOnly cookie. Logout increments a per-user token version stored in MySQL, invalidating that user's existing tokens. Tokens expire after 30 minutes by default. Use HTTPS in any shared environment.

This project is for local development and learning. It is not certified for real deposits, payments, or production banking. It does not connect to a bank or payment network.

## Requirements

Install JDK 17, Maven 3.9+, Node.js 22+, and MySQL 8. No Docker or cloud services are used.

## Database

In MySQL Workbench, open and run `database/gcb_wmp_db.sql`. This creates the database. JPA creates and updates tables on backend startup (`ddl-auto=update`). The app inserts `ROLE_CUSTOMER`, `ROLE_BANKER`, and a development banker if missing.

Configure environment variables before starting the backend (PowerShell):

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/gcb_wmp_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="replace-with-at-least-32-random-bytes-before-use"
$env:BANKER_EMAIL="banker@gcb.local"
$env:BANKER_PASSWORD="Banker123!Change"
```

Or copy the root `.env.example` to `backend/.env` and fill in your local MySQL password there. Spring Boot loads this optional local file when run from `backend/`; `.env` files are ignored by Git. Do not paste database passwords into chat or commit them.

The defaults are for a local demo only. Set a unique banker password and JWT secret.

To load disposable demo accounts with initial balances, start once with `$env:DEMO_DATA_ENABLED="true"`. Sign in with `demo.customer@gcb.local` or `demo.receiver@gcb.local`, password `Customer123!`. Turn this option off after local evaluation. Demo seed balances are not backed by a real deposit or ledger entry.

## Run the backend

From the project root:

```powershell
cd backend
mvn spring-boot:run
```

Backend: `http://localhost:8080`; health check: `http://localhost:8080/api/v1/health`.

## Run the frontend

Open a second terminal at the project root:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to the backend. Axios sends the secure-session cookie with credentials.

## GitHub Pages preview

The public [browser-only UI preview](https://kistagirirajkumar-oss.github.io/Global-Core-Banking/) is published from `docs/`. The preview uses sample accounts and stores changes in the visitor's browser. It does not connect to MySQL or run the Spring Boot backend. Use the local run instructions above for the full application.

GitHub Pages publishes the contents of `docs/` from the `main` branch. To refresh the preview after changing the frontend, build it from `frontend/` with `VITE_BASE_PATH=/Global-Core-Banking/` and `VITE_DEMO_MODE=true`, then copy the generated `dist/` contents into `docs/` and push the changes. The full application still runs locally with Spring Boot and MySQL.

## First use and expected output

Register a customer, sign in, create an account, and transfer funds to another active account. Newly opened accounts have a zero balance. Enable the optional demo seeder for two local accounts with test balances to try a transfer immediately. On successful transfer, both balances change in one database transaction and a reference appears in transaction history. Failed validations leave balances unchanged.

Banker login uses `BANKER_EMAIL` and `BANKER_PASSWORD` from the backend environment. The banker can see customer/account/transaction summaries and activate or deactivate accounts.

## API overview

All endpoints are under `/api/v1`.

| Method | Path | Access |
|---|---|---|
| POST | `/auth/register` | Public |
| POST | `/auth/login` | Public |
| POST | `/auth/logout` | Authenticated |
| GET, PUT | `/customers/me` | Customer |
| GET | `/customers` | Banker |
| POST | `/accounts` | Customer |
| GET | `/accounts`, `/accounts/{id}`, `/accounts/{id}/balance` | Customer; banker may view all |
| PUT | `/accounts/{id}/status` | Banker |
| POST | `/transfers` | Customer; requires `Idempotency-Key` |
| GET | `/transfers/{reference}` | Involved customer or banker |
| GET | `/transactions`, `/transactions/recent`, `/transactions/{id}` | Customer or banker, ownership enforced |
| GET | `/dashboard/customer` | Customer |
| GET | `/dashboard/banker` | Banker |

Errors use JSON `{timestamp,status,error,message,path}`. Validation errors return HTTP 400; duplicates and idempotency conflicts return 409; authentication/authorization return 401/403.

### Transfer request

```http
POST /api/v1/transfers
Idempotency-Key: a-unique-client-generated-value
Content-Type: application/json

{"sourceAccountId":1,"destinationAccountNumber":"GCB...","amount":25.50,"description":"Personal transfer"}
```

The same key and request returns the original transfer; reusing the key with different request data is rejected. Transfers lock both account rows in ID order, use `BigDecimal`, optimistic versions, database transaction boundaries, and check ownership/status/funds before persisting.

## Project structure

```text
backend/       Spring Boot API and JUnit tests
frontend/      React + Vite application
database/      MySQL database creation script
postman/       API collection for manual checks
```

Detailed layout:

```text
GCB-WMP/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/tap/gcbwmp/
│       │   ├── config/       Security, CORS and password encoding
│       │   ├── controller/  REST endpoints
│       │   ├── dto/         Request and response records
│       │   ├── entity/      User, role, account and transaction entities
│       │   ├── exception/   Banking errors and JSON error handling
│       │   ├── repository/  Spring Data repositories
│       │   ├── security/    JWT filter, token service and user details
│       │   └── service/     Banking rules and transactional operations
│       ├── main/resources/application.properties
│       └── test/java/com/tap/gcbwmp/service/
├── database/gcb_wmp_db.sql
├── frontend/
│   ├── package.json, vite.config.js, index.html
│   └── src/
│       ├── components/      Layout and shared UI
│       ├── context/         Authentication state
│       ├── pages/           Login, registration, dashboards, accounts, transfers, profile, customers
│       ├── routes/          Role protected routes
│       ├── services/        Axios API and feature services
│       └── styles/          Base, dashboard, auth and responsive CSS
└── postman/GCB-WMP.postman_collection.json
```

## Tests

From `backend/`: `mvn test`. Tests cover registration, duplicate-email rejection, transfer success/failure, and rejection of same-account transfers. From `frontend/`: `npm test` and `npm run build`. No coverage percentage is claimed unless a coverage report is generated and measured.

## Security notes and limitations

- Passwords use BCrypt; API responses never include hashes.
- Backend checks roles, customer ownership, and account status; frontend route guards are convenience only.
- Cookies use HttpOnly, SameSite=Lax, and a separate CSRF cookie/header check. Local HTTP disables Secure; set `COOKIE_SECURE=true` behind HTTPS. For a public deployment, review secrets, rate limits, audit logging, monitoring, account funding controls, fraud controls, and get an independent security review.
- The development banker is created from environment credentials. Remove or replace this bootstrap before production.
- The simplified transaction list returns bounded results. Pagination, exports, real-money settlement, and full banker customer-status management are not implemented.

## Troubleshooting

- `Communications link failure`: start MySQL and confirm `DB_URL`, user, and password.
- Port 8080 busy: stop the other process or change `SERVER_PORT`.
- CORS/cookie login issue: use the Vite URL `http://localhost:5173` and backend `http://localhost:8080`; do not mix `localhost` and `127.0.0.1`.
- `JWT_SECRET` error: set a secret of at least 32 bytes.

## Screenshots

Add local screenshots here after running the application.
