package com.letsgoip.global;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 배포 서비스가 서버 상태를 확인하는 주소. 자주 불리므로 DB를 쓰지 않아 Neon을 깨우지 않는다. */
@Hidden
@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
