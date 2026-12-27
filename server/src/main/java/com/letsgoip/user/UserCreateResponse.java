package com.letsgoip.user;

import com.letsgoip.school.SchoolSummary;
import java.time.LocalDate;

/** @param school 목표 학교. 정하지 않았으면 null */
public record UserCreateResponse(String token, SchoolType schoolType, SchoolSummary school, String department,
                                 LocalDate startDate, LocalDate deadline) {

    static UserCreateResponse of(User user, SchoolSummary school) {
        return new UserCreateResponse(user.getToken(), user.getSchoolType(), school, user.getDepartment(),
                user.getStartDate(), user.getDeadline());
    }
}
