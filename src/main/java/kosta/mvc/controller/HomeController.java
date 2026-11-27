package kosta.mvc.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 루트("/") 접속 시 서버 연결 상태를 안내하는 컨트롤러.
 */
@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    public String home() {
        return """
                <!DOCTYPE html>
                <html lang="ko">
                <head>
                    <meta charset="UTF-8">
                    <title>서버 연결 확인</title>
                </head>
                <body>
                    <h1>서버에 성공적으로 연결되었습니다.</h1>
                    <p>백엔드 API 서버가 정상적으로 실행 중입니다.</p>
                </body>
                </html>
                """;
    }
}
