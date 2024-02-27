package scip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author xuxueli 2018-10-28 00:38:13
 */
@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class ScheduleTaskApplication {

	public static void main(String[] args) {
        SpringApplication.run(ScheduleTaskApplication.class, args);
		System.out.println("scheduleTask启动成功");
	}

}