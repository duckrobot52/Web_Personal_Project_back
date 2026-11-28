package kosta.mvc.service;

import kosta.mvc.domain.Customer;
import kosta.mvc.domain.Goods;
import kosta.mvc.domain.OrderLine;
import kosta.mvc.domain.Orders;
import kosta.mvc.dto.OrderRequest;
import kosta.mvc.dto.OrderResponse;
import kosta.mvc.dto.PageResponse;
import kosta.mvc.exception.BusinessException;
import kosta.mvc.repository.CustomerRepository;
import kosta.mvc.repository.GoodsRepository;
import kosta.mvc.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final GoodsRepository goodsRepository;

    /**
     * 주문하기 (step19 OrderDAOImpl.orderInsert)
     * 1) 상품 단가 조회  2) 재고 확인 후 차감  3) orders + order_line 저장
     * 한 트랜잭션이므로 중간에 실패하면 전부 롤백된다.
     */
    @Transactional
    public OrderResponse place(String userId, OrderRequest req) {
        Customer customer = customerRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다: " + userId));

        Orders order = new Orders(customer, req.address());
        for (OrderRequest.ItemRequest item : req.items()) {
            Goods goods = goodsRepository.findById(item.goodsId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다: " + item.goodsId()));
            // ponytail: 동시 주문 시 초과 판매 가능. 필요해지면 @Lock(PESSIMISTIC_WRITE) 또는 @Version 추가
            goods.decreaseStock(item.qty());
            order.addOrderLine(new OrderLine(goods, item.qty()));
        }
        return OrderResponse.from(orderRepository.save(order));
    }

    /** 회원별 주문내역 (step19 selectOrdersByUserId) */
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findByUser(String userId, Pageable pageable) {
        return PageResponse.of(orderRepository.findByCustomerUserId(userId, pageable).map(OrderResponse::from));
    }
}
