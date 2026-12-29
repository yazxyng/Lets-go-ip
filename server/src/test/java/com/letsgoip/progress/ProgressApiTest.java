package com.letsgoip.progress;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class ProgressApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    CompletionRepository completionRepository;
    @Autowired
    BusyDayRepository busyDayRepository;

    User user;

    @BeforeEach
    void setUp() {
        user = testUsers.save("test-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 완료하고_취소한다() throws Exception {
        call(put("/cards/1/completion")).andExpect(status().isNoContent());
        call(get("/plans/today")).andExpect(jsonPath("$.bundles[0].cards[0].done").value(true));

        call(delete("/cards/1/completion")).andExpect(status().isNoContent());
        call(get("/plans/today")).andExpect(jsonPath("$.bundles[0].cards[0].done").value(false));
    }

    @Test
    void 다시_완료해도_처음_날짜를_유지한다() throws Exception {
        completionRepository.save(new Completion(user, cardRepository.findById(1L).orElseThrow(), TODAY.minusDays(1)));

        call(put("/cards/1/completion")).andExpect(status().isNoContent());

        assertThat(completionRepository.findAllByUserId(user.getId())).singleElement()
                .satisfies(completion -> assertThat(completion.getDoneDate()).isEqualTo(TODAY.minusDays(1)));
    }

    @Test
    void 없는_카드는_완료할_수_없다() throws Exception {
        call(put("/cards/999/completion")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void 쉬는_날을_지정하고_해제한다() throws Exception {
        call(put("/busy-days/2026-10-01")).andExpect(status().isNoContent());
        call(put("/busy-days/2026-10-01")).andExpect(status().isNoContent());
        assertThat(busyDayRepository.findAllByUserId(user.getId())).hasSize(1);
        call(get("/plans/today")).andExpect(jsonPath("$.status").value("REST"));

        call(delete("/busy-days/2026-10-01")).andExpect(status().isNoContent());
        call(get("/plans/today")).andExpect(jsonPath("$.status").value("CARDS"));
    }

    @Test
    void 쉬는_날은_오늘부터_마감일까지만_된다() throws Exception {
        call(put("/busy-days/2026-10-31")).andExpect(status().isNoContent());
        for (String date : new String[]{"2026-09-30", "2026-11-01", "내일"}) {
            call(put("/busy-days/" + date)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
    }

    @Test
    void 이어진_쉬는_날을_한_번에_넣고_지운다() throws Exception {
        call(put("/busy-days/2026-10-03")).andExpect(status().isNoContent());
        call(put("/busy-days?from=2026-10-02&to=2026-10-05")).andExpect(status().isNoContent());
        assertThat(busyDayRepository.findAllByUserId(user.getId())).hasSize(4);

        call(delete("/busy-days?from=2026-10-02&to=2026-10-04")).andExpect(status().isNoContent());
        assertThat(busyDayRepository.findAllByUserId(user.getId())).extracting(BusyDay::getDate)
                .containsExactly(TODAY.plusDays(4));

        call(put("/busy-days?from=2026-10-05&to=2026-10-04")).andExpect(status().isBadRequest());
        call(put("/busy-days?from=2026-10-20&to=2026-11-01")).andExpect(status().isBadRequest());
        assertThat(busyDayRepository.findAllByUserId(user.getId())).hasSize(1);
    }

    @Test
    void 기록이_없어도_취소와_해제는_괜찮다() throws Exception {
        call(delete("/cards/1/completion")).andExpect(status().isNoContent());
        call(delete("/busy-days/2026-10-05")).andExpect(status().isNoContent());
    }

    @Test
    void 다른_사용자의_기록은_지우지_않는다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        completionRepository.save(new Completion(other, cardRepository.findById(1L).orElseThrow(), TODAY));
        busyDayRepository.save(new BusyDay(other, TODAY));

        call(delete("/cards/1/completion"));
        call(delete("/busy-days/2026-10-01"));

        assertThat(completionRepository.findAllByUserId(other.getId())).hasSize(1);
        assertThat(busyDayRepository.findAllByUserId(other.getId())).hasSize(1);
    }

    private ResultActions call(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("X-User-Token", "test-token"));
    }
}
