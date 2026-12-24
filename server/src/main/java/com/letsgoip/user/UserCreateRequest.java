package com.letsgoip.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record UserCreateRequest(
        @NotNull(message = "학교 유형을 골라주세요.") SchoolType schoolType,
        @Size(max = 50, message = "학과는 50자까지 쓸 수 있어요.") String department,
        @NotNull(message = "원서 접수 마감일을 알려주세요.") LocalDate deadline) {
}
