package kosta.mvc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** step19 OrderLine (order_line 테이블) */
@Entity
@Table(name = "order_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_id")
    private Long orderLineId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private Orders orders;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goods_id")
    private Goods goods;

    @Column(name = "unit_price")
    private int unitPrice;

    private int qty;

    private int amount;

    /** 단가는 DB 상품 가격을 사용 (클라이언트 입력 무시) */
    public OrderLine(Goods goods, int qty) {
        this.goods = goods;
        this.qty = qty;
        this.unitPrice = goods.getGoodsPrice();
        this.amount = this.unitPrice * qty;
    }

    void setOrders(Orders orders) {
        this.orders = orders;
    }
}
