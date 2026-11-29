CREATE DATABASE IF NOT EXISTS ebs
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE ebs;

DROP TABLE IF EXISTS payment_attempt;
DROP TABLE IF EXISTS bill;
DROP TABLE IF EXISTS meter_info;
DROP TABLE IF EXISTS login;
DROP TABLE IF EXISTS customer;
DROP TABLE IF EXISTS tax;

CREATE TABLE customer (
    meter_no   VARCHAR(20)  PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    address    VARCHAR(200) NOT NULL,
    city       VARCHAR(60)  NOT NULL,
    state      VARCHAR(60)  NOT NULL,
    email      VARCHAR(100) NOT NULL,
    phone      VARCHAR(15)  NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE login (
    id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
    meter_no      VARCHAR(20)  NULL UNIQUE,
    username      VARCHAR(50)  NULL UNIQUE,
    name          VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'Customer',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_login_role CHECK (role IN ('Admin', 'Customer')),
    CONSTRAINT fk_login_customer FOREIGN KEY (meter_no)
        REFERENCES customer(meter_no) ON DELETE CASCADE
);

CREATE TABLE meter_info (
    meter_no       VARCHAR(20) PRIMARY KEY,
    meter_location VARCHAR(30) NOT NULL,
    meter_type     VARCHAR(30) NOT NULL,
    phase_code     VARCHAR(10) NOT NULL,
    bill_type      VARCHAR(20) NOT NULL,
    days           INT         NOT NULL DEFAULT 30,
    CONSTRAINT chk_meter_days CHECK (days > 0),
    CONSTRAINT fk_meter_customer FOREIGN KEY (meter_no)
        REFERENCES customer(meter_no) ON DELETE CASCADE
);

CREATE TABLE bill (
    id         BIGINT        AUTO_INCREMENT PRIMARY KEY,
    meter_no   VARCHAR(20)   NOT NULL,
    month      VARCHAR(20)   NOT NULL,
    units      INT           NOT NULL,
    totalbill  DECIMAL(12,2) NOT NULL,
    status     VARCHAR(20)   NOT NULL DEFAULT 'Not Paid',
    created_at TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_bill_units  CHECK (units >= 0),
    CONSTRAINT chk_bill_total  CHECK (totalbill >= 0),
    CONSTRAINT chk_bill_status CHECK (status IN ('Not Paid', 'Paid')),
    CONSTRAINT uq_bill_meter_month UNIQUE (meter_no, month),
    CONSTRAINT fk_bill_customer FOREIGN KEY (meter_no)
        REFERENCES customer(meter_no) ON DELETE CASCADE
);

CREATE TABLE tax (
    id                 INT           AUTO_INCREMENT PRIMARY KEY,
    cost_per_unit      DECIMAL(10,2) NOT NULL,
    meter_rent         DECIMAL(10,2) NOT NULL,
    service_charge     DECIMAL(10,2) NOT NULL,
    service_tax        DECIMAL(10,2) NOT NULL,
    swacch_bharat_cess DECIMAL(10,2) NOT NULL,
    fixed_tax          DECIMAL(10,2) NOT NULL
);

CREATE TABLE payment_attempt (
    id                BIGINT        AUTO_INCREMENT PRIMARY KEY,
    transaction_ref   VARCHAR(64)   NOT NULL UNIQUE,
    meter_no          VARCHAR(20)   NOT NULL,
    month             VARCHAR(20)   NOT NULL,
    amount            DECIMAL(12,2) NOT NULL,
    payment_method    VARCHAR(30)   NOT NULL,
    status            VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    verification_code VARCHAR(32)   NOT NULL,
    failure_reason    VARCHAR(255)  NULL,
    attempted_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verified_at       TIMESTAMP     NULL DEFAULT NULL,
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status CHECK (status IN ('PENDING', 'VERIFIED', 'FAILED', 'CANCELLED')),
    CONSTRAINT fk_payment_bill FOREIGN KEY (meter_no, month)
        REFERENCES bill(meter_no, month) ON DELETE CASCADE
);

INSERT INTO tax (cost_per_unit, meter_rent, service_charge, service_tax, swacch_bharat_cess, fixed_tax)
VALUES (9.00, 47.00, 22.00, 57.00, 6.00, 18.00);

-- Default Admin: username = admin, password = Admin@123 (BCrypt hash)
INSERT INTO login (meter_no, username, name, password_hash, role)
VALUES (NULL, 'admin', 'System Administrator',
        '$2a$10$5nFeF4Zj.JnBOoKsfqo/p.vQtBrlfKAG8HdwTTGTbvT1Tl45hYfze', 'Admin');