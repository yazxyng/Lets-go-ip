package com.letsgoip.auth;

/** @param recoveryCode 새 복구 코드. 전에 쓰던 코드는 더 이상 쓸 수 없다. */
public record PasswordResetResponse(String token, String recoveryCode) {
}
