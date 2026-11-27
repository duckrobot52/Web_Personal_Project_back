package kosta.mvc.repository;

import kosta.mvc.domain.Goods;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GoodsRepository extends JpaRepository<Goods, String> {

    /** 상품명 검색 + 카테고리 필터. 둘 다 null 이면 전체 */
    @Query("""
            select g from Goods g
            where (:keyword is null or g.goodsName like concat('%', :keyword, '%'))
              and (:category is null or g.category = :category)""")
    Page<Goods> search(@Param("keyword") String keyword, @Param("category") String category, Pageable pageable);

    @Query("select distinct g.category from Goods g where g.category is not null order by g.category")
    List<String> findCategories();
}
