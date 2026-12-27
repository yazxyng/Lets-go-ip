package com.letsgoip.saved;

import java.time.LocalDate;

/** @param deadline 원서 접수 마감일. 아직 모르면 null */
public record DeadlineRequest(LocalDate deadline) {
}
