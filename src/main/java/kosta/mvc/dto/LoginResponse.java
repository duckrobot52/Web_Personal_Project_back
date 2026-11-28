package kosta.mvc.dto;

import java.time.LocalDate;

/** 로그인 결과: 회원 정보 + 이후 요청에 쓸 JWT */
public record LoginResponse(String userId, String userName, LocalDate regDate, String token) {

    public static LoginResponse of(CustomerResponse c, String token) {
        return new LoginResponse(c.userId(), c.userName(), c.regDate(), token);
    }
}
