package kosta.mvc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kosta.mvc.exception.BusinessException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/** step19 Goods (goods 테이블) + 쇼핑몰용 카테고리/설명/이미지 */
@Entity
@Table(name = "goods")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Goods {

    @Id
    @Column(name = "goods_id", length = 20)
    private String goodsId;

    @Column(name = "goods_name", nullable = false, length = 50)
    private String goodsName;

    @Column(name = "goods_price")
    private int goodsPrice;

    private int stock;

    @Column(name = "regdate")
    private LocalDateTime regDate;

    @Column(length = 20)
    private String category;

    @Column(length = 500)
    private String description;

    @Column(name = "image_url", length = 300)
    private String imageUrl;

    public Goods(String goodsId, String goodsName, int goodsPrice, int stock) {
        this(goodsId, goodsName, goodsPrice, stock, null, null, null);
    }

    public Goods(String goodsId, String goodsName, int goodsPrice, int stock,
                 String category, String description, String imageUrl) {
        this.goodsId = goodsId;
        this.goodsName = goodsName;
        this.goodsPrice = goodsPrice;
        this.stock = stock;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
        this.regDate = LocalDateTime.now();
    }

    /** 초기 데이터용: 등록일을 흩어 놓아야 신상품 정렬이 의미 있다 */
    public Goods registeredAt(LocalDateTime regDate) {
        this.regDate = regDate;
        return this;
    }

    public void update(String goodsName, int goodsPrice, int stock, String category, String description, String imageUrl) {
        this.goodsName = goodsName;
        this.goodsPrice = goodsPrice;
        this.stock = stock;
        this.category = category;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    /** step19 OrderDAOImpl 재고 체크 + 재고 감소 */
    public void decreaseStock(int qty) {
        if (this.stock < qty) {
            throw new BusinessException(HttpStatus.CONFLICT, goodsName + " 재고가 부족합니다.");
        }
        this.stock -= qty;
    }
}
