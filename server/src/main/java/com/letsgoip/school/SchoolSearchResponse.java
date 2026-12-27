package com.letsgoip.school;

import com.letsgoip.user.SchoolType;
import java.util.List;

/** @param totalCount 조건에 맞는 전체 학교 수 */
public record SchoolSearchResponse(int totalCount, List<SchoolSummary> schools) {

    public record SchoolSummary(Long id, String name, SchoolType type, SchoolCategory category, String region,
                                String address) {

        static SchoolSummary from(School school) {
            return new SchoolSummary(school.id(), school.name(), school.type(), school.category(), school.region(),
                    school.address());
        }
    }
}
