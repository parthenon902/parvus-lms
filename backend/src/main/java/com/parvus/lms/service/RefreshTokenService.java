package com.parvus.lms.service;

import com.parvus.lms.entity.RefreshToken;
import com.parvus.lms.entity.UserAccount;
import com.parvus.lms.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration-days:7}")
    private long refreshExpirationDays;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public RefreshToken createRefreshToken(UserAccount user) {
        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID().toString(),
                user,
                Instant.now().plus(refreshExpirationDays, ChronoUnit.DAYS),
                false,
                Instant.now()
        );
        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional(noRollbackFor = {SecurityException.class, IllegalArgumentException.class})
    public RefreshToken rotateRefreshToken(String requestToken) {
        RefreshToken token = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh токен не найдений!"));

        if (token.isRevoked()) {
            refreshTokenRepository.revokeAllUserTokens(token.getUser());
            throw new SecurityException("Підозра.");
        }

        if (token.getExpiryDate().isBefore(Instant.now())) {
            token.setRevoked(true);
            throw new IllegalArgumentException("термін дії refresh токена зтік!");
        }

        token.setRevoked(true);

        return createRefreshToken(token.getUser());
    }

    @Transactional
    public void revokeAllUserTokens(UserAccount user) {
        refreshTokenRepository.revokeAllUserTokens(user);
    }
}
