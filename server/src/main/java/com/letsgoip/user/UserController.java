package com.letsgoip.user;

import com.letsgoip.auth.AuthService;
import com.letsgoip.auth.PasswordRequest;
import com.letsgoip.auth.RecoveryCodeResponse;
import com.letsgoip.global.TokenInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final WithdrawalService withdrawalService;

    @Operation(summary = "회원가입과 초기 설정, 토큰 발급", description = "schoolId와 schoolType 중 하나는 있어야 한다.")
    @SecurityRequirements
    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserCreateResponse create(@Valid @RequestBody SignupRequest request) {
        return userService.create(request);
    }

    @Operation(summary = "내 설정")
    @GetMapping("/users/me")
    public UserResponse get(@RequestAttribute(TokenInterceptor.USER) User user) {
        return userService.get(user);
    }

    @Operation(summary = "내 설정 수정", description = "바꾸지 않는 값도 함께 보낸다. 비운 값은 지워진다.")
    @PutMapping("/users/me")
    public UserResponse update(@RequestAttribute(TokenInterceptor.USER) User user,
                               @Valid @RequestBody UserSettingRequest request) {
        return userService.update(user, request);
    }

    @Operation(summary = "정보 수정", description = "아이디, 비밀번호, 이메일을 바꿀 때는 지금 비밀번호가 필요하다.")
    @PutMapping("/users/me/profile")
    public UserResponse updateProfile(@RequestAttribute(TokenInterceptor.USER) User user,
                                      @Parameter(hidden = true) @RequestHeader(TokenInterceptor.HEADER) String token,
                                      @Valid @RequestBody ProfileRequest request) {
        return userService.updateProfile(user, token, request);
    }

    @Operation(summary = "내 플랜 관리", description = "하루 권장 카드 수(1~5장)를 바꾸면 일정을 다시 짠다.")
    @PutMapping("/users/me/plan-setting")
    public UserResponse updatePlanSetting(@RequestAttribute(TokenInterceptor.USER) User user,
                                          @Valid @RequestBody PlanSettingRequest request) {
        return userService.updatePlanSetting(user, request);
    }

    @Operation(summary = "복구 코드 새로 받기", description = "전에 받은 코드는 쓸 수 없게 된다.")
    @PostMapping("/users/me/recovery-code")
    public RecoveryCodeResponse renewRecoveryCode(@RequestAttribute(TokenInterceptor.USER) User user,
                                                  @Valid @RequestBody PasswordRequest request) {
        return authService.renewRecoveryCode(user, request.password());
    }

    @Operation(summary = "회원 탈퇴", description = "모든 기록이 바로 지워지고 되돌릴 수 없다.")
    @PostMapping("/users/me/withdrawal")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdraw(@RequestAttribute(TokenInterceptor.USER) User user,
                         @Valid @RequestBody PasswordRequest request) {
        withdrawalService.withdraw(user, request.password());
    }
}
