package com.letsgoip.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 정보 수정 화면의 값을 한 번에 받는다. 바꾸지 않는 값도 함께 보낸다.
 *
 * @param currentPassword 지금 비밀번호. 아이디, 비밀번호, 이메일을 바꿀 때만 필요하다.
 * @param newPassword     바꾸지 않으면 비운다.
 */
public record ProfileRequest(
        @NotNull(message = SignupRequest.LOGIN_ID_MESSAGE)
        @Pattern(regexp = SignupRequest.LOGIN_ID, message = SignupRequest.LOGIN_ID_MESSAGE) String loginId,
        String currentPassword,
        @Pattern(regexp = SignupRequest.PASSWORD, message = SignupRequest.PASSWORD_MESSAGE) String newPassword,
        @NotBlank(message = "이름을 적어주세요.")
        @Size(max = 20, message = "이름은 20자까지 쓸 수 있어요.") String name,
        @NotNull(message = "생년월일을 골라주세요.") LocalDate birthDate,
        @NotNull(message = SignupRequest.REGION_MESSAGE)
        @Pattern(regexp = SignupRequest.REGION, message = SignupRequest.REGION_MESSAGE) String region,
        @NotBlank(message = SignupRequest.EMAIL_MESSAGE)
        @Email(regexp = SignupRequest.EMAIL, message = SignupRequest.EMAIL_MESSAGE)
        @Size(max = 100, message = SignupRequest.EMAIL_MESSAGE) String email,
        Long schoolId,
        SchoolType schoolType,
        @Size(max = 50, message = "학과는 50자까지 쓸 수 있어요.") String department,
        @NotNull(message = "원서 접수 마감일을 알려주세요.") LocalDate deadline) {

    UserSettingRequest settings() {
        return new UserSettingRequest(schoolId, schoolType, department, deadline);
    }

    /** 비밀번호와 개인정보가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "ProfileRequest[]";
    }
}
