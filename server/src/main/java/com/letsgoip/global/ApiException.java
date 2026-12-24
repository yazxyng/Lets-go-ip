package com.letsgoip.global;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 사용자에게 보여줄 메시지를 담은 예외 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
