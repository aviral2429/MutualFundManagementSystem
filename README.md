<div align="center">

# Mutual Fund Management System (MVC)

**A role-based Java Swing desktop app for running a mutual fund distribution desk: funds, investors, transactions and portfolio reports on a normalised MySQL database.**

![Java](https://img.shields.io/badge/Java-11+-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-5382A1)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
![Pattern](https://img.shields.io/badge/Architecture-MVC%20%2B%20DAO-6DB33F)

</div>

<!-- Tip: add a screenshot of the dashboard here, e.g. ![Dashboard](docs/dashboard.png) -->

## Features

| Module | What you can do |
|---|---|
| 🔐 **Login & roles** | SHA-256 hashed passwords; four roles (`ADMIN`, `MANAGER`, `AGENT`, `VIEWER`) control which actions each screen offers |
| 📊 **Dashboard** | Fund, investor and this-month transaction counts, total AUM, recent transactions, and quick actions |
| 💼 **Mutual funds** | Search and filter by type; 1Y/3Y/5Y returns; add and edit schemes; update NAV, which also writes daily NAV history |
| 👤 **Investors** | Register investors with PAN, phone and age (18+) validation; track KYC status and risk profile; deactivate without losing history |
| 🔁 **Transactions** | Purchases, redemptions, switches and dividends; units auto-calculated from amount ÷ NAV; minimum-investment and "can't redeem more than you hold" checks; pending → completed/cancelled workflow |
| 📑 **Reports** | Investor holdings, single-investor portfolio, fund summary (AUM, investors) and transaction summary for a date range, all exportable to CSV |
| 🛠️ **User management** | Admins can add staff accounts and reset passwords |

## Architecture

```mermaid
flowchart LR
    V[View<br/>Swing screens + reusable components] --> C[Controller<br/>validation & business rules]
    C --> D[DAO<br/>JDBC PreparedStatements]
    D --> DB[(MySQL<br/>tables · view · stored procedure)]
    U[util<br/>DatabaseUtil · DateUtil · ReportGenerator] -.-> C
    U -.-> D
```

```
src/main/java/com/mutualfund/
├── app/MutualFundApp.java        # Entry point: checks DB, opens login
├── model/                        # User, Investor, Fund, Investment, Report
├── dao/                          # UserDAO, InvestorDAO, FundDAO, InvestmentDAO, ReportDAO
├── controller/                   # One controller per module, all input validation lives here
├── util/                         # DatabaseUtil, DateUtil, ReportGenerator (CSV)
└── view/                         # LoginView, DashboardView, FundView, InvestorView,
    └── components/               #   TransactionView, ReportView, UserView
                                  # CustomButton, CustomPanel, CustomTable
src/main/resources/
├── config/database.properties    # Local defaults (override with env vars)
└── sql/schema.sql                # Schema + sample data
```

## Database design

[`schema.sql`](src/main/resources/sql/schema.sql) creates **8 tables, 1 view and 1 stored procedure**:

- **Tables:** `users`, `asset_management_companies`, `fund_categories`, `mutual_funds`, `fund_performance` (NAV history), `fund_returns`, `investors`, `transactions`
- **Integrity:** foreign keys, `UNIQUE` PAN / Aadhaar / fund names, `ENUM` domains for types and statuses, and `CHECK` constraints such as `nav > 0` and expense ratio between 0 and 5
- **View `v_investor_holdings`:** nets completed purchases, switches, dividends and redemptions into current units and net invested amount per investor and fund
- **Procedure `sp_investor_portfolio(id)`:** values one investor's holdings at the current NAV with gain/loss; the Portfolio report calls it through JDBC `CallableStatement`
- **Indexes** on fund type, investor name, and transaction investor / fund / date

Sample data (fictional AMCs, funds and investors) is included so every screen has something to show on first run.

## Getting started

**You need:** JDK 11+, Maven 3.8+, and MySQL 8.0.16+ (for `CHECK` constraints).

```bash
# 1. Create the database, schema and sample data
mysql -u root -p < src/main/resources/sql/schema.sql

# 2. Create an app user (or use your own credentials)
mysql -u root -p -e "CREATE USER 'mutualfund_user'@'localhost' IDENTIFIED BY 'your-password';
                     GRANT ALL ON mutual_fund_db.* TO 'mutualfund_user'@'localhost';"

# 3. Tell the app how to connect (env vars override database.properties)
export MF_DB_USER=mutualfund_user
export MF_DB_PASSWORD=your-password
# optional: export MF_DB_URL="jdbc:mysql://localhost:3306/mutual_fund_db"

# 4. Run
mvn compile exec:java
```

On Windows PowerShell use `$env:MF_DB_PASSWORD="your-password"`.

To build a single runnable jar: `mvn package`, then `java -jar target/mutual-fund-management-system-1.0.0-jar-with-dependencies.jar`.

### First login

On first start, if the `users` table is empty, the app creates two accounts: **`admin` / `admin`** and **`manager` / `manager`**. Change these passwords straight away from **User Management → Reset Password**.

| Role | Can do |
|---|---|
| ADMIN | Everything, including user management |
| MANAGER | Manage funds and NAVs, investors, transactions, reports |
| AGENT | Manage investors and transactions, view funds and reports |
| VIEWER | Read-only |

## Business rules enforced

- PAN must match `ABCDE1234F`; phone must be 10 digits; investors must be 18 or older
- ELSS funds need a lock-in of at least 36 months; expense ratio must be between 0 and 5%
- A purchase must meet the fund's minimum investment
- A redemption or switch-out can't exceed the units currently held, checked both when it's entered and when it's completed
- 18% GST is applied to transaction charges; total amount = amount + charges + GST
- Only `PENDING` transactions can be completed or cancelled

## Roadmap

- [ ] SIP (recurring purchase) scheduling
- [ ] NAV history chart per fund
- [ ] Salted password hashing (PBKDF2 / bcrypt) and forced password change on first login
- [ ] Connection pooling (HikariCP) and unit tests for the controllers

## Author

**Aviral Pandey**, B.Tech CSE (Cloud Computing), SRM IST
[LinkedIn](https://www.linkedin.com/in/aviral-pandey-b9b846177/) · [GitHub](https://github.com/aviral2429)
