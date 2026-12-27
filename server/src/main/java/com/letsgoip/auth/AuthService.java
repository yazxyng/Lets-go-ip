package com.letsgoip.auth;

import com.letsgoip.global.ApiException;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SessionService sessionService;
    private final LoginAttempts loginAttempts;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByLoginId(request.loginId().strip().toLowerCase(Locale.ROOT))
                .orElseThrow(this::wrong);
        loginAttempts.check(user.getId());
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            loginAttempts.fail(user.getId());
            throw wrong();
        }
        loginAttempts.succeed(user.getId());
        return new LoginResponse(sessionService.issue(user));
    }

    public LoginIdResponse checkLoginId(String loginId) {
        return new LoginIdResponse(!userRepository.existsByLoginId(loginId));
    }

    /** 아이디와 비밀번호 중 무엇이 틀렸는지는 알려주지 않는다. */
    private ApiException wrong() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "아이디나 비밀번호를 다시 확인해 주세요.");
    }
}
