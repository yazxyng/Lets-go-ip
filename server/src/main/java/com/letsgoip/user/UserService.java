package com.letsgoip.user;

import com.letsgoip.auth.AuthService;
import com.letsgoip.auth.SessionService;
import com.letsgoip.global.ApiException;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.school.SchoolSummary;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SchoolStore schoolStore;
    private final AuthService authService;
    private final SessionService sessionService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Transactional
    public UserCreateResponse create(SignupRequest signup) {
        UserSettingRequest request = signup.settings();
        LocalDate today = LocalDate.now(clock);
        checkDeadline(request.deadline(), today);
        User user = new User(signup.loginId(), passwordEncoder.encode(signup.password()), schoolType(request),
                request.schoolId(), department(request), today, request.deadline());
        String recoveryCode = authService.issueRecoveryCode(user);
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 쓰고 있는 아이디예요. 다른 아이디를 골라주세요.");
        }
        return UserCreateResponse.of(sessionService.issue(user), recoveryCode, user, school(user));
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
}
