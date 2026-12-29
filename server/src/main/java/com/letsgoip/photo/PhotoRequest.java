package com.letsgoip.photo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/** @param image JPEG 파일. JSON에서는 base64로 주고받는다. */
public record PhotoRequest(
        @NotEmpty(message = "사진을 골라주세요.")
        @Size(max = UserPhoto.MAX_BYTES, message = "사진이 너무 커요. 다른 사진을 골라주세요.") byte[] image) {

    /** 사진이 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "PhotoRequest[]";
    }
}
