package com.letsgoip.plan;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @Operation(summary = "오늘의 카드", description = "컨디션이 LOW면 한 장만 보여준다.")
    @GetMapping("/plans/today")
    public TodayResponse getToday(@RequestAttribute(TokenInterceptor.USER) User user,
                                  @RequestParam(defaultValue = "NORMAL") Condition condition) {
        return planService.getToday(user, condition);
    }

    @Operation(summary = "준비 요약", description = "홈 화면에서 원서 준비와 면접 준비가 어디까지 왔는지 보여준다.")
    @GetMapping("/plans/summary")
    public SummaryResponse getSummary(@RequestAttribute(TokenInterceptor.USER) User user) {
        return planService.getSummary(user);
    }

    @Operation(summary = "전체 일정", description = "지난 날에는 완료한 카드가, 오늘부터는 앞으로 할 카드가 들어 있다.")
    @GetMapping("/plans")
    public PlanResponse getAll(@RequestAttribute(TokenInterceptor.USER) User user) {
        return planService.getAll(user);
    }
}
