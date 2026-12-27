package com.letsgoip.global;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/** 다른 주소에 있는 화면이 API를 부를 수 있게 한다. 토큰 확인보다 먼저 처리되도록 필터를 쓴다. */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter(@Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(allowedOrigins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        cors.setAllowedHeaders(List.of("Content-Type", TokenInterceptor.HEADER));
        cors.setMaxAge(Duration.ofHours(1));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 주소를 정하지 않았으면 검사하지 않는다. 로컬 개발 화면은 프록시로 부르므로 허용이 필요 없다.
        if (!allowedOrigins.isEmpty()) {
            source.registerCorsConfiguration("/**", cors);
        }
        return new CorsFilter(source);
    }
}
