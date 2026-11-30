# Electricity Billing System (v2.0)

[![Java CI with Maven](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml/badge.svg)](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Maven](https://img.shields.io/badge/Build-Apache%20Maven-blue)
![FlatLaf](https://img.shields.io/badge/Desktop%20UI-FlatLaf%203.5.4-0f172a)
![Jakarta Servlet](https://img.shields.io/badge/Web-Jakarta%20Servlet%206.0-2563eb)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-00758f)
![Tests](https://img.shields.io/badge/JUnit%205-13%20Passing-15803d)

A full-stack, role-based **Electricity Billing & Payment Management System** built in **Java 17**. Version 2.0 delivers **two complete interfaces** — a modernized **FlatLaf Swing Desktop Console** and an interactive **Jakarta Servlet Web Portal** — powered by a single shared **Service, DAO, Security, and MySQL** backend.

---

## Table of Contents

1. [Project Team](#project-team-galgotias-university)
2. [Review 1 Feedback — Detailed 8/8 Resolution](#review-1-feedback--detailed-88-resolution)
3. [Review 2 Marking Rubric Coverage](#review-2-marking-rubric-coverage)
4. [System Architecture & Design Patterns](#system-architecture--design-patterns)
5. [Billing & Tariff Calculation Engine](#billing--tariff-calculation-engine)
6. [Database Schema (`ebs_schema.sql`)](#database-schema-ebs_schemasql)
7. [Jakarta Servlet REST API Reference](#jakarta-servlet-rest-api-reference)
8. [Security, Concurrency & Transaction Safety](#security-concurrency--transaction-safety)
9. [Project Directory Structure](#project-directory-structure)
10. [Setup, Configuration & Running Locally](#setup-configuration--running-locally)
11. [Automated JUnit 5 Test Suite & CI](#automated-junit-5-test-suite--ci)
12. [Troubleshooting](#troubleshooting)

---

## Project Team (Galgotias University)

| Name | Admission / Roll Number | Primary Modules & Contributions |
| :--- | :--- | :--- |
| **Rahul Pratap Singh** | `25SCSE1010427` | System Architecture, Maven Migration, FlatLaf Desktop UI (`UiTheme`), Jakarta Servlet Web Layer & GitHub Actions CI |
| **Pawanee Srivastava** | `25SCSE1010457` | `BigDecimal` Billing & Tariff Engine (`Bill`, `NormalBill`, `IndustrialBill`), Printable Itemized Receipts & Input Validation |
| **Aman Ishwar** | `25SCSE1010411` | MySQL Schema Normalization, Generic DAO Layer, BCrypt Password Hashing (`PasswordHasher`) & 2-Step OTP Payment Workflow |
| **Ritika Singh** | `25SCSE1010466` | JUnit 5 Unit/DAO/Concurrency/Servlet Integration Test Suite, In-Memory H2 Test Harness & Project Documentation |

---

## Review 1 Feedback — Detailed 8/8 Resolution

Every single issue raised in Review 1 has been engineered, tested, and verified in v2.0:

| # | Review 1 Comment | Before (Legacy v1) | How It Was Fixed in v2.0 | Verification Proof |
| :---: | :--- | :--- | :--- | :--- |
| **1** | Do not mark bills as paid until payment is verified | Clicking Pay immediately updated `bill.status = 'Paid'` without verification. | Implemented a 2-step OTP workflow in `PaymentService` (`initiatePayment` -> `verifyPayment` / `failPayment` / `cancelPayment`). Bills remain `Not Paid` on wrong OTP, decline, or cancellation. | `DuplicatePreventionAndTransactionTest` & `ServletApiIntegrationTest` |
| **2** | Replace plaintext passwords with BCrypt or Argon2id | Plaintext passwords stored in `login.password`. | Added `PasswordHasher` using `jBCrypt 0.4`. All Admin and Customer passwords are salted and stored as `$2a$...` hashes in `login.password_hash`. | `PasswordHasherTest` + MySQL `login` table |
| **3** | Enforce uniqueness on meter/month bill combinations | Duplicate bills for the same `(meter_no, month)` could be inserted. | Added composite `UNIQUE (meter_no, month)` constraint in `ebs_schema.sql`, synchronized `BillingService`, custom `DuplicateBillException`, and HTTP `409 Conflict`. | `BillingConcurrencyTest` (10 threads -> 1 created, 9 blocked) |
| **4** | Store usage as integers and monetary values as `DECIMAL`, using `BigDecimal` in Java | Units and bill totals stored as `VARCHAR` and calculated with `double`. | Migrated `bill.units` to `INT` and `bill.totalbill` to `DECIMAL(10,2)`. Refactored `Bill`, `NormalBill`, `IndustrialBill`, `TaxRate`, and `MoneyUtil` to use `BigDecimal`. | `BillCalculationAndTariffTest` (exact `BigDecimal` assertions) |
| **5** | Remove database passwords from committed configuration | Hardcoded DB credentials committed in `src/db.properties`. | Removed committed credentials, added `db.properties` to `.gitignore`, provided safe `src/main/resources/db.properties.example`, and added `EBS_DB_*` env var fallback in `DBConnection`. | `git status` & `.gitignore` verification |
| **6** | Replace machine-specific JAR paths with portable build dependencies | NetBeans Ant (`build.xml`) with local `.jar` file paths. | Migrated to standard **Apache Maven (`pom.xml`)** with central dependencies (`mysql-connector-j`, `jbcrypt`, `flatlaf`, `tomcat-embed-core`, `gson`, `junit-jupiter`, `h2`). | `mvn clean test` runs cleanly on GitHub Actions Linux runners |
| **7** | Test bill calculations, tariff selection, duplicate prevention, and transaction rollback | No automated tests. | Built a **13-test JUnit 5 suite** using an isolated in-memory H2 database (`TestDatabaseHelper`) covering tariffs, duplicates, rollback/OTP failures, concurrency, and Servlet HTTP endpoints. | `Tests run: 13, Failures: 0, Errors: 0` |
| **8** | Store payment attempts, verification status, and timestamps | No payment history or audit trail. | Created `payment_attempt` table (`transaction_ref`, `amount`, `payment_method`, `verification_code`, `status`, `failure_reason`, `attempted_at`, `verified_at`) + Swing & Web Audit Log screens. | `PaymentHistory` (Swing) & `/api/payments` (Web) |

---

## Review 2 Marking Rubric Coverage

### Java GUI Based Projects Rubric
* **Servlet Implementation (10 Marks):** Embedded Apache Tomcat `10.1.34` (`WebServerLauncher`), `WEB-INF/web.xml` deployment descriptor, session-guard `AuthFilter`, and 4 JSON REST Servlets (`AuthServlet`, `CustomerServlet`, `BillServlet`, `PaymentServlet`) serving an interactive web dashboard (`index.html`).
* **Code Quality & Execution (5 Marks):** Clean layered architecture (`model`, `billing`, `dao`, `service`, `security`, `ui`, `web`, `exception`, `util`), parameterized `PreparedStatement` queries everywhere, non-blocking `SwingWorker` (`BackgroundTask`) UI updates, and clean exception handling.
* **Innovation / Extra Effort (2 Marks):** FlatLaf `3.5.4` UI modernization with custom `Graphics2D` vector icons and status pill badges, offline-safe interactive **SVG Monthly Revenue/Units Bar Chart** and **Collection Health Donut Chart**, printable/PDF itemized receipts, 10-thread concurrency testing, and **GitHub Actions CI**.

### Java Web Based Projects Rubric
* **Code Quality & Testing (10 Marks):** 13 automated JUnit 5 tests including 5 live Embedded Tomcat `HttpClient` integration tests (`ServletApiIntegrationTest`) verifying `401` auth guards, `201` creation, `409` duplicate blocking, receipt breakdown, OTP verification, and session logout.
* **Teamwork & Collaboration (5 Marks):** Modular separation of concerns across all 4 team members, public GitHub repository with clean commit history and automated CI badge.
* **Innovation / Extra Effort (2 Marks):** Dual Desktop + Web interfaces sharing one backend, interactive client-side SVG analytics (zero external CDN dependency), and two-step OTP payment audit logging.

---

## System Architecture & Design Patterns

```text
+-----------------------------------+      +-----------------------------------+
|   Desktop UI (FlatLaf 3.5 Swing)  |      |   Web Portal (HTML / CSS / SVG)   |
|  Splash, Login, Project Dashboard |      |  index.html (Charts + Modals)     |
+-----------------+-----------------+      +-----------------+-----------------+
                  |                                          | HTTP / JSON
                  | BackgroundTask (SwingWorker)             v
                  |                        +-----------------------------------+
                  |                        |  Embedded Tomcat 10.1 (Servlet 6) |
                  |                        |  AuthFilter + 4 REST Servlets     |
                  |                        +-----------------+-----------------+
                  +---------------------+--------------------+
                                        v
+------------------------------------------------------------------------------+
|                            Service & Security Layer                          |
|  BillingService  |  PaymentService (OTP)  |  MeterNumberGenerator  | BCrypt  |
+---------------------------------------+--------------------------------------+
                                        v
+------------------------------------------------------------------------------+
|                          DAO Layer (GenericDAO<T, K>)                        |
|  CustomerDAO | MeterDAO | BillDAO | LoginDAO | PaymentDAO | TaxDAO (JDBC)    |
+---------------------------------------+--------------------------------------+
                                        v
+------------------------------------------------------------------------------+
|                 MySQL 8.0 (Production)  /  H2 In-Memory (JUnit)              |
+------------------------------------------------------------------------------+
```

### OOP & Design Patterns Applied
* **Inheritance & Abstraction:** `Person` (abstract) -> `Admin`, `Customer`; `Bill` (abstract implementing `Billable`) -> `NormalBill`, `IndustrialBill`.
* **Runtime Polymorphism & Factory Pattern:** `BillFactory.create(...)` selects `NormalBill` or `IndustrialBill` dynamically based on `meter_info.bill_type`.
* **Generic DAO Pattern:** `GenericDAO<T, K>` standardizes CRUD contracts across all 6 database tables.
* **Singleton Pattern:** Thread-safe `DBConnection.getInstance()` manages configuration loading and JDBC connections.
* **Custom Exception Hierarchy:** `EBSException` base class with specialized `AuthenticationException`, `DatabaseException`, `DuplicateBillException`, `PaymentException`, and `ValidationException`.

---

## Billing & Tariff Calculation Engine

All financial calculations use `java.math.BigDecimal` with `RoundingMode.HALF_UP` (`MoneyUtil`) to eliminate floating-point drift.

### Formula
* **Normal Tariff:** `Energy Charge = units * cost_per_unit`
* **Industrial Tariff:** `Energy Charge = (units * cost_per_unit) + 20% Industrial Surcharge`
* **Total Payable:** `Energy Charge + Meter Rent + Service Charge + Service Tax + Swacch Bharat Cess + Fixed Tax`

### Worked Example (100 Units, Default Tax Rates)

| Charge Component | Normal Tariff | Industrial Tariff (+20%) |
| :--- | :---: | :---: |
| Energy Charge (`100 * 9.00`) | `Rs 900.00` | `Rs 900.00` |
| Industrial Surcharge (`20%`) | `Rs 0.00` | `Rs 180.00` |
| Fixed & Tax Charges (Meter Rent + Service + Taxes) | `Rs 150.00` | `Rs 150.00` |
| **Total Payable** | **`Rs 1,050.00`** | **`Rs 1,230.00`** |

---

## Database Schema (`ebs_schema.sql`)

All core tables are normalized and linked by `meter_no`.

| Table | Key Columns & Data Types | Purpose & Constraints |
| :--- | :--- | :--- |
| **`login`** | `id` (PK), `meter_no`, `username` (UNIQUE), `name`, `password_hash` (VARCHAR 100), `role` (`Admin`/`Customer`) | Stores salted BCrypt password hashes and role-based access control |
| **`customer`** | `meter_no` (PK), `name`, `address`, `city`, `state`, `email`, `phone` | Stores registered consumer contact & address details |
| **`meter_info`** | `meter_no` (PK/FK), `meter_location`, `meter_type`, `phase_code`, `bill_type` (`Normal`/`Industrial`), `days` (`INT`) | Stores meter hardware specs and tariff classification |
| **`tax`** | `cost_per_unit`, `meter_rent`, `service_charge`, `service_tax`, `swacch_bharat_cess`, `fixed_tax` (`DECIMAL(10,2)`) | Configurable tariff rate sheet |
| **`bill`** | `meter_no`, `month`, `units` (`INT`), `totalbill` (`DECIMAL(10,2)`), `status` (`Paid`/`Not Paid`) | Monthly bills with **composite `UNIQUE (meter_no, month)`** |
| **`payment_attempt`** | `transaction_ref` (PK), `meter_no`, `month`, `amount` (`DECIMAL(10,2)`), `payment_method`, `verification_code`, `status` (`PENDING`/`VERIFIED`/`FAILED`/`CANCELLED`), `failure_reason`, `attempted_at`, `verified_at` | Complete payment verification audit trail |

---

## Jakarta Servlet REST API Reference

All `/api/*` endpoints (except `/api/auth/login`) are guarded by `AuthFilter` and return `401 Unauthorized` JSON if no valid `HttpSession` exists.

| Method | Endpoint | Access | Request Parameters / Query | Responses |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | Public | — | `200` Interactive HTML/SVG Web Portal |
| `POST` | `/api/auth/login` | Public | `username`, `password`, `role` | `200` Session created / `401` Invalid credentials |
| `POST` | `/api/auth/logout` | Authenticated | — | `200` Session invalidated |
| `GET` | `/api/customers` | Authenticated | — | `200` JSON list (all for Admin, own for Customer) |
| `POST` | `/api/customers` | Admin | `name`, `address`, `city`, `state`, `email`, `phone`, `billType`, `meterType` | `201` Created with auto-generated 6-digit `meterNo` |
| `GET` | `/api/bills` | Authenticated | Optional `?meterNo=` | `200` JSON array of monthly bills |
| `GET` | `/api/bills/receipt` | Authenticated | `?meterNo=...&month=...` | `200` Itemized breakdown + customer + meter + verified payment |
| `POST` | `/api/bills` | Admin | `meterNo`, `month`, `units` | `201` Bill created / `409` Duplicate bill blocked |
| `GET` | `/api/payments` | Authenticated | — | `200` JSON array of payment attempts (audit trail) |
| `POST` | `/api/payments/initiate` | Authenticated | `meterNo`, `month`, `paymentMethod` | `201` `PENDING` attempt + 6-digit OTP code |
| `POST` | `/api/payments/verify` | Authenticated | `transactionRef`, `verificationCode` | `200` `VERIFIED` & bill marked `Paid` / `400` Wrong OTP (`FAILED`) |
| `POST` | `/api/payments/fail` | Authenticated | `transactionRef`, `reason` | `200` Marked `FAILED` (bill stays `Not Paid`) |
| `POST` | `/api/payments/cancel` | Authenticated | `transactionRef` | `200` Marked `CANCELLED` (bill stays `Not Paid`) |

---

## Security, Concurrency & Transaction Safety

* **Password Security:** `PasswordHasher` hashes passwords with BCrypt random salts (`BCrypt.gensalt(10)`); plaintext passwords are never persisted or logged.
* **SQL Injection Protection:** 100% of JDBC queries use `PreparedStatement` with `?` parameter binding and `try-with-resources`.
* **Atomic Transactions:** Multi-table operations (such as customer + login creation and OTP payment verification + bill status update) use `setAutoCommit(false)`, `commit()`, and `rollback()` on failure.
* **Thread Safety & Non-Blocking UI:**
  * `SwingWorker` (`BackgroundTask`) runs all database I/O off the Swing Event Dispatch Thread (EDT).
  * `BillingService.generateBill(...)` and `MeterNumberGenerator.generate()` are synchronized to prevent race conditions.
  * `BillingConcurrencyTest` spawns 10 simultaneous threads for the same `(meter, month)` and asserts that exactly 1 bill is created while 9 receive `DuplicateBillException`.

---

## Project Directory Structure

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
|   |   |-- exception/                   # EBSException + 5 custom domain exceptions
|   |   |-- model/                       # Person, Admin, Customer, Meter, BillKey, BillRecord, TaxRate, PaymentAttempt
|   |   |-- security/                    # PasswordHasher (BCrypt)
|   |   |-- service/                     # BillingService, PaymentService, MeterNumberGenerator
|   |   |-- ui/                          # UiTheme (FlatLaf 3.5 setup, vector icons, status pill badge renderer)
|   |   |-- util/                        # BackgroundTask, MoneyUtil, Months, TableModelBuilder, Validator, MessageUtil
|   |   |-- web/                         # WebServerLauncher, AuthFilter, AuthServlet, CustomerServlet, BillServlet, PaymentServlet
|   |   `-- *.java                       # Modernized FlatLaf Swing frames (Splash, Login, Signup, Project, NewCustomer,
|   |                                    #   MeterInfo, CalculateBill, GenerateBill, PayBill, Paytm, PaymentHistory, etc.)
|   |-- resources/
|   |   |-- db.properties.example        # Safe database configuration template
|   |   `-- icon/                        # Bundled icon assets
|   `-- webapp/
|       |-- WEB-INF/web.xml              # Servlet 6.0 & AuthFilter deployment descriptor
|       `-- index.html                   # Interactive Web Portal with SVG Revenue/Units & Donut charts
`-- src/test/java/electricity/billing/system/
    |-- TestDatabaseHelper.java          # Isolated H2 schema bootstrapper for tests
    |-- billing/BillCalculationAndTariffTest.java
    |-- dao/DuplicatePreventionAndTransactionTest.java
    |-- security/PasswordHasherTest.java
    |-- service/BillingConcurrencyTest.java
    `-- web/ServletApiIntegrationTest.java
```

---

## Setup, Configuration & Running Locally

### Prerequisites
* **JDK 17+**
* **Apache Maven 3.9+**
* **MySQL Server 8.0+**

### 1. Initialize the MySQL Database
Run `ebs_schema.sql` in MySQL Workbench or the MySQL CLI:
```sql
SOURCE ebs_schema.sql;
```
*(Creates database `ebs`, all 6 normalized tables, default tariff rates, and the default BCrypt-hashed Admin account.)*

### 2. Configure Database Credentials
Copy `src/main/resources/db.properties.example` to `db.properties` in the project root and enter your MySQL password:
```properties
db.url=jdbc:mysql://localhost:3306/ebs?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```
*(Alternatively, set `EBS_DB_URL`, `EBS_DB_USER`, and `EBS_DB_PASSWORD` environment variables.)*

### 3. Run the Automated JUnit 5 Test Suite (No MySQL Needed)
Uses an isolated in-memory H2 database:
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
Open **`http://localhost:8080`** in your browser. (Set `EBS_WEB_PORT` env var to use a custom port.)

### Default Admin Credentials & Customer Signup Flow
* **Username:** `admin` | **Password:** `Admin@123` | **Role:** `Admin`
* **Customer Activation Flow:** Admin first registers a customer (**New Customer -> Meter Setup**) to generate a unique 6-digit meter number. The customer then activates their account via **Create Account -> Customer** using that meter number (their name auto-fills from the database).

---

## Automated JUnit 5 Test Suite & CI

All **13 tests** run automatically on every push via `.github/workflows/maven.yml`:

| Test Class | Tests | Coverage |
| :--- | :---: | :--- |
| `BillCalculationAndTariffTest` | 3 | Exact `BigDecimal` Normal & Industrial tariff math and itemized breakdown |
| `DuplicatePreventionAndTransactionTest` | 3 | Duplicate bill rejection, OTP mismatch rollback/status preservation, valid OTP verification |
| `PasswordHasherTest` | 1 | BCrypt salting, `$2a$` hash format, and positive/negative password verification |
| `BillingConcurrencyTest` | 1 | 10 concurrent threads racing on `(meter, month)` — 1 succeeds, 9 throw `DuplicateBillException` |
| `ServletApiIntegrationTest` | 5 | Live Embedded Tomcat HTTP tests (`401` AuthFilter, customer/bill creation, `409` duplicate check, receipt API, OTP flow, logout) |

---

## Troubleshooting

* **Port 8080 already in use (Web Portal):** Stop any running Tomcat process or set `EBS_WEB_PORT=8081` before running `mvn compile exec:java -Pweb`.
* **Customer Signup says meter not found / already activated:** Ensure the 6-digit meter number was first created by Admin under **New Customer** and has not already been activated.
* **MySQL connection refused:** Verify MySQL 8.0 service is running, `ebs_schema.sql` has been imported, and root `db.properties` has the correct password.