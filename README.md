# Indian Bank Account Service — Java Spring Boot

A complete migration of the original COBOL `bank-account.cob` program into a
production-ready Java 17 + Spring Boot 3 REST API.

---

## COBOL → REST Mapping

| COBOL Paragraph   | HTTP Endpoint                              | Method |
|-------------------|--------------------------------------------|--------|
| `MAIN-PARA`       | `/api/accounts`                            | POST   |
| `DEPOSIT-PARA`    | `/api/accounts/{accountId}/deposit`        | POST   |
| `WITHDRAW-PARA`   | `/api/accounts/{accountId}/withdraw`       | POST   |
| `BALANCE-PARA`    | `/api/accounts/{accountId}/balance`        | GET    |

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+     |
| Maven | 3.8+   |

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

The API is available at: `http://localhost:8080`

---

## Running Tests

```bash
mvn test
```

---

## API Reference

### 1. Create Account

**POST** `/api/accounts`

Mirrors COBOL `MAIN-PARA` — accepts the account holder name and opening balance,
validates them, and returns the new `accountId` (use this in subsequent requests).

**Request body:**
```json
{
  "accountHolderName": "Rahul Sharma",
  "openingBalance": 10000.00
}
```

**201 Created — success:**
```json
{
  "accountId": "3f8e2b1a-...",
  "accountHolder": "Rahul Sharma",
  "balance": 10000.00,
  "message": "Hello, Rahul Sharma! Your Account is Ready."
}
```

**422 Unprocessable Entity — blank name:**
```json
{
  "statusCode": 422,
  "error": "Invalid Input",
  "messages": ["Name cannot be blank! Please try again."],
  "timestamp": "2024-01-15T10:30:00"
}
```

**422 Unprocessable Entity — zero opening balance:**
```json
{
  "statusCode": 422,
  "error": "Invalid Input",
  "messages": ["Opening Balance cannot be 0! Please try again."],
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 2. Deposit Money

**POST** `/api/accounts/{accountId}/deposit`

Mirrors COBOL `DEPOSIT-PARA` — adds the given amount to the account balance.

**Request body:**
```json
{
  "amount": 5000.00
}
```

**200 OK — success:**
```json
{
  "status": "DEPOSIT SUCCESSFUL",
  "accountHolder": "Rahul Sharma",
  "amountDeposited": 5000.00,
  "newBalance": 15000.00,
  "message": "Deposit of Rs 5000.00 completed successfully."
}
```

**422 Unprocessable Entity — zero amount:**
```json
{
  "statusCode": 422,
  "error": "Invalid Input",
  "messages": ["Amount cannot be 0 or blank! Please enter a valid amount."],
  "timestamp": "2024-01-15T10:30:00"
}
```

**404 Not Found — invalid accountId:**
```json
{
  "statusCode": 404,
  "error": "Account Not Found",
  "messages": ["Account not found for ID: <id>"],
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 3. Withdraw Money

**POST** `/api/accounts/{accountId}/withdraw`

Mirrors COBOL `WITHDRAW-PARA` — subtracts the amount; returns 422 with
`"Insufficient Funds!"` when the requested amount exceeds the balance.

**Request body:**
```json
{
  "amount": 3000.00
}
```

**200 OK — success:**
```json
{
  "status": "WITHDRAWAL SUCCESSFUL",
  "accountHolder": "Priya Gupta",
  "amountRequested": 3000.00,
  "amountWithdrawn": 3000.00,
  "newBalance": 5000.00,
  "message": "Withdrawal of Rs 3000.00 completed successfully."
}
```

**422 Unprocessable Entity — insufficient funds:**
```json
{
  "status": "TRANSACTION FAILED",
  "accountHolder": "Sana Khan",
  "amountRequested": 9000.00,
  "availableBalance": 2000.00,
  "message": "[X] TRANSACTION FAILED!",
  "reason": "Insufficient Funds!"
}
```

---

### 4. Check Balance

**GET** `/api/accounts/{accountId}/balance`

Mirrors COBOL `BALANCE-PARA` — returns account holder name, current balance, and status.

**200 OK:**
```json
{
  "accountHolder": "Amit Kumar",
  "currentBalance": 20000.00,
  "accountStatus": "ACTIVE",
  "message": "Account Statement for Amit Kumar"
}
```

---

## Postman Collection

Import `api-endpoints.json` (at the project root) directly into Postman.

**Quick workflow:**
1. Call **Create Account** → copy the `accountId` from the response.
2. Set the `accountId` path variable in Deposit / Withdraw / Balance requests.
3. Run your operations.

---

## Project Structure

```
bank-account/
├── pom.xml
├── api-endpoints.json          ← Postman collection (import directly)
├── .env.example
├── README.md
└── src/
    ├── main/
    │   ├── java/com/indianbank/
    │   │   ├── BankAccountApplication.java        ← Spring Boot entry point
    │   │   ├── controller/
    │   │   │   └── BankAccountController.java     ← REST endpoints
    │   │   ├── service/
    │   │   │   └── BankAccountService.java        ← Business logic (COBOL paragraphs)
    │   │   ├── store/
    │   │   │   └── AccountStore.java              ← In-memory account state
    │   │   ├── model/
    │   │   │   └── Account.java                  ← Account entity
    │   │   ├── dto/
    │   │   │   ├── CreateAccountRequest.java
    │   │   │   ├── CreateAccountResponse.java
    │   │   │   ├── DepositRequest.java
    │   │   │   ├── DepositResponse.java
    │   │   │   ├── WithdrawRequest.java
    │   │   │   ├── WithdrawResponse.java
    │   │   │   ├── BalanceResponse.java
    │   │   │   └── ErrorResponse.java
    │   │   └── exception/
    │   │       ├── AccountNotFoundException.java
    │   │       ├── InsufficientFundsException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/indianbank/service/
            └── BankAccountServiceTest.java        ← Unit tests for all COBOL scenarios
```

---

## Validation Rules (same as COBOL)

| Field                  | Rule                        | HTTP Status | Error Message                              |
|------------------------|-----------------------------|-------------|--------------------------------------------|
| `accountHolderName`    | Cannot be blank             | 422         | `Name cannot be blank! Please try again.` |
| `openingBalance`       | Must be > 0                 | 422         | `Opening Balance cannot be 0! Please try again.` |
| Deposit/Withdraw `amount` | Must be > 0              | 422         | `Amount cannot be 0 or blank! Please enter a valid amount.` |
| Withdraw `amount`      | Must be ≤ current balance   | 422         | `Insufficient Funds!`                      |
| `accountId` (path)     | Must exist in store         | 404         | `Account not found for ID: <id>`           |