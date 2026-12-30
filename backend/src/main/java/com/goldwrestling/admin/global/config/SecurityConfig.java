package com.goldwrestling.admin.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 초기 보안 설정.
 *
 * <p>인증/인가 방식(세션, 토큰 등)은 아직 결정되지 않았다. 결정 전까지는 로그인 수단을 제공하지 않고
 * 모든 요청의 접근을 제한한다. 로컬 프로파일에서만 API 문서(Swagger) 경로를 허용한다.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] API_DOCS_PATHS = {
            "/swagger-ui.html",
            "/swagger-ui/**",
            "/v3/api-docs",
            "/v3/api-docs/**"
    };

    @Bean
    @Order(1)
    @Profile("local")
    SecurityFilterChain localApiDocsSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(API_DOCS_PATHS)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
        return http.build();
    }
}
