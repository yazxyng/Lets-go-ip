package com.letsgoip.user;

import com.letsgoip.global.TokenInterceptor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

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
}
