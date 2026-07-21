package com.storage.management.service;

import com.storage.management.entity.BlacklistedToken;
import com.storage.management.repository.BlacklistedTokenRepository;
import com.storage.management.security.jwt.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Date;
import io.jsonwebtoken.Claims;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public void blacklistToken(String token) {
        if (!blacklistedTokenRepository.existsByToken(token)) {
            // Extract expiration date from the token to know when it naturally expires
            Date expirationDate = jwtService.extractClaim(token, Claims::getExpiration);

            BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                    .token(token)
                    .expiresAt(expirationDate)
                    .build();

            blacklistedTokenRepository.save(blacklistedToken);
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokenRepository.existsByToken(token);
    }
}