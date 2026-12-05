package com.example.gringotts;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class VaultDTO {
    // Wizard & Leaderboard fields
    private Integer wizardId;
    private String wizardName;
    private String house;
    private Integer vaultCount;
    private Long totalGalleons;
    private Long totalSickles;
    private Long totalKnuts;
    private BigDecimal netWorthInGalleons;
    private Integer wealthRank;

    // Single Vault detail fields
    private Integer vaultId;
    private String securityLevel;
}
