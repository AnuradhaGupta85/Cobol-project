# Indian Bank Account — Java Spring Boot Migration

This project is a complete migration of the original **COBOL `bank-account.cob`** program
into a production-ready **Java 17 / Spring Boot 3.2** REST API.

---

## COBOL → Spring Boot Mapping

| COBOL Paragraph   | REST Endpoint                              | Method |
|-------------------|--------------------------------------------|--------|
| `MAIN-PARA`       | `/api/accounts`                            | POST   |
| `DEPOSIT-PARA`    | `/api/accounts/{accountId}/deposit`        | POST   |
| `WITHDRAW-PARA`   | `/api/accounts/{accountId}/withdraw`       | POST   |
| `BALANCE-PARA`    | `/api/accounts/{accountId}/balance`        | GET    |
| *(extra)*         | `/api/accounts`                            | GET    |

All COBOL business rules are preserved exactly:

- **Account holder name** cannot be blank (was `IF WS-ACCOUNT-HOLDER = SPACES`)
- **Opening balance** must be greater than 0 (was `IF WS-BALANCE = 0`)
- **Deposit / Withdraw amount** must be greater than 0 (was `IF WS-AMOUNT = 0`)
- **Insufficient funds** check on withdrawal (was `IF WS-AMOUNT > WS-BALANCE`)

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+     |
| Maven| 3.8+    |

---

## Setup & Run

```bash
# 1. Clone / enter the project directory
cd bank-account

# 2. Build and install dependencies
mvn install

# 3. Run the application
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

---

## Running Tests

```bash
mvn test
```

---

## API Usage

### 1. Create an Account
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountHolder": "Shailesh", "openingBalance": 5000.00}'
```

**Response:**
```json
{
  "accountId": "d3f1c2b4-...",
  "accountHolder": "Shailesh",
  "balance": 5000.00,
  "message": "Hello, Shailesh! Your Account is Ready.",
  "status": "ACTIVE"
}
```

---

### 2. Deposit Money
```bash
curl -X POST http://localhost:8080/api/accounts/{accountId}/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount": 1500.00}'
```

**Response:**
```json
{
  "accountId": "d3f1c2b4-...",
  "accountHolder": "Shailesh",
  "amountProcessed": 1500.00,
  "newBalance": 6500.00,
  "transactionType": "DEPOSIT",
  "message": "DEPOSIT SUCCESSFUL!",
  "status": "SUCCESS"
}
```

---

### 3. Withdraw Money
```bash
curl -X POST http://localhost:8080/api/accounts/{accountId}/withdraw \
  -H "Content-Type: application/json" \
  -d '{"amount": 500.00}'
```

**Response (success):**
```json
{
  "accountId": "d3f1c2b4-...",
  "accountHolder": "Shailesh",
  "amountProcessed": 500.00,
  "newBalance": 6000.00,
  "transactionType": "WITHDRAWAL",
  "message": "WITHDRAWAL SUCCESSFUL!",
  "status": "SUCCESS"
}
```

**Response (insufficient funds — HTTP 400):**
```json
{
  "statusCode": 400,
  "error": "Insufficient Funds",
  "messages": ["Insufficient funds. Requested: Rs 99999.00, Available: Rs 6000.00"],
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 4. Check Balance
```bash
curl http://localhost:8080/api/accounts/{accountId}/balance
```

**Response:**
```json
{
  "accountId": "d3f1c2b4-...",
  "accountHolder": "Shailesh",
  "balance": 6000.00,
  "message": "ACCOUNT STATEMENT",
  "status": "ACTIVE"
}
```

---

### 5. List All Accounts
```bash
curl http://localhost:8080/api/accounts
```

---

## Postman Collection

Import **`api-endpoints.json`** directly into Postman:
1. Open Postman → **Import**
2. Select `api-endpoints.json`
3. Replace `REPLACE_WITH_ACCOUNT_ID` path variable with an actual ID from the Create Account response

---

## Project Structure

```
bank-account/
├── pom.xml
├── api-endpoints.json
├── .env.example
├── README.md
└── src/
    ├── main/
    │   ├── java/com/indianbank/bankaccount/
    │   │   ├── BankAccountApplication.java
    │   │   ├── controller/
    │   │   │   └── AccountController.java
    │   │   ├── service/
    │   │   │   └── AccountService.java
    │   │   ├── repository/
    │   │   │   └── AccountRepository.java
    │   │   ├── model/
    │   │   │   └── Account.java
    │   │   ├── dto/
    │   │   │   ├── CreateAccountRequest.java
    │   │   │   ├── TransactionRequest.java
    │   │   │   ├── AccountResponse.java
    │   │   │   ├── TransactionResponse.java
    │   │   │   └── ErrorResponse.java
    │   │   └── exception/
    │   │       ├── AccountNotFoundException.java
    │   │       ├── InsufficientFundsException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/indianbank/bankaccount/
            └── AccountServiceTest.java
```