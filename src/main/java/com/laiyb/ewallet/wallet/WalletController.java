package com.laiyb.ewallet.wallet;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    public record WalletResponse(BigDecimal balance, String currency) {}

    private final WalletRepository wallets;

    public WalletController(WalletRepository wallets) { this.wallets = wallets; }

    @GetMapping
    public WalletResponse myWallet(@AuthenticationPrincipal Jwt jwt) {
        return wallets.findByUserId(Long.valueOf(jwt.getSubject()))
                .map(w -> new WalletResponse(w.getBalance(), w.getCurrency()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
