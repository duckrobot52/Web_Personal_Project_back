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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 주문하기 (보안 활성화 시 userId는 토큰에서 꺼내도록 변경) */
    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.place(req));
    }

    /** 회원별 주문내역 (최신순 페이징) */
    @GetMapping
    public PageResponse<OrderResponse> list(
            @RequestParam String userId,
            @PageableDefault(size = 10, sort = "orderId", direction = Sort.Direction.DESC) Pageable pageable) {
        return orderService.findByUser(userId, pageable);
    }
}
