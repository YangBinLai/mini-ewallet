package com.laiyb.ewallet.transaction;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) { this.service = service; }

    @PostMapping("/wallet/topup")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse topUp(@AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody TopUpRequest req) {
        return service.topUp(Long.valueOf(jwt.getSubject()), req.amount());
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse transfer(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody TransferRequest req) {
        return service.transfer(Long.valueOf(jwt.getSubject()), req.recipientEmail(), req.amount());
    }
}
