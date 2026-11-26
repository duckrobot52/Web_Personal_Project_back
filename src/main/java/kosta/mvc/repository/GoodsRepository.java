package kosta.mvc.repository;

import kosta.mvc.domain.Goods;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoodsRepository extends JpaRepository<Goods, String> {

    /** 상품명 검색 (step19 전체 상품 조회 + 검색 옵션) */
    Page<Goods> findByGoodsNameContaining(String goodsName, Pageable pageable);
}
