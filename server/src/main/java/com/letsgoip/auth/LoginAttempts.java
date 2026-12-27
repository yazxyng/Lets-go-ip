package com.letsgoip.auth;

import com.letsgoip.global.ApiException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** 비밀번호를 계속 넣어보며 맞히지 못하게 한다. 서버가 한 대라서 메모리에 둔다. */
@Component
@RequiredArgsConstructor
public class LoginAttempts {

    static final int MAX_FAILURES = 5;
    static final Duration WAIT = Duration.ofMinutes(5);

    private final Map<Long, Failures> failuresByUser = new ConcurrentHashMap<>();
    private final Clock clock;

    void check(Long userId) {
        Failures failures = failuresByUser.get(userId);
        if (failures != null && failures.count() >= MAX_FAILURES && !failures.isOver(clock.instant())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "잠시 쉬었다가 5분 뒤에 다시 로그인해 주세요.");
        }
    }

    void fail(Long userId) {
        Instant now = clock.instant();
        failuresByUser.merge(userId, new Failures(1, now),
                (old, first) -> old.isOver(now) ? first : new Failures(old.count() + 1, now));
    }

    void succeed(Long userId) {
        failuresByUser.remove(userId);
    }

    private record Failures(int count, Instant lastAt) {

        boolean isOver(Instant now) {
            return !now.isBefore(lastAt.plus(WAIT));
        }
    }
}
