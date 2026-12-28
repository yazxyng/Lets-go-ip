package com.letsgoip.auth;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClock.class)
@Transactional
class AuthApiTest {

    private static final String PASSWORD = "planner!2026";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    LoginSessionRepository sessionRepository;

    @Test
    void 가입하면_바로_쓸_수_있고_다른_기기에서도_로그인된다() throws Exception {
        String phone = token(signup("minji_07", PASSWORD).andExpect(status().isCreated()));
        String computer = token(login("Minji_07 ", PASSWORD).andExpect(status().isOk()));

        assertThat(computer).isNotEqualTo(phone);
        me(phone).andExpect(status().isOk()).andExpect(jsonPath("$.loginId").value("minji_07"));
        me(computer).andExpect(status().isOk());
        assertThat(sessionRepository.findAll()).extracting(LoginSession::getTokenHash)
                .doesNotContain(phone, computer);
    }

    @Test
    void 로그아웃하면_그_기기만_로그아웃된다() throws Exception {
        String phone = token(signup("minji_07", PASSWORD));
        String computer = token(login("minji_07", PASSWORD));

        mockMvc.perform(post("/auth/logout").header("X-User-Token", phone)).andExpect(status().isNoContent());
        mockMvc.perform(post("/auth/logout").header("X-User-Token", phone)).andExpect(status().isNoContent());
        mockMvc.perform(post("/auth/logout")).andExpect(status().isNoContent());

        me(phone).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("로그인해 주세요."));
        me(computer).andExpect(status().isOk());
    }

    @Test
    void 아이디나_비밀번호가_틀리면_같은_안내를_준다() throws Exception {
        signup("minji_07", PASSWORD);
        String message = "아이디나 비밀번호를 다시 확인해 주세요.";
        login("minji_07", "wrong-password").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(message));
        login("nobody", PASSWORD).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(message));
        login("minji_07", "").andExpect(status().isBadRequest());
    }

    @Test
    void 계속_틀리면_잠시_막는다() throws Exception {
        signup("minji_07", PASSWORD);
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            login("minji_07", "wrong-password").andExpect(status().isUnauthorized());
        }
        login("minji_07", PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void 이미_있는_아이디는_쓸_수_없다() throws Exception {
        mockMvc.perform(get("/auth/login-ids/minji_07")).andExpect(jsonPath("$.available").value(true));
        signup("minji_07", PASSWORD);
        mockMvc.perform(get("/auth/login-ids/minji_07")).andExpect(jsonPath("$.available").value(false));
        signup("minji_07", PASSWORD).andExpect(status().isConflict());
    }

    @Test
    void 형식에_맞지_않는_아이디와_비밀번호는_안내한다() throws Exception {
        for (String loginId : new String[]{"abc", "Minji07", "민지민지", "a@b.com", "a".repeat(21)}) {
            signup(loginId, PASSWORD).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(startsWith("아이디는")));
        }
        for (String password : new String[]{"short7!", "비밀번호비밀번호", "has space 1", "a".repeat(65)}) {
            signup("minji_07", password).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(startsWith("비밀번호는")));
        }
        mockMvc.perform(get("/auth/login-ids/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(startsWith("아이디는")));
        assertThat(userRepository.count()).isZero();
    }

    @Test
    void 기간이_지난_토큰은_쓸_수_없고_다음_로그인_때_지워진다() throws Exception {
        signup("minji_07", PASSWORD);
        User user = userRepository.findByLoginId("minji_07").orElseThrow();
        sessionRepository.save(new LoginSession(SessionService.hash("old"), user, TODAY.minusDays(1)));
        sessionRepository.save(new LoginSession(SessionService.hash("last-day"), user, TODAY));

        me("old").andExpect(status().isUnauthorized());
        me("last-day").andExpect(status().isOk());
        login("minji_07", PASSWORD).andExpect(status().isOk());
        assertThat(sessionRepository.findByTokenHash(SessionService.hash("old"))).isEmpty();
    }

    private ResultActions signup(String loginId, String password) throws Exception {
        return send("/users", """
                {"loginId": "%s", "password": "%s", "email": "%s@example.com", %s,
                 "schoolType": "MEISTER", "deadline": "2026-10-31"}"""
                .formatted(loginId, password, UUID.randomUUID(), TestUsers.PROFILE));
    }

    private ResultActions login(String loginId, String password) throws Exception {
        return send("/auth/login", """
                {"loginId": "%s", "password": "%s"}""".formatted(loginId, password));
    }

    private ResultActions send(String path, String body) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions me(String token) throws Exception {
        return mockMvc.perform(get("/users/me").header("X-User-Token", token));
    }

    private String token(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.token");
    }
}
