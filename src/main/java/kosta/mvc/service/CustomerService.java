package kosta.mvc.service;

import kosta.mvc.domain.Customer;
import kosta.mvc.dto.CustomerResponse;
import kosta.mvc.dto.LoginRequest;
import kosta.mvc.dto.SignupRequest;
import kosta.mvc.exception.BusinessException;
import kosta.mvc.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public CustomerResponse signup(SignupRequest req) {
        if (customerRepository.existsById(req.userId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        Customer customer = customerRepository.save(
                new Customer(req.userId(), passwordEncoder.encode(req.userPwd()), req.userName()));
        return CustomerResponse.from(customer);
    }

    /** step19 CustomerService.login. JWT 발급은 SecurityConfig와 함께 주석 처리 상태. */
    @Transactional(readOnly = true)
    public CustomerResponse login(LoginRequest req) {
        Customer customer = customerRepository.findById(req.userId())
                .filter(c -> passwordEncoder.matches(req.userPwd(), c.getUserPwd()))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."));
        return CustomerResponse.from(customer);
    }
}
