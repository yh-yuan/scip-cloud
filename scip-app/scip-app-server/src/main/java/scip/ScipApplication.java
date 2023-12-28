package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ScipApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScipApplication.class, args);
        System.out.println("app启动成功");
    }
}
