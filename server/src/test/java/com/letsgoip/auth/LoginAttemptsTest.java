package com.letsgoip.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.letsgoip.auth.LoginAttempts.Type;
import com.letsgoip.global.ApiException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class LoginAttemptsTest {

    Instant now = Instant.parse("2026-10-01T00:00:00Z");
    LoginAttempts attempts = new LoginAttempts(new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneId.of("Asia/Seoul");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    });

    @Test
    void 기다리면_다시_처음부터_셀_수_있다() {
        fail(LoginAttempts.MAX_FAILURES);
        assertThatThrownBy(() -> attempts.check(Type.LOGIN, 1L)).isInstanceOf(ApiException.class);
        assertThatCode(() -> attempts.check(Type.LOGIN, 2L)).doesNotThrowAnyException();
        assertThatCode(() -> attempts.check(Type.RECOVERY, 1L)).doesNotThrowAnyException();

        now = now.plus(LoginAttempts.WAIT);
        assertThatCode(() -> attempts.check(Type.LOGIN, 1L)).doesNotThrowAnyException();
        fail(1);
        assertThatCode(() -> attempts.check(Type.LOGIN, 1L)).doesNotThrowAnyException();
    }

    @Test
    void 성공하면_틀린_횟수를_잊는다() {
        fail(LoginAttempts.MAX_FAILURES - 1);
        attempts.succeed(Type.LOGIN, 1L);
        fail(1);
        assertThatCode(() -> attempts.check(Type.LOGIN, 1L)).doesNotThrowAnyException();
    }

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            attempts.fail(Type.LOGIN, 1L);
        }
    }
}
