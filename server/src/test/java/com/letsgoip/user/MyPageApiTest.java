package com.letsgoip.user;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import jakarta.persistence.EntityManager;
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

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class MyPageApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    EntityManager entityManager;

    @BeforeEach
    void setUp() {
        testUsers.save("test-token", SchoolType.MEISTER, null, "디자인과", TODAY, TODAY.plusDays(30));
    }

    @Test
    void 이름과_지역만_고치고_다른_설정은_그대로_둔다() throws Exception {
        send("/users/me/profile", """
                {"name": " 이서율 ", "region": "경기"}""").andExpect(status().isOk());

        me().andExpect(jsonPath("$.name").value("이서율"))
                .andExpect(jsonPath("$.region").value("경기"))
                .andExpect(jsonPath("$.department").value("디자인과"))
                .andExpect(jsonPath("$.deadline").value(TODAY.plusDays(30).toString()));
    }

    @Test
    void 잘못된_이름과_지역은_안내한다() throws Exception {
        send("/users/me/profile", """
                {"name": " ", "region": "경기"}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이름을 적어주세요."));
        send("/users/me/profile", """
                {"name": "이서율", "region": "도쿄"}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("거주 지역을 골라주세요."));
        mockMvc.perform(put("/users/me/profile").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": "이서율", "region": "경기"}""")).andExpect(status().isUnauthorized());
    }

    @Test
    void 플랜_설정은_기본값으로_시작하고_바꿀_수_있다() throws Exception {
        me().andExpect(jsonPath("$.stage").value("BEFORE_START")).andExpect(jsonPath("$.dailyCards").value(2));

        send("/users/me/plan-setting", """
                {"stage": "EXPLORING", "dailyCards": 5}""").andExpect(status().isOk());
        me().andExpect(jsonPath("$.stage").value("EXPLORING")).andExpect(jsonPath("$.dailyCards").value(5));

        for (int dailyCards : new int[]{0, 6}) {
            send("/users/me/plan-setting", """
                    {"stage": "EXPLORING", "dailyCards": %d}""".formatted(dailyCards)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("하루 카드 수는 1장부터 5장까지 고를 수 있어요."));
        }
        send("/users/me/plan-setting", """
                {"dailyCards": 1}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("준비 상태를 골라주세요."));
    }

    /** DB에 저장된 값을 다시 읽는다. */
    private ResultActions me() throws Exception {
        entityManager.flush();
        entityManager.clear();
        return mockMvc.perform(get("/users/me").header("X-User-Token", "test-token")).andExpect(status().isOk());
    }

    private ResultActions send(String path, String body) throws Exception {
        return mockMvc.perform(put(path).header("X-User-Token", "test-token")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
