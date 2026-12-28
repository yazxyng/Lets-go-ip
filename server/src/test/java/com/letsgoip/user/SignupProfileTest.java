package com.letsgoip.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.letsgoip.global.FixedClock;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** 오늘은 2026-10-01 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(FixedClock.class)
@Transactional
class SignupProfileTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;

    @Test
    void 가입_정보를_저장하고_내_설정에서_볼_수_있다() throws Exception {
        String response = signup("minji_07", " 김민지 ", "2011-05-01", "서울", "Minji@Example.com", "true")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        mockMvc.perform(get("/users/me").header("X-User-Token", JsonPath.<String>read(response, "$.token")))
                .andExpect(jsonPath("$.name").value("김민지"))
                .andExpect(jsonPath("$.birthDate").value("2011-05-01"))
                .andExpect(jsonPath("$.region").value("서울"))
                .andExpect(jsonPath("$.email").value("minji@example.com"));
        assertThat(userRepository.findAll()).extracting(User::getTermsAgreedDate)
                .containsExactly(LocalDate.of(2026, 10, 1));
    }

    @Test
    void 만_14세부터_가입할_수_있다() throws Exception {
        signup("young_01", "김민지", "2012-10-02", "서울", "a@example.com", "true").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("만 14세부터 가입할 수 있어요."));
        signup("young_01", "김민지", "2012-10-01", "서울", "a@example.com", "true").andExpect(status().isCreated());
    }

    @Test
    void 잘못된_가입_정보는_안내하고_저장하지_않는다() throws Exception {
        expect(signup("minji_07", " ", "2011-05-01", "서울", "a@example.com", "true"), "이름을 적어주세요.");
        expect(signup("minji_07", "김민지", "2027-05-01", "서울", "a@example.com", "true"), "생년월일을 다시 확인해 주세요.");
        expect(signup("minji_07", "김민지", "2011-05-01", "도쿄", "a@example.com", "true"), "거주 지역을 골라주세요.");
        for (String email : new String[]{"minji", "minji@", "minji@example", "a b@example.com"}) {
            expect(signup("minji_07", "김민지", "2011-05-01", "서울", email, "true"), "이메일 주소를 다시 확인해 주세요.");
        }
        expect(signup("minji_07", "김민지", "2011-05-01", "서울", "a@example.com", "false"),
                "필수 약관에 동의해야 가입할 수 있어요.");
        assertThat(userRepository.count()).isZero();
    }

    @Test
    void 이메일은_한_번만_쓸_수_있다() throws Exception {
        checkEmail("minji@example.com").andExpect(jsonPath("$.available").value(true));
        signup("minji_07", "김민지", "2011-05-01", "서울", "minji@example.com", "true");
        checkEmail("MINJI@example.com").andExpect(jsonPath("$.available").value(false));
        signup("minji_08", "김민지", "2011-05-01", "서울", "MINJI@example.com", "true")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("이미 가입한 이메일이에요."));
        checkEmail("minji").andExpect(status().isBadRequest());
    }

    private void expect(ResultActions result, String message) throws Exception {
        result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value(message));
    }

    private ResultActions checkEmail(String email) throws Exception {
        return send("/auth/email-check", "{\"email\": \"" + email + "\"}");
    }

    private ResultActions signup(String loginId, String name, String birthDate, String region, String email,
                                 String termsAgreed) throws Exception {
        return send("/users", """
                {"loginId": "%s", "password": "planner!2026", "name": "%s", "birthDate": "%s", "region": "%s",
                 "email": "%s", "termsAgreed": %s, "schoolType": "MEISTER", "deadline": "2026-10-31"}"""
                .formatted(loginId, name, birthDate, region, email, termsAgreed));
    }

    private ResultActions send(String path, String body) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
