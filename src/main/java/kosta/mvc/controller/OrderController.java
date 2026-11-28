package kosta.mvc.controller;

import jakarta.validation.Valid;
import kosta.mvc.dto.OrderRequest;
import kosta.mvc.dto.OrderResponse;
import kosta.mvc.dto.PageResponse;
import kosta.mvc.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 주문하기: 주문자는 토큰의 회원 */
    @PostMapping
    public ResponseEntity<OrderResponse> place(@AuthenticationPrincipal String userId, @Valid @RequestBody OrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.place(userId, req));
    }

    /** 내 주문내역 (최신순 페이징). 다른 회원의 주문은 볼 수 없다 */
    @GetMapping
    public PageResponse<OrderResponse> list(
            @AuthenticationPrincipal String userId,
            @PageableDefault(size = 10, sort = "orderId", direction = Sort.Direction.DESC) Pageable pageable) {
        return orderService.findByUser(userId, pageable);
    }
}
