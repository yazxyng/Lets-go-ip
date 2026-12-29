package com.letsgoip.auth;

import com.letsgoip.user.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그인 토큰을 발급하고 확인한다. */
@Service
@RequiredArgsConstructor
public class SessionService {

    static final int VALID_DAYS = 90;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LoginSessionRepository sessionRepository;
    private final Clock clock;

    @Transactional
    public String issue(User user) {
        LocalDate today = LocalDate.now(clock);
        sessionRepository.deleteByUserIdAndExpiresOnBefore(user.getId(), today);
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessionRepository.save(new LoginSession(hash(token), user, today.plusDays(VALID_DAYS)));
        return token;
    }

    public Optional<User> findUser(String token) {
        LocalDate today = LocalDate.now(clock);
        return sessionRepository.findByTokenHash(hash(token))
                .filter(session -> !session.getExpiresOn().isBefore(today))
                .map(LoginSession::getUser);
    }

    @Transactional
    public void remove(String token) {
        sessionRepository.deleteByTokenHash(hash(token));
    }

    /** 모든 기기에서 로그아웃한다. */
    @Transactional
    public void removeAll(User user) {
        sessionRepository.deleteAllByUserId(user.getId());
    }

    /** 지금 쓰는 기기만 남기고 로그아웃한다. */
    @Transactional
    public void removeOthers(User user, String token) {
        sessionRepository.deleteByUserIdAndTokenHashNot(user.getId(), hash(token));
    }

    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
