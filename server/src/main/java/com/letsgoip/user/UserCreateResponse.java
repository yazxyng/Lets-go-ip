package com.letsgoip.user;

import com.letsgoip.school.SchoolSummary;
import java.time.LocalDate;

/**
 * @param recoveryCode 비밀번호를 잊었을 때 쓰는 코드. 지금 한 번만 볼 수 있다.
 * @param school       목표 학교. 정하지 않았으면 null
 */
public record UserCreateResponse(String token, String recoveryCode, SchoolType schoolType, SchoolSummary school,
                                 String department, LocalDate startDate, LocalDate deadline) {

    static UserCreateResponse of(String token, String recoveryCode, User user, SchoolSummary school) {
        return new UserCreateResponse(token, recoveryCode, user.getSchoolType(), school,
                user.getDepartment(), user.getStartDate(), user.getDeadline());
    }
}
