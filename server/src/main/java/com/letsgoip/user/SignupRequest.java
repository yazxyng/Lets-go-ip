package com.letsgoip.user;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 회원가입과 초기 설정을 한 번에 받는다.
 *
 * @param region 거주 지역. 서울, 경기, 전남처럼 줄임말로 받는다.
 */
public record SignupRequest(
        @NotNull(message = LOGIN_ID_MESSAGE)
        @Pattern(regexp = LOGIN_ID, message = LOGIN_ID_MESSAGE) String loginId,
        @NotNull(message = PASSWORD_MESSAGE)
        @Pattern(regexp = PASSWORD, message = PASSWORD_MESSAGE) String password,
        @NotBlank(message = "이름을 적어주세요.")
        @Size(max = 20, message = "이름은 20자까지 쓸 수 있어요.") String name,
        @NotNull(message = "생년월일을 골라주세요.") LocalDate birthDate,
        @NotNull(message = REGION_MESSAGE)
        @Pattern(regexp = REGION, message = REGION_MESSAGE) String region,
        @NotBlank(message = EMAIL_MESSAGE)
        @Email(regexp = EMAIL, message = EMAIL_MESSAGE)
        @Size(max = 100, message = EMAIL_MESSAGE) String email,
        @NotNull(message = TERMS_MESSAGE)
        @AssertTrue(message = TERMS_MESSAGE) Boolean termsAgreed,
        Long schoolId,
        SchoolType schoolType,
        @Size(max = 50, message = "학과는 50자까지 쓸 수 있어요.") String department,
        @NotNull(message = "원서 접수 마감일을 알려주세요.") LocalDate deadline) {

    public static final String LOGIN_ID = "[a-z0-9_]{4,20}";
    public static final String LOGIN_ID_MESSAGE = "아이디는 영어 소문자, 숫자, _로 4~20자까지 쓸 수 있어요.";
    public static final String PASSWORD = "[!-~]{8,64}";
    public static final String PASSWORD_MESSAGE = "비밀번호는 영어, 숫자, 특수문자로 8자 이상 써주세요.";
    public static final String REGION = "서울|부산|대구|인천|광주|대전|울산|세종|경기|강원|충북|충남|전북|전남|경북|경남|제주";
    public static final String REGION_MESSAGE = "거주 지역을 골라주세요.";
    public static final String EMAIL = "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+";
    public static final String EMAIL_MESSAGE = "이메일 주소를 다시 확인해 주세요.";
    public static final String TERMS_MESSAGE = "필수 약관에 동의해야 가입할 수 있어요.";

    UserSettingRequest settings() {
        return new UserSettingRequest(schoolId, schoolType, department, deadline);
    }

    /** 비밀번호와 개인정보가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "SignupRequest[loginId=" + loginId + "]";
    }
}
