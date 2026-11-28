package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 로그인 토큰이 아직 없으므로 현재 비밀번호로 본인을 확인한다. */
public record ChangeNameRequest(
        @NotBlank String userId,
        @NotBlank String userPwd,
        @NotBlank @Size(max = 30) String userName) {
}
