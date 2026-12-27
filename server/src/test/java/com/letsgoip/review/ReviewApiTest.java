package com.letsgoip.review;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.school.SchoolStore;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClock.class)
@Transactional
class ReviewApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ReviewRepository reviewRepository;
    @Autowired
    SchoolStore schoolStore;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    EntityManager entityManager;

    @Test
    void 쓴_후기는_팀이_확인한_뒤에만_보인다() throws Exception {
        write(1, """
                {"topic": "INTERVIEW", "content": " 천천히 말해도 괜찮아요. ", "admissionYear": 2027}""")
                .andExpect(status().isCreated());
        read(1).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

        assertThat(reviewRepository.findAll()).singleElement().satisfies(review ->
                assertThat(review.getSchoolName()).isEqualTo(schoolStore.findById(1L).orElseThrow().name()));
        approveAll();

        read(1).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].topic").value("INTERVIEW"))
                .andExpect(jsonPath("$[0].content").value("천천히 말해도 괜찮아요."))
                .andExpect(jsonPath("$[0].admissionYear").value(2027))
                .andExpect(jsonPath("$[0].createdDate").value(TODAY.toString()));
        read(2).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void 최신순으로_보여주고_종류로_고를_수_있다() throws Exception {
        write(1, """
                {"topic": "INTERVIEW", "content": "하나"}""");
        write(1, """
                {"topic": "SCHOOL_LIFE", "content": "둘"}""");
        write(1, """
                {"topic": "INTERVIEW", "content": "셋"}""");
        approveAll();

        read(1).andExpect(jsonPath("$[*].content", contains("셋", "둘", "하나")));
        mockMvc.perform(get("/schools/1/reviews").param("topic", "INTERVIEW"))
                .andExpect(jsonPath("$[*].content", contains("셋", "하나")));
    }

    @Test
    void 잘못된_후기는_저장하지_않는다() throws Exception {
        write(1, """
                {"content": "종류 없음"}""").andExpect(status().isBadRequest());
        write(1, """
                {"topic": "INTERVIEW", "content": "  "}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("후기를 적어주세요."));
        write(1, """
                {"topic": "INTERVIEW", "content": "%s"}""".formatted("가".repeat(1001))).andExpect(status().isBadRequest());
        write(1, """
                {"topic": "INTERVIEW", "content": "후기", "admissionYear": 2028}""").andExpect(status().isBadRequest());
        write(99999, """
                {"topic": "INTERVIEW", "content": "후기"}""").andExpect(status().isNotFound());
        read(99999).andExpect(status().isNotFound());
        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void 확인을_기다리는_후기가_너무_많으면_잠시_받지_않는다() throws Exception {
        String body = """
                {"topic": "INTERVIEW", "content": "후기"}""";
        for (int i = 0; i < ReviewService.MAX_WAITING; i++) {
            write(1, body).andExpect(status().isCreated());
        }
        write(1, body).andExpect(status().isTooManyRequests()).andExpect(jsonPath("$.message").isNotEmpty());
        write(2, body).andExpect(status().isCreated());
        approveAll();
        write(1, body).andExpect(status().isCreated());
    }

    @Test
    void 모든_학교의_공개된_후기를_모아서_나눠_보여준다() throws Exception {
        write(1, """
                {"topic": "INTERVIEW", "content": "하나"}""");
        write(2, """
                {"topic": "SCHOOL_LIFE", "content": "둘"}""");
        write(3, """
                {"topic": "INTERVIEW", "content": "셋"}""");
        approveAll();
        write(1, """
                {"topic": "INTERVIEW", "content": "확인 전"}""");

        collection("").andExpect(status().isOk()).andExpect(jsonPath("$.totalCount").value(3))
                .andExpect(jsonPath("$.reviews[*].content", contains("셋", "둘", "하나")))
                .andExpect(jsonPath("$.reviews[0].schoolId").value(3))
                .andExpect(jsonPath("$.reviews[0].schoolName").value(schoolStore.findById(3L).orElseThrow().name()));
        collection("?page=1&size=2").andExpect(jsonPath("$.totalCount").value(3))
                .andExpect(jsonPath("$.reviews[*].content", contains("하나")));
        collection("?topic=INTERVIEW&size=1").andExpect(jsonPath("$.totalCount").value(2))
                .andExpect(jsonPath("$.reviews[*].content", contains("셋")));
        collection("?size=51").andExpect(status().isBadRequest());
    }

    private ResultActions collection(String query) throws Exception {
        return mockMvc.perform(get("/reviews" + query));
    }

    /** 팀이 Neon에서 직접 바꾸는 것과 같은 방법 */
    private void approveAll() {
        reviewRepository.flush();
        jdbcTemplate.update("update reviews set approved = true");
        entityManager.clear();
    }

    private ResultActions write(long schoolId, String body) throws Exception {
        return mockMvc.perform(post("/schools/" + schoolId + "/reviews")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions read(long schoolId) throws Exception {
        return mockMvc.perform(get("/schools/" + schoolId + "/reviews"));
    }
}
