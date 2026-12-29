package com.letsgoip.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** @param dailyCards 하루 권장 카드 수 */
public record PlanSettingRequest(
        @NotNull(message = "준비 상태를 골라주세요.") Stage stage,
        @NotNull(message = DAILY_CARDS_MESSAGE)
        @Min(value = 1, message = DAILY_CARDS_MESSAGE)
        @Max(value = 5, message = DAILY_CARDS_MESSAGE) Integer dailyCards) {

    static final String DAILY_CARDS_MESSAGE = "하루 카드 수는 1장부터 5장까지 고를 수 있어요.";
}
