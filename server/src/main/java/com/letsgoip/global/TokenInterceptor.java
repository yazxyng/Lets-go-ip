package com.letsgoip.global;

import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 토큰 헤더로 사용자를 찾아 요청에 담는다. 컨트롤러에서는 @RequestAttribute(USER)로 꺼낸다. */
@Component
@RequiredArgsConstructor
public class TokenInterceptor implements HandlerInterceptor {

    public static final String HEADER = "X-User-Token";
    public static final String USER = "user";

    private final UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        User user = Optional.ofNullable(request.getHeader(HEADER))
                .flatMap(userRepository::findByToken)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "처음 설정부터 다시 시작해 주세요."));
        request.setAttribute(USER, user);
        return true;
    }
}
