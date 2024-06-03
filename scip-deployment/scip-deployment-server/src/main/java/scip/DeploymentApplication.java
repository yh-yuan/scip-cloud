package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 热更新启动类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@SpringBootApplication
@EnableFeignClients
public class DeploymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeploymentApplication.class, args);
        System.out.println("deployment启动成功");
    }

}
