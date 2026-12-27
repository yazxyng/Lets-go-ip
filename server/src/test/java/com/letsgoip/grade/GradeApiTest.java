package com.letsgoip.grade;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class GradeApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    GradeRepository gradeRepository;

    User user;

    @BeforeEach
    void setUp() {
        user = testUsers.save("test-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 성적을_적는다() throws Exception {
        send(post("/grades"), body(2, 1, " 수학 ", "A", "93")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.subject").value("수학"))
                .andExpect(jsonPath("$.achievement").value("A"))
                .andExpect(jsonPath("$.score").value(93));
        send(post("/grades"), body(1, 2, "진로", "P", "null")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").isEmpty());
    }

    @Test
    void 잘못된_값은_저장하지_않는다() throws Exception {
        for (String body : new String[]{body(4, 1, "수학", "A", "90"), body(2, 3, "수학", "A", "90"),
                body(2, 1, " ", "A", "90"), body(2, 1, "가".repeat(21), "A", "90"), body(2, 1, "수학", "F", "90"),
                body(2, 1, "수학", "A", "101"), body(2, 1, "수학", "A", "-1"), "{}"}) {
            send(post("/grades"), body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
        assertThat(gradeRepository.count()).isZero();
        mockMvc.perform(post("/grades")).andExpect(status().isUnauthorized());
    }

    @Test
    void 같은_학기에_같은_과목은_한_번만_적는다() throws Exception {
        send(post("/grades"), body(2, 1, "수학", "A", "93"));
        send(post("/grades"), body(2, 1, "수학", "B", "85")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이 학기에 같은 과목이 이미 있어요."));
    }

    @Test
    void 내_성적만_학기별로_모아_보여준다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        gradeRepository.save(new Grade(other, new GradeRequest(1, 1, "국어", Achievement.B, null)));
        send(post("/grades"), body(2, 2, "국어", "B", "88"));
        send(post("/grades"), body(2, 1, "수학", "A", "93"));
        send(post("/grades"), body(2, 1, "영어", "C", "null"));

        send(get("/grades"), "").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].schoolYear").value(2)).andExpect(jsonPath("$[0].semester").value(1))
                .andExpect(jsonPath("$[0].grades[*].subject").value(contains("수학", "영어")))
                .andExpect(jsonPath("$[1].grades[*].subject").value(contains("국어")));
    }

    @Test
    void 내_성적을_고치고_지운다() throws Exception {
        Grade grade = gradeRepository.save(new Grade(user, new GradeRequest(2, 1, "수학", Achievement.B, 88)));
        String path = "/grades/" + grade.getId();
        send(put(path), body(2, 1, "수학", "A", "null")).andExpect(status().isOk())
                .andExpect(jsonPath("$.achievement").value("A")).andExpect(jsonPath("$.score").isEmpty());
        send(delete(path), "").andExpect(status().isNoContent());
        send(delete(path), "").andExpect(status().isNoContent());
        assertThat(gradeRepository.count()).isZero();
    }

    @Test
    void 다른_사용자의_성적은_고치거나_지울_수_없다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        Grade grade = gradeRepository.save(new Grade(other, new GradeRequest(2, 1, "수학", Achievement.B, 88)));
        String path = "/grades/" + grade.getId();
        send(put(path), body(2, 1, "수학", "A", "100")).andExpect(status().isNotFound());
        send(delete(path), "").andExpect(status().isNoContent());
        assertThat(gradeRepository.findAll()).extracting(Grade::getScore).containsExactly(88);
    }

    private String body(int schoolYear, int semester, String subject, String achievement, String score) {
        return """
                {"schoolYear": %d, "semester": %d, "subject": "%s", "achievement": "%s", "score": %s}"""
                .formatted(schoolYear, semester, subject, achievement, score);
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.header("X-User-Token", "test-token")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
