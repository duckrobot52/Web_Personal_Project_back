package kosta.mvc.dto;

import kosta.mvc.domain.Goods;

import java.time.LocalDateTime;

public record GoodsResponse(String goodsId, String goodsName, int goodsPrice, int stock, LocalDateTime regDate) {

    public static GoodsResponse from(Goods g) {
        return new GoodsResponse(g.getGoodsId(), g.getGoodsName(), g.getGoodsPrice(), g.getStock(), g.getRegDate());
    }
}
