# Electricity Billing System (v2.0)

[![Java CI with Maven](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml/badge.svg)](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![FlatLaf](https://img.shields.io/badge/Desktop%20UI-FlatLaf%203.5-0f172a)
![Jakarta Servlet](https://img.shields.io/badge/Web-Jakarta%20Servlet%206.0-2563eb)
![Tests](https://img.shields.io/badge/JUnit%205-13%20Passing-15803d)

A full-stack **Electricity Billing & Payment Management System** built in **Java 17** featuring both a modernized **FlatLaf Swing Desktop Console** and an interactive **Jakarta Servlet Web Portal** backed by a shared **MySQL + DAO + Service** architecture.

---

## Key Highlights

* **Dual Interface, Single Backend:** Run as a native desktop console (`mvn compile exec:java`) or an embedded Tomcat web portal (`mvn compile exec:java -Pweb`) sharing the exact same DAO, billing, security, and payment services.
* **Modern Desktop UI (FlatLaf 3.5):** Dark-slate gradient splash screen, split-card authentication with password reveal, live sidebar KPI dashboard, vector iconography, status pill badges, and live-searchable tables across every screen.
* **Interactive Web Analytics Portal:** SaaS-style sidebar dashboard with KPI cards, an offline-safe **SVG Monthly Revenue & Consumption Bar Chart**, a **Collection Health Donut Chart**, instant filtering, and print/PDF receipts.
* **BCrypt Authentication & Session Security:** Zero plaintext passwords — all credentials are hashed with `jBCrypt` and protected in the web layer by `AuthFilter` (`401 Unauthorized` on unauthenticated `/api/*` requests).
* **Exact `BigDecimal` Tariff Engine:** Polymorphic `Billable` / `Bill` hierarchy supporting `Normal` and `Industrial` tariffs with itemized charge breakdowns and zero floating-point rounding drift.
* **Two-Step OTP Payment Verification & Audit Trail:** Payments start in `PENDING` state and only mark a bill `Paid` after OTP verification. Every `PENDING`, `FAILED`, `CANCELLED`, and `VERIFIED` attempt is logged with failure reasons and timestamps in `payment_attempt`.
* **Concurrency & Duplicate Protection:** Composite database uniqueness on `(meter_no, month)` verified under a 10-thread concurrency test (`DuplicateBillException` / HTTP `409 Conflict`).
* **Automated CI Pipeline:** 13 JUnit 5 unit, DAO, concurrency, and live embedded-Tomcat HTTP integration tests executed automatically on every push via GitHub Actions.

---

## Review 2 Engineering Upgrades (Before vs. After)

| Area | Before (Legacy) | After (v2.0) |
| :--- | :--- | :--- |
| **Build & Structure** | NetBeans Ant (`build.xml`), flat `src/` | Standard Maven project (`pom.xml`) with layered packages & GitHub Actions CI |
| **Password Security** | Plaintext passwords stored in MySQL | Salted **BCrypt** hashes (`PasswordHasher`) + session-guarded `AuthFilter` |
| **Credentials** | Hardcoded DB credentials in repo | Externalized `db.properties` (git-ignored) + `db.properties.example` template |
| **Financial Math & Schema** | `VARCHAR` amounts & `double` math | `INT` units, `DECIMAL(10,2)` bills, `BigDecimal` calculations (`MoneyUtil`) |
| **Payment Workflow** | Direct update to `Paid` without check | 2-step OTP verification (`initiate` -> `verify`/`fail`/`cancel`) + full audit table |
| **Duplicate Billing** | Allowed duplicate monthly bills | Enforced `(meter_no, month)` constraint + 10-thread concurrency test |
| **Web Layer** | Desktop-only Swing app | Embedded Tomcat 10.1 + 4 Jakarta Servlets + interactive analytics portal |
| **Desktop UI & Receipts** | Basic AWT `Choice`, unprintable bills | FlatLaf 3.5 sidebar KPI dashboard + itemized printable/PDF receipts |

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Build** | Java 17, Apache Maven |
| **Desktop GUI** | Java Swing, FlatLaf `3.5.4`, `SwingWorker` (`BackgroundTask`) |
| **Web & REST API** | Embedded Apache Tomcat `10.1.34` (Jakarta Servlet 6.0), Gson `2.11.0`, Vanilla HTML/CSS/SVG |
| **Database** | MySQL 8.0 (`mysql-connector-j 8.4.0`), H2 `2.3.232` (in-memory test DB) |
| **Security** | `jBCrypt 0.4`, `PreparedStatement` parameterized queries, Servlet `HttpSession` + `AuthFilter` |
| **Testing & CI** | JUnit Jupiter `5.11.3`, Java `HttpClient` integration tests, GitHub Actions |

---

## Project Architecture

```text
Electricity-Billing-System/
|-- .github/workflows/maven.yml          # GitHub Actions CI (runs mvn clean test on push)
|-- ebs_schema.sql                       # Normalized MySQL schema + seeded BCrypt admin & tariffs
|-- pom.xml                              # Maven dependencies, desktop & web exec profiles
|-- src/main/
|   |-- java/electricity/billing/system/
|   |   |-- billing/                     # Billable, Bill, NormalBill, IndustrialBill, BillFactory
|   |   |-- dao/                         # GenericDAO, BillDAO, CustomerDAO, MeterDAO, LoginDAO, PaymentDAO, TaxDAO
|   |   |-- db/                          # DBConnection (reads db.properties / env / test H2)
|   |   |-- exception/                   # EBSException hierarchy (Auth, Database, DuplicateBill, Payment, Validation)
|   |   |-- model/                       # Person, Admin, Customer, Meter, BillKey, BillRecord, TaxRate, PaymentAttempt
|   |   |-- security/                    # PasswordHasher (BCrypt)
|   |   |-- service/                     # BillingService, PaymentService, MeterNumberGenerator
|   |   |-- ui/                          # UiTheme (FlatLaf setup, design tokens, vector icons, pill badge renderer)
|   |   |-- util/                        # BackgroundTask, MoneyUtil, Months, TableModelBuilder, Validator, MessageUtil
|   |   |-- web/                         # WebServerLauncher, AuthFilter, AuthServlet, CustomerServlet, BillServlet, PaymentServlet
|   |   `-- *.java                       # Swing UI frames (Splash, Login, Signup, Project, NewCustomer, MeterInfo,
|   |                                    #   CalculateBill, GenerateBill, PayBill, Paytm, PaymentHistory, etc.)
|   |-- resources/
|   |   |-- db.properties.example        # Safe configuration template
|   |   `-- icon/                        # Legacy bundled icon assets
|   `-- webapp/
|       |-- WEB-INF/web.xml              # Servlet 6.0 & AuthFilter deployment descriptor
|       `-- index.html                   # Interactive Web Portal with SVG Revenue/Units & Donut charts
`-- src/test/java/electricity/billing/system/
    |-- TestDatabaseHelper.java          # Isolated H2 schema bootstrapper
    |-- billing/BillCalculationAndTariffTest.java
    |-- dao/DuplicatePreventionAndTransactionTest.java
    |-- security/PasswordHasherTest.java
    |-- service/BillingConcurrencyTest.java
    `-- web/ServletApiIntegrationTest.java
```

---

## Database Schema Overview

* **`login`** — Stores `username`, BCrypt `password_hash`, `role` (`Admin` / `Customer`), and linked `meter_no`.
* **`customer`** — Consumer profile (`meter_no` PK, name, address, city, state, email, phone).
* **`meter_info`** — Hardware & tariff metadata (`meter_no` FK, location, meter type, phase code, `bill_type`, billing cycle days).
* **`tax`** — Configurable tariff rates (`cost_per_unit`, `meter_rent`, `service_charge`, `service_tax`, `swacch_bharat_cess`, `fixed_tax`).
* **`bill`** — Monthly bills with composite uniqueness on `(meter_no, month)`, `INT` units, `DECIMAL(10,2)` total, and `Paid` / `Not Paid` status.
* **`payment_attempt`** — Full payment audit trail storing `transaction_ref`, amount, method, OTP verification code, status (`PENDING`, `VERIFIED`, `FAILED`, `CANCELLED`), `failure_reason`, `attempted_at`, and `verified_at`.

---

## Jakarta Servlet API Endpoints

All `/api/*` routes (except `/api/auth/login`) are protected by `AuthFilter` and return JSON.

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Public | Serves the interactive Web Dashboard (`index.html`) |
| `POST` | `/api/auth/login` | Public | Authenticates Admin/Customer via BCrypt and creates `HttpSession` |
| `POST` | `/api/auth/logout` | Authenticated | Invalidates the current session |
| `GET` | `/api/customers` | Authenticated | Lists all customers (Admin) or own profile (Customer) |
| `POST` | `/api/customers` | Admin | Registers a customer, generates a unique 6-digit meter, and saves meter config |
| `GET` | `/api/bills` | Authenticated | Lists monthly bills (supports `?meterNo=` filter for Admin) |
| `GET` | `/api/bills/receipt` | Authenticated | Returns full itemized bill breakdown, customer, meter, and verified payment receipt |
| `POST` | `/api/bills` | Admin | Generates a monthly bill (`201 Created`, or `409 Conflict` if duplicate) |
| `GET` | `/api/payments` | Authenticated | Returns payment verification audit trail |
| `POST` | `/api/payments/initiate` | Authenticated | Creates a `PENDING` payment attempt with a 6-digit OTP code |
| `POST` | `/api/payments/verify` | Authenticated | Verifies OTP and atomically marks bill `Paid` (or logs `FAILED` on mismatch) |
| `POST` | `/api/payments/fail` | Authenticated | Records a simulated gateway decline without marking the bill `Paid` |
| `POST` | `/api/payments/cancel` | Authenticated | Marks a pending payment attempt as `CANCELLED` |

---

## Setup & Running Locally

### Prerequisites
* **JDK 17+**
* **Apache Maven 3.9+**
* **MySQL Server 8.0+**

### 1. Initialize the MySQL Database
```sql
SOURCE ebs_schema.sql;
```

### 2. Configure Database Credentials
Copy `src/main/resources/db.properties.example` to `db.properties` in the project root and set your local MySQL password:
```properties
db.url=jdbc:mysql://localhost:3306/ebs?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```
*(Alternatively, set `EBS_DB_URL`, `EBS_DB_USER`, and `EBS_DB_PASSWORD` environment variables.)*

### 3. Run Automated JUnit 5 Tests (No MySQL Required — Uses In-Memory H2)
```bash
mvn clean test
```

### 4. Launch the Desktop Application (FlatLaf Swing Console)
```bash
mvn compile exec:java
```

### 5. Launch the Web Portal (Embedded Tomcat on Port 8080)
```bash
mvn compile exec:java -Pweb
```
Open **`http://localhost:8080`** in your browser.

### Default Admin Credentials
* **Username:** `admin`
* **Password:** `Admin@123`
* **Role:** `Admin`

> **Customer Signup Flow:** First register a new customer as Admin (**New Customer -> Meter Setup**) to generate their 6-digit meter number. The customer can then activate their login credentials via **Create Account -> Customer** using that meter number.

---

## Automated Test Suite (13 Tests Passing)

| Test Class | Tests | What It Verifies |
| :--- | :---: | :--- |
| `BillCalculationAndTariffTest` | 3 | Exact `BigDecimal` Normal & Industrial tariff math and itemized breakdown |
| `DuplicatePreventionAndTransactionTest` | 3 | Duplicate bill rejection, OTP mismatch keeps bill `Not Paid`, valid OTP marks `Paid` |
| `PasswordHasherTest` | 1 | BCrypt salting, hash format, and positive/negative password verification |
| `BillingConcurrencyTest` | 1 | 10 concurrent threads racing on the same `(meter, month)` — exactly 1 succeeds, 9 hit `DuplicateBillException` |
| `ServletApiIntegrationTest` | 5 | Live Embedded Tomcat HTTP tests for `401` AuthFilter, customer/bill creation, `409` duplicate check, receipt API, OTP payment flow, and logout |