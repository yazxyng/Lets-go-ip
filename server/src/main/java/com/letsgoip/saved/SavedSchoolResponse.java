package com.letsgoip.saved;

import com.letsgoip.school.SchoolSummary;
import java.time.LocalDate;

/**
 * @param target   플래너의 목표 학교인지
 * @param deadline 원서 접수 마감일. 아직 모르면 null
 * @param daysLeft 마감일까지 남은 날. 마감일 당일은 0, 지났으면 음수, 마감일을 모르면 null
 */
public record SavedSchoolResponse(SchoolSummary school, boolean target, LocalDate deadline, Long daysLeft) {
}
