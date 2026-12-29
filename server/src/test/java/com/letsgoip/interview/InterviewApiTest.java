package com.letsgoip.interview;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.school.Field;
import com.letsgoip.user.SchoolType;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class InterviewApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    InterviewAnswerRepository answerRepository;
    @Autowired
    JsonMapper jsonMapper;

    @BeforeEach
    void setUp() {
        testUsers.save("software", SchoolType.MEISTER, null, "뉴미디어소프트웨어과", TODAY, TODAY.plusDays(30));
        testUsers.save("none", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 목표_학과에_맞는_질문만_준다() throws Exception {
        questions("software").andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("뉴미디어소프트웨어과"))
                .andExpect(jsonPath("$.questions", hasSize(22)))
                .andExpect(jsonPath("$.questions[0].question").value("많은 분야 중에 왜 뉴미디어소프트웨어과에서 배우고 싶나요?"))
                .andExpect(jsonPath("$.questions[*].question", hasItem(containsString("AI가 코드를"))))
                .andExpect(jsonPath("$.questions[*].question", not(hasItem(containsString("콘텐츠")))))
                .andExpect(jsonPath("$.questions[*].question", everyItem(not(containsString("{")))));
    }

    @Test
    void 학과를_정하지_않았으면_모두에게_보여주는_질문만_준다() throws Exception {
        questions("none").andExpect(jsonPath("$.department").isEmpty())
                .andExpect(jsonPath("$.questions", hasSize(17)))
                .andExpect(jsonPath("$.questions[*].question", hasItem("지원한 학과에서 가장 배우고 싶은 것은 무엇인가요?")));
    }

    @Test
    void 답변을_저장하고_고치고_지운다() throws Exception {
        answer("software", 1, "선배에게 들었어요").andExpect(status().isNoContent());
        answer("software", 1, "학교 설명회에서 알았어요").andExpect(status().isNoContent());
        questions("software").andExpect(jsonPath("$.questions[5].id").value(1))
                .andExpect(jsonPath("$.questions[5].answer").value("학교 설명회에서 알았어요"));
        questions("none").andExpect(jsonPath("$.questions[0].answer").isEmpty());

        answer("software", 1, " ").andExpect(status().isNoContent());
        assertThat(answerRepository.count()).isZero();
    }

    @Test
    void 없는_질문이나_너무_긴_답변은_안내한다() throws Exception {
        answer("software", 9999, "답변").andExpect(status().isNotFound());
        answer("software", 1, "가".repeat(1001)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("답변은 1000자까지 쓸 수 있어요."));
    }

    @Test
    void 분야마다_질문이_있고_id가_겹치지_않는다() throws Exception {
        List<InterviewQuestion> questions;
        try (InputStream file = new ClassPathResource("data/interview-questions.json").getInputStream()) {
            questions = jsonMapper.readValue(file, new TypeReference<>() {
            });
        }

        assertThat(questions).extracting(InterviewQuestion::id).doesNotHaveDuplicates();
        assertThat(questions).extracting(InterviewQuestion::question).doesNotHaveDuplicates();
        assertThat(Arrays.stream(Field.values()).filter(field -> field != Field.ETC)).allSatisfy(field ->
                assertThat(questions).filteredOn(question -> question.field() == field).hasSize(5));
    }

    @Test
    void 학과_이름의_뒤에_오는_말로_분야_하나를_고른다() {
        assertThat(Field.mainOf("뉴미디어소프트웨어과")).isEqualTo(Field.SOFTWARE);
        assertThat(Field.mainOf("뉴미디어디자인과")).isEqualTo(Field.DESIGN);
        assertThat(Field.mainOf("카페경영과")).isEqualTo(Field.BUSINESS);
        assertThat(Field.mainOf("그래픽과")).isEqualTo(Field.DESIGN);
        assertThat(Field.mainOf("공통과정")).isEqualTo(Field.ETC);
    }

    private ResultActions questions(String token) throws Exception {
        return mockMvc.perform(get("/interview-questions").header("X-User-Token", token));
    }

    private ResultActions answer(String token, long id, String text) throws Exception {
        return mockMvc.perform(put("/interview-questions/" + id + "/answer").header("X-User-Token", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"text\": \"" + text + "\"}"));
    }
}
