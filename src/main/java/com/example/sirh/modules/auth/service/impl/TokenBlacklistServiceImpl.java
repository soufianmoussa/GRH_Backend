package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.entity.BlacklistedToken;
import com.example.sirh.modules.auth.repository.BlacklistedTokenRepository;
import com.example.sirh.modules.auth.security.JwtUtil;
import com.example.sirh.modules.auth.service.ITokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistServiceImpl implements ITokenBlacklistService {

    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public void blacklist(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        if (blacklistedTokenRepository.existsByToken(token)) {
            return;
        }

        Date expiration = jwtUtil.extractExpiration(token);
        LocalDateTime expiryDate = expiration.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        BlacklistedToken entry = BlacklistedToken.builder()
                .token(token)
                .expiryDate(expiryDate)
                .build();

        blacklistedTokenRepository.save(entry);
    }

    @Override
    public boolean isBlacklisted(String token) {
        return blacklistedTokenRepository.existsByToken(token);
    }

    /**
     * Purge expired blacklisted tokens every hour.
     * Once a token's natural expiry has passed, it no longer needs to be in the blacklist.
     */
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void purgeExpiredTokens() {
        blacklistedTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        log.debug("Purged expired blacklisted tokens");
    }
}
