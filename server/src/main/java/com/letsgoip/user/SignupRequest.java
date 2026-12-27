package com.letsgoip.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** 회원가입과 초기 설정을 한 번에 받는다. 이름, 연락처, 이메일은 받지 않는다. */
public record SignupRequest(
        @NotNull(message = LOGIN_ID_MESSAGE)
        @Pattern(regexp = LOGIN_ID, message = LOGIN_ID_MESSAGE) String loginId,
        @NotNull(message = PASSWORD_MESSAGE)
        @Pattern(regexp = PASSWORD, message = PASSWORD_MESSAGE) String password,
        Long schoolId,
        SchoolType schoolType,
        @Size(max = 50, message = "학과는 50자까지 쓸 수 있어요.") String department,
        @NotNull(message = "원서 접수 마감일을 알려주세요.") LocalDate deadline) {

    public static final String LOGIN_ID = "[a-z0-9_]{4,20}";
    public static final String LOGIN_ID_MESSAGE = "아이디는 영어 소문자, 숫자, _로 4~20자까지 쓸 수 있어요.";
    public static final String PASSWORD = "[!-~]{8,64}";
    public static final String PASSWORD_MESSAGE = "비밀번호는 영어, 숫자, 특수문자로 8자 이상 써주세요.";

    UserSettingRequest settings() {
        return new UserSettingRequest(schoolId, schoolType, department, deadline);
    }

    /** 비밀번호가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "SignupRequest[loginId=" + loginId + "]";
    }
}
