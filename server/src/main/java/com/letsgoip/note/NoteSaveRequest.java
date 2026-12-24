package com.letsgoip.note;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NoteSaveRequest(
        @NotNull(message = "메모 내용을 보내주세요.")
        @Size(max = Note.MAX_LENGTH, message = "메모는 " + Note.MAX_LENGTH + "자까지 쓸 수 있어요.")
        String text) {
}
