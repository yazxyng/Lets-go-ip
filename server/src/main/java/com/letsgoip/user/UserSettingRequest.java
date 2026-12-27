package com.letsgoip.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 설정 수정에 쓴다. 초기 설정은 SignupRequest로 받는다.
 *
 * @param schoolId   목표 학교. 아직 정하지 않았으면 비운다.
 * @param schoolType 목표 학교를 고르면 그 학교의 유형을 쓰므로 비워도 된다.
 */
public record UserSettingRequest(
        Long schoolId,
        SchoolType schoolType,
        @Size(max = 50, message = "학과는 50자까지 쓸 수 있어요.") String department,
        @NotNull(message = "원서 접수 마감일을 알려주세요.") LocalDate deadline) {
}
