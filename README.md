# 🏦 Gringotts Wizarding Bank — Core Banking System

A backend-focused financial ledger and staff management system inspired by Gringotts Wizarding Bank, built with **Java 21 and PostgreSQL (Neon)**. 

Instead of building a standard CRUD app, this project focuses on solving **real-world core banking challenges**: floating-point precision loss, pessimistic concurrency locking, deadlock prevention, multi-currency FX exchange, and database-level data integrity.

> 🌐 **Live Interactive Business Logic Demo:** [Launch Gringotts Simulator](https://yuetongshi.github.io/Gringotts/)  
> *(Note: Because GitHub Pages only hosts static files without a JVM, the web demo is **simulated in client-side JavaScript (`gringotts.js`)** to showcase the core banking rules. All native PostgreSQL queries, `@Transactional` boundaries, and pessimistic row locks (`SELECT ... FOR UPDATE`) live in the Java backend under `vault/` and `staff/`, which were verified via REST API endpoints against a live Neon PostgreSQL database.)*<br><br/>
> 📝 **Engineering Dev Log:** Check out [Developer's notes](./NOTES.md) for real debugging stories, SQL traps, and architectural trade-offs encountered while building this project.

---

## 🛠️ Tech Stack & Architecture

* **Language & Framework:** Java 21, Spring Boot 4, Lombok
* **Data Access:** MyBatis (Annotation-based native PostgreSQL queries & dynamic SQL)
* **Database:** PostgreSQL (Cloud-hosted on Neon)
* **Frontend Demo:** Static HTML5 / CSS3 / Vanilla JS (`index.html`)

### 📂 Repository Structure

```text
Gringotts/
├── README.md                 # Project overview, API endpoints & architecture highlights
├── NOTES.md                  # Engineering notes & SQL pitfalls log
├── index.html                # Static parchment-themed UI preview (GitHub Pages ready)
├── gringotts.js              # Simulator for Clients
├── database/
│   └── schema.sql            # PostgreSQL DDL, CHECK constraints, and seed data
├── vault/                    # Core banking: accounts, deposits, transfers, FX & leaderboard
│   ├── VaultDTO.java
│   ├── VaultCommands.java
│   ├── VaultLocker.java
│   └── VaultController.java
└── staff/                    # Goblin HR & shift scheduling with pessimistic table locking
    ├── Staff.java
    ├── StaffCommands.java
    ├── StaffLocker.java
    └── StaffController.java
```
## 🔥 Core Engineering Highlights (Beyond Basic CRUD)

### 1. Zero Floating-Point Errors (`BIGINT` Discrete Coin Accounting)
Real-world payment systems avoid `FLOAT` or `DOUBLE` because binary decimals (e.g., `0.1 + 0.2`) introduce rounding drift， and to aviod errors caused by base 2 calculation under float or double. Gringotts stores `galleons`, `sickles`, and `knuts` as separate, discrete `BIGINT` integer counts—treating each coin tier as an indivisible physical unit—and applies the canonical `1 Galleon = 17 Sickles = 493 Knuts` conversion only when computing portfolio net worth and wealth rankings.

### 2. Deadlock-Free Peer-to-Peer Transfers
When transferring funds between two vaults concurrently, locking vaults in arbitrary order can cause circular deadlocks. `VaultLocker` enforces **strict ascending lock ordering** (`Math.min(fromId, toId)` locked before `Math.max(fromId, toId)`) using PostgreSQL `SELECT ... FOR UPDATE` inside a `@Transactional` boundary.

### 3. Preventing "Stale Read" Roster Bugs (`StaffLocker`)
If two managers edit staff shifts simultaneously, reading stale schedules could accidentally leave a day (e.g., Sunday) completely unstaffed. `StaffLocker` acquires a pessimistic row lock across the active roster during updates, forcing concurrent edits to wait until fresh shift data is committed.

### 4. Muggle-to-Wizard FX & Goblin Rounding Rules
Supports live currency conversion from Muggle currencies (**CAD**, **GBP**) into Galleons via the `exchange_rates` table. Conversions apply `RoundingMode.FLOOR`—ensuring Gringotts never loses money on fractional exchange rates.

### 5. Database-Level Guardrails & PostgreSQL Arrays
* **Schema Constraints:** Uses `CHECK` constraints directly in PostgreSQL to reject invalid staff roles or species at the database gate.
* **Native Array Storage:** Utilizes PostgreSQL's `TEXT[]` array type (`work_days`) and `string_to_array()` / `ANY()` functions to manage weekly employee schedules without extra join tables.
* **Analytical SQL:** Powers the Wizard Wealth Leaderboard using `LEFT JOIN`, currency normalization, and the `RANK()` window function.

---

## 🚀 REST API Endpoints

> 💡 **Developer Note:** While strict REST conventions separate state-changing actions into `POST`, `PUT`, and `DELETE`, all endpoints below intentionally use `@GetMapping` (`GET`) so every operation can be tested directly from a standard browser address bar without external API clients like Postman or cURL.

### 💰 Vault & Core Banking (`/vault`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/vault/leaderboard` | Ranks wizards by total net worth in Galleons using `RANK()` window function |
| `GET` | `/vault/open` | Atomically creates a new wizard profile and opens an initial vault |
| `GET` | `/vault/deposit` | Deposits Galleons, Sickles, or Knuts with row locking and audit logging |
| `GET` | `/vault/withdraw` | Withdraws funds with overdraft protection (`FOR UPDATE`) |
| `GET` | `/vault/transfer` | Deadlock-safe transfer between two vaults + immutable ledger entry |
| `GET` | `/vault/fx` | Exchanges Muggle currency (`CAD` / `GBP`) into Galleons at live rates |

### 👺 Goblin Staff & Scheduling (`/staff`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/staff/all` | Fetches all Gringotts employees and their weekly work schedules |
| `GET` | `/staff/hire` | Onboards a new staff member with a PostgreSQL `TEXT[]` shift array |
| `GET` | `/staff/schedule` | Updates shifts atomically under pessimistic locking (`StaffLocker`) |
| `GET` | `/staff/fire` | Removes a staff record by `work_id` |

---

## ⚠️ Disclaimer & Copyright Notice

* **Personal & Educational Use Only:** This project (*Gringotts Wizarding Bank*) was created strictly for personal learning, backend architecture exploration, and portfolio demonstration purposes.
* **Non-Commercial:** This application is completely non-profit. Commercial use, monetization, redistribution for profit, or any form of unauthorized commercial adaptation is strictly prohibited.
* **No Official Affiliation:** *Harry Potter*, *Gringotts Wizarding Bank*, and all related character names, currencies (Galleons, Sickles, Knuts), and lore elements are trademarks and copyrights of **J.K. Rowling** and **Warner Bros. Entertainment Inc.** This is an unofficial fan-made project and is not affiliated with, endorsed by, sponsored by, or connected to Warner Bros. or J.K. Rowling in any way.
