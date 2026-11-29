package com.example.wallet.service;

import com.example.wallet.model.*;
import com.example.wallet.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;

@Service
public class WalletService {
    private final WalletRepository wallets;
    private final LedgerRepository ledger;

    public WalletService(WalletRepository wallets, LedgerRepository ledger) {
        this.wallets = wallets; this.ledger = ledger;
    }

    @Transactional
    public Wallet createWallet(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (wallets.findByOwnerEmail(normalized).isPresent())
            throw new IllegalArgumentException("A wallet already exists for this email");
        return wallets.save(new Wallet(normalized));
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(Long id) {
        return wallets.findById(id).orElseThrow(() -> new NoSuchElementException("Wallet not found"));
    }

    @Transactional
    public Wallet addMoney(Long walletId, BigDecimal amount, String referenceId) {
        validateAmount(amount);
        Wallet wallet = getWallet(walletId);
        ensureNewReference(referenceId);
        wallet.setBalance(wallet.getBalance().add(amount));
        wallets.save(wallet);
        ledger.save(new LedgerEntry(walletId, "CREDIT", amount, wallet.getBalance(), referenceId));
        return wallet;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount, String referenceId) {
        validateAmount(amount);
        if (fromId.equals(toId)) throw new IllegalArgumentException("Source and destination wallets must differ");
        ensureNewReference(referenceId);

        // Consistent lock order reduces deadlock risk in concurrent transfers.
        Long firstId = Math.min(fromId, toId), secondId = Math.max(fromId, toId);
        Wallet first = wallets.findById(firstId).orElseThrow(() -> new NoSuchElementException("Wallet " + firstId + " not found"));
        Wallet second = wallets.findById(secondId).orElseThrow(() -> new NoSuchElementException("Wallet " + secondId + " not found"));
        Wallet source = fromId.equals(firstId) ? first : second;
        Wallet destination = toId.equals(firstId) ? first : second;

        if (source.getBalance().compareTo(amount) < 0) throw new IllegalStateException("Insufficient funds");
        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));
        wallets.save(source); wallets.save(destination);
        ledger.save(new LedgerEntry(fromId, "TRANSFER_DEBIT", amount, source.getBalance(), referenceId));
        ledger.save(new LedgerEntry(toId, "TRANSFER_CREDIT", amount, destination.getBalance(), referenceId));
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> getLedger(Long walletId) {
        getWallet(walletId);
        return ledger.findByWalletIdOrderByCreatedAtDesc(walletId);
    }

    private void ensureNewReference(String referenceId) {
        if (referenceId == null || referenceId.isBlank()) throw new IllegalArgumentException("referenceId is required");
        if (ledger.existsByReferenceId(referenceId)) throw new IllegalArgumentException("Duplicate referenceId");
    }
    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2)
            throw new IllegalArgumentException("Amount must be positive and have at most 2 decimal places");
    }
}
