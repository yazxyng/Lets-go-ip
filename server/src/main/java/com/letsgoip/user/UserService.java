package com.letsgoip.user;

import com.letsgoip.global.ApiException;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.school.SchoolSummary;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final SchoolStore schoolStore;
    private final Clock clock;

    @Transactional
    public UserCreateResponse create(UserSettingRequest request) {
        LocalDate today = LocalDate.now(clock);
        checkDeadline(request.deadline(), today);
        User user = userRepository.save(new User(newToken(), schoolType(request), request.schoolId(),
                department(request), today, request.deadline()));
        return UserCreateResponse.of(user, school(user));
    }

    public UserResponse get(User user) {
        return UserResponse.of(user, school(user));
    }

    /** 완료 기록, 메모, 쉬는 날은 그대로 두고 일정만 새 마감일에 맞춰 다시 계산되게 한다. */
    @Transactional
    public UserResponse update(User loginUser, UserSettingRequest request) {
        User user = userRepository.findById(loginUser.getId()).orElseThrow();
        // 마감이 지난 뒤에도 학교나 학과는 고칠 수 있다.
        if (!request.deadline().equals(user.getDeadline())) {
            checkDeadline(request.deadline(), LocalDate.now(clock));
        }
        user.changeSettings(schoolType(request), request.schoolId(), department(request), request.deadline());
        return UserResponse.of(user, school(user));
    }

    private void checkDeadline(LocalDate deadline, LocalDate today) {
        if (deadline.isBefore(today)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "마감일은 오늘이나 그 이후로 골라주세요.");
        }
    }

    private SchoolType schoolType(UserSettingRequest request) {
        if (request.schoolId() != null) {
            return schoolStore.findById(request.schoolId()).map(School::type)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "학교를 찾지 못했어요. 다시 골라주세요."));
        }
        if (request.schoolType() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "학교나 학교 유형을 골라주세요.");
        }
        return request.schoolType();
    }

    private String department(UserSettingRequest request) {
        return request.department() == null || request.department().isBlank() ? null : request.department().strip();
    }

    private SchoolSummary school(User user) {
        return user.getSchoolId() == null ? null
                : schoolStore.findById(user.getSchoolId()).map(SchoolSummary::from).orElse(null);
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
