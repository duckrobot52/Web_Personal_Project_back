package kosta.mvc.dto;

import kosta.mvc.domain.OrderLine;
import kosta.mvc.domain.Orders;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        LocalDateTime orderDate,
        String userId,
        String address,
        int totalAmount,
        List<LineResponse> lines) {

    public static OrderResponse from(Orders o) {
        List<LineResponse> lines = o.getOrderLines().stream().map(LineResponse::from).toList();
        return new OrderResponse(o.getOrderId(), o.getOrderDate(), o.getCustomer().getUserId(),
                o.getAddress(), o.getTotalAmount(), lines);
    }

    public record LineResponse(String goodsId, String goodsName, int unitPrice, int qty, int amount) {

        static LineResponse from(OrderLine l) {
            return new LineResponse(l.getGoods().getGoodsId(), l.getGoods().getGoodsName(),
                    l.getUnitPrice(), l.getQty(), l.getAmount());
        }
    }
}
