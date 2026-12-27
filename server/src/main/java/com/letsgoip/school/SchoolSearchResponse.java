package com.letsgoip.school;

import java.util.List;

/** @param totalCount 조건에 맞는 전체 학교 수 */
public record SchoolSearchResponse(int totalCount, List<SchoolSummary> schools) {
}
