## 💰 Why I Used BIGINT Instead of Floats for Money

When designing the vault balances, I avoided using `FLOAT` or `DOUBLE` and went with `BIGINT` (64-bit integers) instead. 

In binary, simple decimals like `0.1 + 0.2` don't add up cleanly and can turn into `0.30000000000000004`. In a banking system, losing or gaining tiny fractions of a coin over thousands of transactions is a huge bug. 

Just like how real-world payment systems (like Stripe) store money in the smallest unit—**cents** instead of dollars—Gringotts tracks exact coin counts using integers, with **Knuts** as the smallest base unit (1 Galleon = 493 Knuts). Since integer math in computers is 100% exact, there are zero rounding errors, and `BIGINT` gives plenty of room even for the Malfoy family vault.

## 🧙‍♂️ The "Dumbledore Rule": Changing VARCHAR(100) to VARCHAR(300)

At first, I set the wizard `name` column to `VARCHAR(100)`, which seemed plenty long for normal names like "Harry Potter". 

Then I realized: what if **Albus Percival Wulfric Brian Dumbledore** opens an account, along with all his titles? Suddenly, 100 characters felt way too risky. I bumped the limit up to `VARCHAR(300)` to prevent truncation errors on long full names. It was a fun reminder to always check edge cases in real-world data instead of assuming every user has a short name!

## 🔤 Single Quotes vs. Double Quotes in PostgreSQL

When creating the `staff` table, I wrote `DEFAULT "CLERK"` using double quotes—and immediately hit a classic PostgreSQL trap! 

Unlike Python or JavaScript where single and double quotes work almost the same, PostgreSQL treats them very differently: **single quotes (`'CLERK'`) are for text values**, while **double quotes (`"CLERK"`) are for column or table names**. Because I used double quotes, PostgreSQL went looking for a column named `CLERK` and threw an error. Switching to single quotes fixed it right away!

## 🛡️ Using `CHECK` Constraints to Stop Bad Data at the Door

For the `staff` table, I only wanted specific roles like `'CLERK'`, `'GOBLIN'`, or `'CURSE_BREAKER'`. Instead of relying only on Java code to check user input, I added a `CHECK (...)` constraint right inside the database table.

This acts like a strict goblin guard at the database gate—even if someone bypasses the backend API and tries to insert a random role like `'MUGGLE'` directly into SQL, PostgreSQL automatically blocks it. Putting safety rules directly in the schema keeps the data clean and reliable.

## 💾 Why SQL Doesn't "Reset" Like a Python Script

Coming from Python, I was used to hitting "Run" and having everything start fresh from a blank slate in memory. So when I edited my SQL file and hit "Run" again in Neon, I was surprised to get an `already exists` error!

It was a good hands-on reminder of **data persistence**: unlike Python variables that vanish from RAM when a script finishes, SQL commands permanently write tables and data onto the database disk. To safely re-run my setup script while tweaking the schema during development, I learned to add `DROP TABLE IF EXISTS ... CASCADE;` at the top so I can cleanly rebuild the tables from scratch.

## 💱 Dual-Locking FX Rates & Vaults During Currency Exchange

When converting Muggle money (like `CAD` or `GBP`) into Galleons, locking only the user's vault isn't enough. If a goblin admin updates the exchange rate in `exchange_rates` at the exact millisecond a wizard is exchanging money, the transaction could use a stale rate or cause inconsistent accounting.

To fix this, `exchangeMuggleToGalleon` locks **both** the specific `exchange_rates` row (`SELECT ... FOR UPDATE`) and the target `vaults` row inside the same `@Transactional` block. This guarantees the exchange rate stays frozen until the Galleons are safely credited to the vault.

## 🛒 Why Split the Code into `Controller`, `Locker`, and `Commands`?

At first, having similar method names (like `transfer` or `changeSchedule`) across three different files felt redundant. However, each layer has a completely distinct job and transaction lifespan—best understood as a classic three-tier Gringotts workflow:

* **`Controller` (The Front-Desk Teller 🤵‍♂️):** Receives incoming HTTP requests from wizards, unpacks the URL parameters, and delegates the work. It never touches vault keys or SQL directly.
* **`Locker` (The Mine-Cart Security Chief 🛒🔑):** Annotated with `@Transactional`, this layer is the brain of the operation. A single SQL statement inside `Commands` auto-commits and releases its lock the microsecond it finishes. `Locker` drives the mine cart down to the vaults, locks the doors (`SELECT ... FOR UPDATE`), holds those locks across multiple steps (checking balances, doing floor-rounded math), and only releases the locks when the entire method exits (`COMMIT` or `ROLLBACK`).
* **`Commands` (The Ledger Clerk 📊✍️):** A pure SQL translator (MyBatis Mapper). It knows nothing about business rules or lock lifecycles—it simply executes the exact database queries requested by `Locker` and updates the master ledger tables.

## 📦 How `VaultDTO` & Lombok `@Data` Work Together

Instead of creating separate classes for every single query shape, `VaultDTO` (Data Transfer Object) acts as a multi-purpose parchment envelope moving data between Java and PostgreSQL:

* **Capturing Auto-Generated Keys on Insert:** When registering a new wizard (`insertWizard`), we pass a `VaultDTO` containing just the name and house. Using `@Options(useGeneratedKeys = true, keyProperty = "wizardId")`, MyBatis automatically stamps the database-generated `wizard_id` back onto that exact object so `VaultLocker` can immediately link a new vault to the owner.
* **Carrying Multi-Table Query Results:** For single-vault lookups, portfolio summaries, and the `RANK()` wealth leaderboard, MyBatis maps joined SQL columns directly into `VaultDTO` fields to serialize cleanly into JSON.
* **Zero Boilerplate (`@Data`):** Thanks to Lombok's `@Data` annotation, all getters, setters, and `toString()` methods are generated silently at compile time—keeping the source file clean without writing repetitive boilerplate code.
