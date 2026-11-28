package kosta.mvc.service;

import kosta.mvc.domain.Customer;
import kosta.mvc.dto.ChangeNameRequest;
import kosta.mvc.dto.ChangePasswordRequest;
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

    /** step19 CustomerService.login. 토큰은 AuthController 가 발급한다. */
    @Transactional(readOnly = true)
    public CustomerResponse login(LoginRequest req) {
        return CustomerResponse.from(verify(req.userId(), req.userPwd(), "아이디 또는 비밀번호가 올바르지 않습니다."));
    }

    @Transactional
    public CustomerResponse changeName(String userId, ChangeNameRequest req) {
        Customer customer = verify(userId, req.userPwd(), "현재 비밀번호가 올바르지 않습니다.");
        customer.changeName(req.userName().trim());
        return CustomerResponse.from(customer);
    }

    @Transactional
    public void changePassword(String userId, ChangePasswordRequest req) {
        Customer customer = verify(userId, req.currentPwd(), "현재 비밀번호가 올바르지 않습니다.");
        if (req.currentPwd().equals(req.newPwd())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "새 비밀번호가 현재 비밀번호와 같습니다.");
        }
        customer.changePassword(passwordEncoder.encode(req.newPwd()));
    }

    private Customer verify(String userId, String rawPwd, String failMessage) {
        return customerRepository.findById(userId)
                .filter(c -> passwordEncoder.matches(rawPwd, c.getUserPwd()))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, failMessage));
    }
}
