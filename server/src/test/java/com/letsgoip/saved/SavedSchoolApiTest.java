package com.letsgoip.saved;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("X-User-Token", "test-token"));
    }
}
