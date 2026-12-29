package com.letsgoip.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** @param note 시험 기간처럼 짧게 적는 이유. 비워도 된다. */
public record PaceRequest(
        @NotNull(message = "준비 상태를 골라주세요.") Pace pace,
        @Size(max = 20, message = "이유는 20자까지 쓸 수 있어요.") String note) {
}
