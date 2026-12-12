-- =====================================================================
-- Mutual Fund Management System - MySQL 8 schema
-- Run:  mysql -u root -p < src/main/resources/sql/schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS mutual_fund_db;
CREATE DATABASE mutual_fund_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mutual_fund_db;

-- ---------------------------------------------------------------------
-- Application users (staff who operate the system)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  CHAR(64)     NOT NULL,              -- SHA-256 hex
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    role           ENUM('ADMIN','MANAGER','AGENT','VIEWER') NOT NULL DEFAULT 'VIEWER',
    last_login     TIMESTAMP NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active      BOOLEAN   NOT NULL DEFAULT TRUE
);

-- ---------------------------------------------------------------------
-- Reference data
-- ---------------------------------------------------------------------
CREATE TABLE asset_management_companies (
    amc_id       INT AUTO_INCREMENT PRIMARY KEY,
    amc_name     VARCHAR(100) NOT NULL UNIQUE,
    sebi_reg_no  VARCHAR(30)  UNIQUE,
    headquarters VARCHAR(100),
    website      VARCHAR(150)
);

CREATE TABLE fund_categories (
    category_id   INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(60) NOT NULL UNIQUE,
    asset_class   ENUM('EQUITY','DEBT','HYBRID','SOLUTION','OTHER') NOT NULL,
    description   VARCHAR(255)
);

-- ---------------------------------------------------------------------
-- Funds
-- ---------------------------------------------------------------------
CREATE TABLE mutual_funds (
    fund_id              INT AUTO_INCREMENT PRIMARY KEY,
    amc_id               INT NOT NULL,
    category_id          INT NOT NULL,
    fund_name            VARCHAR(150) NOT NULL UNIQUE,
    fund_type            ENUM('EQUITY','DEBT','HYBRID','ELSS','INDEX','LIQUID') NOT NULL,
    nav                  DECIMAL(12,4) NOT NULL CHECK (nav > 0),
    min_investment       DECIMAL(12,2) NOT NULL DEFAULT 500.00,
    expense_ratio        DECIMAL(5,2)  NOT NULL CHECK (expense_ratio BETWEEN 0 AND 5),
    launch_date          DATE NOT NULL,
    fund_manager         VARCHAR(100),
    benchmark            VARCHAR(100),
    investment_objective TEXT,
    exit_load            VARCHAR(100),
    lock_in_period       INT NOT NULL DEFAULT 0,          -- months
    fund_size            DECIMAL(16,2) NOT NULL DEFAULT 0, -- AUM in INR
    is_active            BOOLEAN NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_fund_amc      FOREIGN KEY (amc_id)      REFERENCES asset_management_companies(amc_id),
    CONSTRAINT fk_fund_category FOREIGN KEY (category_id) REFERENCES fund_categories(category_id),
    INDEX idx_fund_type (fund_type)
);

-- Daily NAV history (written whenever a NAV is updated)
CREATE TABLE fund_performance (
    performance_id INT AUTO_INCREMENT PRIMARY KEY,
    fund_id        INT NOT NULL,
    date           DATE NOT NULL,
    nav            DECIMAL(12,4) NOT NULL,
    CONSTRAINT fk_perf_fund FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id) ON DELETE CASCADE,
    INDEX idx_perf_fund_date (fund_id, date)
);

-- Trailing returns per period
CREATE TABLE fund_returns (
    return_id         INT AUTO_INCREMENT PRIMARY KEY,
    fund_id           INT NOT NULL,
    time_period       ENUM('1M','6M','1Y','3Y','5Y') NOT NULL,
    return_percentage DECIMAL(7,2) NOT NULL,
    as_of_date        DATE NOT NULL,
    CONSTRAINT fk_ret_fund FOREIGN KEY (fund_id) REFERENCES mutual_funds(fund_id) ON DELETE CASCADE,
    UNIQUE KEY uq_fund_period_date (fund_id, time_period, as_of_date)
);

-- ---------------------------------------------------------------------
-- Investors
-- ---------------------------------------------------------------------
CREATE TABLE investors (
    investor_id     INT AUTO_INCREMENT PRIMARY KEY,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    date_of_birth   DATE         NOT NULL,
    gender          ENUM('MALE','FEMALE','OTHER') NOT NULL,
    pan_number      CHAR(10)     NOT NULL UNIQUE,
    aadhar_number   CHAR(12)     UNIQUE,
    email           VARCHAR(100),
    phone           CHAR(10)     NOT NULL,
    address_line1   VARCHAR(150),
    address_line2   VARCHAR(150),
    city            VARCHAR(60),
    state           VARCHAR(60),
    postal_code     VARCHAR(10),
    country         VARCHAR(60)  NOT NULL DEFAULT 'India',
    occupation      VARCHAR(60),
    annual_income   DECIMAL(14,2) DEFAULT 0,
    risk_profile    ENUM('CONSERVATIVE','MODERATE','AGGRESSIVE') NOT NULL DEFAULT 'MODERATE',
    kyc_status      ENUM('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
    registered_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_investor_name (last_name, first_name)
);

-- ---------------------------------------------------------------------
-- Transactions (purchases, redemptions, switches, dividends)
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    transaction_id      INT AUTO_INCREMENT PRIMARY KEY,
    investor_id         INT NOT NULL,
    fund_id             INT NOT NULL,
    transaction_type    ENUM('PURCHASE','REDEMPTION','SWITCH_IN','SWITCH_OUT','DIVIDEND') NOT NULL,
    amount              DECIMAL(14,2) NOT NULL CHECK (amount > 0),
    units               DECIMAL(14,4) NOT NULL CHECK (units > 0),
    nav                 DECIMAL(12,4) NOT NULL CHECK (nav > 0),
    transaction_date    DATETIME NOT NULL,
    status              ENUM('PENDING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    payment_mode        ENUM('NETBANKING','UPI','DEBIT_CARD','CHEQUE','NEFT','RTGS','AUTO_DEBIT') NOT NULL,
    payment_reference   VARCHAR(60),
    transaction_charges DECIMAL(10,2) NOT NULL DEFAULT 0,
    gst                 DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount        DECIMAL(14,2) NOT NULL,
    created_by          INT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_investor FOREIGN KEY (investor_id) REFERENCES investors(investor_id),
    CONSTRAINT fk_txn_fund     FOREIGN KEY (fund_id)     REFERENCES mutual_funds(fund_id),
    CONSTRAINT fk_txn_user     FOREIGN KEY (created_by)  REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_txn_investor (investor_id),
    INDEX idx_txn_fund (fund_id),
    INDEX idx_txn_date (transaction_date)
);

-- ---------------------------------------------------------------------
-- View: current holdings per investor and fund (completed transactions only)
-- Units bought (PURCHASE / SWITCH_IN / DIVIDEND reinvestment) minus units sold.
-- ---------------------------------------------------------------------
CREATE VIEW v_investor_holdings AS
SELECT
    i.investor_id,
    CONCAT(i.first_name, ' ', i.last_name) AS investor_name,
    f.fund_id,
    f.fund_name,
    f.fund_type,
    f.nav AS current_nav,
    SUM(CASE WHEN t.transaction_type IN ('PURCHASE','SWITCH_IN','DIVIDEND') THEN t.units ELSE -t.units END) AS units_held,
    SUM(CASE WHEN t.transaction_type IN ('PURCHASE','SWITCH_IN') THEN t.amount
             WHEN t.transaction_type IN ('REDEMPTION','SWITCH_OUT') THEN -t.amount
             ELSE 0 END) AS net_invested
FROM transactions t
JOIN investors i    ON i.investor_id = t.investor_id
JOIN mutual_funds f ON f.fund_id = t.fund_id
WHERE t.status = 'COMPLETED'
GROUP BY i.investor_id, investor_name, f.fund_id, f.fund_name, f.fund_type, f.nav
HAVING units_held > 0;

-- ---------------------------------------------------------------------
-- Stored procedure: portfolio valuation for one investor
-- ---------------------------------------------------------------------
DELIMITER //
CREATE PROCEDURE sp_investor_portfolio(IN p_investor_id INT)
BEGIN
    SELECT fund_name,
           fund_type,
           units_held,
           current_nav,
           net_invested,
           ROUND(units_held * current_nav, 2)                AS current_value,
           ROUND(units_held * current_nav - net_invested, 2) AS gain
    FROM v_investor_holdings
    WHERE investor_id = p_investor_id
    ORDER BY current_value DESC;
END //
DELIMITER ;

-- =====================================================================
-- Sample data (fictional AMCs, funds and investors for demo purposes)
-- The app creates default logins admin/admin and manager/manager on first start.
-- =====================================================================
INSERT INTO asset_management_companies (amc_name, sebi_reg_no, headquarters, website) VALUES
('Northstar Asset Management', 'MF/000/01/001', 'Mumbai',    'https://example.com/northstar'),
('Ganga Capital AMC',          'MF/000/02/002', 'Bengaluru', 'https://example.com/ganga'),
('Vertex Mutual Fund',         'MF/000/03/003', 'Chennai',   'https://example.com/vertex');

INSERT INTO fund_categories (category_name, asset_class, description) VALUES
('Large Cap',         'EQUITY', 'At least 80% in the top 100 companies by market cap'),
('Flexi Cap',         'EQUITY', 'Equity across market caps'),
('ELSS',              'EQUITY', 'Tax-saving equity fund with a 3-year lock-in'),
('Corporate Bond',    'DEBT',   'At least 80% in AA+ and above corporate bonds'),
('Liquid',            'DEBT',   'Money-market instruments up to 91 days'),
('Balanced Advantage','HYBRID', 'Dynamic equity/debt allocation'),
('Index',             'EQUITY', 'Passively tracks a market index');

INSERT INTO mutual_funds (amc_id, category_id, fund_name, fund_type, nav, min_investment, expense_ratio,
                          launch_date, fund_manager, benchmark, investment_objective, exit_load, lock_in_period, fund_size) VALUES
(1, 1, 'Northstar Bluechip Fund',          'EQUITY', 84.5321, 500,  1.05, '2012-04-02', 'R. Mehta',  'NIFTY 100 TRI',            'Long-term growth from large-cap equities', '1% if redeemed within 1 year', 0,  42500000000),
(1, 3, 'Northstar Tax Saver Fund',         'ELSS',   112.0874, 500, 1.20, '2010-01-15', 'R. Mehta',  'NIFTY 500 TRI',            'Tax saving under Section 80C with equity growth', 'Nil', 36, 18750000000),
(2, 2, 'Ganga Flexi Cap Fund',             'EQUITY', 56.7710, 1000, 0.95, '2015-07-20', 'S. Iyer',   'NIFTY 500 TRI',            'Growth through a diversified multi-cap portfolio', '1% if redeemed within 1 year', 0, 26300000000),
(2, 4, 'Ganga Corporate Bond Fund',        'DEBT',   31.4402, 1000, 0.45, '2014-03-10', 'A. Rao',    'CRISIL Corporate Bond Index','Regular income from high-quality corporate debt', 'Nil', 0, 15400000000),
(3, 5, 'Vertex Liquid Fund',               'LIQUID', 2845.1190, 500, 0.20, '2009-11-01', 'K. Nair',  'CRISIL Liquid Debt Index',  'Liquidity with low risk', 'Graded, up to day 7', 0, 61200000000),
(3, 6, 'Vertex Balanced Advantage Fund',   'HYBRID', 41.2935, 500,  0.85, '2017-09-05', 'P. Kulkarni','NIFTY 50 Hybrid Composite','Equity upside with downside protection', '1% if redeemed within 1 year', 0, 22100000000),
(3, 7, 'Vertex Nifty 50 Index Fund',       'INDEX',  23.8810, 100,  0.18, '2019-02-11', 'K. Nair',   'NIFTY 50 TRI',             'Replicate the NIFTY 50 index', 'Nil', 0, 9800000000);

INSERT INTO fund_returns (fund_id, time_period, return_percentage, as_of_date) VALUES
(1,'1Y',14.20,'2026-11-30'),(1,'3Y',13.10,'2026-11-30'),(1,'5Y',15.40,'2026-11-30'),
(2,'1Y',17.85,'2026-11-30'),(2,'3Y',16.20,'2026-11-30'),(2,'5Y',18.05,'2026-11-30'),
(3,'1Y',19.30,'2026-11-30'),(3,'3Y',17.45,'2026-11-30'),(3,'5Y',19.90,'2026-11-30'),
(4,'1Y', 7.60,'2026-11-30'),(4,'3Y', 6.90,'2026-11-30'),(4,'5Y', 7.20,'2026-11-30'),
(5,'1Y', 6.95,'2026-11-30'),(5,'3Y', 6.40,'2026-11-30'),(5,'5Y', 5.80,'2026-11-30'),
(6,'1Y',11.80,'2026-11-30'),(6,'3Y',10.90,'2026-11-30'),(6,'5Y',12.30,'2026-11-30'),
(7,'1Y',12.95,'2026-11-30'),(7,'3Y',12.40,'2026-11-30'),(7,'5Y',14.70,'2026-11-30');

INSERT INTO investors (first_name, last_name, date_of_birth, gender, pan_number, aadhar_number, email, phone,
                       address_line1, city, state, postal_code, occupation, annual_income, risk_profile, kyc_status) VALUES
('Ananya', 'Sharma', '1990-05-14', 'FEMALE', 'ABCPS1234K', '123412341234', 'ananya.sharma@example.com', '9876543210', '12 MG Road',     'Bengaluru', 'Karnataka',   '560001', 'Software Engineer', 1800000, 'AGGRESSIVE',   'VERIFIED'),
('Rohit',  'Verma',  '1985-11-02', 'MALE',   'BCDPV2345L', '234523452345', 'rohit.verma@example.com',   '9123456780', '44 Park Street',  'Kolkata',   'West Bengal', '700016', 'Chartered Accountant', 2400000, 'MODERATE', 'VERIFIED'),
('Meera',  'Iyer',   '1978-02-20', 'FEMALE', 'CDEPI3456M', '345634563456', 'meera.iyer@example.com',    '9988776655', '7 Anna Salai',    'Chennai',   'Tamil Nadu',  '600002', 'Doctor', 3200000, 'CONSERVATIVE', 'VERIFIED'),
('Arjun',  'Singh',  '1996-08-30', 'MALE',   'DEFPS4567N', NULL,           'arjun.singh@example.com',   '9012345678', '3 Civil Lines',   'Delhi',     'Delhi',       '110054', 'Analyst', 950000, 'AGGRESSIVE', 'PENDING');

INSERT INTO transactions (investor_id, fund_id, transaction_type, amount, units, nav, transaction_date, status,
                          payment_mode, payment_reference, transaction_charges, gst, total_amount) VALUES
(1, 3, 'PURCHASE',   50000.00,  1012.5000,   49.3827, '2026-01-10 11:00:00', 'COMPLETED', 'UPI',        'UPI2601100001', 0, 0, 50000.00),
(1, 7, 'PURCHASE',   20000.00,   935.6000,   21.3767, '2026-02-05 10:30:00', 'COMPLETED', 'AUTO_DEBIT', 'SIP2602050001', 0, 0, 20000.00),
(2, 1, 'PURCHASE',  100000.00,  1290.3000,   77.5013, '2025-12-15 15:10:00', 'COMPLETED', 'NETBANKING', 'NB2512150001',  0, 0, 100000.00),
(2, 4, 'PURCHASE',   75000.00,  2487.9000,   30.1459, '2026-03-01 12:00:00', 'COMPLETED', 'NEFT',       'NEFT2603010001',0, 0, 75000.00),
(2, 1, 'REDEMPTION', 20000.00,   245.1000,   81.6000, '2026-09-20 09:45:00', 'COMPLETED', 'NETBANKING', 'RD2609200001',  0, 0, 20000.00),
(3, 5, 'PURCHASE',  250000.00,    90.3200, 2767.9000, '2026-06-01 10:00:00', 'COMPLETED', 'RTGS',       'RTGS2606010001',0, 0, 250000.00),
(3, 6, 'PURCHASE',   60000.00,  1530.2000,   39.2105, '2026-07-12 14:20:00', 'COMPLETED', 'CHEQUE',     'CHQ000451',     0, 0, 60000.00),
(4, 2, 'PURCHASE',   15000.00,   139.8000,  107.2961, '2026-10-03 16:00:00', 'PENDING',   'UPI',        'UPI2610030001', 0, 0, 15000.00);
