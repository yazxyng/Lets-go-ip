package com.letsgoip.tip;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@RestController
public class TipController {

    private final List<InterviewTip> tips;

    public TipController(JsonMapper jsonMapper) throws IOException {
        try (InputStream file = new ClassPathResource("data/interview-tips.json").getInputStream()) {
            tips = List.copyOf(jsonMapper.readValue(file, new TypeReference<List<InterviewTip>>() {
            }));
        }
    }

    @Operation(summary = "면접 꿀팁", description = "category는 선택이다. 로그인하지 않아도 볼 수 있다.")
    @SecurityRequirements
    @GetMapping("/interview-tips")
    public List<InterviewTip> getTips(@RequestParam(required = false) TipCategory category) {
        return tips.stream().filter(tip -> category == null || tip.category() == category).toList();
    }
}
