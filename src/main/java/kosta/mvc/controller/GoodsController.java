package kosta.mvc.controller;

import jakarta.validation.Valid;
import kosta.mvc.dto.GoodsCreateRequest;
import kosta.mvc.dto.GoodsResponse;
import kosta.mvc.dto.GoodsUpdateRequest;
import kosta.mvc.dto.PageResponse;
import kosta.mvc.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    /** 목록 + 검색(keyword) + 카테고리(category) + 페이징(page, size, sort) */
    @GetMapping
    public PageResponse<GoodsResponse> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @PageableDefault(size = 10, sort = "goodsId") Pageable pageable) {
        return goodsService.search(keyword, category, pageable);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return goodsService.categories();
    }

    @GetMapping("/{goodsId}")
    public GoodsResponse get(@PathVariable String goodsId) {
        return goodsService.get(goodsId);
    }

    // 관리자 전용 (SecurityConfig 에서 ROLE_ADMIN 으로 제한)
    @PostMapping
    public ResponseEntity<GoodsResponse> create(@Valid @RequestBody GoodsCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goodsService.create(req));
    }

    @PutMapping("/{goodsId}")
    public GoodsResponse update(@PathVariable String goodsId, @Valid @RequestBody GoodsUpdateRequest req) {
        return goodsService.update(goodsId, req);
    }

    @DeleteMapping("/{goodsId}")
    public ResponseEntity<Void> delete(@PathVariable String goodsId) {
        goodsService.delete(goodsId);
        return ResponseEntity.noContent().build();
    }
}
