package com.letsgoip.plan;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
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
@Import(FixedClock.class)
@Transactional
class TodayApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    CompletionRepository completionRepository;
    @Autowired
    BusyDayRepository busyDayRepository;

    @Test
    void 오늘의_카드를_보여준다() throws Exception {
        user(TODAY, TODAY.plusDays(30));

        today("").andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-10-01"))
                .andExpect(jsonPath("$.status").value("CARDS"))
                .andExpect(jsonPath("$.limitRaised").value(false))
                .andExpect(jsonPath("$.bundles[*].cards[*].id").value(contains(1, 2)))
                .andExpect(jsonPath("$.bundles[0].cards[0].title").isNotEmpty())
                .andExpect(jsonPath("$.bundles[0].cards[0].done").value(false));
    }

    @Test
    void 컨디션이_낮으면_한_장만_보여준다() throws Exception {
        user(TODAY, TODAY.plusDays(30));

        today("?condition=LOW").andExpect(jsonPath("$.bundles[*].cards[*].id").value(contains(1)));
    }

    @Test
    void 컨디션이_낮은_날_완료하면_다음_카드가_나오지_않는다() throws Exception {
        User user = user(TODAY, TODAY.plusDays(30));
        complete(user, 2, TODAY);

        today("?condition=LOW")
                .andExpect(jsonPath("$.bundles[*].cards[*].id").value(contains(2)))
                .andExpect(jsonPath("$.bundles[0].cards[0].done").value(true));
        today("").andExpect(jsonPath("$.bundles[*].cards[*].id").value(contains(2, 1)));
    }

    @Test
    void 이미_완료한_카드는_컨디션이_낮아도_모두_보여준다() throws Exception {
        User user = user(TODAY, TODAY.plusDays(30));
        complete(user, 1, TODAY);
        complete(user, 2, TODAY);

        today("?condition=LOW").andExpect(jsonPath("$.bundles", hasSize(2)));
    }

    @Test
    void 기간이_짧으면_묶고_늘어난_장수를_표시한다() throws Exception {
        user(TODAY, TODAY.plusDays(1));

        today("").andExpect(jsonPath("$.limitRaised").value(true))
                .andExpect(jsonPath("$.bundles[0].cards", hasSize(3)));
    }

    @Test
    void 카드가_없는_이유를_알려준다() throws Exception {
        User user = user(TODAY.minusDays(1), TODAY.plusDays(59));
        complete(user, 1, TODAY.minusDays(1));
        complete(user, 2, TODAY.minusDays(1));
        today("").andExpect(jsonPath("$.status").value("EMPTY")).andExpect(jsonPath("$.bundles", hasSize(0)));

        busyDayRepository.save(new BusyDay(user, TODAY));
        today("").andExpect(jsonPath("$.status").value("REST"));

        cardRepository.findAll().stream().filter(card -> card.getId() > 2)
                .forEach(card -> completionRepository.save(new Completion(user, card, TODAY.minusDays(1))));
        today("").andExpect(jsonPath("$.status").value("FINISHED"));
    }

    @Test
    void 마감이_지나면_알려준다() throws Exception {
        user(TODAY.minusDays(30), TODAY.minusDays(1));

        today("").andExpect(jsonPath("$.status").value("CLOSED")).andExpect(jsonPath("$.bundles", hasSize(0)));
    }

    @Test
    void 다른_사용자의_완료는_섞이지_않는다() throws Exception {
        user(TODAY, TODAY.plusDays(30));
        User other = userRepository.save(new User("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30)));
        complete(other, 1, TODAY.minusDays(1));

        today("").andExpect(jsonPath("$.bundles[*].cards[*].id").value(contains(1, 2)));
    }

    @Test
    void 없는_컨디션은_안내_메시지를_준다() throws Exception {
        user(TODAY, TODAY.plusDays(30));

        today("?condition=GREAT").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
    }

    private User user(LocalDate startDate, LocalDate deadline) {
        return userRepository.save(new User("test-token", SchoolType.MEISTER, null, null, startDate, deadline));
    }

    private void complete(User user, long cardId, LocalDate date) {
        completionRepository.save(new Completion(user, cardRepository.findById(cardId).orElseThrow(), date));
    }

    private ResultActions today(String query) throws Exception {
        return mockMvc.perform(get("/plans/today" + query).header("X-User-Token", "test-token"));
    }
}
