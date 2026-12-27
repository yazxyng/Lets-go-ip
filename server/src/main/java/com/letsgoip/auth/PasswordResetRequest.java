package com.letsgoip.auth;

import com.letsgoip.user.SignupRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
        @NotBlank(message = "아이디를 적어주세요.") String loginId,
        @NotBlank(message = "복구 코드를 적어주세요.")
        @Size(max = 30, message = "복구 코드를 다시 확인해 주세요.") String recoveryCode,
        @NotNull(message = SignupRequest.PASSWORD_MESSAGE)
        @Pattern(regexp = SignupRequest.PASSWORD, message = SignupRequest.PASSWORD_MESSAGE) String newPassword) {

    /** 비밀번호와 코드가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "PasswordResetRequest[loginId=" + loginId + "]";
    }
}
