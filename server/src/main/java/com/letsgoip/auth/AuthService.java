package com.letsgoip.auth;

import com.letsgoip.auth.LoginAttempts.Type;
import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SessionService sessionService;
    private final LoginAttempts loginAttempts;
    private final PasswordEncoder passwordEncoder;

    /** 아이디와 비밀번호 중 무엇이 틀렸는지는 알려주지 않는다. */
    public LoginResponse login(LoginRequest request) {
        User user = findUser(request.loginId())
                .filter(found -> matches(Type.LOGIN, found, request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "아이디나 비밀번호를 다시 확인해 주세요."));
        return new LoginResponse(sessionService.issue(user));
    }

    public AvailabilityResponse checkLoginId(String loginId) {
        return new AvailabilityResponse(!userRepository.existsByLoginId(loginId));
    }

    public AvailabilityResponse checkEmail(String email) {
        return new AvailabilityResponse(!userRepository.existsByEmail(email.toLowerCase(Locale.ROOT)));
    }

    /** 비밀번호를 바꾸고 모든 기기에서 로그아웃한 뒤 새로 로그인한다. 복구 코드는 한 번만 쓸 수 있다. */
    @Transactional
    public PasswordResetResponse resetPassword(PasswordResetRequest request) {
        User user = findUser(request.loginId())
                .filter(found -> matches(Type.RECOVERY, found, RecoveryCode.normalize(request.recoveryCode()),
                        found.getRecoveryCodeHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "아이디나 복구 코드를 다시 확인해 주세요."));
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        String recoveryCode = issueRecoveryCode(user);
        sessionService.removeAll(user);
        loginAttempts.succeed(Type.LOGIN, user.getId());
        return new PasswordResetResponse(sessionService.issue(user), recoveryCode);
    }

    /** 복구 코드를 잃어버렸을 때 새로 만든다. */
    @Transactional
    public RecoveryCodeResponse renewRecoveryCode(User loginUser, String password) {
        checkPassword(loginUser, password);
        return new RecoveryCodeResponse(issueRecoveryCode(userRepository.findById(loginUser.getId()).orElseThrow()));
    }

    /** 코드는 해시만 저장하므로 지금 한 번만 보여줄 수 있다. */
    public String issueRecoveryCode(User user) {
        String code = RecoveryCode.create();
        user.changeRecoveryCode(passwordEncoder.encode(RecoveryCode.normalize(code)));
        return code;
    }

    /** 로그인은 되어 있으므로 401이 아니라 400을 준다. 화면이 로그아웃된 것으로 착각하지 않게 하기 위해서다. */
    public void checkPassword(User user, String password) {
        if (!matches(Type.LOGIN, user, password, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "비밀번호를 다시 확인해 주세요.");
        }
    }

    private Optional<User> findUser(String loginId) {
        return userRepository.findByLoginId(loginId.strip().toLowerCase(Locale.ROOT));
    }

    private boolean matches(Type type, User user, String secret, String hash) {
        loginAttempts.check(type, user.getId());
        if (hash == null || !passwordEncoder.matches(secret, hash)) {
            loginAttempts.fail(type, user.getId());
            return false;
        }
        loginAttempts.succeed(type, user.getId());
        return true;
    }
}
