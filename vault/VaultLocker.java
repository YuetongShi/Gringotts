package com.example.gringotts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VaultLocker {

    private final VaultCommands vaultCommands;

    // 1a. Open account for a brand-new wizard
    @Transactional(rollbackFor = Exception.class)
    public String openNewWizardAccount(String wizardName, String house, Integer vaultId, String securityLevel, Long initialGalleons) {
        VaultDTO wizard = new VaultDTO();
        wizard.setWizardName(wizardName);
        wizard.setHouse(house);
        vaultCommands.insertWizard(wizard);

        vaultCommands.insertVault(vaultId, wizard.getWizardId(), securityLevel, initialGalleons);
        if (initialGalleons > 0) {
            vaultCommands.logTransaction(null, vaultId, "GALLEON", initialGalleons, "DEPOSIT");
        }
        return "Created Wizard #" + wizard.getWizardId() + " (" + wizardName + ") & opened Vault #" + vaultId;
    }

    // 1b. Open an ADDITIONAL vault for an existing wizard (e.g., Harry opening a second vault!)
    @Transactional(rollbackFor = Exception.class)
    public String openAdditionalVault(Integer wizardId, Integer vaultId, String securityLevel, Long initialGalleons) {
        VaultDTO existingWizard = vaultCommands.getWizardTotalBalance(wizardId);
        if (existingWizard == null) {
            throw new IllegalArgumentException("Wizard #" + wizardId + " does not exist!");
        }

        vaultCommands.insertVault(vaultId, wizardId, securityLevel, initialGalleons);
        if (initialGalleons > 0) {
            vaultCommands.logTransaction(null, vaultId, "GALLEON", initialGalleons, "DEPOSIT");
        }
        return "Opened additional Vault #" + vaultId + " (" + securityLevel + ") for " + existingWizard.getWizardName();
    }

    // 2. Deposit Money
    @Transactional(rollbackFor = Exception.class)
    public String deposit(Integer vaultId, String currency, Long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive!");
        Map<String, Object> vault = vaultCommands.lockVault(vaultId);
        if (vault == null) throw new IllegalArgumentException("Vault #" + vaultId + " does not exist!");

        vaultCommands.updateBalance(vaultId, currency.toUpperCase(), amount);
        vaultCommands.logTransaction(null, vaultId, currency.toUpperCase(), amount, "DEPOSIT");
        return "Deposited " + amount + " " + currency.toUpperCase() + " into Vault #" + vaultId;
    }

    // 3. Withdraw Money
    @Transactional(rollbackFor = Exception.class)
    public String withdraw(Integer vaultId, String currency, Long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive!");
        String curr = currency.toUpperCase();
        Map<String, Object> vault = vaultCommands.lockVault(vaultId);
        if (vault == null) throw new IllegalArgumentException("Vault #" + vaultId + " does not exist!");

        long currentBal = ((Number) vault.get(curr.toLowerCase() + "_balance")).longValue();
        if (currentBal < amount) {
            throw new IllegalStateException("Goblin Alert: Insufficient funds! Available: " + currentBal + " " + curr);
        }

        vaultCommands.updateBalance(vaultId, curr, -amount);
        vaultCommands.logTransaction(vaultId, null, curr, amount, "WITHDRAW");
        return "Withdrew " + amount + " " + curr + " from Vault #" + vaultId;
    }

    // 4. Deadlock-Free Peer-to-Peer Transfer
    @Transactional(rollbackFor = Exception.class)
    public String transfer(Integer fromVaultId, Integer toVaultId, String currency, Long amount) {
        if (fromVaultId.equals(toVaultId)) throw new IllegalArgumentException("Cannot transfer to the same vault!");
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive!");

        int firstLock = Math.min(fromVaultId, toVaultId);
        int secondLock = Math.max(fromVaultId, toVaultId);
        vaultCommands.lockVault(firstLock);
        vaultCommands.lockVault(secondLock);

        String curr = currency.toUpperCase();
        Map<String, Object> fromVault = vaultCommands.lockVault(fromVaultId);
        if (fromVault == null) throw new IllegalArgumentException("Source vault not found!");

        long currentBal = ((Number) fromVault.get(curr.toLowerCase() + "_balance")).longValue();
        if (currentBal < amount) {
            throw new IllegalStateException("Goblin Alert: Insufficient funds for transfer!");
        }

        vaultCommands.updateBalance(fromVaultId, curr, -amount);
        vaultCommands.updateBalance(toVaultId, curr, amount);
        vaultCommands.logTransaction(fromVaultId, toVaultId, curr, amount, "TRANSFER");
        return "Transferred " + amount + " " + curr + " from Vault #" + fromVaultId + " to #" + toVaultId;
    }

    // 5. Muggle FX Exchange: Locks BOTH the exchange rate row AND the target vault atomically!
    @Transactional(rollbackFor = Exception.class)
    public String exchangeMuggleToGalleon(Integer vaultId, String muggleCurrency, BigDecimal muggleAmount) {
        String curr = muggleCurrency.toUpperCase();

        // Lock the FX rate row first so goblins cannot change rates mid-transaction
        BigDecimal rate = vaultCommands.lockExchangeRate("GALLEON", curr);
        if (rate == null) throw new IllegalArgumentException("Unsupported currency: " + curr);

        // Lock the target vault row simultaneously
        Map<String, Object> vault = vaultCommands.lockVault(vaultId);
        if (vault == null) throw new IllegalArgumentException("Vault #" + vaultId + " not found!");

        long galleonsToCredit = muggleAmount.divide(rate, 0, RoundingMode.FLOOR).longValue();
        if (galleonsToCredit <= 0) {
            throw new IllegalArgumentException("Amount too small to exchange for even 1 Galleon!");
        }

        vaultCommands.updateBalance(vaultId, "GALLEON", galleonsToCredit);
        vaultCommands.logTransaction(null, vaultId, "GALLEON", galleonsToCredit, "FX_EXCHANGE_" + curr);
        return String.format("Locked FX Rate (1 Galleon = %.2f %s) & Vault #%d -> Credited %d Galleons!",
                rate, curr, vaultId, galleonsToCredit);
    }
}
