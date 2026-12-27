package com.letsgoip.note;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.user.SchoolType;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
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
@Import(FixedClock.class)
@Transactional
class NoteApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    NoteRepository noteRepository;

    @BeforeEach
    void setUp() {
        user("test-token");
    }

    @Test
    void 메모를_저장하면_재료함에_카드_순서대로_모인다() throws Exception {
        save(8, "게임을 만들어보고 싶었다").andExpect(status().isNoContent());
        save(1, "요강 링크");

        notes().andExpect(status().isOk())
                .andExpect(jsonPath("$[*].cardId").value(contains(1, 8)))
                .andExpect(jsonPath("$[1].track").value("ESSAY"))
                .andExpect(jsonPath("$[1].cardTitle").isNotEmpty())
                .andExpect(jsonPath("$[1].text").value("게임을 만들어보고 싶었다"));
    }

    @Test
    void 다시_저장하면_내용이_바뀐다() throws Exception {
        save(1, "처음");
        save(1, "나중");

        notes().andExpect(jsonPath("$[*].text").value(contains("나중")));
    }

    @Test
    void 비워서_저장하면_지워진다() throws Exception {
        save(1, "메모");
        save(1, "  ").andExpect(status().isNoContent());
        save(2, "").andExpect(status().isNoContent());

        notes().andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void 메모는_2000자까지_된다() throws Exception {
        save(1, "가".repeat(2000)).andExpect(status().isNoContent());
        save(1, "가".repeat(2001)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("메모는 2000자까지 쓸 수 있어요."));
    }

    @Test
    void 없는_카드나_빠진_내용은_안내_메시지를_준다() throws Exception {
        save(999, "메모").andExpect(status().isNotFound()).andExpect(jsonPath("$.message").isNotEmpty());
        mockMvc.perform(put("/cards/1/note").header("X-User-Token", "test-token")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void 다른_사용자의_메모는_보이지_않는다() throws Exception {
        noteRepository.save(new Note(user("other"), cardRepository.findById(1L).orElseThrow(), "남의 메모"));

        notes().andExpect(jsonPath("$", hasSize(0)));
    }

    private User user(String token) {
        return userRepository.save(new User(token, SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30)));
    }

    private ResultActions save(long cardId, String text) throws Exception {
        return mockMvc.perform(put("/cards/" + cardId + "/note").header("X-User-Token", "test-token")
                .contentType(MediaType.APPLICATION_JSON).content("{\"text\": \"" + text + "\"}"));
    }

    private ResultActions notes() throws Exception {
        return mockMvc.perform(get("/notes").header("X-User-Token", "test-token"));
    }
}
