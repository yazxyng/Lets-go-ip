package com.letsgoip.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** 정보 수정. 오늘은 2026-10-01 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClock.class)
@Transactional
class ProfileApiTest {

    private static final String PASSWORD = "planner!2026";
    private static final String NEW_PASSWORD = "new-planner!27";

    @Autowired
    MockMvc mockMvc;

    String token;

    @BeforeEach
    void setUp() throws Exception {
        signup("other_1", "other@example.com");
        token = signup("minji_07", "minji@example.com");
    }

    @Test
    void 이름과_생년월일과_지역과_목표는_비밀번호_없이_고친다() throws Exception {
        update(Map.of("name", " 이서율 ", "birthDate", "2010-05-01", "region", "경기", "department", "디자인과",
                "deadline", "2026-11-20")).andExpect(status().isOk());

        me(token).andExpect(jsonPath("$.name").value("이서율"))
                .andExpect(jsonPath("$.birthDate").value("2010-05-01"))
                .andExpect(jsonPath("$.region").value("경기"))
                .andExpect(jsonPath("$.department").value("디자인과"))
                .andExpect(jsonPath("$.deadline").value("2026-11-20"))
                .andExpect(jsonPath("$.loginId").value("minji_07"));
        login("minji_07", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 아이디와_이메일과_비밀번호는_지금_비밀번호가_맞아야_고친다() throws Exception {
        for (Map<String, Object> change : List.<Map<String, Object>>of(Map.of("loginId", "seoyul_1"),
                Map.of("email", "new@example.com"), Map.of("newPassword", NEW_PASSWORD))) {
            update(change).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("지금 비밀번호를 적어주세요."));
            Map<String, Object> wrong = new HashMap<>(change);
            wrong.put("currentPassword", "wrong-password");
            update(wrong).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("비밀번호를 다시 확인해 주세요."));
        }
        me(token).andExpect(jsonPath("$.loginId").value("minji_07"))
                .andExpect(jsonPath("$.email").value("minji@example.com"));

        update(Map.of("loginId", "seoyul_1", "email", "New@Example.com", "currentPassword", PASSWORD))
                .andExpect(status().isOk());
        me(token).andExpect(jsonPath("$.loginId").value("seoyul_1"))
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    void 비밀번호를_바꾸면_다른_기기만_로그아웃된다() throws Exception {
        String otherDevice = JsonPath.read(login("minji_07", PASSWORD).andReturn().getResponse().getContentAsString(),
                "$.token");
        update(Map.of("newPassword", NEW_PASSWORD, "currentPassword", PASSWORD)).andExpect(status().isOk());

        me(token).andExpect(status().isOk());
        me(otherDevice).andExpect(status().isUnauthorized());
        login("minji_07", PASSWORD).andExpect(status().isUnauthorized());
        login("minji_07", NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 다른_사람의_아이디와_이메일은_쓸_수_없다() throws Exception {
        update(Map.of("loginId", "other_1", "currentPassword", PASSWORD)).andExpect(status().isConflict());
        update(Map.of("email", "OTHER@example.com", "currentPassword", PASSWORD)).andExpect(status().isConflict());
    }

    @Test
    void 잘못된_값은_안내한다() throws Exception {
        for (Map<String, Object> change : List.<Map<String, Object>>of(Map.of("name", " "),
                Map.of("birthDate", "2012-10-02"), Map.of("region", "도쿄"), Map.of("email", "minji"),
                Map.of("loginId", "A"), Map.of("newPassword", "short"), Map.of("deadline", "2026-09-30"))) {
            update(change).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
        }
        me(token).andExpect(jsonPath("$.name").value("김민지"));
    }

    private ResultActions update(Map<String, Object> changes) throws Exception {
        Map<String, Object> body = new HashMap<>(Map.of("loginId", "minji_07", "name", "김민지", "birthDate", "2011-05-01",
                "region", "서울", "email", "minji@example.com", "schoolType", "MEISTER", "deadline", "2026-10-31"));
        body.putAll(changes);
        return mockMvc.perform(put("/users/me/profile").header("X-User-Token", token)
                .contentType(MediaType.APPLICATION_JSON).content(new JsonMapper().writeValueAsString(body)));
    }

    private String signup(String loginId, String email) throws Exception {
        return JsonPath.read(mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"loginId": "%s", "password": "%s", "email": "%s", %s,
                         "schoolType": "MEISTER", "deadline": "2026-10-31"}"""
                        .formatted(loginId, PASSWORD, email, TestUsers.PROFILE)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions login(String loginId, String password) throws Exception {
        return mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"loginId": "%s", "password": "%s"}""".formatted(loginId, password)));
    }

    private ResultActions me(String token) throws Exception {
        return mockMvc.perform(get("/users/me").header("X-User-Token", token));
    }
}
