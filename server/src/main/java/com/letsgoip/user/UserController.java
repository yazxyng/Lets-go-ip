package com.letsgoip.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "초기 설정, 토큰 발급")
    @SecurityRequirements
    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserCreateResponse create(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request);
    }
}
