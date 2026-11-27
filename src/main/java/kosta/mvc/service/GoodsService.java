package kosta.mvc.service;

import kosta.mvc.domain.Goods;
import kosta.mvc.dto.GoodsCreateRequest;
import kosta.mvc.dto.GoodsResponse;
import kosta.mvc.dto.GoodsUpdateRequest;
import kosta.mvc.dto.PageResponse;
import kosta.mvc.exception.BusinessException;
import kosta.mvc.repository.GoodsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoodsService {

    private final GoodsRepository goodsRepository;

    /** 전체 조회 / 상품명 검색 / 카테고리 필터 + 페이징 (step19 goodsSelect) */
    @Transactional(readOnly = true)
    public PageResponse<GoodsResponse> search(String keyword, String category, Pageable pageable) {
        Page<Goods> page = goodsRepository.search(blankToNull(keyword), blankToNull(category), pageable);
        return PageResponse.of(page.map(GoodsResponse::from));
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return goodsRepository.findCategories();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    @Transactional(readOnly = true)
    public GoodsResponse get(String goodsId) {
        return GoodsResponse.from(find(goodsId));
    }

    @Transactional
    public GoodsResponse create(GoodsCreateRequest req) {
        if (goodsRepository.existsById(req.goodsId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 존재하는 상품번호입니다: " + req.goodsId());
        }
        Goods goods = goodsRepository.save(
                new Goods(req.goodsId(), req.goodsName(), req.goodsPrice(), req.stock(),
                        req.category(), req.description(), req.imageUrl()));
        return GoodsResponse.from(goods);
    }

    @Transactional
    public GoodsResponse update(String goodsId, GoodsUpdateRequest req) {
        Goods goods = find(goodsId);
        goods.update(req.goodsName(), req.goodsPrice(), req.stock(), req.category(), req.description(), req.imageUrl());
        return GoodsResponse.from(goods);
    }

    @Transactional
    public void delete(String goodsId) {
        goodsRepository.delete(find(goodsId));
        goodsRepository.flush(); // FK 위반을 이 시점에 드러내서 409로 변환
    }

    private Goods find(String goodsId) {
        return goodsRepository.findById(goodsId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다: " + goodsId));
    }
}
