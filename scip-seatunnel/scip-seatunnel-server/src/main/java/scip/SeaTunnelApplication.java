package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
@EnableScheduling
public class SeaTunnelApplication {
    public static void main(String[] args) {
        SpringApplication.run(SeaTunnelApplication.class, args);
        System.out.println("SeaTunnel服务启动成功");
    }
}
