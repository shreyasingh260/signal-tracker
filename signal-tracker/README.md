# 📈 Trading Signal Tracker

> A production-ready backend system for creating, tracking, and evaluating crypto trading signals in real-time using **Binance live prices**.

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-brightgreen?style=flat-square&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=flat-square&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-3.9-red?style=flat-square&logo=apachemaven)
![Tests](https://img.shields.io/badge/Tests-25%20Passing-success?style=flat-square&logo=junit5)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI%203.0-green?style=flat-square&logo=swagger)

---

## 🚀 What It Does

This application allows users to:

- **Create** BUY or SELL trading signals for any Binance trading pair
- **Track** signal status in real-time using Binance public APIs
- **Automatically evaluate** whether a signal has hit its target, stop loss, or expired
- **Calculate ROI** dynamically based on live market prices
- **Persist** all signal state changes consistently in PostgreSQL

---

## ✨ Features

| Feature | Description |
|--------|-------------|
| 🎯 Signal Creation | Create BUY/SELL signals with entry, stop loss, target, and expiry |
| 📡 Live Price Feed | Real-time prices from Binance public API (no API key needed) |
| 🔄 Auto Status Evaluation | Status updates on every fetch — TARGET_HIT, STOPLOSS_HIT, EXPIRED |
| 🔒 Final State Protection | Terminal states never transition again |
| 📊 ROI Calculation | Live ROI calculated to 2 decimal precision |
| ✅ Smart Validation | Full BUY/SELL price logic + time range validation |
| 🌐 REST API | Clean endpoints with proper HTTP status codes |
| 📖 Swagger UI | Interactive API documentation out of the box |
| 🧪 25 Unit Tests | Full coverage of validation, evaluation, and service logic |
| ⚡ Global Error Handling | Consistent error responses across all endpoints |

---

## 🏗️ Architecture

```
com.zuvomo.signal_tracker/
│
├── 🌐 controller/
│   └── SignalController.java        # REST API endpoints
│
├── ⚙️  service/
│   ├── SignalService.java           # Core business orchestration
│   ├── SignalValidatorService.java  # BUY/SELL price & time validation
│   └── SignalEvaluatorService.java  # Status evaluation & ROI logic
│
├── 📡 client/
│   └── BinanceClient.java          # Live price fetching via RestClient
│
├── 🗄️  repository/
│   └── SignalRepository.java       # JPA data access layer
│
├── 📦 entity/
│   └── Signal.java                 # JPA entity mapped to signals table
│
├── 📋 dto/
│   ├── SignalRequest.java          # Validated input DTO
│   └── SignalResponse.java         # Enriched output DTO with live data
│
├── 🔢 enums/
│   ├── Direction.java              # BUY | SELL
│   └── SignalStatus.java           # OPEN | TARGET_HIT | STOPLOSS_HIT | EXPIRED
│
├── ⚠️  exception/
│   ├── GlobalExceptionHandler.java # Centralized error handling
│   ├── ValidationException.java    # Business rule violations
│   └── SignalNotFoundException.java
│
└── 🔧 config/
    └── SwaggerConfig.java          # OpenAPI 3.0 configuration
```

---

## 📐 Business Logic

### Signal Validation

**BUY Signals**
```
stop_loss   < entry_price  ✅
target_price > entry_price  ✅
```

**SELL Signals**
```
stop_loss   > entry_price  ✅
target_price < entry_price  ✅
```

**Time Rules**
```
entry_time  → up to 24 hours in the past allowed
expiry_time → must always be after entry_time
```

---

### Status Evaluation Flow

```
                    ┌─────────────────┐
                    │   Fetch Signal  │
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │ Is status final?│ ──YES──► Return as-is
                    └────────┬────────┘
                             │ NO
                    ┌────────▼────────┐
                    │ Current > expiry│ ──YES──► EXPIRED
                    └────────┬────────┘
                             │ NO
              ┌──────────────▼──────────────┐
              │     Fetch Binance Price      │
              └──────────────┬──────────────┘
                             │
           ┌─────────────────┼─────────────────┐
           │                                   │
    ┌──────▼──────┐                    ┌───────▼──────┐
    │  BUY Signal │                    │ SELL Signal  │
    └──────┬──────┘                    └───────┬──────┘
           │                                   │
    price >= target ──► TARGET_HIT      price <= target ──► TARGET_HIT
    price <= stop   ──► STOPLOSS_HIT    price >= stop   ──► STOPLOSS_HIT
    else            ──► OPEN            else            ──► OPEN
```

---

### ROI Calculation

```
BUY  ROI = (currentPrice − entryPrice) / entryPrice × 100
SELL ROI = (entryPrice − currentPrice) / entryPrice × 100
```
> Returned with **2 decimal precision**

---

## 🔌 API Endpoints

### Base URL: `http://localhost:8080`

| Method | Endpoint | Description | Status Code |
|--------|----------|-------------|-------------|
| `POST` | `/api/signals` | Create a new trading signal | `201 Created` |
| `GET` | `/api/signals` | Get all signals with live status | `200 OK` |
| `GET` | `/api/signals/{id}` | Get signal by ID with live status | `200 OK` |
| `DELETE` | `/api/signals/{id}` | Delete a signal | `204 No Content` |
| `GET` | `/api/signals/{id}/status` | Get live status & ROI | `200 OK` |

---

### 📥 Sample Request — Create BUY Signal

```json
POST /api/signals
Content-Type: application/json

{
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 65000.00,
  "stopLoss": 63000.00,
  "targetPrice": 68000.00,
  "entryTime": "2026-06-27T10:00:00",
  "expiryTime": "2026-06-28T10:00:00"
}
```

### 📤 Sample Response

```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 65000.00,
  "stopLoss": 63000.00,
  "targetPrice": 68000.00,
  "entryTime": "2026-06-27T10:00:00",
  "expiryTime": "2026-06-28T10:00:00",
  "createdAt": "2026-06-27T12:00:00",
  "status": "OPEN",
  "currentPrice": 65842.50,
  "realizedRoi": 1.30
}
```

---

## 🗄️ Database Schema

```sql
CREATE TABLE signals (
    id            VARCHAR(255) PRIMARY KEY,
    symbol        VARCHAR(255) NOT NULL,
    direction     VARCHAR(10)  NOT NULL CHECK (direction IN ('BUY', 'SELL')),
    entry_price   NUMERIC(20,8) NOT NULL,
    stop_loss     NUMERIC(20,8) NOT NULL,
    target_price  NUMERIC(20,8) NOT NULL,
    entry_time    TIMESTAMP NOT NULL,
    expiry_time   TIMESTAMP NOT NULL,
    created_at    TIMESTAMP NOT NULL,
    status        VARCHAR(20) NOT NULL CHECK (status IN ('OPEN','TARGET_HIT','STOPLOSS_HIT','EXPIRED')),
    realized_roi  NUMERIC(10,2)
);
```

---

## ⚙️ Setup & Installation

### Prerequisites

- Java 17+
- PostgreSQL 14+
- Maven 3.9+

### Step 1 — Clone the Repository

```bash
git clone https://github.com/yourusername/signal-tracker.git
cd signal-tracker
```

### Step 2 — Create Database

```sql
CREATE DATABASE signal_tracker;
```

### Step 3 — Configure Properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/signal_tracker
spring.datasource.username=postgres
spring.datasource.password=yourpassword
```

### Step 4 — Run the Application

```bash
.\mvnw spring-boot:run
```

App starts at: `http://localhost:8080`

### Step 5 — View API Docs

```
http://localhost:8080/swagger-ui/index.html
```

---

## 🧪 Running Tests

```bash
.\mvnw test
```

### Test Coverage — 25 Tests

| Test Class | Tests | Covers |
|-----------|-------|--------|
| `SignalValidatorServiceTest` | 8 | BUY/SELL price rules, time validation |
| `SignalEvaluatorServiceTest` | 11 | Status transitions, final states, ROI |
| `SignalServiceTest` | 5 | Service layer with mocked dependencies |
| `SignalTrackerApplicationTests` | 1 | Spring context loads |

---

## 📡 External API Integration

Live prices are fetched from the **Binance Public API** — no authentication required:

```
GET https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT

Response: { "symbol": "BTCUSDT", "price": "65842.50000000" }
```

> If Binance is unreachable, the last known signal state is returned gracefully without throwing an error.

---

## 🛡️ Error Handling

| Scenario | HTTP Status | Response |
|----------|-------------|----------|
| Invalid BUY/SELL prices | `400 Bad Request` | `{ "error": "..." }` |
| Missing required fields | `400 Bad Request` | `{ "field": "message" }` |
| Signal not found | `404 Not Found` | `{ "error": "Signal not found with id: ..." }` |
| Server error | `500 Internal Server Error` | `{ "error": "Something went wrong" }` |

---

## 📁 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.3.0 |
| API Layer | Spring MVC |
| Data Layer | Spring Data JPA + Hibernate 6 |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation |
| HTTP Client | Spring RestClient |
| API Docs | Springdoc OpenAPI 2.5.0 |
| Testing | JUnit 5 + Mockito |
| Build Tool | Maven |

---

## 👨‍💻 Author

Built for **Zuvomo** backend evaluation assignment.

> Focused on correctness, clean architecture, and maintainable code.