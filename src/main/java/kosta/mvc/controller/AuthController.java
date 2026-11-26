package kosta.mvc.controller;

import jakarta.validation.Valid;
import kosta.mvc.dto.CustomerResponse;
import kosta.mvc.dto.LoginRequest;
import kosta.mvc.dto.SignupRequest;
import kosta.mvc.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CustomerService customerService;

    @PostMapping("/signup")
    public ResponseEntity<CustomerResponse> signup(@Valid @RequestBody SignupRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.signup(req));
    }

    // 보안 활성화 시: JwtTokenProvider로 토큰 발급 후 응답에 포함 (security/ 주석 참고)
    @PostMapping("/login")
    public ResponseEntity<CustomerResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(customerService.login(req));
    }
}
