package com.letsgoip.user;

import com.letsgoip.school.SchoolSummary;
import java.time.LocalDate;

/** @param school 목표 학교. 정하지 않았으면 null */
public record UserResponse(String loginId, SchoolType schoolType, SchoolSummary school, String department,
                           LocalDate startDate, LocalDate deadline) {

    static UserResponse of(User user, SchoolSummary school) {
        return new UserResponse(user.getLoginId(), user.getSchoolType(), school, user.getDepartment(),
                user.getStartDate(), user.getDeadline());
    }
}
