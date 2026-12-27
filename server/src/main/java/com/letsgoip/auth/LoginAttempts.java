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

/** 비밀번호나 복구 코드를 계속 넣어보며 맞히지 못하게 한다. 서버가 한 대라서 메모리에 둔다. */
@Component
@RequiredArgsConstructor
public class LoginAttempts {

    static final int MAX_FAILURES = 5;
    static final Duration WAIT = Duration.ofMinutes(5);

    private final Map<Key, Failures> failuresByKey = new ConcurrentHashMap<>();
    private final Clock clock;

    void check(Type type, Long userId) {
        Failures failures = failuresByKey.get(new Key(type, userId));
        if (failures != null && failures.count() >= MAX_FAILURES && !failures.isOver(clock.instant())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "잠시 쉬었다가 5분 뒤에 다시 해주세요.");
        }
    }

    void fail(Type type, Long userId) {
        Instant now = clock.instant();
        failuresByKey.merge(new Key(type, userId), new Failures(1, now),
                (old, first) -> old.isOver(now) ? first : new Failures(old.count() + 1, now));
    }

    void succeed(Type type, Long userId) {
        failuresByKey.remove(new Key(type, userId));
    }

    /** 비밀번호를 여러 번 틀린 사람도 복구 코드는 바로 쓸 수 있도록 따로 센다. */
    enum Type {
        LOGIN, RECOVERY
    }

    private record Key(Type type, Long userId) {
    }

    private record Failures(int count, Instant lastAt) {

        boolean isOver(Instant now) {
            return !now.isBefore(lastAt.plus(WAIT));
        }
    }
}
