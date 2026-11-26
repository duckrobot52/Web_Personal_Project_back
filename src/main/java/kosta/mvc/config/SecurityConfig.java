/*
 * [보안 주석 처리] 활성화 방법
 *  1) pom.xml 에서 spring-boot-starter-security, jjwt-api/impl/jackson 주석 해제
 *  2) 이 블록 주석을 제거
 *  3) security/JwtTokenProvider.java, security/JwtAuthenticationFilter.java 도 같은 방식으로 해제
 *  4) AuthController.login 에서 토큰을 발급해 응답에 포함
 *
package kosta.mvc.config;

import kosta.mvc.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())                       // REST API: 토큰 기반이라 CSRF 비활성화
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/goods/**").permitAll()
                .requestMatchers("/api/goods/**").hasRole("ADMIN")   // 상품 등록/수정/삭제는 관리자
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
*/
