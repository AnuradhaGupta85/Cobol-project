# Indian Bank Account System — Java Spring Boot

> **Migrated from COBOL** (`bank-account.cob`) to a production-ready Java 17 Spring Boot 3 REST API.

---

## Project Structure

```
bank-account/
├── pom.xml
├── api-endpoints.json                  ← Import into Postman
├── .env.example
├── README.md
└── src/
    ├── main/
    │   ├── java/com/indianbank/
    │   │   ├── BankAccountApplication.java
    │   │   ├── controller/
    │   │   │   └── BankController.java
    │   │   ├── service/
    │   │   │   └── BankService.java
    │   │   ├── store/
    │   │   │   └── AccountStore.java
    │   │   ├── model/
    │   │   │   ├── Account.java
    │   │   │   ├── request/
    │   │   │   │   ├── CreateAccountRequest.java
    │   │   │   │   └── TransactionRequest.java
    │   │   │   └── response/
    │   │   │       └── AccountResponse.java
    │   │   └── exception/
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/indianbank/
            └── BankServiceTest.java
```

---

## COBOL → Java Mapping

| COBOL Element | Java Equivalent |
|---|---|
| `WS-ACCOUNT-HOLDER` | `Account.accountHolder` |
| `WS-BALANCE` | `Account.balance` |
| `WS-AMOUNT` | `TransactionRequest.amount` |
| `MAIN-PARA` (account setup) | `POST /api/accounts` |
| `DEPOSIT-PARA` | `POST /api/accounts/{id}/deposit` |
| `WITHDRAW-PARA` | `POST /api/accounts/{id}/withdraw` |
| `BALANCE-PARA` | `GET  /api/accounts/{id}/balance` |

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 17+ |
| Maven | 3.8+ |

---

## Setup & Run

```bash
# 1. Clone / enter the project directory
cd bank-account

# 2. Build and install dependencies
mvn install

# 3. Start the server (runs on port 8080)
mvn spring-boot:run
```

The API is now live at: `http://localhost:8080`

---

## Running Tests

```bash
mvn test
```

---

## API Endpoints

### 1. Create Account — `POST /api/accounts`

**Equivalent COBOL step:** enter account holder name + opening balance.

**Request:**
```json
{
  "accountHolder": "Rahul Sharma",
  "openingBalance": 10000
}
```

**Success (201):**
```json
{
  "status": "SUCCESS",
  "message": "Hello, Rahul Sharma! Your Account is Ready.",
  "accountHolder": "Rahul Sharma",
  "balance": 10000,
  "amount": null
}
```
The response header `X-Account-Id` contains the generated account ID — copy it for subsequent calls.

**Errors:**

| Scenario | HTTP Status | status field |
|---|---|---|
| Blank name | 400 | ERROR |
| Balance = 0 or negative | 422 | ERROR |

---

### 2. Deposit — `POST /api/accounts/{accountId}/deposit`

**Request:**
```json
{ "amount": 5000 }
```

**Success (200):**
```json
{
  "status": "SUCCESS",
  "message": "DEPOSIT SUCCESSFUL!",
  "accountHolder": "Rahul Sharma",
  "balance": 15000,
  "amount": 5000
}
```

**Errors:**

| Scenario | HTTP Status | status field |
|---|---|---|
| Account not found | 404 | ERROR |
| Amount = 0 or negative | 422 | ERROR |

---

### 3. Withdraw — `POST /api/accounts/{accountId}/withdraw`

**Request:**
```json
{ "amount": 3000 }
```

**Success (200):**
```json
{
  "status": "SUCCESS",
  "message": "WITHDRAWAL SUCCESSFUL!",
  "accountHolder": "Priya Gupta",
  "balance": 5000,
  "amount": 3000
}
```

**Errors:**

| Scenario | HTTP Status | status field |
|---|---|---|
| Account not found | 404 | ERROR |
| Amount = 0 or negative | 422 | ERROR |
| Insufficient funds | 409 | FAILED |

---

### 4. Check Balance — `GET /api/accounts/{accountId}/balance`

**Success (200):**
```json
{
  "status": "SUCCESS",
  "message": "ACCOUNT STATEMENT — Status: ACTIVE",
  "accountHolder": "Amit Kumar",
  "balance": 20000,
  "amount": null
}
```

**Errors:**

| Scenario | HTTP Status | status field |
|---|---|---|
| Account not found | 404 | ERROR |

---

## Postman Collection

Import `api-endpoints.json` directly into Postman:

1. Open Postman → **Import** → select `api-endpoints.json`
2. Call **Create Account** first
3. Copy the `X-Account-Id` response header value
4. Set the Postman variable `{{accountId}}` to that value
5. Call Deposit, Withdraw, or Check Balance

---

## Validation Rules (mirror of COBOL)

| Field | Rule | HTTP Status |
|---|---|---|
| `accountHolder` | Cannot be blank | 400 |
| `openingBalance` | Must be > 0 | 422 |
| `amount` (deposit) | Must be > 0 | 422 |
| `amount` (withdraw) | Must be > 0 | 422 |
| `amount` (withdraw) | Must not exceed balance | 409 |