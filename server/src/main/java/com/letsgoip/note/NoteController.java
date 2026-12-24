package com.letsgoip.note;

import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @Operation(summary = "메모 저장", description = "내용을 비워서 보내면 메모를 지운다.")
    @PutMapping("/cards/{id}/note")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@RequestAttribute(TokenInterceptor.USER) User user, @PathVariable Long id,
                     @Valid @RequestBody NoteSaveRequest request) {
        noteService.save(user, id, request.text());
    }

    @Operation(summary = "재료함", description = "카드에 남긴 메모를 카드 순서대로 모두 보여준다.")
    @GetMapping("/notes")
    public List<NoteResponse> getAll(@RequestAttribute(TokenInterceptor.USER) User user) {
        return noteService.getAll(user);
    }
}
