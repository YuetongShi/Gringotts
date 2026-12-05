package com.example.gringotts;

import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface VaultCommands {

    // 1a. Create a brand-new wizard profile
    @Insert("INSERT INTO wizards (name, house) VALUES (#{wizardName}, #{house})")
    @Options(useGeneratedKeys = true, keyProperty = "wizardId", keyColumn = "wizard_id")
    int insertWizard(VaultDTO wizard);

    // 1b. Open a vault for an existing wizard (supports multiple vaults per wizard!)
    @Insert("INSERT INTO vaults (vault_id, wizard_id, security_level, galleon_balance, sickle_balance, knut_balance) " +
            "VALUES (#{vaultId}, #{wizardId}, #{securityLevel}, #{galleons}, 0, 0)")
    int insertVault(@Param("vaultId") Integer vaultId,
                    @Param("wizardId") Integer wizardId,
                    @Param("securityLevel") String securityLevel,
                    @Param("galleons") Long galleons);

    // 2. Query a SINGLE vault's details & balance
    @Select("SELECT v.vault_id AS vaultId, v.wizard_id AS wizardId, w.name AS wizardName, " +
            "v.security_level AS securityLevel, v.galleon_balance AS totalGalleons, " +
            "v.sickle_balance AS totalSickles, v.knut_balance AS totalKnuts " +
            "FROM vaults v JOIN wizards w ON v.wizard_id = w.wizard_id " +
            "WHERE v.vault_id = #{vaultId}")
    VaultDTO getSingleVault(@Param("vaultId") Integer vaultId);

    // 3. Query ALL vaults owned by a specific wizard
    @Select("SELECT v.vault_id AS vaultId, v.wizard_id AS wizardId, w.name AS wizardName, " +
            "v.security_level AS securityLevel, v.galleon_balance AS totalGalleons, " +
            "v.sickle_balance AS totalSickles, v.knut_balance AS totalKnuts " +
            "FROM vaults v JOIN wizards w ON v.wizard_id = w.wizard_id " +
            "WHERE v.wizard_id = #{wizardId} ORDER BY v.vault_id ASC")
    List<VaultDTO> getWizardVaults(@Param("wizardId") Integer wizardId);

    // 4. Query TOTAL aggregated balance across all vaults of a wizard
    @Select("SELECT w.wizard_id AS wizardId, w.name AS wizardName, w.house AS house, " +
            "COUNT(v.vault_id) AS vaultCount, " +
            "COALESCE(SUM(v.galleon_balance), 0) AS totalGalleons, " +
            "COALESCE(SUM(v.sickle_balance), 0) AS totalSickles, " +
            "COALESCE(SUM(v.knut_balance), 0) AS totalKnuts, " +
            "ROUND(COALESCE(SUM(v.galleon_balance + v.sickle_balance / 17.0 + v.knut_balance / 493.0), 0), 2) AS netWorthInGalleons " +
            "FROM wizards w LEFT JOIN vaults v ON w.wizard_id = v.wizard_id " +
            "WHERE w.wizard_id = #{wizardId} " +
            "GROUP BY w.wizard_id, w.name, w.house")
    VaultDTO getWizardTotalBalance(@Param("wizardId") Integer wizardId);

    // 5. Pessimistic row lock on a vault (prevents concurrent overdrafts)
    @Select("SELECT vault_id, galleon_balance, sickle_balance, knut_balance " +
            "FROM vaults WHERE vault_id = #{vaultId} FOR UPDATE")
    Map<String, Object> lockVault(@Param("vaultId") Integer vaultId);

    // 6. Pessimistic row lock on FX rate (prevents rate changes mid-exchange!)
    @Select("SELECT rate FROM exchange_rates " +
            "WHERE from_currency = #{from} AND to_currency = #{to} FOR UPDATE")
    BigDecimal lockExchangeRate(@Param("from") String from, @Param("to") String to);

    // 7. Update balance dynamically by currency type
    @Update("<script>" +
            "UPDATE vaults SET " +
            "<if test='currency == \"GALLEON\"'> galleon_balance = galleon_balance + #{delta} </if>" +
            "<if test='currency == \"SICKLE\"'> sickle_balance = sickle_balance + #{delta} </if>" +
            "<if test='currency == \"KNUT\"'> knut_balance = knut_balance + #{delta} </if>" +
            "WHERE vault_id = #{vaultId}" +
            "</script>")
    int updateBalance(@Param("vaultId") Integer vaultId,
                      @Param("currency") String currency,
                      @Param("delta") Long delta);

    // 8. Record audit trail in transactions ledger
    @Insert("INSERT INTO transactions (from_vault_id, to_vault_id, currency_type, amount, tx_type) " +
            "VALUES (#{fromVaultId}, #{toVaultId}, #{currency}, #{amount}, #{txType})")
    int logTransaction(@Param("fromVaultId") Integer fromVaultId,
                       @Param("toVaultId") Integer toVaultId,
                       @Param("currency") String currency,
                       @Param("amount") Long amount,
                       @Param("txType") String txType);

    // 9. Wizard Wealth Leaderboard using LEFT JOIN + Window Function RANK()
    @Select("SELECT " +
            "  w.wizard_id AS wizardId, " +
            "  w.name AS wizardName, " +
            "  w.house AS house, " +
            "  COUNT(v.vault_id) AS vaultCount, " +
            "  COALESCE(SUM(v.galleon_balance), 0) AS totalGalleons, " +
            "  COALESCE(SUM(v.sickle_balance), 0) AS totalSickles, " +
            "  COALESCE(SUM(v.knut_balance), 0) AS totalKnuts, " +
            "  ROUND(COALESCE(SUM(v.galleon_balance + v.sickle_balance / 17.0 + v.knut_balance / 493.0), 0), 2) AS netWorthInGalleons, " +
            "  RANK() OVER (ORDER BY COALESCE(SUM(v.galleon_balance + v.sickle_balance / 17.0 + v.knut_balance / 493.0), 0) DESC) AS wealthRank " +
            "FROM wizards w " +
            "LEFT JOIN vaults v ON w.wizard_id = v.wizard_id " +
            "GROUP BY w.wizard_id, w.name, w.house")
    List<VaultDTO> getLeaderboard();
}
