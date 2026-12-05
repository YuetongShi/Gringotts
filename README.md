# 🏦 Gringotts Wizarding Bank — Core Banking & Ledger System

A backend-focused financial ledger and staff management system inspired by Gringotts Wizarding Bank, built with **Java 21, Spring Boot, MyBatis, and PostgreSQL (Neon)**. 

Instead of building a standard CRUD app, this project focuses on solving **real-world core banking challenges**: floating-point precision loss, pessimistic concurrency locking, deadlock prevention, multi-currency FX exchange, and database-level data integrity.

> 🌐 **Live Static Preview:** [View Interactive Demo (`index.html`)](https://yuetongshi.github.io/Gringotts/) *(Hosted via GitHub Pages with simulated ledger data)*  
> 📝 **Engineering Dev Log:** Check out [`NOTES.md`](./NOTES.md) for real debugging stories, SQL traps, and architectural trade-offs encountered while building this project.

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
