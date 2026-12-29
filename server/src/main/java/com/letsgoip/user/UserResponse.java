package com.letsgoip.user;

import com.letsgoip.school.SchoolSummary;
import java.time.LocalDate;

/**
 * @param school     목표 학교. 정하지 않았으면 null
 * @param dailyCards 하루 권장 카드 수
 */
public record UserResponse(String loginId, String name, LocalDate birthDate, String region, String email,
                           SchoolType schoolType, SchoolSummary school, String department, LocalDate startDate, LocalDate deadline,
                           Stage stage, int dailyCards) {

    static UserResponse of(User user, SchoolSummary school) {
        return new UserResponse(user.getLoginId(), user.getName(), user.getBirthDate(), user.getRegion(),
                user.getEmail(), user.getSchoolType(), school, user.getDepartment(), user.getStartDate(), user.getDeadline(),
                user.getStage(), user.getDailyCards());
    }
}
