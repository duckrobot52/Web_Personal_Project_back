package kosta.mvc.repository;

import kosta.mvc.domain.Orders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Orders, Long> {

    /** 회원별 주문내역 (step19 selectOrdersByUserId) */
    Page<Orders> findByCustomerUserId(String userId, Pageable pageable);
}
