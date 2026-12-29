package com.letsgoip.photo;

/** @param image base64로 바꾼 JPEG. 사진이 없으면 null */
public record PhotoResponse(byte[] image) {
}
