package kosta.mvc.exception;

import org.springframework.http.HttpStatus;

/** 업무 규칙 위반 예외 (step19 NotFoundException, 재고 부족 등) */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
