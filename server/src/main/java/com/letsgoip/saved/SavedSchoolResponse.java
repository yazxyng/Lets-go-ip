package com.letsgoip.saved;

import com.letsgoip.school.SchoolSummary;

/** @param target 플래너의 목표 학교인지 */
public record SavedSchoolResponse(SchoolSummary school, boolean target) {
}
