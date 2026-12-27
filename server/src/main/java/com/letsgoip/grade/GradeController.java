package com.letsgoip.grade;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @Operation(summary = "성적 모아보기", description = "학기별로 묶어서 준다.")
    @GetMapping
    public List<SemesterResponse> getAll(@RequestAttribute(TokenInterceptor.USER) User user) {
        return gradeService.getAll(user);
    }

    @Operation(summary = "성적 적기")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GradeResponse add(@RequestAttribute(TokenInterceptor.USER) User user,
                             @Valid @RequestBody GradeRequest request) {
        return gradeService.add(user, request);
    }

    @Operation(summary = "성적 고치기", description = "바꾸지 않는 값도 함께 보낸다.")
    @PutMapping("/{id}")
    public GradeResponse change(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id,
                                @Valid @RequestBody GradeRequest request) {
        return gradeService.change(user, id, request);
    }

    @Operation(summary = "성적 지우기")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id) {
        gradeService.remove(user, id);
    }
}
