package com.letsgoip.school;

import com.letsgoip.user.SchoolType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 초기 설정에서 학교를 고를 수 있도록 토큰 없이 쓸 수 있다. */
@RestController
@RequestMapping("/schools")
@RequiredArgsConstructor
@SecurityRequirements
public class SchoolController {

    private final SchoolService schoolService;

    @Operation(summary = "학교 검색", description = "조건은 모두 선택이다. keyword는 학교 이름과 학과에서 찾는다. region은 서울, 경기, 전남처럼 줄임말로 보낸다.")
    @GetMapping
    public SchoolSearchResponse search(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) SchoolType type,
                                       @RequestParam(required = false) SchoolCategory category,
                                       @RequestParam(required = false) Field field,
                                       @RequestParam(required = false) String region,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return schoolService.search(keyword, type, category, field, region, page, size);
    }

    @Operation(summary = "분야 목록", description = "분야 버튼에 쓸 이름과 학교 수")
    @GetMapping("/fields")
    public List<FieldResponse> getFields() {
        return schoolService.getFields();
    }

    @Operation(summary = "학교 상세")
    @GetMapping("/{id}")
    public School get(@PathVariable Long id) {
        return schoolService.get(id);
    }
}
