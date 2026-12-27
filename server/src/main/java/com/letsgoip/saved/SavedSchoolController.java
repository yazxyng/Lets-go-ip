package com.letsgoip.saved;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/saved-schools")
@RequiredArgsConstructor
public class SavedSchoolController {

    private final SavedSchoolService savedSchoolService;

    @Operation(summary = "저장한 학교", description = "마감이 가까운 학교부터 준다. 마감일을 모르거나 지난 학교는 뒤에 온다.")
    @GetMapping
    public List<SavedSchoolResponse> getAll(@RequestAttribute(TokenInterceptor.USER) User user) {
        return savedSchoolService.getAll(user);
    }

    @Operation(summary = "학교 하나의 저장 여부와 디데이", description = "학교 상세 화면에서 쓴다. 저장하지 않은 학교도 된다.")
    @GetMapping("/{schoolId}")
    public SchoolStatusResponse getStatus(@RequestAttribute(TokenInterceptor.USER) User user,
                                          @PathVariable Long schoolId) {
        return savedSchoolService.getStatus(user, schoolId);
    }

    @Operation(summary = "학교 저장")
    @PutMapping("/{schoolId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long schoolId) {
        savedSchoolService.save(user, schoolId);
    }

    @Operation(summary = "저장한 학교의 원서 마감일 입력", description = "비워서 보내면 지워진다. 목표 학교는 내 설정에서 바꾼다.")
    @PutMapping("/{schoolId}/deadline")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeDeadline(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long schoolId,
                               @RequestBody DeadlineRequest request) {
        savedSchoolService.changeDeadline(user, schoolId, request.deadline());
    }

    @Operation(summary = "학교 저장 해제")
    @DeleteMapping("/{schoolId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long schoolId) {
        savedSchoolService.remove(user, schoolId);
    }
}
