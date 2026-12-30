package com.laiyb.ewallet.auth;

import com.laiyb.ewallet.user.User;
import com.laiyb.ewallet.user.UserRepository;
import com.laiyb.ewallet.wallet.Wallet;
import com.laiyb.ewallet.wallet.WalletRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {
    private final UserRepository users;
    private final WalletRepository wallets;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository users, WalletRepository wallets,
                       PasswordEncoder encoder, JwtEncoder jwtEncoder) {
        this.users = users;
        this.wallets = wallets;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
    }

    @Transactional   // user and wallet are both saved, or neither is
    public void register(AuthRequest req) {
        User user;
        try {
            user = users.saveAndFlush(new User(req.email(), encoder.encode(req.password())));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        wallets.save(new Wallet(user.getId()));
    }

    public TokenResponse login(AuthRequest req) {
        User user = users.findByEmail(req.email())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new TokenResponse(
                jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    }
}
