package com.letsgoip.inquiry;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;

    @Operation(summary = "오류 제보와 문의 보내기", description = "schoolId는 선택이다. 답은 가입한 이메일로 보낸다고 안내한다.")
    @PostMapping("/inquiries")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestAttribute(TokenInterceptor.USER) User user, @Valid @RequestBody InquiryRequest request) {
        inquiryService.create(user, request);
    }
}
