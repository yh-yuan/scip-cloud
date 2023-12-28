package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ExtendApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExtendApplication.class, args);
        System.out.println("Extend启动成功");
    }
}
