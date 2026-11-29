# Fault-Tolerant Digital Wallet & Real-Time Financial Ledger System

A starter REST API built with Java 17, Spring Boot 3, Spring Data JPA, and MySQL.

## Features
- Create one wallet per email address
- View wallet balance
- Deposit money
- Transfer money between wallets
- View a wallet's transaction ledger
- Database transactions keep both sides of a transfer together
- Duplicate reference IDs are rejected to reduce accidental replay
- Optimistic version field on wallets and consistent wallet lookup order for transfers

## Requirements
- Java 17+
- Maven 3.8+
- MySQL 8+

## Run
1. Create the database (or let the application create it):
   ```sql
   CREATE DATABASE digital_wallet;
   ```
2. Configure environment variables if needed:
   - `DB_URL` (default `jdbc:mysql://localhost:3306/digital_wallet?createDatabaseIfNotExist=true`)
   - `DB_USER` (default `root`)
   - `DB_PASSWORD` (default `root`)
3. Start the app:
   ```bash
   mvn spring-boot:run
   ```
4. API base URL: `http://localhost:8080/api`

## Example requests

Create wallet:
```bash
curl -X POST http://localhost:8080/api/wallets -H "Content-Type: application/json" -d '{"email":"user1@example.com"}'
```

Deposit:
```bash
curl -X POST http://localhost:8080/api/wallets/1/deposit -H "Content-Type: application/json" -d '{"amount":500.00,"referenceId":"deposit-001"}'
```

Create another wallet, then transfer:
```bash
curl -X POST http://localhost:8080/api/transfers -H "Content-Type: application/json" -d '{"fromWalletId":1,"toWalletId":2,"amount":100.00,"referenceId":"transfer-001"}'
```

View wallet:
```bash
curl http://localhost:8080/api/wallets/1
```

View ledger:
```bash
curl http://localhost:8080/api/wallets/1/ledger
```

## Important engineering notes
This is an academic starter project, not a production-ready financial service. Before production use, add authentication/authorization, password handling, rate limiting, audit monitoring, database migrations, robust idempotency records with unique constraints, pessimistic row locking or retry handling for concurrency conflicts, reconciliation jobs, and integration tests. Deposits are simulated; this project does not connect to a real payment provider.
