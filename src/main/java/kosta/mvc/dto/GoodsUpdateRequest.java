package kosta.mvc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GoodsUpdateRequest(
        @NotBlank @Size(max = 50) String goodsName,
        @PositiveOrZero int goodsPrice,
        @PositiveOrZero int stock,
        @Size(max = 20) String category,
        @Size(max = 500) String description,
        @Size(max = 300) String imageUrl) {
}
