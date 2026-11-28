package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 회원은 토큰으로 확인하고, 중요한 변경이라 현재 비밀번호를 한 번 더 확인한다. */
public record ChangeNameRequest(
        @NotBlank String userPwd,
        @NotBlank @Size(max = 30) String userName) {
}
