package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@SpringBootApplication
@EnableFeignClients
public class PermissionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PermissionApplication.class, args);
        System.out.println("permission启动成功");
    }


}
