package com.letsgoip.tip;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TipApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 로그인하지_않아도_면접_꿀팁을_볼_수_있다() throws Exception {
        mockMvc.perform(get("/interview-tips")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(10))))
                .andExpect(jsonPath("$[*].title").value(everyItem(not(""))))
                .andExpect(jsonPath("$[*].content").value(everyItem(not(""))));
    }

    @Test
    void 종류마다_꿀팁이_있다() throws Exception {
        for (TipCategory category : TipCategory.values()) {
            mockMvc.perform(get("/interview-tips").param("category", category.name()))
                    .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                    .andExpect(jsonPath("$[*].category").value(everyItem(is(category.name()))));
        }
    }
}
