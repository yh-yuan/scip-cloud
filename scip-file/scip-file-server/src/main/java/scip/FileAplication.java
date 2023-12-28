package scip;

import cn.scip.spring.file.storage.EnableFileStorage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@EnableFileStorage
public class FileAplication {
    public static void main(String[] args) {
        SpringApplication.run(FileAplication.class,args);
        System.out.println("scipFile启动完成");
    }
}
