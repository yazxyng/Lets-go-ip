package com.letsgoip.auth;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<LoginSession> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteByUserIdAndExpiresOnBefore(Long userId, LocalDate date);
}
