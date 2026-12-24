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

    @Operation(summary = "쉬는 날 해제")
    @DeleteMapping("/busy-days/{date}")
    public void removeBusyDay(@RequestAttribute(TokenInterceptor.USER) User user,
                              @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        progressService.removeBusyDay(user, date);
    }
}
