package com.letsgoip.user;

import java.time.LocalDate;

public record UserCreateResponse(String token, SchoolType schoolType, String department, LocalDate startDate,
                                 LocalDate deadline) {

    static UserCreateResponse from(User user) {
        return new UserCreateResponse(user.getToken(), user.getSchoolType(), user.getDepartment(),
                user.getStartDate(), user.getDeadline());
    }
}
