package com.example.gringotts;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/vault")
@RequiredArgsConstructor
public class VaultController {

    private final VaultCommands vaultCommands;
    private final VaultLocker vaultLocker;

    // 1. Check SINGLE vault balance: http://localhost:8080/vault/single?vaultId=687
    @GetMapping("/single")
    public VaultDTO getSingleVault(@RequestParam Integer vaultId) {
        return vaultCommands.getSingleVault(vaultId);
    }

    // 2. List ALL vaults for one wizard: http://localhost:8080/vault/my-vaults?wizardId=1
    @GetMapping("/my-vaults")
    public List<VaultDTO> getMyVaults(@RequestParam Integer wizardId) {
        return vaultCommands.getWizardVaults(wizardId);
    }

    // 3. Check TOTAL combined balance across all vaults: http://localhost:8080/vault/total?wizardId=1
    @GetMapping("/total")
    public VaultDTO getTotalBalance(@RequestParam Integer wizardId) {
        return vaultCommands.getWizardTotalBalance(wizardId);
    }

    // 4. Wealth Leaderboard: http://localhost:8080/vault/leaderboard
    @GetMapping("/leaderboard")
    public List<VaultDTO> leaderboard() {
        return vaultCommands.getLeaderboard();
    }

    // 5a. Open account for a NEW wizard: http://localhost:8080/vault/open?name=Luna&house=Ravenclaw&vaultId=888&level=STANDARD&galleons=500
    @GetMapping("/open")
    public String open(@RequestParam String name,
                       @RequestParam String house,
                       @RequestParam Integer vaultId,
                       @RequestParam(defaultValue = "STANDARD") String level,
                       @RequestParam(defaultValue = "0") Long galleons) {
        return vaultLocker.openNewWizardAccount(name, house, vaultId, level, galleons);
    }

    // 5b. Open a SECOND vault for an EXISTING wizard: http://localhost:8080/vault/open-extra?wizardId=1&vaultId=999&level=DRAGON_GUARDED&galleons=10000
    @GetMapping("/open-extra")
    public String openExtra(@RequestParam Integer wizardId,
                            @RequestParam Integer vaultId,
                            @RequestParam(defaultValue = "STANDARD") String level,
                            @RequestParam(defaultValue = "0") Long galleons) {
        return vaultLocker.openAdditionalVault(wizardId, vaultId, level, galleons);
    }

    // 6. Deposit: http://localhost:8080/vault/deposit?vaultId=687&currency=GALLEON&amount=1000
    @GetMapping("/deposit")
    public String deposit(@RequestParam Integer vaultId,
                          @RequestParam String currency,
                          @RequestParam Long amount) {
        return vaultLocker.deposit(vaultId, currency, amount);
    }

    // 7. Withdraw: http://localhost:8080/vault/withdraw?vaultId=687&currency=GALLEON&amount=200
    @GetMapping("/withdraw")
    public String withdraw(@RequestParam Integer vaultId,
                           @RequestParam String currency,
                           @RequestParam Long amount) {
        return vaultLocker.withdraw(vaultId, currency, amount);
    }

    // 8. Transfer: http://localhost:8080/vault/transfer?from=101&to=687&currency=GALLEON&amount=5000
    @GetMapping("/transfer")
    public String transfer(@RequestParam Integer from,
                           @RequestParam Integer to,
                           @RequestParam String currency,
                           @RequestParam Long amount) {
        return vaultLocker.transfer(from, to, currency, amount);
    }

    // 9. FX Exchange (locks rate + vault): http://localhost:8080/vault/fx?vaultId=687&currency=CAD&amount=925
    @GetMapping("/fx")
    public String exchange(@RequestParam Integer vaultId,
                           @RequestParam String currency,
                           @RequestParam BigDecimal amount) {
        return vaultLocker.exchangeMuggleToGalleon(vaultId, currency, amount);
    }
}
