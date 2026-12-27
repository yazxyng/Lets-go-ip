package com.letsgoip.global;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.cors.allowed-origins=https://app.example.com,https://other.example.com")
@AutoConfigureMockMvc
class DeployConfigTest {

    private static final String ALLOW_ORIGIN = "Access-Control-Allow-Origin";

    @Autowired
    MockMvc mockMvc;

    @Test
    void 상태_확인은_토큰_없이_된다() throws Exception {
        mockMvc.perform(get("/health")).andExpect(status().isOk()).andExpect(content().string("ok"));
    }

    @Test
    void 허용한_화면은_토큰_헤더를_보낼_수_있다() throws Exception {
        mockMvc.perform(options("/users/me").header("Origin", "https://other.example.com")
                        .header("Access-Control-Request-Method", "PUT")
                        .header("Access-Control-Request-Headers", "content-type,x-user-token"))
                .andExpect(status().isOk())
                .andExpect(header().string(ALLOW_ORIGIN, "https://other.example.com"));
        // 토큰이 틀려도 화면에서 안내 메시지를 읽을 수 있어야 한다.
        mockMvc.perform(get("/users/me").header("Origin", "https://app.example.com"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(ALLOW_ORIGIN, "https://app.example.com"));
    }

    @Test
    void 허용하지_않은_화면은_막는다() throws Exception {
        mockMvc.perform(get("/schools").header("Origin", "https://evil.example.com"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(ALLOW_ORIGIN));
    }
}
