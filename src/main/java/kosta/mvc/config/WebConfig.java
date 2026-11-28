package kosta.mvc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 프론트(front/, 별도 포트에서 실행)가 API를 호출할 수 있도록 CORS 허용.
 * 로컬 개발용 origin 만 허용한다. 배포 시에는 실제 프론트 도메인으로 바꾼다.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*", "http://3.36.73.195:*",
                        "https://dongnejin.o-r.kr", "https://www.dongnejin.o-r.kr")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
