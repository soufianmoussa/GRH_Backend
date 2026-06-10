package com.example.sirh.modules.auth.service.impl;

import com.example.sirh.modules.auth.service.*;

import com.example.sirh.modules.auth.entity.RefreshToken;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.RefreshTokenRepository;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.shared.exception.InvalidRefreshTokenException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements IRefreshTokenService {

    @Value("${jwt.refreshExpirationMs:604800000}")
    private long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé."));

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenDurationMs / 1000))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now()) || token.isRevoked()) {
            refreshTokenRepository.delete(token);
            throw new InvalidRefreshTokenException("Le token de rafraîchissement a expiré ou a été révoqué. Veuillez vous reconnecter.");
        }
        return token;
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    @Transactional
    public void deleteToken(RefreshToken token) {
        refreshTokenRepository.delete(token);
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(Long userId) {
        userRepository.findById(userId).ifPresent(user ->
                refreshTokenRepository.deleteByUser(user)
        );
    }
}
