package com.letsgoip.inquiry;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.school.School;
import com.letsgoip.school.SchoolStore;
import com.letsgoip.user.SchoolType;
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
class InquiryApiTest {

    private static final String QUESTION = """
            {"type": "QUESTION", "content": "궁금해요"}""";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    InquiryRepository inquiryRepository;
    @Autowired
    SchoolStore schoolStore;

    @BeforeEach
    void setUp() {
        testUsers.save("test-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        testUsers.save("other-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 학교를_골라_오류를_제보한다() throws Exception {
        School school = schoolStore.findAll().get(0);
        send("test-token", """
                {"type": "WRONG_INFO", "schoolId": %d, "content": " 학과 이름이 바뀌었어요 "}""".formatted(school.id()))
                .andExpect(status().isCreated());

        Inquiry inquiry = inquiryRepository.findAll().get(0);
        assertThat(inquiry.getType()).isEqualTo(InquiryType.WRONG_INFO);
        assertThat(inquiry.getSchoolName()).isEqualTo(school.name());
        assertThat(inquiry.getContent()).isEqualTo("학과 이름이 바뀌었어요");
        assertThat(inquiry.getCreatedDate()).isEqualTo(TODAY);
        assertThat(inquiry.isResolved()).isFalse();
    }

    @Test
    void 학교_없이도_문의할_수_있고_로그인은_해야_한다() throws Exception {
        send("test-token", QUESTION).andExpect(status().isCreated());
        send("wrong-token", QUESTION).andExpect(status().isUnauthorized());
        assertThat(inquiryRepository.count()).isEqualTo(1);
    }

    @Test
    void 잘못된_내용은_안내하고_저장하지_않는다() throws Exception {
        send("test-token", """
                {"type": "QUESTION", "content": " "}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("내용을 적어주세요."));
        send("test-token", """
                {"content": "궁금해요"}""").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("제보인지 문의인지 골라주세요."));
        send("test-token", """
                {"type": "QUESTION", "content": "%s"}""".formatted("가".repeat(1001))).andExpect(status().isBadRequest());
        send("test-token", """
                {"type": "QUESTION", "schoolId": 99999, "content": "궁금해요"}""").andExpect(status().isNotFound());
        assertThat(inquiryRepository.count()).isZero();
    }

    @Test
    void 확인을_기다리는_내용이_많으면_그_사람만_잠시_막는다() throws Exception {
        for (int i = 0; i < InquiryService.MAX_WAITING; i++) {
            send("test-token", QUESTION).andExpect(status().isCreated());
        }
        send("test-token", QUESTION).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").isNotEmpty());
        send("other-token", QUESTION).andExpect(status().isCreated());
    }

    private ResultActions send(String token, String body) throws Exception {
        return mockMvc.perform(post("/inquiries").header("X-User-Token", token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
