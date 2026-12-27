package com.letsgoip.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "아이디를 적어주세요.") String loginId,
        @NotBlank(message = "비밀번호를 적어주세요.") String password) {

    /** 비밀번호가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "LoginRequest[loginId=" + loginId + "]";
    }
}
