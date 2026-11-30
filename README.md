# Electricity Billing System (v2.0)

[![Java CI with Maven](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml/badge.svg)](https://github.com/Singhpyush45/Electricity-Billing-System/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Maven](https://img.shields.io/badge/Build-Maven-blue)
![FlatLaf](https://img.shields.io/badge/Desktop%20UI-FlatLaf%203.5-0f172a)
![Jakarta Servlet](https://img.shields.io/badge/Web-Jakarta%20Servlet%206.0-2563eb)
![Tests](https://img.shields.io/badge/JUnit%205-13%20Passing-15803d)

A full-stack **Electricity Billing & Payment Management System** built in **Java 17** featuring both a modernized **FlatLaf Swing Desktop Console** and an interactive **Jakarta Servlet Web Portal** backed by a shared **MySQL + DAO + Service** architecture.

---

## Project Team (Galgotias University)

| Name | Admission / Roll Number | Key Contribution |
| :--- | :--- | :--- |
| **Rahul Pratap Singh** | `25SCSE1010427` | Core Architecture, Maven Migration, FlatLaf Desktop UI, Jakarta Servlets & CI |
| **Pawanee Srivastava** | `25SCSE1010457` | Billing Engine (`BigDecimal` Tariffs), Printable Receipts & Validation |
| **Aman Ishwar** | `25SCSE1010411` | MySQL Schema Normalization, DAO Layer, BCrypt Security & OTP Payment Flow |
| **Ritika Singh** | `25SCSE1010466` | JUnit 5 & Concurrency Test Suite, Servlet API Testing & Documentation |

---

## Review 1 Feedback — How All 8 Comments Were Fixed

| # | Review 1 Comment | How It Was Fixed in v2.0 |
| :---: | :--- | :--- |
| **1** | Do not mark bills as paid until payment is verified | Implemented 2-step OTP verification (`PaymentService.initiatePayment()` -> `verifyPayment()`). Bills stay `Not Paid` on wrong OTP, `failPayment()`, or `cancelPayment()`. |
| **2** | Replace plaintext passwords with BCrypt or Argon2id | Added `PasswordHasher` using `jBCrypt 0.4`. All Admin and Customer passwords are salted and hashed (`$2a$...`) in `login.password_hash`. |
| **3** | Enforce uniqueness on meter/month bill combinations | Added composite `UNIQUE (meter_no, month)` constraint in `ebs_schema.sql`, synchronized `BillingService`, custom `DuplicateBillException`, and HTTP `409 Conflict`. |
| **4** | Store usage as integers and money as `DECIMAL` / `BigDecimal` | Migrated `bill.units` to `INT` and `bill.totalbill` to `DECIMAL(10,2)`. Refactored `Bill`, `NormalBill`, `IndustrialBill`, and `MoneyUtil` to use exact `BigDecimal`. |
| **5** | Remove database passwords from committed configuration | Removed hardcoded/committed `db.properties`, added `db.properties` to `.gitignore`, and provided a safe `src/main/resources/db.properties.example` template + env var support. |
| **6** | Replace machine-specific JAR paths with portable build | Migrated from NetBeans Ant (`build.xml`) to standard Apache Maven (`pom.xml`) with automatic dependency resolution and desktop/web exec profiles. |
| **7** | Test bill calculations, tariff selection, duplicates & rollback | Built a 13-test JUnit 5 suite on an isolated in-memory H2 DB covering tariffs, duplicate blocking, rollback/OTP failure, 10-thread concurrency, and live Servlet HTTP calls. |
| **8** | Store payment attempts, verification status & timestamps | Added `payment_attempt` table (`transaction_ref`, `amount`, `payment_method`, `status`, `failure_reason`, `attempted_at`, `verified_at`) + Swing & Web Audit Log views. |

---

## Review 2 Marking Rubric Coverage

* **Servlet Implementation (10 Marks):** Embedded Apache Tomcat 10.1 (`WebServerLauncher`), `WEB-INF/web.xml`, session-guard `AuthFilter` (`401` on unauthorized `/api/*`), and 4 JSON REST Servlets (`AuthServlet`, `CustomerServlet`, `BillServlet`, `PaymentServlet`) powering `src/main/webapp/index.html`.
* **Code Quality, Execution & Testing (5 / 10 Marks):** Clean layered packages (`model`, `billing`, `dao`, `service`, `security`, `ui`, `web`, `exception`, `util`), `PreparedStatement` everywhere, non-blocking `SwingWorker` (`BackgroundTask`), and **13/13 automated JUnit 5 tests passing**.
* **Teamwork & Collaboration (5 Marks):** Clear modular ownership across backend, database, security, UI, testing, and documentation, tracked in a public GitHub repository with automated CI.
* **Innovation / Extra Effort (2 Marks):** FlatLaf 3.5 desktop UI overhaul with custom vector icons & status pill badges, offline-safe interactive **SVG Revenue/Units Bar Chart & Collection Health Donut** on the web portal, printable/PDF itemized receipts, 10-thread concurrency testing, and **GitHub Actions CI**.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Build** | Java 17, Apache Maven |
| **Desktop GUI** | Java Swing, FlatLaf `3.5.4`, `SwingWorker` (`BackgroundTask`) |
| **Web & REST API** | Embedded Apache Tomcat `10.1.34` (Jakarta Servlet 6.0), Gson `2.11.0`, HTML/CSS/SVG |
| **Database** | MySQL 8.0 (`mysql-connector-j 8.4.0`), H2 `2.3.232` (in-memory test DB) |
| **Security** | `jBCrypt 0.4`, `PreparedStatement`, Servlet `HttpSession` + `AuthFilter` |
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
|   |   `-- *.java                       # Modernized FlatLaf Swing frames (Splash, Login, Signup, Project, NewCustomer,
|   |                                    #   MeterInfo, CalculateBill, GenerateBill, PayBill, Paytm, PaymentHistory, etc.)
|   |-- resources/
|   |   |-- db.properties.example        # Safe configuration template
|   |   `-- icon/                        # Bundled icon assets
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
* **JDK 17+**, **Apache Maven 3.9+**, **MySQL Server 8.0+**

### 1. Initialize MySQL Database
```sql
SOURCE ebs_schema.sql;
```

### 2. Configure Database Credentials
Copy `src/main/resources/db.properties.example` to `db.properties` in the project root and set your MySQL password:
```properties
db.url=jdbc:mysql://localhost:3306/ebs?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

### 3. Run Automated JUnit 5 Tests (No MySQL Required — Uses In-Memory H2)
```bash
mvn clean test
```

### 4. Launch Desktop Application (FlatLaf Swing Console)
```bash
mvn compile exec:java
```

### 5. Launch Web Portal (Embedded Tomcat on Port 8080)
```bash
mvn compile exec:java -Pweb
```
Open **`http://localhost:8080`** in your browser. Default Admin: **`admin`** / **`Admin@123`**.

---

## Automated Test Suite (13 Tests Passing)

| Test Class | Tests | What It Verifies |
| :--- | :---: | :--- |
| `BillCalculationAndTariffTest` | 3 | Exact `BigDecimal` Normal & Industrial tariff math and itemized breakdown |
| `DuplicatePreventionAndTransactionTest` | 3 | Duplicate bill rejection, OTP mismatch keeps bill `Not Paid`, valid OTP marks `Paid` |
| `PasswordHasherTest` | 1 | BCrypt salting, hash format, and positive/negative password verification |
| `BillingConcurrencyTest` | 1 | 10 concurrent threads racing on `(meter, month)` — 1 succeeds, 9 hit `DuplicateBillException` |
| `ServletApiIntegrationTest` | 5 | Live Embedded Tomcat HTTP tests (`401` AuthFilter, customer/bill creation, `409` duplicate, receipt, OTP flow, logout) |