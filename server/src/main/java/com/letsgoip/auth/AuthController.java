package com.letsgoip.auth;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.SignupRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 회원가입은 초기 설정과 함께 POST /users에서 한다. */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;

    @Operation(summary = "로그인", description = "받은 토큰을 X-User-Token 헤더에 넣어 보낸다. 90일 동안 쓸 수 있다.")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "로그아웃", description = "이 기기만 로그아웃한다.")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(name = TokenInterceptor.HEADER, required = false) String token) {
        if (token != null) {
            sessionService.remove(token);
        }
    }

    @Operation(summary = "복구 코드로 비밀번호 새로 정하기",
            description = "모든 기기에서 로그아웃되고, 새 토큰과 새 복구 코드를 준다. 쓴 코드는 다시 쓸 수 없다.")
    @SecurityRequirements
    @PostMapping("/password-reset")
    public PasswordResetResponse resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        return authService.resetPassword(request);
    }

    @Operation(summary = "아이디를 쓸 수 있는지 확인")
    @SecurityRequirements
    @GetMapping("/login-ids/{loginId}")
    public AvailabilityResponse checkLoginId(
            @PathVariable @Pattern(regexp = SignupRequest.LOGIN_ID, message = SignupRequest.LOGIN_ID_MESSAGE)
            String loginId) {
        return authService.checkLoginId(loginId);
    }

    @Operation(summary = "이메일을 쓸 수 있는지 확인", description = "이메일이 주소 기록에 남지 않도록 본문으로 받는다.")
    @SecurityRequirements
    @PostMapping("/email-check")
    public AvailabilityResponse checkEmail(@Valid @RequestBody EmailRequest request) {
        return authService.checkEmail(request.email());
    }
}
