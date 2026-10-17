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

    @Transactional
    public RefreshToken rotateRefreshToken(String requestToken) {
        RefreshToken token = refreshTokenRepository.findByToken(requestToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh токен не найден!"));

        // Проверка на повторное использование (Replay Attack)
        if (token.isRevoked()) {
            // АННУЛИРУЕМ ВСЕ ТОКЕНЫ ПОЛЬЗОВАТЕЛЯ!
            refreshTokenRepository.revokeAllUserTokens(token.getUser());
            throw new SecurityException("Подозрение на компрометацию! Токен уже был использован. Все сессии отозваны.");
        }

        // Проверка на истечение срока
        if (token.getExpiryDate().isBefore(Instant.now())) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new IllegalArgumentException("Срок действия refresh токена истек!");
        }

        // Помечаем старый токен как отозванный/использованный
        token.setRevoked(true);
        refreshTokenRepository.save(token);

        // Создаем новый refresh токен для этого же пользователя
        return createRefreshToken(token.getUser());
    }

    @Transactional
    public void revokeAllUserTokens(UserAccount user) {
        refreshTokenRepository.revokeAllUserTokens(user);
    }
}
