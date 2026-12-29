package com.letsgoip.faq;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@RestController
public class FaqController {

    private final List<Faq> faqs;

    public FaqController(JsonMapper jsonMapper) throws IOException {
        try (InputStream file = new ClassPathResource("data/faqs.json").getInputStream()) {
            faqs = List.copyOf(jsonMapper.readValue(file, new TypeReference<List<Faq>>() {
            }));
        }
    }

    @Operation(summary = "자주 묻는 질문", description = "로그인하지 않아도 볼 수 있다.")
    @SecurityRequirements
    @GetMapping("/faqs")
    public List<Faq> getFaqs() {
        return faqs;
    }
}
