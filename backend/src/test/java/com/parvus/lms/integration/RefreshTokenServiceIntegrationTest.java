package com.parvus.lms.integration;

import com.parvus.lms.entity.RefreshToken;
import com.parvus.lms.entity.UserAccount;
import com.parvus.lms.repository.RefreshTokenRepository;
import com.parvus.lms.repository.UserAccountRepository;
import com.parvus.lms.role.Role;
import com.parvus.lms.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * ВАЖНО: класс намеренно НЕ помечен @Transactional.
 * Если повесить @Transactional на тест, сервис присоединится к транзакции теста (REQUIRED),
 * а в конце теста всё откатится — и проверка "закоммитилась ли ревокация" станет бессмысленной.
 * Здесь каждый вызов сервиса — отдельная реальная транзакция с реальным COMMIT/ROLLBACK.
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("postgres")
class RefreshTokenServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private UserAccount user;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();

        // Уникальный email, чтобы тесты не конфликтовали по UNIQUE constraint
        user = userAccountRepository.save(
                new UserAccount("user-" + UUID.randomUUID() + "@test.com", "hashed", Role.ROLE_STUDENT)
        );
    }

    /**
     * Хелпер: сохраняет токен напрямую в БД в нужном состоянии (минуя сервис).
     */
    private RefreshToken saveToken(boolean revoked, Instant expiryDate) {
        return refreshTokenRepository.save(new RefreshToken(
                UUID.randomUUID().toString(),
                user,
                expiryDate,
                revoked,
                Instant.now()
        ));
    }

    @Test
    @DisplayName("Валидный токен: старый помечается revoked, возвращается новый активный токен")
    void rotate_WhenTokenIsValid_ShouldRevokeOldAndIssueNew() {
        // GIVEN
        RefreshToken oldToken = saveToken(false, Instant.now().plus(7, ChronoUnit.DAYS));

        // WHEN
        var newToken = refreshTokenService.rotateRefreshToken(oldToken.getToken());

        // THEN
        var tokenToTest = refreshTokenRepository.findByToken(oldToken.getToken())
                .orElseThrow(() -> new RuntimeException("Старый токен не найден в БД"));
        assertThat(tokenToTest.isRevoked()).isTrue();
        assertThat(newToken.getToken()).isNotEqualTo(tokenToTest.getToken());
        assertThat(newToken.isRevoked()).isFalse();
        assertThat(newToken.getUser().getEmail()).isEqualTo(user.getEmail());
    }

    @Test
    @DisplayName("Replay Attack: повторное использование отозванного токена отзывает ВСЕ токены пользователя")
    void rotate_WhenTokenAlreadyRevoked_ShouldRevokeAllUserTokensAndThrow() {
        // GIVEN
        RefreshToken stolenToken = saveToken(true, Instant.now().plus(7, ChronoUnit.DAYS));
        RefreshToken activeSession1 = saveToken(false, Instant.now().plus(7, ChronoUnit.DAYS));
        RefreshToken activeSession2 = saveToken(false, Instant.now().plus(7, ChronoUnit.DAYS));

        // WHEN + THEN (исключение)
        assertThatThrownBy(() -> refreshTokenService.rotateRefreshToken(stolenToken.getToken()))
                .isInstanceOf(SecurityException.class);

        // THEN (состояние БД после выхода из транзакции)
        RefreshToken activeToken1 = refreshTokenRepository.findByToken(activeSession1.getToken())
                .orElseThrow(() -> new RuntimeException("Токен сессии 1 не найден в БД"));
        RefreshToken activeToken2 = refreshTokenRepository.findByToken(activeSession2.getToken())
                .orElseThrow(() -> new RuntimeException("Токен сессии 2 не найден в БД"));

        assertThat(activeToken1.isRevoked()).isTrue();
        assertThat(activeToken2.isRevoked()).isTrue();
    }

    @Test
    @DisplayName("Просроченный токен: бросается исключение, но токен в БД помечается revoked")
    void rotate_WhenTokenExpired_ShouldMarkRevokedAndThrow() {
        // GIVEN
        RefreshToken expiredToken = saveToken(false, Instant.now().minus(1, ChronoUnit.DAYS));

        // WHEN + THEN (исключение)
        assertThatThrownBy(() -> refreshTokenService.rotateRefreshToken(expiredToken.getToken()))
                .isInstanceOf(IllegalArgumentException.class);

        // THEN (состояние БД)
        RefreshToken expiredTokenAfter = refreshTokenRepository.findByToken(expiredToken.getToken())
                .orElseThrow(() -> new RuntimeException("Просроченный токен не найден в БД"));

        assertThat(expiredTokenAfter.isRevoked()).isTrue();
    }

    @Test
    @DisplayName("Несуществующий токен: бросается IllegalArgumentException")
    void rotate_WhenTokenNotFound_ShouldThrow() {
        assertThatThrownBy(() -> refreshTokenService.rotateRefreshToken("non-existent-token"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
