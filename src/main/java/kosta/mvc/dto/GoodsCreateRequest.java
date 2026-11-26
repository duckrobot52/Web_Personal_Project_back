package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GoodsCreateRequest(
        @NotBlank @Size(max = 20) String goodsId,
        @NotBlank @Size(max = 50) String goodsName,
        @PositiveOrZero int goodsPrice,
        @PositiveOrZero int stock) {
}
