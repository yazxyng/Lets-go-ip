package com.letsgoip.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasLength;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import java.time.LocalDate;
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
@Import({FixedClock.class, TestUsers.class})
@Transactional
class UserApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    TestUsers testUsers;

    @Test
    void 초기_설정을_하면_토큰을_받는다() throws Exception {
        create("""
                {"loginId": "minji_07", "password": "planner!2026",
                 "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                 "schoolType": "MEISTER", "department": "소프트웨어과", "deadline": "2026-10-31"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value(hasLength(43)))
                .andExpect(jsonPath("$.startDate").value("2026-10-01"))
                .andExpect(jsonPath("$.deadline").value("2026-10-31"));

        assertThat(userRepository.findAll()).singleElement()
                .satisfies(user -> {
                    assertThat(user.getLoginId()).isEqualTo("minji_07");
                    assertThat(user.getPasswordHash()).startsWith("$2").doesNotContain("planner");
                });
    }

    @Test
    void 학과는_비워도_되고_마감일은_오늘부터_된다() throws Exception {
        create("""
                {"loginId": "minji_07", "password": "planner!2026",
                 "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                 "schoolType": "SPECIALIZED", "deadline": "2026-10-01"}""").andExpect(status().isCreated());
    }

    @Test
    void 지난_마감일은_받지_않는다() throws Exception {
        create("""
                {"loginId": "minji_07", "password": "planner!2026",
                 "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                 "schoolType": "MEISTER", "deadline": "2026-09-30"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("마감일은 오늘이나 그 이후로 골라주세요."));
    }

    @Test
    void 빠지거나_잘못된_값은_안내_메시지를_준다() throws Exception {
        create("""
                {"loginId": "minji_07", "password": "planner!2026",
                 "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                 "schoolType": "MEISTER"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("원서 접수 마감일을 알려주세요."));
        create("""
                {"loginId": "minji_07", "password": "planner!2026",
                 "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                 "schoolType": "없는 유형", "deadline": "2026-10-31"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void 토큰이_없거나_틀리면_막고_맞으면_통과시킨다() throws Exception {
        testUsers.save("test-token", SchoolType.MEISTER, null, null, LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31));

        mockMvc.perform(get("/no-such-path")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isNotEmpty());
        mockMvc.perform(get("/no-such-path").header("X-User-Token", "wrong")).andExpect(status().isUnauthorized());
        // 통과한 뒤에는 없는 주소라서 404가 된다.
        mockMvc.perform(get("/no-such-path").header("X-User-Token", "test-token")).andExpect(status().isNotFound());
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
