package com.letsgoip.special;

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
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/special-periods")
@RequiredArgsConstructor
public class SpecialPeriodController {

    private final SpecialPeriodService periodService;

    @Operation(summary = "특수 일정", description = "끝나지 않은 일정을 시작하는 날 순서로 준다.")
    @GetMapping
    public List<SpecialPeriodResponse> getAll(@RequestAttribute(TokenInterceptor.USER) User user) {
        return periodService.getAll(user);
    }

    @Operation(summary = "특수 일정 등록", description = "dailyCards가 0이면 카드를 쉬고 1이면 하루 한 장만 한다. "
            + "겹치는 날은 쉬는 쪽을 따른다.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpecialPeriodResponse add(@RequestAttribute(TokenInterceptor.USER) User user,
                                     @Valid @RequestBody SpecialPeriodRequest request) {
        return periodService.add(user, request);
    }

    @Operation(summary = "특수 일정 지우기")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id) {
        periodService.remove(user, id);
    }
}
