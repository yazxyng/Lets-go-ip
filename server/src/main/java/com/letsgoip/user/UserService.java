package com.letsgoip.user;

import com.letsgoip.auth.AuthService;
import com.letsgoip.auth.SessionService;
import com.letsgoip.global.ApiException;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.school.SchoolSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    static final int MIN_AGE = 14;
    static final int FIRST_BIRTH_YEAR = 1900;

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
        checkAge(signup.birthDate(), today);
        String email = signup.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 가입한 이메일이에요.");
        }
        User user = new User(signup.loginId(), passwordEncoder.encode(signup.password()), schoolType(request),
                request.schoolId(), department(request), today, request.deadline());
        user.changeProfile(signup.name().strip(), signup.birthDate(), signup.region(), email, today);
        String recoveryCode = authService.issueRecoveryCode(user);
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 쓰고 있는 아이디나 이메일이에요. 다시 확인해 주세요.");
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
        changeSettings(user, request);
        return UserResponse.of(user, school(user));
    }

    private void changeSettings(User user, UserSettingRequest request) {
        // 마감이 지난 뒤에도 학교나 학과는 고칠 수 있다.
        if (!request.deadline().equals(user.getDeadline())) {
            checkDeadline(request.deadline(), LocalDate.now(clock));
        }
        user.changeSettings(schoolType(request), request.schoolId(), department(request), request.deadline());
    }

    /** 비밀번호를 바꾸면 지금 쓰는 기기만 빼고 모두 로그아웃한다. */
    @Transactional
    public UserResponse updateProfile(User loginUser, String token, ProfileRequest request) {
        User user = userRepository.findById(loginUser.getId()).orElseThrow();
        String email = request.email().toLowerCase(Locale.ROOT);
        boolean loginIdChanged = !request.loginId().equals(user.getLoginId());
        boolean emailChanged = !email.equals(user.getEmail());
        if (loginIdChanged || emailChanged || request.newPassword() != null) {
            if (request.currentPassword() == null || request.currentPassword().isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "지금 비밀번호를 적어주세요.");
            }
            authService.checkPassword(user, request.currentPassword());
        }
        if (loginIdChanged && userRepository.existsByLoginId(request.loginId())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 쓰고 있는 아이디예요.");
        }
        if (emailChanged && userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 가입한 이메일이에요.");
        }
        checkAge(request.birthDate(), LocalDate.now(clock));
        changeSettings(user, request.settings());
        user.changeAccount(request.loginId(), request.name().strip(), request.birthDate(), request.region(), email);
        if (request.newPassword() != null) {
            user.changePassword(passwordEncoder.encode(request.newPassword()));
        }
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 쓰고 있는 아이디나 이메일이에요. 다시 확인해 주세요.");
        }
        UserResponse response = UserResponse.of(user, school(user));
        if (request.newPassword() != null) {
            sessionService.removeOthers(user, token);
        }
        return response;
    }

    @Transactional
    public UserResponse updatePlanSetting(User loginUser, PlanSettingRequest request) {
        User user = userRepository.findById(loginUser.getId()).orElseThrow();
        user.changePlanSetting(request.stage(), request.dailyCards());
        return UserResponse.of(user, school(user));
    }

    /** 만 14세 미만의 개인정보는 보호자 동의를 확인해야 받을 수 있는데, 아직 확인할 방법이 없다. */
    private void checkAge(LocalDate birthDate, LocalDate today) {
        if (birthDate.isAfter(today) || birthDate.getYear() < FIRST_BIRTH_YEAR) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "생년월일을 다시 확인해 주세요.");
        }
        if (birthDate.isAfter(today.minusYears(MIN_AGE))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "만 " + MIN_AGE + "세부터 가입할 수 있어요.");
        }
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
