package kosta.mvc.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Page 객체를 직접 직렬화하지 않고 필요한 필드만 내보낸다. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <T> PageResponse<T> of(Page<T> p) {
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
