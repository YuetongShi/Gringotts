DROP TABLE IF EXISTS transactions, vaults, exchange_rates, wizards, staff CASCADE; -- Comment out this line when necessary

-- 1. Wizard Customers
CREATE TABLE wizards (
    wizard_id SERIAL PRIMARY KEY,
    name VARCHAR(300) NOT NULL,
    house VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table of Vaults
CREATE TABLE vaults (
    vault_id INT PRIMARY KEY,
    wizard_id INT REFERENCES wizards(wizard_id),
    security_level VARCHAR(50) DEFAULT 'STANDARD', -- STANDARD / DRAGON_GUARDED
    galleon_balance BIGINT DEFAULT 0 CHECK (galleon_balance >= 0),
    sickle_balance BIGINT DEFAULT 0 CHECK (sickle_balance >= 0),
    knut_balance BIGINT DEFAULT 0 CHECK (knut_balance >= 0),
    version INT DEFAULT 0
);

-- 3. Goblins' Exchange Rate
CREATE TABLE exchange_rates (
    from_currency VARCHAR(20),
    to_currency VARCHAR(20),
    rate DECIMAL(10, 4) NOT NULL,
    PRIMARY KEY (from_currency, to_currency)
);

-- 4. Transaction
CREATE TABLE transactions (
    tx_id SERIAL PRIMARY KEY,
    from_vault_id INT REFERENCES vaults(vault_id),
    to_vault_id INT REFERENCES vaults(vault_id),
    currency_type VARCHAR(20) NOT NULL, -- GALLEON / SICKLE / KNUT
    amount BIGINT NOT NULL,
    tx_type VARCHAR(30) NOT NULL, -- TRANSFER / DEPOSIT / WITHDRAW / EXCHANGE
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Staff
CREATE TABLE staff (
    work_id SERIAL PRIMARY KEY,
    name VARCHAR(300) NOT NULL,
    occupation VARCHAR(100) NOT NULL DEFAULT 'CLERK' 
        CHECK (occupation IN ('CLERK', 'JANITOR', 'GUARD', 'CURSE_BREAKER', 'OTHERS')),
    breed VARCHAR(50) NOT NULL DEFAULT 'HUMAN' 
        CHECK (breed IN ('HUMAN', 'GOBLIN', 'OTHERS')), -- HUMAN / GOBLIN / OTHERS, avoid dirty values
    work_days TEXT[] NOT NULL DEFAULT ARRAY['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday']
);

-- Insert default testing data
INSERT INTO wizards (name, house) VALUES 
('Harry Potter', 'Gryffindor'),
('Draco Malfoy', 'Slytherin'),
('Hermione Granger', 'Gryffindor'),
('Bellatrix Lestrange', 'Slytherin');

INSERT INTO vaults (vault_id, wizard_id, security_level, galleon_balance, sickle_balance, knut_balance) VALUES
(687, 1, 'STANDARD', 50625, 340, 120),
(101, 2, 'DRAGON_GUARDED', 250000, 1000, 500),
(314, 3, 'STANDARD', 1200, 85, 40),
(711, 4, 'DRAGON_GUARDED', 180000, 0, 0);

INSERT INTO exchange_rates (from_currency, to_currency, rate) VALUES
('GALLEON', 'SICKLE', 17.0000),
('SICKLE', 'KNUT', 29.0000),
('GALLEON', 'KNUT', 493.0000),
('GALLEON', 'GBP', 5.0000),
('GALLEON', 'CAD',9.2500);

INSERT INTO staff (name, occupation, breed, work_days) VALUES
('Bill Weasley', 'CURSE_BREAKER', 'HUMAN', ARRAY['Monday', 'Wednesday', 'Friday']),
('Griphook', 'CLERK', 'GOBLIN', ARRAY['Monday', 'Tuesday', 'Thursday', 'Saturday']);
