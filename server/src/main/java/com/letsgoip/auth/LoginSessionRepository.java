package com.letsgoip.auth;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LoginSessionRepository extends JpaRepository<LoginSession, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<LoginSession> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteByUserIdAndExpiresOnBefore(Long userId, LocalDate date);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from LoginSession x where x.user.id = :userId")
    void deleteAllByUserId(Long userId);

    void deleteByUserIdAndTokenHashNot(Long userId, String tokenHash);
}
