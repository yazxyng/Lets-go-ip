package com.letsgoip.special;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class SpecialPeriodApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    SpecialPeriodRepository periodRepository;

    User user;

    @BeforeEach
    void setUp() {
        user = testUsers.save("test-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 쉬어가기로_등록하면_그날은_카드를_비운다() throws Exception {
        add(" 시험 기간 ", TODAY, TODAY.plusDays(2), 0).andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("시험 기간"));

        call(get("/plans/today")).andExpect(jsonPath("$.status").value("REST"));
        call(get("/plans")).andExpect(jsonPath("$.busyDays").value(contains("2026-10-01", "2026-10-02", "2026-10-03")))
                .andExpect(jsonPath("$.days[0].date").value("2026-10-04"));
        call(get("/plans/summary")).andExpect(jsonPath("$.specialPeriod").value("시험 기간"));
    }

    @Test
    void 최소한만_유지하면_하루_한_장만_놓는다() throws Exception {
        call(get("/plans/today")).andExpect(jsonPath("$.bundles", hasSize(2)));

        add("시험 기간", TODAY, TODAY.plusDays(2), 1).andExpect(status().isCreated());

        call(get("/plans/today")).andExpect(jsonPath("$.status").value("CARDS"))
                .andExpect(jsonPath("$.bundles", hasSize(1)));
        call(get("/plans")).andExpect(jsonPath("$.busyDays").isEmpty());
    }

    @Test
    void 겹치는_날은_쉬는_쪽을_따른다() throws Exception {
        add("시험 기간", TODAY, TODAY.plusDays(2), 1);
        add("수학여행", TODAY, TODAY, 0);

        call(get("/plans/today")).andExpect(jsonPath("$.status").value("REST"));
    }

    @Test
    void 등록한_일정을_보고_지운다() throws Exception {
        add("체육대회", TODAY.plusDays(9), TODAY.plusDays(9), 1);
        add("시험 기간", TODAY.plusDays(3), TODAY.plusDays(5), 0);
        periodRepository.save(new SpecialPeriod(user,
                new SpecialPeriodRequest("지난 일정", TODAY.minusDays(3), TODAY.minusDays(1), 0)));

        call(get("/special-periods")).andExpect(jsonPath("$[*].name").value(contains("시험 기간", "체육대회")))
                .andExpect(jsonPath("$[0].dailyCards").value(0));
        call(get("/plans/summary")).andExpect(jsonPath("$.specialPeriod").isEmpty());

        Long id = periodRepository.findAllByUserIdOrderByStartDateAscIdAsc(user.getId()).get(1).getId();
        call(delete("/special-periods/" + id)).andExpect(status().isNoContent());
        call(delete("/special-periods/" + id)).andExpect(status().isNoContent());
        call(get("/special-periods")).andExpect(jsonPath("$[*].name").value(contains("체육대회")));
    }

    @Test
    void 다른_사용자의_일정은_보거나_지울_수_없다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        SpecialPeriod period = periodRepository.save(
                new SpecialPeriod(other, new SpecialPeriodRequest("시험 기간", TODAY, TODAY, 0)));

        call(get("/special-periods")).andExpect(jsonPath("$").isEmpty());
        call(delete("/special-periods/" + period.getId()));

        assertThat(periodRepository.count()).isEqualTo(1);
    }

    @Test
    void 잘못_적으면_안내한다() throws Exception {
        add(" ", TODAY, TODAY, 0).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("일정 이름을 적어주세요."));
        add("가".repeat(21), TODAY, TODAY, 0).andExpect(status().isBadRequest());
        add("시험", TODAY, TODAY, 2).andExpect(status().isBadRequest());
        add("시험", TODAY.plusDays(2), TODAY.plusDays(1), 0).andExpect(status().isBadRequest());
        add("시험", TODAY.minusDays(1), TODAY, 0).andExpect(status().isBadRequest());
        add("시험", TODAY, TODAY.plusDays(31), 0).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("특수 일정은 오늘부터 마감일 사이에서 골라주세요."));
        assertThat(periodRepository.count()).isZero();
    }

    private ResultActions add(String name, LocalDate start, LocalDate end, int dailyCards) throws Exception {
        return call(post("/special-periods").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": "%s", "startDate": "%s", "endDate": "%s", "dailyCards": %d}
                """.formatted(name, start, end, dailyCards)));
    }

    private ResultActions call(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("X-User-Token", "test-token"));
    }
}
