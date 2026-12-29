package com.letsgoip.auth;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.letsgoip.card.Card;
import com.letsgoip.card.CardRepository;
import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.grade.Achievement;
import com.letsgoip.grade.Grade;
import com.letsgoip.grade.GradeRepository;
import com.letsgoip.grade.GradeRequest;
import com.letsgoip.inquiry.Inquiry;
import com.letsgoip.inquiry.InquiryRepository;
import com.letsgoip.inquiry.InquiryType;
import com.letsgoip.interview.InterviewAnswer;
import com.letsgoip.interview.InterviewAnswerRepository;
import com.letsgoip.note.Note;
import com.letsgoip.note.NoteRepository;
import com.letsgoip.photo.UserPhoto;
import com.letsgoip.photo.UserPhotoRepository;
import com.letsgoip.progress.BusyDay;
import com.letsgoip.progress.BusyDayRepository;
import com.letsgoip.progress.Completion;
import com.letsgoip.progress.CompletionRepository;
import com.letsgoip.saved.SavedSchool;
import com.letsgoip.saved.SavedSchoolRepository;
import com.letsgoip.special.SpecialPeriod;
import com.letsgoip.special.SpecialPeriodRepository;
import com.letsgoip.special.SpecialPeriodRequest;
import com.letsgoip.user.User;
import com.letsgoip.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.UUID;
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
@Import(FixedClock.class)
@Transactional
class AccountRecoveryApiTest {

    private static final String PASSWORD = "planner!2026";
    private static final String NEW_PASSWORD = "new-planner!27";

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
    @Autowired
    InterviewAnswerRepository answerRepository;
    @Autowired
    SpecialPeriodRepository periodRepository;
    @Autowired
    NoteRepository noteRepository;
    @Autowired
    LoginSessionRepository sessionRepository;
    @Autowired
    SavedSchoolRepository savedSchoolRepository;
    @Autowired
    GradeRepository gradeRepository;
    @Autowired
    InquiryRepository inquiryRepository;
    @Autowired
    UserPhotoRepository photoRepository;
    @Autowired
    EntityManager entityManager;

    String token;
    String code;

    @BeforeEach
    void setUp() throws Exception {
        ResultActions result = signup("minji_07").andExpect(status().isCreated())
                .andExpect(jsonPath("$.recoveryCode").value(matchesPattern("([A-Z2-9]{4}-){2}[A-Z2-9]{4}")));
        token = read(result, "$.token");
        code = read(result, "$.recoveryCode");
    }

    @Test
    void 복구_코드로_비밀번호를_새로_정하면_다른_기기는_로그아웃된다() throws Exception {
        ResultActions result = reset(code.toLowerCase().replace("-", " "), NEW_PASSWORD).andExpect(status().isOk());

        me(token).andExpect(status().isUnauthorized());
        me(read(result, "$.token")).andExpect(status().isOk());
        login(PASSWORD).andExpect(status().isUnauthorized());
        login(NEW_PASSWORD).andExpect(status().isOk());

        // 쓴 코드는 다시 못 쓰고, 새 코드는 쓸 수 있다.
        reset(code, PASSWORD).andExpect(status().isBadRequest());
        reset(read(result, "$.recoveryCode"), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 비밀번호를_여러_번_틀려_막혀도_복구_코드는_바로_쓸_수_있다() throws Exception {
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            login("wrong-password");
        }
        login(PASSWORD).andExpect(status().isTooManyRequests());
        reset(code, NEW_PASSWORD).andExpect(status().isOk());
        login(NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 틀린_코드는_안내하고_계속_틀리면_막는다() throws Exception {
        reset(code, "short").andExpect(status().isBadRequest());
        for (int i = 0; i < LoginAttempts.MAX_FAILURES; i++) {
            reset("AAAA-AAAA-AAAA", NEW_PASSWORD).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("아이디나 복구 코드를 다시 확인해 주세요."));
        }
        reset(code, NEW_PASSWORD).andExpect(status().isTooManyRequests());
        login(PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 복구_코드를_새로_받으면_전_코드는_쓸_수_없다() throws Exception {
        withPassword("/users/me/recovery-code", "wrong-password").andExpect(status().isBadRequest());
        ResultActions result = withPassword("/users/me/recovery-code", PASSWORD).andExpect(status().isOk());

        reset(code, NEW_PASSWORD).andExpect(status().isBadRequest());
        reset(read(result, "$.recoveryCode"), NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void 탈퇴하면_내_기록만_모두_지워진다() throws Exception {
        signup("other_1");
        User me = userRepository.findByLoginId("minji_07").orElseThrow();
        User other = userRepository.findByLoginId("other_1").orElseThrow();
        saveRecords(me);
        saveRecords(other);
        entityManager.flush();
        entityManager.clear();

        withPassword("/users/me/withdrawal", "wrong-password").andExpect(status().isBadRequest());
        assertThat(userRepository.count()).isEqualTo(2);
        withPassword("/users/me/withdrawal", PASSWORD).andExpect(status().isNoContent());
        userRepository.flush();

        assertThat(userRepository.findAll()).extracting(User::getLoginId).containsExactly("other_1");
        assertThat(completionRepository.count()).isEqualTo(1);
        assertThat(busyDayRepository.count()).isEqualTo(1);
        assertThat(answerRepository.count()).isEqualTo(1);
        assertThat(periodRepository.count()).isEqualTo(1);
        assertThat(noteRepository.count()).isEqualTo(1);
        assertThat(savedSchoolRepository.count()).isEqualTo(1);
        assertThat(gradeRepository.count()).isEqualTo(1);
        assertThat(inquiryRepository.count()).isEqualTo(1);
        assertThat(photoRepository.count()).isEqualTo(1);
        assertThat(sessionRepository.count()).isEqualTo(1);
        me(token).andExpect(status().isUnauthorized());
        signup("minji_07").andExpect(status().isCreated());
    }

    private void saveRecords(User user) {
        Card card = cardRepository.findById(1L).orElseThrow();
        completionRepository.save(new Completion(user, card, TODAY));
        busyDayRepository.save(new BusyDay(user, TODAY));
        answerRepository.save(new InterviewAnswer(user.getId(), 1L, "답변"));
        periodRepository.save(new SpecialPeriod(user, new SpecialPeriodRequest("시험 기간", TODAY, TODAY, 0)));
        noteRepository.save(new Note(user, card, "메모"));
        savedSchoolRepository.save(new SavedSchool(user, 1L));
        gradeRepository.save(new Grade(user, new GradeRequest(2, 1, "수학", Achievement.A, 93)));
        inquiryRepository.save(new Inquiry(user, InquiryType.QUESTION, null, "문의", TODAY));
        photoRepository.save(new UserPhoto(user.getId(), new byte[]{1}));
    }

    private ResultActions signup(String loginId) throws Exception {
        return send(post("/users").content("""
                {"loginId": "%s", "password": "%s", "email": "%s@example.com", %s,
                 "schoolType": "MEISTER", "deadline": "2026-10-31"}"""
                .formatted(loginId, PASSWORD, UUID.randomUUID(), TestUsers.PROFILE)));
    }

    private ResultActions login(String password) throws Exception {
        return send(post("/auth/login").content("""
                {"loginId": "minji_07", "password": "%s"}""".formatted(password)));
    }

    private ResultActions reset(String recoveryCode, String newPassword) throws Exception {
        return send(post("/auth/password-reset").content("""
                {"loginId": "minji_07", "recoveryCode": "%s", "newPassword": "%s"}"""
                .formatted(recoveryCode, newPassword)));
    }

    private ResultActions withPassword(String path, String password) throws Exception {
        return send(post(path).header("X-User-Token", token).content("""
                {"password": "%s"}""".formatted(password)));
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON));
    }

    private ResultActions me(String token) throws Exception {
        return mockMvc.perform(get("/users/me").header("X-User-Token", token));
    }

    private String read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }
}
