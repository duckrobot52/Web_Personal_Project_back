package kosta.mvc.dto;

import kosta.mvc.domain.Customer;

import java.time.LocalDate;

/** 비밀번호는 응답에 포함하지 않는다. */
public record CustomerResponse(String userId, String userName, LocalDate regDate) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getUserId(), c.getUserName(), c.getRegDate());
    }
}
