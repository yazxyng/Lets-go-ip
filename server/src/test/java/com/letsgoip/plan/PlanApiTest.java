package com.letsgoip.plan;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class PlanApiTest {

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

    @Test
    void 전체_일정을_보여준다() throws Exception {
        user(TODAY, TODAY.plusDays(30));

        plans().andExpect(status().isOk())
                .andExpect(jsonPath("$.today").value("2026-10-01"))
                .andExpect(jsonPath("$.deadline").value("2026-10-31"))
                .andExpect(jsonPath("$.closed").value(false))
                .andExpect(jsonPath("$.limitRaised").value(false))
                .andExpect(jsonPath("$.days[0].date").value("2026-10-01"))
                .andExpect(jsonPath("$.days[*].bundles[*].cards[*].id", hasSize(41)))
                .andExpect(jsonPath("$.foldedCards", hasSize(0)));
    }

    @Test
    void 지난_날에는_완료한_카드가_나오고_오늘_완료한_카드는_한_번만_나온다() throws Exception {
        User user = user(TODAY.minusDays(3), TODAY.plusDays(27));
        complete(user, 2, TODAY.minusDays(3));
        complete(user, 1, TODAY.minusDays(3));
        complete(user, 3, TODAY);

        plans().andExpect(jsonPath("$.days[0].date").value("2026-09-28"))
                .andExpect(jsonPath("$.days[0].bundles[*].cards[*].id").value(contains(1, 2)))
                .andExpect(jsonPath("$.days[0].bundles[0].cards[0].done").value(true))
                .andExpect(jsonPath("$.days[1].date").value("2026-10-01"))
                .andExpect(jsonPath("$.days[1].bundles[0].cards[0].id").value(3))
                .andExpect(jsonPath("$.days[*].bundles[*].cards[*].id", hasSize(41)));
    }

    @Test
    void 쉬는_날을_날짜순으로_보여주고_그날은_비운다() throws Exception {
        User user = user(TODAY, TODAY.plusDays(30));
        busyDayRepository.save(new BusyDay(user, TODAY.plusDays(2)));
        busyDayRepository.save(new BusyDay(user, TODAY));

        plans().andExpect(jsonPath("$.busyDays").value(contains("2026-10-01", "2026-10-03")))
                .andExpect(jsonPath("$.days[0].date").value("2026-10-02"));
    }

    @Test
    void 접은_카드를_따로_보여준다() throws Exception {
        user(TODAY, TODAY.plusDays(5));

        // 필수 23장은 일정에, 나머지 18장은 접은 카드에 들어간다.
        plans().andExpect(jsonPath("$.days[*].bundles[*].cards[*].id", hasSize(23)))
                .andExpect(jsonPath("$.foldedCards", hasSize(18)))
                .andExpect(jsonPath("$.limitRaised").value(false));
    }

    @Test
    void 마감이_지나도_완료한_카드는_볼_수_있다() throws Exception {
        User user = user(TODAY.minusDays(30), TODAY.minusDays(1));
        complete(user, 1, TODAY.minusDays(20));
        complete(user, 2, TODAY);

        plans().andExpect(jsonPath("$.closed").value(true))
                .andExpect(jsonPath("$.days[*].bundles[*].cards[*].id").value(contains(1, 2)));
    }

    @Test
    void 원서와_면접_준비를_나눠서_요약한다() throws Exception {
        User user = user(TODAY.minusDays(3), TODAY.plusDays(27));
        complete(user, 1, TODAY.minusDays(3));
        complete(user, 2, TODAY);
        complete(user, 24, TODAY);

        summary().andExpect(status().isOk())
                .andExpect(jsonPath("$.deadline").value("2026-10-28"))
                .andExpect(jsonPath("$.application.doneCount").value(2))
                .andExpect(jsonPath("$.application.totalCount").value(33))
                .andExpect(jsonPath("$.application.nextCard.id").value(3))
                .andExpect(jsonPath("$.interview.doneCount").value(1))
                .andExpect(jsonPath("$.interview.totalCount").value(8))
                .andExpect(jsonPath("$.interview.nextCard.track").value("INTERVIEW"));
    }

    @Test
    void 요약에서_접은_카드는_세지_않는다() throws Exception {
        user(TODAY, TODAY.plusDays(5));
        summary().andExpect(jsonPath("$.interview.totalCount").value(3));
    }

    @Test
    void 마감이_지나면_요약에_완료한_카드만_남는다() throws Exception {
        User user = user(TODAY.minusDays(30), TODAY.minusDays(1));
        complete(user, 1, TODAY.minusDays(20));

        summary().andExpect(jsonPath("$.application.doneCount").value(1))
                .andExpect(jsonPath("$.application.totalCount").value(1))
                .andExpect(jsonPath("$.application.nextCard").isEmpty());
    }

    private User user(LocalDate startDate, LocalDate deadline) {
        return testUsers.save("test-token", SchoolType.MEISTER, null, null, startDate, deadline);
    }

    private void complete(User user, long cardId, LocalDate date) {
        completionRepository.save(new Completion(user, cardRepository.findById(cardId).orElseThrow(), date));
    }

    private ResultActions plans() throws Exception {
        return mockMvc.perform(get("/plans").header("X-User-Token", "test-token"));
    }

    private ResultActions summary() throws Exception {
        return mockMvc.perform(get("/plans/summary").header("X-User-Token", "test-token"));
    }
}
