package com.letsgoip.user;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolStore;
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
class UserSettingApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    TestUsers testUsers;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    CompletionRepository completionRepository;
    @Autowired
    BusyDayRepository busyDayRepository;
    @Autowired
    SchoolStore schoolStore;

    @Test
    void 처음부터_목표_학교를_고르면_유형도_채워진다() throws Exception {
        School school = school(SchoolType.SPECIALIZED);
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("""
                        {"loginId": "minji_07", "password": "planner!2026",
                         "name": "김민지", "birthDate": "2011-05-01", "region": "서울", "email": "minji@example.com", "termsAgreed": true,
                         "schoolId": %d, "schoolType": "MEISTER", "deadline": "2026-10-31"}""".formatted(school.id())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.schoolType").value("SPECIALIZED"))
                .andExpect(jsonPath("$.school.name").value(school.name()));
    }

    @Test
    void 설정을_고치면_다시_볼_때도_바뀌어_있다() throws Exception {
        save(TODAY, TODAY.plusDays(30));
        School school = school(SchoolType.SPECIALIZED);
        update("""
                {"schoolId": %d, "department": " 디자인과 ", "deadline": "2026-11-20"}""".formatted(school.id()))
                .andExpect(status().isOk());

        userRepository.flush();
        mockMvc.perform(get("/users/me").header("X-User-Token", "test-token")).andExpect(status().isOk())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.loginId").value("test_token"))
                .andExpect(jsonPath("$.schoolType").value("SPECIALIZED"))
                .andExpect(jsonPath("$.school.id").value(school.id()))
                .andExpect(jsonPath("$.department").value("디자인과"))
                .andExpect(jsonPath("$.startDate").value(TODAY.toString()))
                .andExpect(jsonPath("$.deadline").value("2026-11-20"));

        update("""
                {"schoolType": "MEISTER", "deadline": "2026-11-20"}""")
                .andExpect(jsonPath("$.school").isEmpty())
                .andExpect(jsonPath("$.department").isEmpty());
    }

    @Test
    void 마감일을_앞당겨도_완료_기록은_남고_일정은_새_마감일에_맞춘다() throws Exception {
        User user = save(TODAY.minusDays(5), TODAY.plusDays(30));
        completionRepository.save(new Completion(user, cardRepository.findAll().get(0), TODAY.minusDays(1)));
        busyDayRepository.save(new BusyDay(user, TODAY.plusDays(3)));
        busyDayRepository.save(new BusyDay(user, TODAY.plusDays(20)));

        LocalDate deadline = TODAY.plusDays(10);
        update("""
                {"schoolType": "MEISTER", "deadline": "%s"}""".formatted(deadline)).andExpect(status().isOk());

        assertThat(completionRepository.findAllByUserId(user.getId())).hasSize(1);
        mockMvc.perform(get("/plans").header("X-User-Token", "test-token"))
                .andExpect(jsonPath("$.deadline").value(deadline.toString()))
                .andExpect(jsonPath("$.days[0].date").value(TODAY.minusDays(1).toString()))
                .andExpect(jsonPath("$.days[-1].date").value(deadline.minusDays(1).toString()))
                .andExpect(jsonPath("$.busyDays", hasSize(1)));
    }

    @Test
    void 마감이_지나도_학교는_고칠_수_있고_새_마감일을_넣으면_다시_시작된다() throws Exception {
        save(TODAY.minusDays(40), TODAY.minusDays(1));
        update("""
                {"schoolId": %d, "deadline": "2026-09-30"}""".formatted(school(SchoolType.MEISTER).id()))
                .andExpect(status().isOk());
        update("""
                {"schoolType": "MEISTER", "deadline": "2026-09-29"}""").andExpect(status().isBadRequest());
        update("""
                {"schoolType": "MEISTER", "deadline": "2026-10-20"}""").andExpect(status().isOk());
        mockMvc.perform(get("/plans/today").header("X-User-Token", "test-token"))
                .andExpect(jsonPath("$.status").value("CARDS"));
    }

    @Test
    void 잘못된_값은_안내하고_원래_설정을_지킨다() throws Exception {
        User user = save(TODAY, TODAY.plusDays(30));
        update("""
                {"schoolId": 99999, "deadline": "2026-11-20"}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("학교를 찾지 못했어요. 다시 골라주세요."));
        update("""
                {"deadline": "2026-11-20"}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("학교나 학교 유형을 골라주세요."));
        update("""
                {"schoolType": "MEISTER"}""").andExpect(status().isBadRequest());
        assertThat(user.getDeadline()).isEqualTo(TODAY.plusDays(30));

        mockMvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
    }

    private School school(SchoolType type) {
        return schoolStore.findAll().stream().filter(school -> school.type() == type).findFirst().orElseThrow();
    }

    private User save(LocalDate startDate, LocalDate deadline) {
        return testUsers.save("test-token", SchoolType.MEISTER, null, null, startDate, deadline);
    }

    private ResultActions update(String body) throws Exception {
        return mockMvc.perform(put("/users/me").header("X-User-Token", "test-token")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
