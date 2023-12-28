package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "scip")
@EnableFeignClients(basePackages = "scip")
public class VisualdevApplication {

    public static void main(String[] args) {
        SpringApplication.run(VisualdevApplication.class, args);
        System.out.println("visualdev启动成功");
    }

}
