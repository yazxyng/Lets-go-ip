package com.letsgoip.progress;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@ResponseStatus(HttpStatus.NO_CONTENT)
public class ProgressController {

    private final ProgressService progressService;

    @Operation(summary = "카드 완료")
    @PutMapping("/cards/{id}/completion")
    public void complete(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id) {
        progressService.complete(user, id);
    }

    @Operation(summary = "카드 완료 취소")
    @DeleteMapping("/cards/{id}/completion")
    public void cancelCompletion(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id) {
        progressService.cancelCompletion(user, id);
    }

    @Operation(summary = "쉬는 날 지정", description = "오늘부터 마감일 사이의 날짜만 받는다. 예: 2026-10-05")
    @PutMapping("/busy-days/{date}")
    public void addBusyDay(@RequestAttribute(TokenInterceptor.USER) User user,
                           @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        progressService.addBusyDay(user, date);
    }

    @Operation(summary = "쉬는 날 여러 날 지정", description = "시험 기간처럼 이어진 날을 한 번에 넣는다. from과 to도 들어간다.")
    @PutMapping("/busy-days")
    public void addBusyDays(@RequestAttribute(TokenInterceptor.USER) User user,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        progressService.addBusyDays(user, from, to);
    }

    @Operation(summary = "쉬는 날 여러 날 해제")
    @DeleteMapping("/busy-days")
    public void removeBusyDays(@RequestAttribute(TokenInterceptor.USER) User user,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        progressService.removeBusyDays(user, from, to);
    }

    @Operation(summary = "쉬는 날 해제")
    @DeleteMapping("/busy-days/{date}")
    public void removeBusyDay(@RequestAttribute(TokenInterceptor.USER) User user,
                              @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        progressService.removeBusyDay(user, date);
    }
}
