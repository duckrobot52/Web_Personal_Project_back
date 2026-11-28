package kosta.mvc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** step19 Customer (customer 테이블) */
@Entity
@Table(name = "customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer {

    @Id
    @Column(name = "user_id", length = 30)
    private String userId;

    // BCrypt 해시 저장(60자). 기존 varchar(30)이면 ALTER 필요
    @Column(name = "user_pwd", nullable = false, length = 100)
    private String userPwd;

    @Column(name = "user_name", length = 30)
    private String userName;

    @Column(name = "reg_date")
    private LocalDate regDate;

    public Customer(String userId, String userPwd, String userName) {
        this.userId = userId;
        this.userPwd = userPwd;
        this.userName = userName;
        this.regDate = LocalDate.now();
    }

    public void changeName(String userName) {
        this.userName = userName;
    }

    public void changePassword(String encodedPwd) {
        this.userPwd = encodedPwd;
    }
}
