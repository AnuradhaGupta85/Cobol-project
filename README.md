# Indian Bank — Spring Boot REST API

A Java Spring Boot REST API that faithfully reproduces the business logic of the original COBOL bank-account program.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.0 |
| Build tool | Maven |
| Testing | JUnit 5 (Spring Boot Test) |

---

## Project Structure

```
indian-bank/
├── pom.xml
├── api-endpoints.json          ← Postman Collection (import directly)
├── README.md
└── src/
    ├── main/
    │   ├── java/com/indianbank/
    │   │   ├── IndianBankApplication.java
    │   │   ├── controller/
    │   │   │   └── BankController.java
    │   │   ├── service/
    │   │   │   └── BankService.java
    │   │   ├── model/
    │   │   │   ├── AccountRequest.java
    │   │   │   └── AccountResponse.java
    │   │   └── exception/
    │   │       ├── BankException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/indianbank/
            └── IndianBankApplicationTests.java
```

---

## Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+

### 1 — Clone / unzip the project

```bash
cd indian-bank
```

### 2 — Build

```bash
mvn install
```

### 3 — Run

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**

---

## API Reference

### POST `/api/bank/transaction`

Single endpoint that handles all three banking operations controlled by the `choice` field.

| `choice` | Operation |
|---|---|
| `1` | Deposit |
| `2` | Withdraw |
| `3` | Balance Check |

#### Request Body

```json
{
  "accountHolderName": "string  (required, non-blank)",
  "openingBalance":    "number  (required, > 0)",
  "choice":            "integer (required, 1 | 2 | 3)",
  "amount":            "number  (required for choice 1 and 2, omit for 3)"
}
```

#### Response Fields

```json
{
  "success":           true,
  "operation":         "DEPOSIT | WITHDRAW | BALANCE_CHECK",
  "accountHolderName": "Rahul Sharma",
  "openingBalance":    10000.0,
  "transactionAmount": 5000.0,
  "newBalance":        15000.0,
  "status":            "ACTIVE | FAILED",
  "message":           "Deposit successful",
  "formattedOutput":   "<exact COBOL-style terminal output>"
}
```

---

## Example Requests & Responses

### Example 1 — Deposit

```bash
curl -X POST http://localhost:8080/api/bank/transaction \
     -H "Content-Type: application/json" \
     -d '{
           "accountHolderName": "Rahul Sharma",
           "openingBalance": 10000,
           "choice": 1,
           "amount": 5000
         }'
```

**Response 200 OK**
```json
{
  "success": true,
  "operation": "DEPOSIT",
  "accountHolderName": "Rahul Sharma",
  "openingBalance": 10000.0,
  "transactionAmount": 5000.0,
  "newBalance": 15000.0,
  "status": "ACTIVE",
  "message": "Deposit successful",
  "formattedOutput": "Hello, Rahul Sharma!\n====================================\n  DEPOSIT SUCCESSFUL!\n------------------------------------\n  Account Holder : Rahul Sharma\n  Amount Deposited: Rs 5000.00\n  New Balance    : Rs 15000.00\n===================================="
}
```

---

### Example 2 — Withdraw

```bash
curl -X POST http://localhost:8080/api/bank/transaction \
     -H "Content-Type: application/json" \
     -d '{
           "accountHolderName": "Priya Gupta",
           "openingBalance": 8000,
           "choice": 2,
           "amount": 3000
         }'
```

**Response 200 OK**

---

### Example 3 — Balance Check

```bash
curl -X POST http://localhost:8080/api/bank/transaction \
     -H "Content-Type: application/json" \
     -d '{
           "accountHolderName": "Amit Kumar",
           "openingBalance": 20000,
           "choice": 3
         }'
```

**Response 200 OK**

---

### Example 4 — Insufficient Funds

```bash
curl -X POST http://localhost:8080/api/bank/transaction \
     -H "Content-Type: application/json" \
     -d '{
           "accountHolderName": "Sana Khan",
           "openingBalance": 2000,
           "choice": 2,
           "amount": 9000
         }'
```

**Response 422 Unprocessable Entity**

---

## Validation Rules

| Field | Rule | HTTP Status | Error Code |
|---|---|---|---|
| `accountHolderName` | Cannot be blank | 400 | `INVALID_NAME` |
| `openingBalance` | Must be > 0 | 400 | `INVALID_OPENING_BALANCE` |
| `choice` | Must be 1, 2, or 3 | 400 | `INVALID_CHOICE` |
| `amount` | Must be > 0 (for Deposit/Withdraw) | 400 | `INVALID_AMOUNT` |

---

## Running Tests

```bash
mvn test
```

All 8 test cases cover the four COBOL example scenarios plus all four validation rules.

---

## Postman Collection

Import `api-endpoints.json` directly into Postman:

1. Open Postman
2. Click **Import**
3. Select `api-endpoints.json`
4. All 8 requests will be loaded and ready to fire against `http://localhost:8080`