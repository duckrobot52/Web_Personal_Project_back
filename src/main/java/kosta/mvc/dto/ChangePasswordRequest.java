package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String userId,
        @NotBlank String currentPwd,
        @NotBlank @Size(min = 4, max = 30) String newPwd) {
}
