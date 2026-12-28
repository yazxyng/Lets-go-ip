package com.letsgoip.global;

import com.letsgoip.auth.LoginSession;
import com.letsgoip.auth.LoginSessionRepository;
import com.letsgoip.auth.SessionService;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;

/** 정해진 토큰으로 로그인해 있는 사용자를 만든다. */
@TestComponent
public class TestUsers {

    /** 회원가입 요청에 넣을 가입 정보. 이메일은 따로 넣는다. */
    public static final String PROFILE = """
            "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "termsAgreed": true""";

    @Autowired
    UserRepository userRepository;
    @Autowired
    LoginSessionRepository sessionRepository;

    public User save(String token, SchoolType schoolType, Long schoolId, String department, LocalDate startDate,
                     LocalDate deadline) {
        User user = userRepository.saveAndFlush(
                new User(token.replace('-', '_'), "hash", schoolType, schoolId, department, startDate, deadline));
        sessionRepository.saveAndFlush(
                new LoginSession(SessionService.hash(token), user, LocalDate.of(2099, 12, 31)));
        return user;
    }
}
