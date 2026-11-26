package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Size(max = 30) String userId,
        @NotBlank @Size(min = 4, max = 30) String userPwd,
        @NotBlank @Size(max = 30) String userName) {
}
