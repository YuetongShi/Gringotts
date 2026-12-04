## 💰 Why I Used BIGINT Instead of Floats for Money

When designing the vault balances, I avoided using `FLOAT` or `DOUBLE` and went with `BIGINT` (64-bit integers) instead. 

In binary, simple decimals like `0.1 + 0.2` don't add up cleanly and can turn into `0.30000000000000004`. In a banking system, losing or gaining tiny fractions of a coin over thousands of transactions is a huge bug. 

Just like how real-world payment systems (like Stripe) store money in the smallest unit—**cents** instead of dollars—Gringotts tracks exact coin counts using integers, with **Knuts** as the smallest base unit (1 Galleon = 493 Knuts). Since integer math in computers is 100% exact, there are zero rounding errors, and `BIGINT` gives plenty of room even for the Malfoy family vault.

## 🧙‍♂️ The "Dumbledore Rule": Changing VARCHAR(100) to VARCHAR(300)

At first, I set the wizard `name` column to `VARCHAR(100)`, which seemed plenty long for normal names like "Harry Potter". 

Then I realized: what if **Albus Percival Wulfric Brian Dumbledore** opens an account, along with all his titles? Suddenly, 100 characters felt way too risky. I bumped the limit up to `VARCHAR(300)` to prevent truncation errors on long full names. It was a fun reminder to always check edge cases in real-world data instead of assuming every user has a short name!
