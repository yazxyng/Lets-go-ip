package com.letsgoip.auth;

import jakarta.validation.constraints.NotBlank;

/** 중요한 일을 하기 전에 비밀번호를 다시 확인할 때 쓴다. */
public record PasswordRequest(@NotBlank(message = "비밀번호를 적어주세요.") String password) {

    /** 비밀번호가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "PasswordRequest[]";
    }
}
