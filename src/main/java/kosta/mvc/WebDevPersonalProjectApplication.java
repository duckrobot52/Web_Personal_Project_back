package kosta.mvc;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "Goods Order API", version = "v1", description = "상품/주문 REST API (step19 JDBC 콘솔 프로젝트 이식)"))
@SpringBootApplication
public class WebDevPersonalProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebDevPersonalProjectApplication.class, args);
    }

}
