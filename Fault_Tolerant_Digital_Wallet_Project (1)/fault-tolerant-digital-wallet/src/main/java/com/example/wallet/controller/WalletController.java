package com.example.wallet.controller;

import com.example.wallet.model.*;
import com.example.wallet.service.WalletService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WalletController {
    private final WalletService service;
    public WalletController(WalletService service) { this.service = service; }

    public record CreateWalletRequest(@NotBlank @Email String email) {}
    public record MoneyRequest(@NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String referenceId) {}
    public record TransferRequest(@NotNull Long fromWalletId, @NotNull Long toWalletId,
                                  @NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String referenceId) {}

    @PostMapping("/wallets")
    public Wallet create(@Valid @RequestBody CreateWalletRequest request) {
        return service.createWallet(request.email());
    }
    @GetMapping("/wallets/{id}")
    public Wallet get(@PathVariable Long id) { return service.getWallet(id); }
    @PostMapping("/wallets/{id}/deposit")
    public Wallet deposit(@PathVariable Long id, @Valid @RequestBody MoneyRequest request) {
        return service.addMoney(id, request.amount(), request.referenceId());
    }
    @PostMapping("/transfers")
    public String transfer(@Valid @RequestBody TransferRequest request) {
        service.transfer(request.fromWalletId(), request.toWalletId(), request.amount(), request.referenceId());
        return "Transfer completed";
    }
    @GetMapping("/wallets/{id}/ledger")
    public List<LedgerEntry> ledger(@PathVariable Long id) { return service.getLedger(id); }
}
