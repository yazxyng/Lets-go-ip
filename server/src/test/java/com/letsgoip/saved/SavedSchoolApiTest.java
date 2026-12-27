package com.letsgoip.saved;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class SavedSchoolApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    SavedSchoolRepository savedSchoolRepository;

    User user;

    @BeforeEach
    void setUp() {
        user = testUsers.save("test-token", SchoolType.MEISTER, 137L, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 저장과_해제는_여러_번_해도_결과가_같다() throws Exception {
        send(put("/saved-schools/1")).andExpect(status().isNoContent());
        send(put("/saved-schools/1")).andExpect(status().isNoContent());
        assertThat(savedSchoolRepository.findAll()).extracting(SavedSchool::getSchoolId).containsExactly(1L);

        send(delete("/saved-schools/1")).andExpect(status().isNoContent());
        send(delete("/saved-schools/1")).andExpect(status().isNoContent());
        assertThat(savedSchoolRepository.count()).isZero();
    }

    @Test
    void 없는_학교나_로그인하지_않은_요청은_받지_않는다() throws Exception {
        send(put("/saved-schools/99999")).andExpect(status().isNotFound());
        mockMvc.perform(put("/saved-schools/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void 다른_사용자가_저장한_학교는_지우지_않는다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        savedSchoolRepository.save(new SavedSchool(other, 1L));
        send(delete("/saved-schools/1")).andExpect(status().isNoContent());
        assertThat(savedSchoolRepository.count()).isEqualTo(1);
    }

    @Test
    void 저장한_학교를_마감이_가까운_순서로_보여준다() throws Exception {
        User other = testUsers.save("other", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        savedSchoolRepository.save(new SavedSchool(other, 5L));
        for (long id : new long[]{1, 2, 3, 4, 137}) {
            send(put("/saved-schools/" + id));
        }
        deadline(2, "\"2026-10-01\"");
        savedSchoolRepository.findByUserIdAndSchoolId(user.getId(), 3L).orElseThrow()
                .changeDeadline(TODAY.minusDays(2));

        send(get("/saved-schools")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].school.id").value(contains(2, 137, 4, 3, 1)))
                .andExpect(jsonPath("$[*].target").value(contains(false, true, false, false, false)))
                .andExpect(jsonPath("$[*].daysLeft").value(contains(0, 30, null, -2, null)))
                .andExpect(jsonPath("$[1].deadline").value("2026-10-31"))
                .andExpect(jsonPath("$[0].school.name").isNotEmpty());
    }

    @Test
    void 마감일을_넣고_지울_수_있다() throws Exception {
        send(put("/saved-schools/1"));
        deadline(1, "\"2026-10-01\"").andExpect(status().isNoContent());
        assertThat(savedSchoolRepository.findAll()).extracting(SavedSchool::getDeadline).containsExactly(TODAY);
        deadline(1, "null").andExpect(status().isNoContent());
        assertThat(savedSchoolRepository.findAll()).extracting(SavedSchool::getDeadline).containsOnlyNulls();
    }

    @Test
    void 지난_날짜나_저장하지_않은_학교나_목표_학교의_마감일은_받지_않는다() throws Exception {
        send(put("/saved-schools/1"));
        send(put("/saved-schools/137"));
        deadline(1, "\"2026-09-30\"").andExpect(status().isBadRequest());
        deadline(2, "\"2026-10-20\"").andExpect(status().isNotFound());
        deadline(137, "\"2026-10-20\"").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("목표 학교의 마감일은 내 설정에서 바꿔주세요."));
    }

    @Test
    void 상세_화면에_쓸_저장_여부와_디데이를_준다() throws Exception {
        send(put("/saved-schools/1"));
        deadline(1, "\"2026-10-11\"");
        send(get("/saved-schools/1")).andExpect(jsonPath("$.saved").value(true))
                .andExpect(jsonPath("$.target").value(false)).andExpect(jsonPath("$.daysLeft").value(10));
        send(get("/saved-schools/2")).andExpect(jsonPath("$.saved").value(false))
                .andExpect(jsonPath("$.daysLeft").isEmpty());
        // 목표 학교는 저장하지 않아도 플래너 마감일로 디데이가 나온다.
        send(get("/saved-schools/137")).andExpect(jsonPath("$.saved").value(false))
                .andExpect(jsonPath("$.target").value(true)).andExpect(jsonPath("$.daysLeft").value(30));
        send(get("/saved-schools/99999")).andExpect(status().isNotFound());
    }

    private ResultActions deadline(long schoolId, String deadline) throws Exception {
        return send(put("/saved-schools/" + schoolId + "/deadline").contentType(MediaType.APPLICATION_JSON)
                .content("{\"deadline\": " + deadline + "}"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("X-User-Token", "test-token"));
    }
}
