package com.example.wallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ledger_entries", indexes = {
    @Index(name = "idx_ledger_wallet_created", columnList = "wallet_id,createdAt"),
    @Index(name = "idx_ledger_reference", columnList = "referenceId")
})
public class LedgerEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long walletId;
    @Column(nullable = false, length = 20) private String entryType;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balanceAfter;
    @Column(nullable = false) private String referenceId;
    @Column(nullable = false) private Instant createdAt;

    protected LedgerEntry() {}
    public LedgerEntry(Long walletId, String entryType, BigDecimal amount,
                       BigDecimal balanceAfter, String referenceId) {
        this.walletId = walletId; this.entryType = entryType; this.amount = amount;
        this.balanceAfter = balanceAfter; this.referenceId = referenceId; this.createdAt = Instant.now();
    }
    public Long getId() { return id; }
    public Long getWalletId() { return walletId; }
    public String getEntryType() { return entryType; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getReferenceId() { return referenceId; }
    public Instant getCreatedAt() { return createdAt; }
}
