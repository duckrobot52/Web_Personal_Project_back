package kosta.mvc.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotBlank String userId,
        @NotBlank @Size(max = 100) String address,
        @NotEmpty List<@Valid ItemRequest> items) {

    /** step19 주문상품번호 + 주문수량. 단가는 서버가 DB에서 조회한다. */
    public record ItemRequest(
            @NotBlank String goodsId,
            @Min(1) int qty) {
    }
}
