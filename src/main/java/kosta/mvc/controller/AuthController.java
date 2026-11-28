package kosta.mvc.controller;

import jakarta.validation.Valid;
import kosta.mvc.dto.ChangeNameRequest;
import kosta.mvc.dto.ChangePasswordRequest;
import kosta.mvc.dto.CustomerResponse;
import kosta.mvc.dto.LoginRequest;
import kosta.mvc.dto.LoginResponse;
import kosta.mvc.dto.SignupRequest;
import kosta.mvc.security.JwtTokenProvider;
import kosta.mvc.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CustomerService customerService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/signup")
    public ResponseEntity<CustomerResponse> signup(@Valid @RequestBody SignupRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.signup(req));
    }

    /** 아이디/비밀번호가 맞으면 JWT 발급 */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        CustomerResponse customer = customerService.login(req);
        return LoginResponse.of(customer, jwtTokenProvider.createToken(customer.userId()));
    }

    // 마이페이지: 닉네임 변경 (회원은 토큰에서 꺼낸다)
    @PatchMapping("/me/name")
    public CustomerResponse changeName(@AuthenticationPrincipal String userId, @Valid @RequestBody ChangeNameRequest req) {
        return customerService.changeName(userId, req);
    }

    // 마이페이지: 비밀번호 변경
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal String userId, @Valid @RequestBody ChangePasswordRequest req) {
        customerService.changePassword(userId, req);
        return ResponseEntity.noContent().build();
    }
}
