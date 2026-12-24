package com.letsgoip.plan;

import com.letsgoip.card.Priority;

/** 일정 계산에 필요한 카드 정보 */
public record ScheduleCard(long id, Priority priority, int daysBeforeDeadline, String mergeGroup) {
}
