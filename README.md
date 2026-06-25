# Accounting App — Java Spring Boot

A complete migration of the COBOL accounting system (and its Node.js intermediate form) into a **Java 17 + Spring Boot 3.2** REST API.

## Architecture Mapping

| COBOL Program       | Java Equivalent                              | Role                                      |
|---------------------|----------------------------------------------|-------------------------------------------|
| `data.cob`          | `DataStore.java`                             | In-memory balance storage (read/write)    |
| `operations.cob`    | `AccountService.java`                        | Business logic: view, credit, debit       |
| `main.cob` (menu)   | `AccountController.java` (REST endpoints)    | HTTP API surface — replaces CLI menu      |

## REST Endpoints

| Method | Path                     | Description                          | COBOL Operation  |
|--------|--------------------------|--------------------------------------|------------------|
| GET    | `/api/account/balance`   | View current account balance         | `TOTAL`          |
| POST   | `/api/account/credit`    | Credit account with an amount        | `CREDIT`         |
| POST   | `/api/account/debit`     | Debit account by an amount           | `DEBIT`          |

## Prerequisites

- Java 17+
- Maven 3.8+

## Setup & Run

```bash
# 1. Clone / enter the project directory
cd accounting-app

# 2. Install dependencies and build
mvn install

# 3. Start the server (runs on port 8080)
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080`

## Running Tests

```bash
mvn test
```

All tests in `TESTPLAN.md` are covered:

| Test Case | Description                                          | Test Method                                          |
|-----------|------------------------------------------------------|------------------------------------------------------|
| TC-1.1    | View current balance                                 | `viewBalance_returnsInitialBalance`                  |
| TC-2.1    | Credit account with valid amount                     | `creditAccount_validAmount_increasesBalance`         |
| TC-2.2    | Credit account with zero amount                      | `creditAccount_zeroAmount_balanceUnchanged`          |
| TC-3.1    | Debit account with valid amount                      | `debitAccount_validAmount_decreasesBalance`          |
| TC-3.2    | Debit amount greater than balance                    | `debitAccount_amountExceedsBalance_throwsInsufficientFunds` |
| TC-3.3    | Debit account with zero amount                       | `debitAccount_zeroAmount_balanceUnchanged`           |

## Example API Usage

### View Balance
```bash
curl http://localhost:8080/api/account/balance
```
```json
{
  "balance": 1000.00,
  "message": "Current balance: 1000.00"
}
```

### Credit Account
```bash
curl -X POST http://localhost:8080/api/account/credit \
  -H "Content-Type: application/json" \
  -d '{"amount": 200.00}'
```
```json
{
  "newBalance": 1200.00,
  "message": "Amount credited. New balance: 1200.00"
}
```

### Debit Account
```bash
curl -X POST http://localhost:8080/api/account/debit \
  -H "Content-Type: application/json" \
  -d '{"amount": 300.00}'
```
```json
{
  "newBalance": 900.00,
  "message": "Amount debited. New balance: 900.00"
}
```

### Insufficient Funds (422)
```bash
curl -X POST http://localhost:8080/api/account/debit \
  -H "Content-Type: application/json" \
  -d '{"amount": 9999.00}'
```
```json
{
  "status": 422,
  "error": "Insufficient Funds",
  "message": "Insufficient funds for this debit. Current balance: 1000.00",
  "timestamp": "2024-01-01T12:00:00"
}
```

## Postman Collection

Import `api-endpoints.json` (at the project root) directly into Postman to get all pre-configured requests.

## Project Structure

```
accounting-app/
├── pom.xml
├── api-endpoints.json
├── .env.example
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/accounting/
    │   │   ├── AccountingAppApplication.java
    │   │   ├── controller/
    │   │   │   └── AccountController.java
    │   │   ├── data/
    │   │   │   └── DataStore.java
    │   │   ├── dto/
    │   │   │   ├── BalanceResponse.java
    │   │   │   ├── ErrorResponse.java
    │   │   │   ├── TransactionRequest.java
    │   │   │   └── TransactionResponse.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InsufficientFundsException.java
    │   │   │   └── InvalidAmountException.java
    │   │   └── service/
    │   │       └── AccountService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/accounting/
            ├── controller/
            │   └── AccountControllerTest.java
            └── service/
                └── AccountServiceTest.java
```