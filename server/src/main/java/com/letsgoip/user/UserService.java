package com.letsgoip.user;

import com.letsgoip.global.ApiException;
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
    private final Clock clock;

    @Transactional
    public UserCreateResponse create(UserCreateRequest request) {
        LocalDate today = LocalDate.now(clock);
        if (request.deadline().isBefore(today)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "마감일은 오늘이나 그 이후로 골라주세요.");
        }
        User user = new User(newToken(), request.schoolType(), request.department(), today, request.deadline());
        return UserCreateResponse.from(userRepository.save(user));
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
