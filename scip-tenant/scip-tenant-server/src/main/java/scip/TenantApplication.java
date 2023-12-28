package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 多租户服务启动类
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@SpringBootApplication
@EnableFeignClients
public class TenantApplication {

    public static void main(String[] args) {
        SpringApplication.run(TenantApplication.class, args);
        System.out.println("tenant启动成功");
    }

}
