package com.example.sirh.modules.auth.service;

import com.example.sirh.modules.auth.entity.RefreshToken;

import java.util.Optional;

public interface IRefreshTokenService {

    RefreshToken createRefreshToken(Long userId);

    RefreshToken verifyExpiration(RefreshToken token);

    Optional<RefreshToken> findByToken(String token);

    void revokeAllUserTokens(Long userId);
}
