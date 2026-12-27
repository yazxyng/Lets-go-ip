package com.letsgoip.saved;

import java.time.LocalDate;

/**
 * 학교 상세 화면에서 저장 버튼과 디데이를 그릴 때 쓴다.
 *
 * @param saved    저장한 학교인지
 * @param target   플래너의 목표 학교인지
 * @param deadline 원서 접수 마감일. 아직 모르면 null
 * @param daysLeft 마감일까지 남은 날. 마감일 당일은 0, 지났으면 음수, 마감일을 모르면 null
 */
public record SchoolStatusResponse(boolean saved, boolean target, LocalDate deadline, Long daysLeft) {
}
